package com.SaintAlfonzo.cdevcapture;

import com.SaintAlfonzo.cdevcapture.compat.CaptureJeiPlugin;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The step kinds of a capture spec (feature_writeup/client_capture.md 2.2) plus the driver's own {@code capture}
 * step. A step runs on the client thread, one {@link Step#tick} per client tick until it returns true; it fails
 * the test by throwing. {@link Step#onFrameEnd} is called at the end of every rendered frame while the step is
 * current (captures happen there).
 */
final class Steps {

	/** Frames rendered after a wait condition is met, before the step counts as done. */
	static final int SETTLE_FRAMES = 3;

	private Steps() {}

	abstract static class Step {
		final String kind;
		int ticks;

		Step(String kind) {
			this.kind = kind;
		}

		abstract boolean tick(CaptureDriver d) throws Exception;

		void onFrameEnd(CaptureDriver d) throws Exception {}

		/** Ticks before the step times out; long holds (walk) raise it. */
		int maxTicks(CaptureDriver d) {
			return d.plan.stepTimeoutTicks();
		}

		/** One line for the step log; set while running (command result, wait reason). */
		String note = "";
	}

	static Step parse(JsonObject o, CaptureDriver d) {
		if (o.has("cmd")) return new Cmd(o.get("cmd").getAsString(), bool(o, "allow_fail"));
		if (o.has("look")) return new Look(o.getAsJsonObject("look"));
		if (o.has("wait")) return new Wait(o.get("wait").getAsString());
		if (o.has("slot")) return new Instant("slot", mc -> mc.player.getInventory().selected =
				Math.floorMod(o.get("slot").getAsInt(), Inventory.getSelectionSize()));
		if (o.has("use")) return new Use(o.get("use").getAsString());
		if (o.has("eat")) return new Eat();
		if (o.has("attack")) return new Attack();
		if (o.has("screen")) return new OpenScreen(o.get("screen").getAsString());
		if (o.has("tooltip")) return new Tooltip(o);
		if (o.has("hover")) return new Hover(o.get("hover"));
		if (o.has("key")) return new Key(o.get("key"));
		if (o.has("reload")) return new Reload();
		if (o.has("respawn")) return new Respawn();
		if (o.has("capture")) return new CaptureShot(o.getAsJsonObject("capture"));
		Step s = Reads.parse(o);
		if (s == null) s = Moves.parse(o);
		if (s == null) s = Widgets.parse(o);
		if (s != null) return s;
		throw new IllegalArgumentException("unknown step " + o);
	}

	// --- helpers ----------------------------------------------------------------------------------------------

	static boolean bool(JsonObject o, String key) {
		return o.has(key) && o.get(key).getAsBoolean();
	}

	static double[] pos(String s) {
		String[] p = s.trim().split("\\s+");
		if (p.length != 3) throw new IllegalArgumentException("position needs 3 numbers: " + s);
		return new double[]{Double.parseDouble(p[0]), Double.parseDouble(p[1]), Double.parseDouble(p[2])};
	}

	static ItemStack stack(String id, int count, String nbt) throws Exception {
		Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		if (item == null || ForgeRegistries.ITEMS.getKey(item) == null
				|| !ForgeRegistries.ITEMS.getKey(item).equals(new ResourceLocation(id))) {
			throw new IllegalArgumentException("no item " + id);
		}
		ItemStack st = new ItemStack(item, Math.max(1, count));
		if (nbt != null && !nbt.isBlank()) st.setTag(TagParser.parseTag(nbt));
		return st;
	}

	static boolean screenIs(Screen s, String name) {
		return s != null && (s.getClass().getName().equals(name) || s.getClass().getSimpleName().equals(name));
	}

	// --- cmd ----------------------------------------------------------------------------------------------------

	/** Runs a command on the integrated server as the player (op level 4) and keeps its feedback. */
	static class Cmd extends Step {
		final String cmd;
		final boolean allowFail;
		CompletableFuture<int[]> result;
		final List<String> feedback = new ArrayList<>();
		int doneAt = -1;

		Cmd(String cmd, boolean allowFail) {
			super("cmd");
			this.cmd = cmd;
			this.allowFail = allowFail;
		}

		@Override
		boolean tick(CaptureDriver d) throws Exception {
			Minecraft mc = d.mc;
			if (result == null) {
				IntegratedServer server = mc.getSingleplayerServer();
				if (mc.player == null) throw new IllegalStateException("no player");
				if (server == null) {
					// Joined a server (plan world.join = server): send it as a chat command; no result code.
					String c = cmd.startsWith("/") ? cmd.substring(1) : cmd;
					if (!mc.player.commandUnsigned(c)) mc.player.commandSigned(c, null);
					result = CompletableFuture.completedFuture(new int[]{1});
					note = "/" + c + " -> sent to server";
					doneAt = ticks + 3; // a few ticks for the reply and block updates
					return false;
				}
				UUID uuid = mc.player.getUUID();
				CommandSource collector = new CommandSource() {
					@Override
					public void sendSystemMessage(Component c) {
						synchronized (feedback) {
							feedback.add(c.getString());
						}
					}

					@Override
					public boolean acceptsSuccess() {
						return true;
					}

					@Override
					public boolean acceptsFailure() {
						return true;
					}

					@Override
					public boolean shouldInformAdmins() {
						return false;
					}
				};
				result = CompletableFuture.supplyAsync(() -> {
					ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
					if (sp == null) return new int[]{-1};
					CommandSourceStack src = sp.createCommandSourceStack().withPermission(4).withSource(collector);
					return new int[]{server.getCommands().performPrefixedCommand(src, cmd)};
				}, server);
				return false;
			}
			if (!result.isDone()) return false;
			if (doneAt < 0) {
				int r = result.get()[0];
				CaptureDriver.LOG.info("[cdevcapture] CMD /{} -> {}", cmd, r);
				synchronized (feedback) {
					note = "/" + cmd + " -> " + r + (feedback.isEmpty() ? "" : " " + String.join(" | ", feedback));
				}
				if (r <= 0 && !allowFail) throw new StepFailed(note);
				doneAt = ticks;
			}
			// Two ticks for the block / entity updates to reach the client.
			return ticks >= doneAt + 2;
		}
	}

	// --- look ---------------------------------------------------------------------------------------------------

	/**
	 * {@code {"from": "x y z", "at": "x y z"}} or {@code {"from": ..., "yaw": a, "pitch": b}}. Positions are an
	 * {@code "x y z"} string or a JSON array {@code [x, y, z]}. {@code at} is the target block: a whole number aims at
	 * that block's center on its axis (+0.5), a number with a decimal point is the exact point (no +0.5), so
	 * {@code "4 101 4"} and {@code "4.5 101.5 4.5"} aim at the same spot and {@code "4 101.1 4"} at a low slab-height
	 * point. {@code from} is the camera (eye) position: its y is always exact, x and z follow the same rule as
	 * {@code at}. Flies, so the player doesn't fall. {@code {"yaw": a, "pitch": b}} without {@code from} only turns the
	 * player where it stands (no teleport).
	 */
	static class Look extends Step {
		final Cmd tp;
		final float yaw, pitch;

		Look(JsonObject o) {
			super("look");
			if (!o.has("from")) {
				tp = null;
				yaw = o.get("yaw").getAsFloat();
				pitch = o.get("pitch").getAsFloat();
				return;
			}
			double[] from = point(o.get("from"), false);
			double ex = from[0], ey = from[1], ez = from[2];
			if (o.has("at")) {
				double[] at = point(o.get("at"), true);
				double dx = at[0] - ex, dy = at[1] - ey, dz = at[2] - ez;
				yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
				pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
			} else {
				yaw = o.get("yaw").getAsFloat();
				pitch = o.get("pitch").getAsFloat();
			}
			tp = new Cmd(String.format(Locale.ROOT, "tp @s %.3f %.3f %.3f %.2f %.2f",
					ex, ey - 1.62, ez, yaw, pitch), false);
		}

		/**
		 * A look position: whole-number components are block coordinates and get +0.5 (the block's center), decimal
		 * ones are exact; {@code centerY} false keeps y exact (the eye height of {@code from}).
		 */
		static double[] point(JsonElement e, boolean centerY) {
			String[] p;
			if (e.isJsonArray()) {
				JsonArray a = e.getAsJsonArray();
				p = new String[a.size()];
				for (int i = 0; i < p.length; i++) p[i] = a.get(i).getAsString();
			} else {
				p = e.getAsString().trim().split("\\s+");
			}
			if (p.length != 3) throw new IllegalArgumentException("position needs 3 numbers: " + e);
			double[] out = new double[3];
			for (int i = 0; i < 3; i++) {
				boolean exact = p[i].contains(".") || p[i].contains("e") || p[i].contains("E") || (i == 1 && !centerY);
				out[i] = Double.parseDouble(p[i]) + (exact ? 0.0 : 0.5);
			}
			return out;
		}

		@Override
		boolean tick(CaptureDriver d) throws Exception {
			LocalPlayer p = d.mc.player;
			if (tp == null) {
				p.setYRot(yaw);
				p.setXRot(pitch);
				p.yRotO = yaw;
				p.xRotO = pitch;
				note = "yaw " + yaw + " pitch " + pitch;
				return ticks >= 1;
			}
			if (tp.ticks == 0 && p.getAbilities().mayfly) {
				p.getAbilities().flying = true;
				p.onUpdateAbilities();
			}
			tp.ticks++;
			if (!tp.tick(d)) return false;
			p.setYRot(yaw);
			p.setXRot(pitch);
			p.yRotO = yaw;
			p.xRotO = pitch;
			note = tp.note;
			return true;
		}
	}

	// --- wait ---------------------------------------------------------------------------------------------------

	/** Ticks ({@code "20"}), {@code chunks}, {@code screen:<class>}, {@code jei}, {@code resources}; then settle frames. */
	static class Wait extends Step {
		final String what;
		int settleUntil = -1;
		int stableTicks;

		Wait(String what) {
			super("wait");
			this.what = what;
		}

		@Override
		boolean tick(CaptureDriver d) {
			if (settleUntil < 0) {
				if (!met(d)) return false;
				settleUntil = d.frames + SETTLE_FRAMES;
			}
			return d.frames >= settleUntil;
		}

		private boolean met(CaptureDriver d) {
			Minecraft mc = d.mc;
			if (what.matches("\\d+")) return ticks >= Integer.parseInt(what);
			switch (what) {
				case "chunks" -> {
					boolean ok = ticks >= 10 && mc.player != null
							&& mc.levelRenderer.isChunkCompiled(mc.player.blockPosition())
							&& mc.levelRenderer.hasRenderedAllChunks();
					stableTicks = ok ? stableTicks + 1 : 0;
					return stableTicks >= 5;
				}
				case "jei" -> {
					return !ModList.get().isLoaded("jei") || CaptureJeiPlugin.ready();
				}
				case "resources" -> {
					return mc.getOverlay() == null;
				}
				default -> {
					if (what.startsWith("screen:")) return screenIs(mc.screen, what.substring(7));
					throw new IllegalArgumentException("unknown wait " + what);
				}
			}
		}
	}

	// --- instant actions ----------------------------------------------------------------------------------------

	interface McAction {
		void run(Minecraft mc) throws Exception;
	}

	static class Instant extends Step {
		final McAction action;

		Instant(String kind, McAction action) {
			super(kind);
			this.action = action;
		}

		@Override
		boolean tick(CaptureDriver d) throws Exception {
			if (ticks == 0) action.run(d.mc);
			return ticks >= 2;
		}
	}

	/** Right-click: {@code "auto"} uses the targeted entity or block, else the held item; {@code "entity"} / {@code "block"} / {@code "item"} force one. */
	static class Use extends Step {
		final String mode;

		Use(String mode) {
			super("use");
			this.mode = mode;
		}

		@Override
		boolean tick(CaptureDriver d) {
			Minecraft mc = d.mc;
			if (ticks == 0) {
				HitResult hit = mc.hitResult;
				boolean onBlock = hit instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK;
				boolean onEntity = hit instanceof EntityHitResult e && e.getType() == HitResult.Type.ENTITY;
				if (mode.equals("block") && !onBlock) throw new StepFailed("use: no block targeted");
				if (mode.equals("entity") && !onEntity) throw new StepFailed("use: no entity targeted");
				if (onEntity && !mode.equals("item") && !mode.equals("block")) {
					// as Minecraft.startUseItem: the exact spot first, then the entity, then the item
					EntityHitResult eh = (EntityHitResult) hit;
					InteractionResult r = mc.gameMode.interactAt(mc.player, eh.getEntity(), eh, InteractionHand.MAIN_HAND);
					if (!r.consumesAction()) r = mc.gameMode.interact(mc.player, eh.getEntity(), InteractionHand.MAIN_HAND);
					note = "on entity " + eh.getEntity().getType().builtInRegistryHolder().key().location() + " -> " + r;
				} else if (onBlock && !mode.equals("item")) {
					note = "on block " + ((BlockHitResult) hit).getBlockPos().toShortString() + " -> "
							+ mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, (BlockHitResult) hit);
				} else {
					note = "item -> " + mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
				}
				mc.player.swing(InteractionHand.MAIN_HAND);
			}
			return ticks >= 3;
		}
	}

	/**
	 * {@code {"eat": true}}: holds the use key until one serving is used up. Eaten = the use finished (Forge's
	 * finish-using event for the player), the held stack changed (smaller, another item, other data: an empty bottle
	 * or bowl, a can with one serving less) or hunger or saturation rose. Multi-serving foods that return a container
	 * and keep the stack count read as eaten by the finish event.
	 */
	static class Eat extends Step {
		/** Ticks of the last finish-using event of the client player (the game's tick count, -1 never). */
		static volatile long lastFinish = -1;
		static volatile String lastFinishItem = "";
		private static boolean listening;
		ItemStack had;
		long startFinish;
		int food;
		float sat;

		Eat() {
			super("eat");
			if (!listening) {
				listening = true;
				MinecraftForge.EVENT_BUS.addListener((LivingEntityUseItemEvent.Finish ev) -> {
					if (ev.getEntity().level.isClientSide && ev.getEntity() == Minecraft.getInstance().player) {
						lastFinish = ev.getEntity().level.getGameTime() + 1;
						lastFinishItem = String.valueOf(ForgeRegistries.ITEMS.getKey(ev.getItem().getItem()));
					}
				});
			}
		}

		@Override
		boolean tick(CaptureDriver d) {
			Minecraft mc = d.mc;
			ItemStack held = mc.player.getMainHandItem();
			if (ticks == 0) {
				if (held.isEmpty()) throw new StepFailed("eat: empty hand");
				had = held.copy();
				startFinish = lastFinish;
				food = mc.player.getFoodData().getFoodLevel();
				sat = mc.player.getFoodData().getSaturationLevel();
				mc.options.keyUse.setDown(true);
				return false;
			}
			String how = null;
			if (lastFinish != startFinish) how = "use finished (" + lastFinishItem + ")";
			else if (!ItemStack.matches(held, had)) how = "stack changed";
			else if (mc.player.getFoodData().getFoodLevel() > food || mc.player.getFoodData().getSaturationLevel() > sat) how = "hunger rose";
			if (how == null && ticks < 200) return false;
			mc.options.keyUse.setDown(false);
			if (how == null) throw new StepFailed("eat: nothing eaten in 200 ticks (full hunger, creative?)");
			note = how + ", now " + held.getCount() + " " + ForgeRegistries.ITEMS.getKey(held.getItem())
					+ ", hunger " + food + " -> " + mc.player.getFoodData().getFoodLevel();
			return true;
		}
	}

	static class Attack extends Step {
		Attack() {
			super("attack");
		}

		@Override
		boolean tick(CaptureDriver d) {
			Minecraft mc = d.mc;
			if (ticks == 0) {
				HitResult hit = mc.hitResult;
				if (hit instanceof EntityHitResult e) {
					mc.gameMode.attack(mc.player, e.getEntity());
					note = "entity " + e.getEntity().getType();
				} else if (hit instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK) {
					mc.gameMode.startDestroyBlock(b.getBlockPos(), b.getDirection());
					note = "block " + b.getBlockPos().toShortString();
				} else {
					throw new StepFailed("attack: nothing targeted");
				}
				mc.player.swing(InteractionHand.MAIN_HAND);
			}
			return ticks >= 3;
		}
	}

	// --- screens ------------------------------------------------------------------------------------------------

	private static Method selectTab;

	/**
	 * {@code inventory}, {@code creative:<tab>}, {@code jei_recipes:<id>}, {@code jei_none:<id>} (no recipe page may open for it),
	 * {@code jei_uses:<id>}, {@code jei_category:<uid>},
	 * {@code close}. A jei id may be {@code fluid:<id>} (a fluid's recipes or uses); an id with no item but a fluid
	 * is taken as the fluid; {@code effect:<id>} is an effect's page (JEED); an item id may carry SNBT ({@code jei_recipes:minecraft:potion{Potion:"..."}}). An
	 * unknown creative tab logs every tab's label and name ({@code READ creative_tab}) before the step fails.
	 */
	static class OpenScreen extends Step {
		final String what;
		boolean opened;

		OpenScreen(String what) {
			super("screen");
			this.what = what;
		}

		@Override
		boolean tick(CaptureDriver d) throws Exception {
			Minecraft mc = d.mc;
			String arg = what.contains(":") ? what.substring(what.indexOf(':') + 1) : "";
			if (!opened) {
				opened = true;
				if (what.equals("close")) {
					if (mc.screen instanceof AbstractContainerScreen<?>) mc.player.closeContainer();
					else mc.setScreen(null);
				} else if (what.equals("inventory") || what.startsWith("creative:")) {
					if (mc.gameMode.getPlayerMode() == GameType.CREATIVE) mc.setScreen(new CreativeModeInventoryScreen(mc.player));
					else if (what.startsWith("creative:")) throw new StepFailed("creative tab needs creative mode");
					else mc.setScreen(new InventoryScreen(mc.player));
				} else if (what.startsWith("jei_")) {
					if (!ModList.get().isLoaded("jei")) throw new StepFailed("JEI not loaded");
					boolean uses = what.startsWith("jei_uses:");
					if (uses || what.startsWith("jei_recipes:") || what.startsWith("jei_none:")) {
						// "fluid:<id>" forces a fluid; an id with no item but a fluid (create:potion) is one too
						boolean fluid = arg.startsWith("fluid:");
						String id = fluid ? arg.substring(6) : arg;
						// "<id>{nbt}": an item with its tag (a potion's tipped arrow); fluids ignore the tag
						String nbt = null;
						int brace = id.indexOf('{');
						if (brace > 0) {
							nbt = id.substring(brace);
							id = id.substring(0, brace);
						}
						if (id.startsWith("effect:")) {
							ResourceLocation eid = new ResourceLocation(id.substring(7));
							if (!ForgeRegistries.MOB_EFFECTS.containsKey(eid)) throw new StepFailed("no effect " + eid);
							CaptureJeiPlugin.showEffectRecipes(ForgeRegistries.MOB_EFFECTS.getValue(eid), uses);
							note = "effect " + eid;
							return false;
						}
						ResourceLocation rl = new ResourceLocation(id);
						if (!fluid && !ForgeRegistries.ITEMS.containsKey(rl) && ForgeRegistries.FLUIDS.containsKey(rl)) fluid = true;
						if (fluid) {
							Fluid f = ForgeRegistries.FLUIDS.getValue(rl);
							if (f == null || f == Fluids.EMPTY || !ForgeRegistries.FLUIDS.containsKey(rl)) throw new StepFailed("no fluid " + id);
							CaptureJeiPlugin.showFluidRecipes(new FluidStack(f, 1000), uses);
							note = "fluid " + id;
						} else {
							CaptureJeiPlugin.showRecipes(stack(id, 1, nbt), uses);
						}
					} else if (what.startsWith("jei_category:")) CaptureJeiPlugin.showCategory(arg);
					else throw new IllegalArgumentException("unknown screen " + what);
				} else {
					throw new IllegalArgumentException("unknown screen " + what);
				}
				return false;
			}
			if (what.equals("close")) return mc.screen == null;
			if (what.startsWith("jei_none:")) {
				if (screenIs(mc.screen, "mezz.jei.gui.recipes.RecipesGui")) throw new StepFailed("JEI has a recipe page for " + arg);
				return ticks >= 10;
			}
			if (what.startsWith("jei_")) return screenIs(mc.screen, "mezz.jei.gui.recipes.RecipesGui") && ticks >= 3;
			if (!(mc.screen instanceof AbstractContainerScreen<?>)) return false;
			if (what.startsWith("creative:") && ticks == 2) {
				CreativeModeTab tab = null;
				for (CreativeModeTab t : CreativeModeTab.TABS) {
					if (t.getRecipeFolderName().equalsIgnoreCase(arg)
							|| t.getDisplayName().getString().equalsIgnoreCase(arg)) tab = t;
				}
				if (tab == null) {
					// every tab's label and display name, so a row can name the right one (CQ-HH-601)
					for (CreativeModeTab t : CreativeModeTab.TABS) {
						d.read("creative_tab", t.getRecipeFolderName() + " | " + t.getDisplayName().getString());
					}
					throw new StepFailed("no creative tab " + arg + " (READ creative_tab lists them)");
				}
				if (selectTab == null) {
					selectTab = ObfuscationReflectionHelper.findMethod(CreativeModeInventoryScreen.class, "m_98560_",
							CreativeModeTab.class);
				}
				selectTab.invoke(mc.screen, tab);
				note = "tab " + tab.getRecipeFolderName();
			}
			return ticks >= 4;
		}
	}

	/** Opens the stage screen. Options: {@code shift}, {@code ctrl}, {@code alt}, {@code advanced}, {@code count}, {@code nbt}, {@code at}. */
	static class Tooltip extends Step {
		final JsonObject o;

		Tooltip(JsonObject o) {
			super("tooltip");
			this.o = o;
		}

		@Override
		boolean tick(CaptureDriver d) throws Exception {
			Minecraft mc = d.mc;
			if (ticks == 0) {
				ItemStack st = stack(o.get("tooltip").getAsString(), o.has("count") ? o.get("count").getAsInt() : 1,
						o.has("nbt") ? o.get("nbt").getAsString() : null);
				VirtualInput.shift = bool(o, "shift");
				VirtualInput.ctrl = bool(o, "ctrl");
				VirtualInput.alt = bool(o, "alt");
				mc.options.advancedItemTooltips = bool(o, "advanced");
				// "at": [x, y] anchor as a share of the screen (an edge case: [0.9, 0.2] makes the tooltip flip left).
				StageScreen stage = o.has("at") ? new StageScreen(st, o.getAsJsonArray("at").get(0).getAsDouble(), o.getAsJsonArray("at").get(1).getAsDouble()) : new StageScreen(st);
				mc.setScreen(stage);
				// The tooltip hangs off the mouse; park the virtual mouse on the stage's anchor.
				Window w = mc.getWindow();
				VirtualInput.mouseX = stage.anchorX() * (double) w.getScreenWidth() / w.getGuiScaledWidth();
				VirtualInput.mouseY = stage.anchorY() * (double) w.getScreenHeight() / w.getGuiScaledHeight();
				VirtualInput.mouseActive = true;
				return false;
			}
			return mc.screen instanceof StageScreen && ticks >= 3;
		}
	}

	/**
	 * {@code {"slot": N}} (slot index in the open container), {@code {"x": gx, "y": gy}} (GUI coords), {@code {"anchor":
	 * "gui" | "gui_right" | "center" | "screen", "x": dx, "y": dy}} (offset from that point, whatever the window size),
	 * {@code {"effect": N}} (the icon of active effect N in an inventory screen's effect column, sorted as drawn; the
	 * tooltip shows when the column is compact), {@code {"jei": "<id>"}} (the first entry of that item on the shown page of
	 * JEI's ingredient list, beside any open screen; search first) or {@code "off"}. Math in {@link HoverMath}.
	 */
	static class Hover extends Step {
		final JsonElement arg;

		Hover(JsonElement arg) {
			super("hover");
			this.arg = arg;
		}

		@Override
		boolean tick(CaptureDriver d) {
			Minecraft mc = d.mc;
			if (arg.isJsonObject() && arg.getAsJsonObject().has("jei")) return jei(mc, arg.getAsJsonObject().get("jei").getAsString());
			if (ticks == 0) {
				if (arg.isJsonPrimitive() && arg.getAsString().equals("off")) {
					VirtualInput.mouseActive = false;
					return false;
				}
				JsonObject o = arg.getAsJsonObject();
				double gx, gy;
				if (o.has("slot")) {
					if (!(mc.screen instanceof AbstractContainerScreen<?> acs)) throw new StepFailed("hover slot: no container screen");
					int n = o.get("slot").getAsInt();
					List<Slot> slots = acs.getMenu().slots;
					if (n < 0 || n >= slots.size()) throw new StepFailed("hover: no slot " + n + " (" + slots.size() + " slots)");
					Slot s = slots.get(n);
					gx = acs.getGuiLeft() + s.x + 8;
					gy = acs.getGuiTop() + s.y + 8;
				} else if (o.has("effect")) {
					if (!(mc.screen instanceof EffectRenderingInventoryScreen<?> ers)) throw new StepFailed("hover effect: no inventory screen with an effect column");
					int n = mc.player == null ? 0 : mc.player.getActiveEffects().size();
					int idx = o.get("effect").getAsInt();
					double[] p = HoverMath.effectIcon(ers.getGuiLeft(), ers.getGuiTop(), ers.getXSize(), ers.width, n, idx);
					if (p == null) throw new StepFailed("hover effect: no icon " + idx + " (" + n + " effects, column needs 32 px right of the GUI)");
					gx = p[0];
					gy = p[1];
					note = "effect " + idx + " of " + n + (HoverMath.effectCompact(ers.getGuiLeft(), ers.getXSize(), ers.width) ? " compact" : " wide (names, no tooltip)");
				} else if (o.has("anchor")) {
					Screen s = mc.screen;
					if (s == null) throw new StepFailed("hover anchor: no screen open");
					int left = 0, top = 0, iw = 0;
					if (s instanceof AbstractContainerScreen<?> acs) {
						left = acs.getGuiLeft();
						top = acs.getGuiTop();
						iw = acs.getXSize();
					}
					String an = o.get("anchor").getAsString();
					if ((an.equals("gui") || an.equals("gui_right")) && !(s instanceof AbstractContainerScreen<?>)) throw new StepFailed("hover anchor " + an + ": no container screen");
					double[] p = HoverMath.anchor(an, left, top, iw, s.width, s.height, o.has("x") ? o.get("x").getAsDouble() : 0, o.has("y") ? o.get("y").getAsDouble() : 0);
					if (p == null) throw new StepFailed("hover anchor: unknown " + an + " (gui, gui_right, center, screen)");
					gx = p[0];
					gy = p[1];
				} else {
					gx = o.get("x").getAsDouble();
					gy = o.get("y").getAsDouble();
				}
				Window w = mc.getWindow();
				VirtualInput.mouseX = (gx + 0.5) * w.getScreenWidth() / w.getGuiScaledWidth();
				VirtualInput.mouseY = (gy + 0.5) * w.getScreenHeight() / w.getGuiScaledHeight();
				VirtualInput.mouseActive = true;
				note = (note == null || note.isEmpty() ? "" : note + ", ") + "gui " + (int) gx + "," + (int) gy;
			}
			return ticks >= 2;
		}

		/** Tick the JEI entry was found on, -1 before. */
		private int jeiAt = -1;

		/** Walks the virtual mouse over the window until JEI's own "ingredient under the mouse" is the item; up to 2 s for the list to fill. */
		private boolean jei(Minecraft mc, String id) {
			if (jeiAt >= 0) return ticks >= jeiAt + 2;
			if (!ModList.get().isLoaded("jei")) throw new StepFailed("hover jei: JEI not loaded");
			if (mc.screen == null) throw new StepFailed("hover jei: no screen open");
			Window w = mc.getWindow();
			VirtualInput.mouseActive = true;
			for (int gy = 4; gy < w.getGuiScaledHeight(); gy += 8) {
				for (int gx = 4; gx < w.getGuiScaledWidth(); gx += 8) {
					VirtualInput.mouseX = (gx + 0.5) * w.getScreenWidth() / w.getGuiScaledWidth();
					VirtualInput.mouseY = (gy + 0.5) * w.getScreenHeight() / w.getGuiScaledHeight();
					ItemStack st = CaptureJeiPlugin.underMouse();
					if (st.isEmpty() || !id.equals(String.valueOf(ForgeRegistries.ITEMS.getKey(st.getItem())))) continue;
					jeiAt = ticks;
					note = "jei " + id + " at gui " + gx + "," + gy;
					return false;
				}
			}
			VirtualInput.mouseActive = false;
			if (ticks >= 40) throw new StepFailed("hover jei: " + id + (CaptureJeiPlugin.listDisplayed()
					? " is not on the shown page of the JEI list" : ": the JEI list is not shown"));
			return false;
		}
	}

	/** Holds modifiers until the test ends: {@code "shift"}, {@code ["shift", "ctrl"]}, or {@code "none"}. */
	static class Key extends Step {
		final Set<String> keys = new HashSet<>();

		Key(JsonElement arg) {
			super("key");
			if (arg.isJsonArray()) arg.getAsJsonArray().forEach(e -> keys.add(e.getAsString()));
			else keys.add(arg.getAsString());
		}

		@Override
		boolean tick(CaptureDriver d) {
			VirtualInput.shift = keys.contains("shift");
			VirtualInput.ctrl = keys.contains("ctrl");
			VirtualInput.alt = keys.contains("alt");
			return ticks >= 1;
		}
	}

	static class Reload extends Step {
		/** A full-pack resource reload takes about a minute, up to a few on a busy machine: 4 minutes of ticks. */
		static final int MAX_TICKS = 4800;

		CompletableFuture<Void> future;

		Reload() {
			super("reload");
		}

		@Override
		int maxTicks(CaptureDriver d) {
			return Math.max(MAX_TICKS, super.maxTicks(d));
		}

		@Override
		boolean tick(CaptureDriver d) {
			if (future == null) {
				future = d.mc.reloadResourcePacks();
				return false;
			}
			return future.isDone() && d.mc.getOverlay() == null;
		}
	}

	/**
	 * {@code {"respawn": true}}: a dead player (death screen) respawns, then fall distance and fire are zeroed on both
	 * sides, so a survival row's fall or death does not carry into the next row. A respawned player is put in creative
	 * flight (the capture world's spawn may be cleared down to the void). Fails ("respawn: ...") when the player
	 * is still dead after 200 ticks; the driver then stops the batch.
	 */
	static class Respawn extends Step {
		CompletableFuture<Void> zero;

		Respawn() {
			super("respawn");
		}

		@Override
		boolean tick(CaptureDriver d) throws Exception {
			Minecraft mc = d.mc;
			LocalPlayer p = mc.player;
			if (p == null) throw new StepFailed("respawn: no player");
			if (p.isDeadOrDying()) {
				if (ticks % 40 == 0) {
					p.respawn(); // again every 2 s in case the server took the first one before the death landed
					note = "respawned";
				}
				if (ticks > 200) throw new StepFailed("respawn: player still dead after 200 ticks");
				return false;
			}
			if (mc.screen instanceof DeathScreen) mc.setScreen(null);
			if (zero == null) {
				p.fallDistance = 0;
				p.clearFire();
				IntegratedServer server = mc.getSingleplayerServer();
				if (server == null) {
					zero = CompletableFuture.completedFuture(null);
				} else {
					UUID uuid = p.getUUID();
					boolean respawned = !note.isEmpty();
					zero = CompletableFuture.runAsync(() -> {
						ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
						if (sp != null) {
							sp.fallDistance = 0;
							sp.clearFire();
							if (respawned) {
								// a void world's spawn may have no floor left: hover in creative flight until the row moves the player
								sp.setGameMode(GameType.CREATIVE);
								sp.getAbilities().flying = true;
								sp.onUpdateAbilities();
								sp.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
							}
						}
					}, server);
				}
				return false;
			}
			if (!zero.isDone()) return false;
			if (note.isEmpty()) note = "alive";
			return ticks >= 2;
		}
	}

	// --- capture ------------------------------------------------------------------------------------------------

	/**
	 * {@code {"name": "", "hide": [...], "frames": [n, interval]}}. The crop rule isn't the driver's business:
	 * crop.py reads it from the spec. Shots are taken at the end of a frame, after {@link #SETTLE_FRAMES}
	 * frames with the hide state applied.
	 */
	static class CaptureShot extends Step {
		final String name;
		final Set<String> hide = new HashSet<>();
		final int count, interval;
		int shot, settleUntil = -1, nextTick;

		CaptureShot(JsonObject o) {
			super("capture");
			name = o.has("name") ? o.get("name").getAsString() : "";
			if (o.has("hide")) o.getAsJsonArray("hide").forEach(e -> hide.add(e.getAsString()));
			JsonArray f = o.getAsJsonArray("frames");
			count = f == null ? 1 : Math.max(1, f.get(0).getAsInt());
			interval = f == null || f.size() < 2 ? 0 : f.get(1).getAsInt();
		}

		@Override
		boolean tick(CaptureDriver d) {
			if (shot >= count) {
				d.capture.clearHide(d.mc);
				return true;
			}
			if (settleUntil < 0 && ticks >= nextTick) {
				d.capture.applyHide(d.mc, hide);
				settleUntil = d.frames + SETTLE_FRAMES;
			}
			return false;
		}

		@Override
		void onFrameEnd(CaptureDriver d) throws Exception {
			if (settleUntil < 0 || d.frames < settleUntil || shot >= count) return;
			String file = d.currentId() + (name.isEmpty() ? "" : "_" + name) + (count > 1 ? "_f" + (shot + 1) : "");
			JsonObject extra = new JsonObject();
			extra.addProperty("test", d.currentId());
			extra.addProperty("name", name);
			extra.addProperty("frame_index", shot + 1);
			d.capture.shoot(d.mc, d.plan.rawDir(), file, extra);
			d.addFile(file + ".png");
			shot++;
			settleUntil = -1;
			nextTick = ticks + interval;
		}
	}

	/** A step failure with a reason for the step log (not a crash). */
	static class StepFailed extends RuntimeException {
		StepFailed(String why) {
			super(why);
		}
	}
}
