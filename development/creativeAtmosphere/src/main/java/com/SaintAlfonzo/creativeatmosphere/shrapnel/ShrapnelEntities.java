package com.SaintAlfonzo.creativeatmosphere.shrapnel;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ShrapnelEntities {

	public static final DeferredRegister<EntityType<?>> ENTITIES =
			DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, CreativeAtmosphere.MOD_ID);

	public static final RegistryObject<EntityType<ShrapnelEntity>> SHRAPNEL = ENTITIES.register("shrapnel",
			() -> EntityType.Builder.<ShrapnelEntity>of(ShrapnelEntity::new, MobCategory.MISC)
					.sized(0.2F, 0.2F)
					.clientTrackingRange(32)
					.updateInterval(10)
					.noSave()
					.fireImmune()
					.build("creativeatmosphere:shrapnel"));

	private ShrapnelEntities() {}

	// Call from CreativeCompat's constructor, same place every other DeferredRegister
	// gets hooked up - without this, ENTITIES never registers with the mod event bus.
	public static void register(IEventBus modEventBus) {
		ENTITIES.register(modEventBus);
	}
}
