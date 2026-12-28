// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.hostiledelight;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Hostile Delight writes one English sentence into the tooltip of each of its items, as literal text no script can
 * remove. Nothing else is in those methods, so they are skipped.
 */
@Pseudo
@Mixin(targets = {
		"net.mcreator.hostiledelight.item.ArdentsauseItem",
		"net.mcreator.hostiledelight.item.AurorasoupItem",
		"net.mcreator.hostiledelight.item.BlazecookieItem",
		"net.mcreator.hostiledelight.item.BlazingaleItem",
		"net.mcreator.hostiledelight.item.BlazingappleItem",
		"net.mcreator.hostiledelight.item.BonegelatinItem",
		"net.mcreator.hostiledelight.item.CandiedsaladItem",
		"net.mcreator.hostiledelight.item.CandiedslimeItem",
		"net.mcreator.hostiledelight.item.CarrotmiteItem",
		"net.mcreator.hostiledelight.item.CaveskewerItem",
		"net.mcreator.hostiledelight.item.CookedguardianfilletItem",
		"net.mcreator.hostiledelight.item.CookedrottenhamItem",
		"net.mcreator.hostiledelight.item.CookendermiteItem",
		"net.mcreator.hostiledelight.item.DimluminaryItem",
		"net.mcreator.hostiledelight.item.DragontonicItem",
		"net.mcreator.hostiledelight.item.EnderpopItem",
		"net.mcreator.hostiledelight.item.EndersubstanceItem",
		"net.mcreator.hostiledelight.item.FriedturtleeggItem",
		"net.mcreator.hostiledelight.item.FrozenFleshItem",
		"net.mcreator.hostiledelight.item.GhastbloodicecreamItem",
		"net.mcreator.hostiledelight.item.GhastbloodItem",
		"net.mcreator.hostiledelight.item.GhastbrewItem",
		"net.mcreator.hostiledelight.item.GhastcookieItem",
		"net.mcreator.hostiledelight.item.GhastpuddingItem",
		"net.mcreator.hostiledelight.item.GhastrollItem",
		"net.mcreator.hostiledelight.item.GhasttentacleItem",
		"net.mcreator.hostiledelight.item.GlimmeringchowderItem",
		"net.mcreator.hostiledelight.item.GlowappleItem",
		"net.mcreator.hostiledelight.item.GlowbreadItem",
		"net.mcreator.hostiledelight.item.GlowgummyItem",
		"net.mcreator.hostiledelight.item.GlowingsauceItem",
		"net.mcreator.hostiledelight.item.GlowpastaItem",
		"net.mcreator.hostiledelight.item.GlowwaxshuffleItem",
		"net.mcreator.hostiledelight.item.GreenpieItem",
		"net.mcreator.hostiledelight.item.GrilledghastItem",
		"net.mcreator.hostiledelight.item.GuardianburgerItem",
		"net.mcreator.hostiledelight.item.GuardiancookieItem",
		"net.mcreator.hostiledelight.item.GuardianfilletItem",
		"net.mcreator.hostiledelight.item.GuardianpattyItem",
		"net.mcreator.hostiledelight.item.GuardianrollItem",
		"net.mcreator.hostiledelight.item.GuardianrossItem",
		"net.mcreator.hostiledelight.item.GuardiansandwichItem",
		"net.mcreator.hostiledelight.item.GuardiansashimiItem",
		"net.mcreator.hostiledelight.item.GuardiansoupItem",
		"net.mcreator.hostiledelight.item.GuardiantartarItem",
		"net.mcreator.hostiledelight.item.MagicalbutterItem",
		"net.mcreator.hostiledelight.item.MagicbuttercookieItem",
		"net.mcreator.hostiledelight.item.MagmabrownieItem",
		"net.mcreator.hostiledelight.item.MagmacookieItem",
		"net.mcreator.hostiledelight.item.MagmajellyItem",
		"net.mcreator.hostiledelight.item.MarinecocktaleItem",
		"net.mcreator.hostiledelight.item.MitecookieItem",
		"net.mcreator.hostiledelight.item.MiteymealItem",
		"net.mcreator.hostiledelight.item.PearlcookieItem",
		"net.mcreator.hostiledelight.item.PopsiclimeItem",
		"net.mcreator.hostiledelight.item.PreparedseapickleItem",
		"net.mcreator.hostiledelight.item.RawendermiteItem",
		"net.mcreator.hostiledelight.item.RefinedgelatinItem",
		"net.mcreator.hostiledelight.item.RottenhamItem",
		"net.mcreator.hostiledelight.item.RottenpieItem",
		"net.mcreator.hostiledelight.item.SeacucumberteaItem",
		"net.mcreator.hostiledelight.item.SilmesyrupItem",
		"net.mcreator.hostiledelight.item.SlimebrownieItem",
		"net.mcreator.hostiledelight.item.SlimestewItem",
		"net.mcreator.hostiledelight.item.SodaItem",
		"net.mcreator.hostiledelight.item.SunsetadeItem",
		"net.mcreator.hostiledelight.item.SuspiciousbaconandaggsItem",
		"net.mcreator.hostiledelight.item.TurtleeggsandwichItem"
}, remap = false)
public abstract class LiteralTooltipMixin {

	@Inject(method = "m_7373_", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativedelight$noLiteralLine(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag, CallbackInfo ci) {
		ci.cancel();
	}
}
