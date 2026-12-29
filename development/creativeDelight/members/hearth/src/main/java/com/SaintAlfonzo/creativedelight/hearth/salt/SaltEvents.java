package com.SaintAlfonzo.creativedelight.hearth.salt;

import com.SaintAlfonzo.creativedelight.hearth.HearthAndHarvestMod;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Player use of a salt lick: lick with both hands empty, honeycomb to wax, an axe to unwax, Rock Salt or a Rock Salt Block
 * to put one layer back (by hand and by dispenser).
 */
public final class SaltEvents {
    public static final TagKey<EntityType<?>> SALT_LICKERS = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation("creativedelight", "salt_lickers"));

    private SaltEvents() {
    }

    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof PathfinderMob mob && mob.getType().is(SALT_LICKERS)) {
            mob.goalSelector.addGoal(4, new StayNearSaltGoal(mob));
        }
    }

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        Player player = event.getEntity();
        InteractionHand hand = event.getHand();
        ItemStack stack = event.getItemStack();
        // Sneaking places a Rock Salt Block against the lick, as with any block that has a use.
        if (SaltLick.canRefill(state, stack) && !(player.isSecondaryUseActive() && stack.getItem() instanceof BlockItem)) {
            if (!level.isClientSide()) {
                SaltLick.refill(level, pos, state, stack);
                consume(player, stack);
            }
            succeed(event, level);
            return;
        }
        if (!SaltLick.isLick(state)) {
            return;
        }
        boolean lickable = SaltLick.isLickable(state);

        if (lickable && stack.is(Items.HONEYCOMB)) {
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, state.setValue(SaltLickBlock.WAXED, true));
                level.playSound(null, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
                consume(player, stack);
            }
            succeed(event, level);
        } else if (!lickable && stack.canPerformAction(ToolActions.AXE_WAX_OFF)) {
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, state.setValue(SaltLickBlock.WAXED, false));
                level.playSound(null, pos, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1.0F, 1.0F);
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }
            succeed(event, level);
        } else if (lickable && hand == InteractionHand.MAIN_HAND && stack.isEmpty() && player.getOffhandItem().isEmpty() && SaltConfig.PLAYER_LICKING.get()) {
            if (!level.isClientSide()) {
                level.playSound(null, pos, HHSaltRegistry.LICK.get(), SoundSource.BLOCKS, 0.8F, 0.8F + level.random.nextFloat() * 0.7F);
                if (level.random.nextFloat() < SaltConfig.PLAYER_LICK_CHANCE.get()) {
                    SaltLick.wear(level, pos, state);
                }
            }
            succeed(event, level);
        }
    }

    private static void succeed(PlayerInteractEvent.RightClickBlock event, Level level) {
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
        event.setCanceled(true);
    }

    private static void consume(Player player, ItemStack stack) {
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }

    /**
     * Rock Salt or a Rock Salt Block in a dispenser facing a worn salt lick (the block also: an empty tray) adds one layer,
     * from any of the six sides, waxed or not. Any other target gets the behavior already registered: Rock Salt drops,
     * Quark places the block or keeps it in the dispenser.
     */
    public static void registerDispenser() {
        registerDispenser(ForgeRegistries.ITEMS.getValue(SaltLick.ROCK_SALT_ID));
        registerDispenser(ForgeRegistries.ITEMS.getValue(SaltLick.ROCK_SALT_BLOCK_ID));
    }

    private static void registerDispenser(Item salt) {
        if (salt == null || salt == Items.AIR) {
            return;
        }
        // The map answers with the plain drop for an item without a behavior of its own.
        java.util.Map<Item, DispenseItemBehavior> registry = ObfuscationReflectionHelper.getPrivateValue(DispenserBlock.class, null, "f_52661_");
        DispenseItemBehavior previous = registry.get(salt);
        DispenserBlock.registerBehavior(salt, (source, stack) -> {
            Direction facing = source.getBlockState().getValue(DispenserBlock.FACING);
            BlockPos target = source.getPos().relative(facing);
            Level level = source.getLevel();
            if (!SaltLick.refill(level, target, level.getBlockState(target), stack)) {
                return previous.dispense(source, stack);
            }
            stack.shrink(1);
            level.levelEvent(LevelEvent.SOUND_DISPENSER_DISPENSE, source.getPos(), 0);
            level.levelEvent(LevelEvent.PARTICLES_SHOOT, source.getPos(), facing.get3DDataValue());
            return stack;
        });
    }

    /** The hint line, and what a lick broken before it was used up still holds. Fires on the client only. */
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(HHSaltRegistry.SALT_LICK_ITEM.get())) {
            return;
        }
        CompoundTag state = stack.getTagElement(BlockItem.BLOCK_STATE_TAG);
        boolean waxed = state != null && state.getString("waxed").equals("true");
        event.getToolTip().add(line(waxed ? "waxed" : "hint"));
        event.getToolTip().add(line("refill"));
        if (state != null && state.contains("layers")) {
            event.getToolTip().add(line("layers", state.getString("layers")));
        }
    }

    private static Component line(String key, Object... args) {
        return Component.translatable(HearthAndHarvestMod.MODID + ".salt_lick." + key, args).withStyle(ChatFormatting.GRAY);
    }
}
