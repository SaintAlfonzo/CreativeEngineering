// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.SaintAlfonzo.creativecompat.compat.jei.JeiTyping;
import com.SaintAlfonzo.creativecompat.share.ShareChat;
import com.mojang.blaze3d.platform.InputConstants;
import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;

/**
 * The key of {@link ShareChat}, Shift + T by default (plan_pet_overhaul.md PET-59). The same key locks Raspberry Pie's
 * food bar and may lock the trash slot, and T alone opens the chat, so it acts only where there is something to share:
 * in a container screen with the mouse on a filled slot, where no other mod hears the key then, and in the world with a
 * mob in view, where it goes before the chat key.
 */
public final class ShareKeys {

	private static final IKeyConflictContext MOB_IN_VIEW = new IKeyConflictContext() {
		@Override
		public boolean isActive() {
			return Minecraft.getInstance().screen == null && mobInView() != null;
		}

		@Override
		public boolean conflicts(IKeyConflictContext other) {
			return this == other;
		}
	};

	private static final KeyMapping SHARE = new KeyMapping("key.creativecompat.share", MOB_IN_VIEW, KeyModifier.SHIFT,
			InputConstants.Type.KEYSYM, InputConstants.KEY_T, "key.categories.multiplayer");

	private ShareKeys() {}

	public static void register(IEventBus modEventBus) {
		modEventBus.addListener((RegisterKeyMappingsEvent event) -> event.register(SHARE));
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, ScreenEvent.KeyPressed.Pre.class,
				event -> onInput(event, event.getScreen() instanceof AbstractContainerScreen<?> screen ? screen : null,
						InputConstants.getKey(event.getKeyCode(), event.getScanCode()), KeyMods.held(SHARE.getKeyModifier(), event.getModifiers())));
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, ScreenEvent.MouseButtonPressed.Pre.class,
				event -> onInput(event, event.getScreen() instanceof AbstractContainerScreen<?> screen ? screen : null,
						// a mouse press carries no modifier bits: the keyboard is read
						InputConstants.Type.MOUSE.getOrCreate(event.getButton()), SHARE.getKeyModifier().isActive(null)));
		MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, TickEvent.ClientTickEvent.class, ShareKeys::onTick);
	}

	/**
	 * On a filled slot the press is ours, shared or still in the pause after the last share. {@code modifier}: the key's
	 * modifier is held, from the event's own bits for a key press ({@link KeyMods}).
	 */
	private static void onInput(Event event, AbstractContainerScreen<?> screen, InputConstants.Key key, boolean modifier) {
		if (screen == null || SHARE.isUnbound() || !key.equals(SHARE.getKey()) || !modifier) return;
		Slot slot = screen.getSlotUnderMouse();
		if (slot == null || !slot.hasItem() || typing(screen)) return;
		event.setCanceled(true);
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || !present()) return;
		Object ask = ask(player, screen, slot);
		if (ask != null) ShareChat.CHANNEL.sendToServer(ask);
	}

	private static Object ask(LocalPlayer player, AbstractContainerScreen<?> screen, Slot slot) {
		if (!(screen instanceof CreativeModeInventoryScreen)) return new ShareChat.SlotAsk(screen.getMenu().containerId, slot.index);
		// the server knows the player's own slots only, whose numbers differ from those of the tabs
		List<Slot> own = player.inventoryMenu.slots;
		for (Slot each : own) {
			if (each.container == slot.container && each.getItem() == slot.getItem()) {
				return new ShareChat.SlotAsk(player.inventoryMenu.containerId, each.index);
			}
		}
		return new ShareChat.TabAsk(slot.getItem());
	}

	private static boolean present() {
		var connection = Minecraft.getInstance().getConnection();
		return connection != null && ShareChat.CHANNEL.isRemotePresent(connection.getConnection());
	}

	private static void onTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		while (SHARE.consumeClick()) {
			Mob mob = mobInView();
			if (mob != null) ShareChat.CHANNEL.sendToServer(new ShareChat.MobAsk(mob.getId()));
		}
	}

	/** The mob under the crosshair when the server would share it: the first thing in the way counts. */
	private static Mob mobInView() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.level == null || !present()) return null;
		double range = CompatConfig.SHARE.mobRange.get();
		Vec3 from = player.getEyePosition();
		Vec3 way = player.getViewVector(1).scale(range);
		HitResult wall = mc.level.clip(new ClipContext(from, from.add(way), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		Vec3 to = wall.getLocation();
		AABB box = player.getBoundingBox().expandTowards(way).inflate(1);
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, from, to, box,
				entity -> !entity.isSpectator() && entity.isPickable(), from.distanceToSqr(to));
		Entity entity = hit == null ? null : hit.getEntity();
		if (entity instanceof PartEntity<?> part) entity = part.getParent();
		return ShareChat.refusal(player, entity) == null ? (Mob) entity : null;
	}

	/** Letters go to a focused text field, the screen's or JEI's. */
	private static boolean typing(AbstractContainerScreen<?> screen) {
		return ModList.get().isLoaded("jei") && JeiTyping.now() || typing(screen, 0);
	}

	private static boolean typing(GuiEventListener widget, int depth) {
		if (widget instanceof EditBox box) return box.canConsumeInput();
		if (widget instanceof ContainerEventHandler parent && depth < 8) {
			for (GuiEventListener child : parent.children()) {
				if (typing(child, depth + 1)) return true;
			}
		}
		// a recipe book's or a backpack's search box is a field, no child
		for (Class<?> type = widget.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
			for (Field field : type.getDeclaredFields()) {
				if (field.getType() != EditBox.class) continue;
				try {
					field.setAccessible(true);
					if (field.get(widget) instanceof EditBox box && box.canConsumeInput()) return true;
				} catch (ReflectiveOperationException | RuntimeException e) {
					// not readable: taken as not in use
				}
			}
		}
		return false;
	}
}
