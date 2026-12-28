package com.SaintAlfonzo.creativeworldgen.mixin;

import com.SaintAlfonzo.creativeworldgen.worldgen.MetaStructure;
import net.minecraft.core.Holder;
import net.minecraft.server.commands.PlaceCommand;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

/**
 * /place structure ignores biomes: PlaceCommand#placeStructure (m_214587_) hands Structure#generate (m_226596_) a
 * predicate that accepts every biome. A meta structure's parts still applied their own biome lists, so the command
 * failed where a part does not belong. The predicate is swapped for {@link MetaStructure#ANY_BIOME} (accepts every
 * biome too), which MetaStructure recognizes and then skips the parts' lists.
 */
@Mixin(value = PlaceCommand.class, remap = false)
public class PlaceCommandMetaMixin {

	@ModifyArg(method = "m_214587_", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/levelgen/structure/Structure;m_226596_(Lnet/minecraft/core/RegistryAccess;"
					+ "Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/world/level/biome/BiomeSource;"
					+ "Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplateManager;"
					+ "JLnet/minecraft/world/level/ChunkPos;ILnet/minecraft/world/level/LevelHeightAccessor;Ljava/util/function/Predicate;)"
					+ "Lnet/minecraft/world/level/levelgen/structure/StructureStart;", remap = false),
			index = 9, require = 1, remap = false)
	private static Predicate<Holder<Biome>> creativeworldgen$placeAnywhere(Predicate<Holder<Biome>> valid) {
		return MetaStructure.ANY_BIOME;
	}
}
