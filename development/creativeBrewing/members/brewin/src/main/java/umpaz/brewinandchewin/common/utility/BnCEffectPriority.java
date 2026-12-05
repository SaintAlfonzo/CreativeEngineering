package umpaz.brewinandchewin.common.utility;

import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * Low-priority effect test for Farmer's Delight's milk bottle and hot cocoa (PreventTaggedEffectRemovalMixin). Kept
 * outside the mixin package: Mixin refuses to load a non-mixin class from a mixin package (IllegalClassLoadError).
 */
public final class BnCEffectPriority {
   private BnCEffectPriority() {
   }

   /** True when the effect is in the tag and the consumer still has an effect outside it (tagged effects go last). */
   public static boolean isDeferred(MobEffectInstance instance, LivingEntity consumer, TagKey<MobEffect> tag) {
      return inTag(instance, tag) && consumer.getActiveEffects().stream().anyMatch(effect -> !inTag(effect, tag));
   }

   private static boolean inTag(MobEffectInstance instance, TagKey<MobEffect> tag) {
      return Registry.MOB_EFFECT.getHolderOrThrow(Registry.MOB_EFFECT.getResourceKey(instance.getEffect()).orElseThrow()).is(tag);
   }
}
