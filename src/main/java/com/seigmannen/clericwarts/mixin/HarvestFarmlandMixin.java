package com.seigmannen.clericwarts.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.seigmannen.clericwarts.ClericWarts;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.behavior.HarvestFarmland;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * HarvestFarmland is the farmer's "harvest and replant" behavior. Every villager has it in its work
 * schedule, but vanilla only lets farmers start it. Here clerics may start it too, and for clerics
 * the targets are nether wart on soul sand instead of crops on farmland, so clerics can run a wart farm
 * the way farmers run a wheat farm.
 */
@Mixin(HarvestFarmland.class)
public abstract class HarvestFarmlandMixin {
	@Shadow @Nullable private BlockPos aboveFarmlandPos;
	@Shadow private long nextOkStartTime;
	@Shadow private int timeWorkedSoFar;
	@Shadow @Final private List<BlockPos> validFarmlandAroundVillager;

	@Shadow
	@Nullable
	private BlockPos getValidFarmland(ServerLevel level) {
		throw new AssertionError();
	}

	/** True while this behavior is being run by a cleric. One HarvestFarmland object exists per villager. */
	@Unique private boolean clericwarts$farmingCleric;

	/** Let clerics pass the "is this a farmer?" check. */
	@WrapOperation(
		method = "checkExtraStartConditions(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;)Z",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Holder;is(Lnet/minecraft/resources/ResourceKey;)Z")
	)
	private boolean clericwarts$letClericsFarm(Holder<VillagerProfession> profession, ResourceKey<VillagerProfession> key, Operation<Boolean> original) {
		this.clericwarts$farmingCleric = profession.is(VillagerProfession.CLERIC);
		return this.clericwarts$farmingCleric || original.call(profession, key);
	}

	/** For clerics a valid target is mature nether wart, or air on top of soul sand. */
	@Inject(method = "validPos", at = @At("HEAD"), cancellable = true)
	private void clericwarts$validWartPos(BlockPos blockPos, ServerLevel level, CallbackInfoReturnable<Boolean> cir) {
		if (this.clericwarts$farmingCleric) {
			BlockState state = level.getBlockState(blockPos);
			cir.setReturnValue(ClericWarts.isMatureWart(state)
				|| state.isAir() && level.getBlockState(blockPos.below()).is(Blocks.SOUL_SAND));
		}
	}

	/**
	 * The cleric version of vanilla's tick(). It follows the same steps (harvest, replant, move on to
	 * the next spot), but checks for nether wart and soul sand instead of crops and farmland.
	 */
	@Inject(method = "tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;J)V", at = @At("HEAD"), cancellable = true)
	private void clericwarts$tickCleric(ServerLevel level, Villager body, long timestamp, CallbackInfo ci) {
		if (!this.clericwarts$farmingCleric) {
			return;
		}
		ci.cancel();

		BlockPos pos = this.aboveFarmlandPos;
		if (pos != null && !pos.closerToCenterThan(body.position(), 1.0)) {
			return;
		}

		if (pos != null && timestamp > this.nextOkStartTime) {
			BlockState state = level.getBlockState(pos);
			boolean onSoulSand = level.getBlockState(pos.below()).is(Blocks.SOUL_SAND);

			if (ClericWarts.isMatureWart(state)) {
				level.destroyBlock(pos, true, body);
			}

			if (state.isAir() && onSoulSand && body.hasFarmSeeds()) {
				clericwarts$plantWart(level, body, pos);
			}

			if (state.is(Blocks.NETHER_WART) && !ClericWarts.isMatureWart(state)) {
				// Already growing here, go to the next spot.
				this.validFarmlandAroundVillager.remove(pos);
				this.aboveFarmlandPos = this.getValidFarmland(level);
				if (this.aboveFarmlandPos != null) {
					this.nextOkStartTime = timestamp + 20L;
					body.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(new BlockPosTracker(this.aboveFarmlandPos), 0.5F, 1));
					body.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(this.aboveFarmlandPos));
				}
			}
		}

		this.timeWorkedSoFar++;
	}

	@Unique
	private static void clericwarts$plantWart(ServerLevel level, Villager body, BlockPos pos) {
		SimpleContainer inventory = body.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack itemStack = inventory.getItem(i);
			if (itemStack.is(Items.NETHER_WART)) {
				BlockState wart = Blocks.NETHER_WART.defaultBlockState();
				level.setBlockAndUpdate(pos, wart);
				level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(body, wart));
				level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.NETHER_WART_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
				itemStack.shrink(1);
				if (itemStack.isEmpty()) {
					inventory.setItem(i, ItemStack.EMPTY);
				}
				return;
			}
		}
	}

	/**
	 * Farmer safety: vanilla farmers plant anything in the villager_plantable_seeds item tag on farmland.
	 * If a datapack or another mod ever adds nether wart to that tag, farmers still won't plant it.
	 * (Clerics never reach this code, their tick is handled above.)
	 */
	@WrapOperation(
		method = "tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;J)V",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/tags/TagKey;)Z")
	)
	private boolean clericwarts$farmersNeverPlantWart(ItemStack itemStack, TagKey<Item> tag, Operation<Boolean> original) {
		return original.call(itemStack, tag) && !itemStack.is(Items.NETHER_WART);
	}
}
