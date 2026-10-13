package com.seigmannen.clericwarts.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherWartBlock;

/**
 * In-game tests, run with "gradlew runGameTest". Each test builds a small pen (8x8, glass walls),
 * spawns an unemployed villager next to a job site block and checks what it does.
 */
public class WartFarmingTests {
	private static final String WORK_TIME = "clericwarts-test:work_time";

	private static final BlockPos SPAWN = new BlockPos(2, 1, 2);
	private static final BlockPos JOB_SITE = new BlockPos(5, 1, 5);
	private static final BlockPos GROUND = new BlockPos(3, 0, 3);
	private static final BlockPos CROP = GROUND.above();

	private static void buildPen(GameTestHelper helper) {
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				helper.setBlock(x, 0, z, Blocks.STONE);
				if (x == 0 || x == 7 || z == 0 || z == 7) {
					helper.setBlock(x, 1, z, Blocks.GLASS);
					helper.setBlock(x, 2, z, Blocks.GLASS);
				}
			}
		}
	}

	private static Villager spawnVillager(GameTestHelper helper, Block jobSite, ItemStack... inventory) {
		helper.setBlock(JOB_SITE, jobSite);
		Villager villager = helper.spawn(EntityTypes.VILLAGER, SPAWN);
		for (ItemStack stack : inventory) {
			villager.getInventory().addItem(stack);
		}
		return villager;
	}

	private static boolean hasWart(Villager villager) {
		return villager.getInventory().hasAnyMatching(stack -> stack.is(Items.NETHER_WART));
	}

	/** Nether wart lying on the ground: the cleric picks it up and plants it on the soul sand. */
	@GameTest(environment = WORK_TIME, maxTicks = 1500)
	public void clericPicksUpAndPlantsWart(GameTestHelper helper) {
		buildPen(helper);
		helper.setBlock(GROUND, Blocks.SOUL_SAND);
		spawnVillager(helper, Blocks.BREWING_STAND);
		helper.spawnItem(Items.NETHER_WART, SPAWN);

		helper.succeedWhen(() -> helper.assertBlockPresent(Blocks.NETHER_WART, CROP));
	}

	/** Mature nether wart: the cleric harvests it and ends up with wart in its inventory. */
	@GameTest(environment = WORK_TIME, maxTicks = 1500)
	public void clericHarvestsMatureWart(GameTestHelper helper) {
		buildPen(helper);
		helper.setBlock(GROUND, Blocks.SOUL_SAND);
		helper.setBlock(CROP, Blocks.NETHER_WART.defaultBlockState().setValue(NetherWartBlock.AGE, NetherWartBlock.MAX_AGE));
		Villager villager = spawnVillager(helper, Blocks.BREWING_STAND);

		helper.succeedWhen(() -> {
			helper.assertBlockState(CROP, state -> !state.is(Blocks.NETHER_WART) || state.getValue(NetherWartBlock.AGE) < NetherWartBlock.MAX_AGE,
				state -> Component.literal("Mature wart was not harvested"));
			helper.assertTrue(hasWart(villager), "Cleric has no nether wart");
		});
	}

	/** A cleric with wart standing next to farmland must not plant wart there. */
	@GameTest(environment = WORK_TIME, maxTicks = 600)
	public void clericIgnoresFarmland(GameTestHelper helper) {
		buildPen(helper);
		helper.setBlock(1, 0, 3, Blocks.WATER);
		helper.setBlock(GROUND, Blocks.FARMLAND);
		// Covered soul sand: gives the cleric a secondary job site, but no free spot to plant on.
		helper.setBlock(5, 0, 2, Blocks.SOUL_SAND);
		helper.setBlock(5, 1, 2, Blocks.STONE);
		spawnVillager(helper, Blocks.BREWING_STAND, new ItemStack(Items.NETHER_WART, 8), new ItemStack(Items.WHEAT_SEEDS, 8));

		helper.onEachTick(() -> helper.assertBlockNotPresent(Blocks.NETHER_WART, CROP));
		helper.onEachTick(() -> helper.assertBlockNotPresent(Blocks.WHEAT, CROP));
		helper.runAtTickTime(590, helper::succeed);
	}

	/** A farmer with both wart and seeds plants wheat on farmland, never wart. */
	@GameTest(environment = WORK_TIME, maxTicks = 1500)
	public void farmerPlantsSeedsNotWart(GameTestHelper helper) {
		buildPen(helper);
		helper.setBlock(1, 0, 3, Blocks.WATER);
		helper.setBlock(GROUND, Blocks.FARMLAND);
		spawnVillager(helper, Blocks.COMPOSTER, new ItemStack(Items.NETHER_WART, 8), new ItemStack(Items.WHEAT_SEEDS, 8));

		helper.onEachTick(() -> helper.assertBlockNotPresent(Blocks.NETHER_WART, CROP));
		helper.succeedWhen(() -> helper.assertBlockPresent(Blocks.WHEAT, CROP));
	}
}
