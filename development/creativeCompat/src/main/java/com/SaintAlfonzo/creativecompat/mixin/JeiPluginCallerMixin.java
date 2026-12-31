package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.jei.JeiIngredientChanges;
import mezz.jei.api.IModPlugin;
import mezz.jei.library.load.PluginCaller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Consumer;

/**
 * Runs each JEI plugin call with that plugin's uid as {@link JeiIngredientChanges#currentPlugin()}, so a runtime
 * ingredient add/remove can be put down to the plugin that made it (the pack's {@code kubejs:jei} vs a mod's).
 *
 * <p>Neapolitan's plugin is not called: all it does is take the milk fluid out of JEI, which the pack lists beside the
 * Milk Bucket (jei-ordering #18).
 */
@Mixin(value = PluginCaller.class, remap = false)
public abstract class JeiPluginCallerMixin {

	@Unique
	private static final String creativecompat$MILK_HIDER = "neapolitan:neapolitan";

	@Redirect(method = "callOnPlugins",
			at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"))
	private static void creativecommon$callAs(Consumer<IModPlugin> func, Object plugin) {
		String uid = ((IModPlugin) plugin).getPluginUid().toString();
		if (creativecompat$MILK_HIDER.equals(uid)) return;
		JeiIngredientChanges.runAs(uid, () -> func.accept((IModPlugin) plugin));
	}
}
