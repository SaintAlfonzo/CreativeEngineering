package com.SaintAlfonzo.creativeequipment.gear;

import com.SaintAlfonzo.creativeequipment.CreativeEquipment;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

/**
 * Repair by sneaking and right-clicking a grindstone (feature_writeup/briefs/gear_grindstone.md, R1 to R13): 10 % of the
 * durability per click, free up to just under 1/3, with one repair material from the other hand per click up to 2/3.
 * Metal swords and axes only, unless the gamerule {@code grindstoneRepairsAll} is on. A Create deployer does the free
 * repair without sneaking. The grindstone screen is {@link GrindstoneRename}.
 */
public final class GrindstoneRepair {

	/** Items the click never repairs. The grindstone screen ignores this tag. */
	public static final TagKey<Item> IGNORE = ItemTags.create(new ResourceLocation(CreativeEquipment.MOD_ID, "grindstone_ignore"));

	private static final TagKey<Item> INGOTS = ItemTags.create(new ResourceLocation("forge", "ingots"));
	private static final String DEPLOYER = "com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer";
	// Quark's Color Runes
	private static final String[] RUNE_KEYS = {"quark:RuneAttached", "quark:RuneColor"};

	private static GameRules.Key<GameRules.BooleanValue> repairsAll;
	/** The server's gamerule, sent to the client: the client has to refuse the same clicks. */
	private static volatile boolean clientRepairsAll;

	/** Items whose anvil repair material is an ingot. Cleared when the tags reload. */
	private static final Map<Item, Boolean> METAL = new ConcurrentHashMap<>();

	private GrindstoneRepair() {
	}

	/** What a click does. */
	public enum Click {
		/** Not a repair click: everything goes on as without this class. */
		PASS,
		/** A worn item that cannot be repaired further here: the click does nothing. */
		HOLD,
		/** Enchanted: refused, with a message. */
		ENCHANTED,
		/** Repaired. */
		REPAIR
	}

	// -------------------------------------------------------------------------
	// Rules (no game needed)
	// -------------------------------------------------------------------------

	/**
	 * Durability left after one click. Free repair stops just under 1/3, because a burned tool gives a whole ingot from
	 * exactly 1/3 up. With a material an item below 1/3 is raised to 1/3 first.
	 */
	public static int repaired(int left, int max, boolean material) {
		int cap = material ? (int) (max * 2L / 3L) : (max - 1) / 3;
		if (left >= cap) {
			return left;
		}
		int base = material ? Math.max(left, max / 3) : left;
		return Math.min(cap, base + Math.max(1, max / 10));
	}

	/** What a click with {@code stack} does. {@code material}: the other hand holds its repair material. */
	public static Click click(ItemStack stack, boolean allowed, boolean material) {
		if (stack.isEmpty() || !allowed || stack.getCount() != 1 || !stack.isDamageableItem() || !stack.isDamaged()
				|| !stack.isRepairable()) {
			return Click.PASS;
		}
		int left = stack.getMaxDamage() - stack.getDamageValue();
		if (repaired(left, stack.getMaxDamage(), material) == left) {
			return Click.HOLD;
		}
		return hasEnchantment(stack) ? Click.ENCHANTED : Click.REPAIR;
	}

	/** Repairs {@code stack} by one click and removes what the grindstone screen removes from an unenchanted item. */
	public static void repair(ItemStack stack, boolean material) {
		int max = stack.getMaxDamage();
		stack.setDamageValue(max - repaired(max - stack.getDamageValue(), max, material));
		stack.removeTagKey("RepairCost");
		removeRunes(stack);
	}

	/** Curses do not count. */
	static boolean hasEnchantment(ItemStack stack) {
		for (Enchantment enchantment : EnchantmentHelper.getEnchantments(stack).keySet()) {
			if (!enchantment.isCurse()) {
				return true;
			}
		}
		return false;
	}

	public static void removeRunes(ItemStack stack) {
		for (String key : RUNE_KEYS) {
			stack.removeTagKey(key);
		}
	}

	private static boolean allowed(ItemStack stack, boolean all) {
		if (stack.is(IGNORE)) {
			return false;
		}
		Item item = stack.getItem();
		return all || (item instanceof SwordItem || item instanceof AxeItem) && METAL.computeIfAbsent(item, GrindstoneRepair::isMetal);
	}

	private static boolean isMetal(Item item) {
		ItemStack stack = new ItemStack(item);
		return ForgeRegistries.ITEMS.tags().getTag(INGOTS).stream().anyMatch(ingot -> item.isValidRepairItem(stack, new ItemStack(ingot)));
	}

	// -------------------------------------------------------------------------
	// The click
	// -------------------------------------------------------------------------

	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		if (event.getHand() != InteractionHand.MAIN_HAND) {
			return;
		}
		Level level = event.getLevel();
		if (!level.getBlockState(event.getPos()).is(Blocks.GRINDSTONE)) {
			return;
		}
		Player player = event.getEntity();
		boolean deployer = player instanceof FakePlayer;
		if (deployer ? !DEPLOYER.equals(player.getClass().getName()) : !player.isSecondaryUseActive() || player.isSpectator()) {
			return;
		}
		ItemStack stack = player.getMainHandItem();
		ItemStack other = player.getOffhandItem();
		boolean material = !deployer && !other.isEmpty() && !stack.isEmpty() && stack.getItem().isValidRepairItem(stack, other);
		Click click = click(stack, allowed(stack, repairsAll(level)), material);
		if (click == Click.PASS) {
			return;
		}
		// Both denied: a deployer reads the two results and not the cancel, and the other hand's block must not be placed.
		event.setCanceled(true);
		event.setUseBlock(Event.Result.DENY);
		event.setUseItem(Event.Result.DENY);
		event.setCancellationResult(click == Click.REPAIR ? InteractionResult.SUCCESS : InteractionResult.FAIL);
		if (!(level instanceof ServerLevel server)) {
			return;
		}
		if (click == Click.ENCHANTED && !deployer) {
			player.displayClientMessage(Component.translatable("creativeequipment.message.grindstone_enchanted"), true);
		} else if (click == Click.REPAIR) {
			repair(stack, material);
			if (material && !player.getAbilities().instabuild) {
				other.shrink(1);
			}
			Vec3 at = event.getHitVec().getLocation();
			server.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 8, 0.1, 0.1, 0.1, 0.2);
			server.playSound(null, event.getPos(), SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.8F, 1.0F);
		}
	}

	@SubscribeEvent
	public static void onTagsUpdated(TagsUpdatedEvent event) {
		METAL.clear();
	}

	// -------------------------------------------------------------------------
	// Gamerule
	// -------------------------------------------------------------------------

	/** Common setup, main thread: gamerules have to exist before a world loads. */
	@SuppressWarnings("unchecked")
	public static void registerRule() {
		BiConsumer<MinecraftServer, GameRules.BooleanValue> changed = (server, value) -> GrindstoneRename.sendRule(null, value.get());
		try {
			// GameRules.BooleanValue#create is not public.
			GameRules.Type<GameRules.BooleanValue> type = (GameRules.Type<GameRules.BooleanValue>) ObfuscationReflectionHelper
					.findMethod(GameRules.BooleanValue.class, "m_46252_", boolean.class, BiConsumer.class).invoke(null, false, changed);
			repairsAll = GameRules.register("grindstoneRepairsAll", GameRules.Category.PLAYER, type);
		} catch (IllegalAccessException | InvocationTargetException | ObfuscationReflectionHelper.UnableToFindMethodException e) {
			CreativeEquipment.LOGGER.error("[creativeequipment] gamerule grindstoneRepairsAll not registered", e);
		}
	}

	private static boolean repairsAll(Level level) {
		return level.isClientSide ? clientRepairsAll : repairsAll != null && level.getGameRules().getBoolean(repairsAll);
	}

	static void setClientRule(boolean value) {
		clientRepairsAll = value;
	}

	@SubscribeEvent
	public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
			GrindstoneRename.sendRule(player, repairsAll(player.level));
		}
	}
}
