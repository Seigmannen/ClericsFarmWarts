package com.seigmannen.clericwarts;

import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Small helpers shared by the mixins. The mod has no entrypoint; all the work happens in the mixins. */
public final class ClericWarts {
	private ClericWarts() {
	}

	public static boolean isCleric(Villager villager) {
		return villager.getVillagerData().profession().is(VillagerProfession.CLERIC);
	}

	public static boolean isMatureWart(BlockState state) {
		return state.is(Blocks.NETHER_WART) && state.getValue(NetherWartBlock.AGE) == NetherWartBlock.MAX_AGE;
	}
}
