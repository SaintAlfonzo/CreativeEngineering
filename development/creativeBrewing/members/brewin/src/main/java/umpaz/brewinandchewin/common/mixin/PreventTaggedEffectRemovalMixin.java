package umpaz.brewinandchewin.common.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import umpaz.brewinandchewin.common.tag.BnCTags;
import umpaz.brewinandchewin.common.utility.BnCEffectPriority;
import vectorwing.farmersdelight.common.item.HotCocoaItem;
import vectorwing.farmersdelight.common.item.MilkBottleItem;

/**
 * Farmer's Delight's milk bottle (and hot cocoa) removes one random curable effect. An effect in the matching
 * low_priority tag only counts once the consumer has no effect outside it (Tipsy goes last). Port: FD 1.2.4 builds its
 * candidate list with MobEffectInstance#isCurativeItem, where FD 1.21 uses a Set lookup. The tag test lives in
 * BnCEffectPriority: a mixin package may only hold mixin classes (a helper here throws IllegalClassLoadError).
 */
public class PreventTaggedEffectRemovalMixin {
   @Mixin(HotCocoaItem.class)
   public static class HotCocoa {
      @ModifyExpressionValue(
         method = "affectConsumer",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffectInstance;isCurativeItem(Lnet/minecraft/world/item/ItemStack;)Z"),
         remap = false
      )
      private boolean brewinandchewin$preventLowPriorityRemoval(boolean original, @Local(argsOnly = true) LivingEntity consumer, @Local MobEffectInstance effectInstance) {
         return original && !BnCEffectPriority.isDeferred(effectInstance, consumer, BnCTags.Effects.HOT_COCOA_LOW_PRIORITY);
      }
   }

   @Mixin(MilkBottleItem.class)
   public static class MilkBottle {
      @ModifyExpressionValue(
         method = "affectConsumer",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffectInstance;isCurativeItem(Lnet/minecraft/world/item/ItemStack;)Z"),
         remap = false
      )
      private boolean brewinandchewin$preventLowPriorityRemoval(boolean original, @Local(argsOnly = true) LivingEntity consumer, @Local MobEffectInstance effectInstance) {
         return original && !BnCEffectPriority.isDeferred(effectInstance, consumer, BnCTags.Effects.MILK_BOTTLE_LOW_PRIORITY);
      }
   }
}
