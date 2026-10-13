package com.seigmannen.clericwarts.mixin;

import com.google.common.collect.ImmutableSet;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * In vanilla, clerics have no secondary job site. This gives them soul sand, the same way farmers have farmland.
 * The SecondaryPoiSensor then remembers nearby soul sand, which HarvestFarmland needs before it can start,
 * and clerics wander over to their soul sand during work hours like farmers do to their fields.
 */
@Mixin(VillagerProfession.class)
public abstract class VillagerProfessionMixin {
	@Shadow
	private static VillagerProfession register(
		Registry<VillagerProfession> registry,
		ResourceKey<VillagerProfession> name,
		ResourceKey<PoiType> jobSite,
		ImmutableSet<Item> requestedItems,
		ImmutableSet<Block> secondaryPoi,
		@Nullable SoundEvent workSound,
		Int2ObjectMap<ResourceKey<TradeSet>> trades
	) {
		throw new AssertionError();
	}

	@WrapOperation(method = "bootstrap", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/npc/villager/VillagerProfession;register(Lnet/minecraft/core/Registry;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/sounds/SoundEvent;Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;)Lnet/minecraft/world/entity/npc/villager/VillagerProfession;"
	))
	private static VillagerProfession clericwarts$addSoulSand(
		Registry<VillagerProfession> registry,
		ResourceKey<VillagerProfession> name,
		ResourceKey<PoiType> jobSite,
		@Nullable SoundEvent workSound,
		Int2ObjectMap<ResourceKey<TradeSet>> trades,
		Operation<VillagerProfession> original
	) {
		if (name == VillagerProfession.CLERIC) {
			return register(registry, name, jobSite, ImmutableSet.of(), ImmutableSet.of(Blocks.SOUL_SAND), workSound, trades);
		}
		return original.call(registry, name, jobSite, workSound, trades);
	}
}
