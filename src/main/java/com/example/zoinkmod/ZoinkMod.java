package com.example.zoinkmod;

import com.example.zoinkmod.entity.ZoinkEntity;
import com.example.zoinkmod.registry.ModEntities;
import com.example.zoinkmod.registry.ModItems;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;

public class ZoinkMod implements ModInitializer {
	public static final String MOD_ID = "zoinkmod";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModItems.init();
		ModEntities.init();

		FabricDefaultAttributeRegistry.register(ModEntities.ZOINK, ZoinkEntity.createAttributes());

		// Зоинк появляется только на песке и только рядом с пустынными храмами.
		SpawnPlacements.register(
				ModEntities.ZOINK,
				SpawnPlacementTypes.ON_GROUND,
				Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				ZoinkEntity::checkZoinkSpawnRules);

		// Биом: пустыня. Вес небольшой, чтобы он был редкой находкой.
		BiomeModifications.addSpawn(
				BiomeSelectors.includeByKey(Biomes.DESERT),
				MobCategory.CREATURE,
				ModEntities.ZOINK,
				10, 1, 1);

		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
			entries.accept(ModItems.FURRY_HEAD);
			entries.accept(ModItems.FURRY_PAWS);
			entries.accept(ModItems.CAT_EAR_HEADPHONES);
		});
	}
}
