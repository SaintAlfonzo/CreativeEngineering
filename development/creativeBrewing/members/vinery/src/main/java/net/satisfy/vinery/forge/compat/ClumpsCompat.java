package net.satisfy.vinery.forge.compat;

import com.blamejared.clumps.api.events.ValueEvent;
import net.minecraftforge.common.MinecraftForge;
import net.satisfy.vinery.core.registry.MobEffectRegistry;

/**
 * The Experience effect with Clumps: Clumps takes over {@code ExperienceOrb.playerTouch} at its head, so
 * {@code ExperienceOrbMixin} never runs there. Its value event carries each orb before Mending and the player.
 */
public final class ClumpsCompat {
    private ClumpsCompat() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener((ValueEvent event) ->
                event.setValue(MobEffectRegistry.withExperienceEffect(event.getPlayer(), event.getValue())));
    }
}
