package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativecommon.effect.GearEffectMarks;
import com.SaintAlfonzo.creativecommon.effect.GearEffects;

import create_deep_dark.procedures.EchoArmorEffectProcedure;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Create: Deep Dark's echo armor grants a hidden full-set bonus of Resistance II +
 * Strength II, reapplied every tick by {@code EchoArmorEffectProcedure.execute} (an
 * MCreator procedure — no config). This gives Night Vision +
 * {@code better_beacons:phantom_bane} in their place.
 *
 * <p>Both {@code addEffect} calls only run on the server after the procedure has confirmed all four
 * echo pieces are worn, so redirecting the two calls is enough — no need to re-check the set here. The
 * effects follow the rule of all worn armor ({@link GearEffects#keepWorn}: given for 40 s, again at 10 s
 * left; TODO effects #23) and are marked as gear-held for the effect list's permanent column. If
 * {@code better_beacons} is not installed the phantom-bane lookup is null and that slot is left as the
 * original Strength effect.
 *
 * <p>Both are level I (amplifier 0): neither effect does anything with a level (Better Beacons only tests
 * {@code hasEffect}), and the procedure's amplifier 1 showed them as "II" (armor_effects.md F7).
 *
 * <p>{@code EchoArmorEffectProcedure} is an unobfuscated mod class and this project ships
 * no Mixin refmap, so {@code remap = false} throughout and {@code addEffect} is matched by
 * its SRG name {@code m_7292_}; the Mojmap references in the handler body are mapped back
 * by the reobf step.
 */
@Mixin(value = EchoArmorEffectProcedure.class, remap = false)
public class EchoArmorEffectProcedureMixin {

	private static final ResourceLocation PHANTOM_BANE =
			new ResourceLocation("better_beacons", "phantom_bane");

	@Redirect(
			method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/entity/LivingEntity;m_7292_(Lnet/minecraft/world/effect/MobEffectInstance;)Z",
					remap = false
			),
			remap = false
	)
	private static boolean creativeequipment$echoSetBonus(LivingEntity wearer, MobEffectInstance original) {
		MobEffect from = original.getEffect();
		MobEffect to = null;
		if (from == MobEffects.DAMAGE_RESISTANCE) to = MobEffects.NIGHT_VISION;
		else if (from == MobEffects.DAMAGE_BOOST) to = ForgeRegistries.MOB_EFFECTS.getValue(PHANTOM_BANE);
		if (to == null) return wearer.addEffect(original);

		GearEffects.keepWorn(wearer, to, 0, original.isVisible(), 0);
		GearEffectMarks.mark(wearer, to);
		return true;
	}
}
