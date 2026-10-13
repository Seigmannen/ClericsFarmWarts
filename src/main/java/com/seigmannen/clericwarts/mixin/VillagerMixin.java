package com.seigmannen.clericwarts.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.seigmannen.clericwarts.ClericWarts;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * In vanilla, clerics ignore nether wart on the ground and only count items in the villager_plantable_seeds
 * tag as seeds. Clerics need to pick up wart and treat it as their only seed, or they have nothing to plant.
 */
@Mixin(Villager.class)
public abstract class VillagerMixin {
	/** Clerics pick up nether wart from the ground (if they have room for it). */
	@ModifyReturnValue(method = "wantsToPickUp", at = @At("RETURN"))
	private boolean clericwarts$pickUpWarts(boolean original, ServerLevel level, ItemStack itemStack) {
		if (original || !itemStack.is(Items.NETHER_WART)) {
			return original;
		}
		Villager self = (Villager) (Object) this;
		return ClericWarts.isCleric(self) && self.getInventory().canAddItem(itemStack);
	}

	/** For clerics, nether wart is the only "seed" that counts. Wheat seeds etc. are ignored. */
	@Inject(method = "hasFarmSeeds", at = @At("HEAD"), cancellable = true)
	private void clericwarts$hasWartsToPlant(CallbackInfoReturnable<Boolean> cir) {
		Villager self = (Villager) (Object) this;
		if (ClericWarts.isCleric(self)) {
			cir.setReturnValue(self.getInventory().hasAnyMatching(stack -> stack.is(Items.NETHER_WART)));
		}
	}
}
