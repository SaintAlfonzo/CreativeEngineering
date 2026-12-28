package net.minecraftforge.network;

import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.simple.SimpleChannel;

/** Test stub: a real channel needs Forge's event classes, which only a class transformer in the game completes. */
public class NetworkRegistry {
	public static SimpleChannel newSimpleChannel(ResourceLocation name, Supplier<String> version, Predicate<String> client, Predicate<String> server) {
		return null;
	}

	public static Predicate<String> acceptMissingOr(String version) {
		return version::equals;
	}
}
