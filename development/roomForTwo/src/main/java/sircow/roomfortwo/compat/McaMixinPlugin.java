// SPDX-License-Identifier: GPL-3.0-only
// Mixin config plugin of roomfortwo.mca.mixins.json: its mixins (package sircow.roomfortwo.mcamixin) target MCA
// classes and apply only when MCA is in the mod list, so Room For Two loads without MCA.
package sircow.roomfortwo.compat;

import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class McaMixinPlugin implements IMixinConfigPlugin {
	private boolean mca;

	@Override
	public void onLoad(String mixinPackage) {
		LoadingModList mods = LoadingModList.get();
		this.mca = mods != null && mods.getModFileById("mca") != null;
	}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		return this.mca;
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
	}

	@Override
	public List<String> getMixins() {
		return null;
	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
	}

	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
	}
}
