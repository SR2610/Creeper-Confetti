package io.sr26.creeperconfetti.gametest;

import io.sr26.creeperconfetti.ConfettiHandler;
import io.sr26.creeperconfetti.ModSounds;
import io.sr26.creeperconfetti.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.level.block.Blocks;

public class CreeperConfettiGameTests {
    private static final int EXPLOSION_DELAY_TICKS = 35;

    public static void init() {
        Services.REGISTRY.registerTestFunction("confetti_preserves_blocks_and_mobs", CreeperConfettiGameTests::confettiPreservesBlocksAndMobs);
        Services.REGISTRY.registerTestFunction("confetti_damages_entities_when_enabled", CreeperConfettiGameTests::confettiDamagesEntitiesWhenEnabled);
        Services.REGISTRY.registerTestFunction("confetti_disabled_triggers_vanilla_explosion", CreeperConfettiGameTests::confettiDisabledTriggersVanillaExplosion);
        Services.REGISTRY.registerTestFunction("firework_explosion_and_sound_registration", CreeperConfettiGameTests::fireworkExplosionAndSoundRegistration);
    }

    private static void buildFloor(GameTestHelper helper) {
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
    }

    public static void confettiPreservesBlocksAndMobs(GameTestHelper helper) {
        buildFloor(helper);
        BlockPos dirtPos = new BlockPos(3, 1, 2);
        helper.setBlock(dirtPos, Blocks.DIRT);

        Creeper creeper = helper.spawnWithNoFreeWill(EntityTypes.CREEPER, new BlockPos(2, 1, 2));
        Pig pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(2, 1, 3));
        float initialHealth = pig.getHealth();

        creeper.ignite();

        helper.runAfterDelay(EXPLOSION_DELAY_TICKS, () -> {
            helper.assertTrue(creeper.isRemoved(), "Expected creeper to be removed after confetti explosion");
            helper.assertBlockPresent(Blocks.DIRT, dirtPos);
            helper.assertTrue(pig.isAlive(), "Expected nearby mob to survive harmless confetti explosion");
            helper.assertValueEqual(pig.getHealth(), initialHealth, "Expected nearby mob to take no damage when damagePlayers is false");
            helper.succeed();
        });
    }

    public static void confettiDamagesEntitiesWhenEnabled(GameTestHelper helper) {
        ConfettiHandler.setTestOverrides(100, true);
        buildFloor(helper);
        BlockPos dirtPos = new BlockPos(3, 1, 2);
        helper.setBlock(dirtPos, Blocks.DIRT);

        Creeper creeper = helper.spawnWithNoFreeWill(EntityTypes.CREEPER, new BlockPos(2, 1, 2));
        Pig pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(2, 1, 3));
        float initialHealth = pig.getHealth();

        creeper.ignite();

        helper.runAfterDelay(EXPLOSION_DELAY_TICKS, () -> {
            try {
                helper.assertTrue(creeper.isRemoved(), "Expected creeper to be removed after confetti explosion");
                helper.assertBlockPresent(Blocks.DIRT, dirtPos);
                helper.assertTrue(!pig.isAlive() || pig.getHealth() < initialHealth,
                        "Expected nearby mob to be damaged when damagePlayers is true");
                helper.succeed();
            } finally {
                ConfettiHandler.clearTestOverrides();
            }
        });
    }

    public static void confettiDisabledTriggersVanillaExplosion(GameTestHelper helper) {
        ConfettiHandler.setTestOverrides(0, false);
        buildFloor(helper);
        BlockPos dirtPos = new BlockPos(3, 1, 2);
        helper.setBlock(dirtPos, Blocks.DIRT);

        Creeper creeper = helper.spawnWithNoFreeWill(EntityTypes.CREEPER, new BlockPos(2, 1, 2));
        creeper.ignite();

        helper.runAfterDelay(EXPLOSION_DELAY_TICKS, () -> {
            try {
                helper.assertTrue(creeper.isRemoved(), "Expected creeper to be removed after vanilla explosion");
                helper.assertBlockNotPresent(Blocks.DIRT, dirtPos);
                helper.succeed();
            } finally {
                ConfettiHandler.clearTestOverrides();
            }
        });
    }

    public static void fireworkExplosionAndSoundRegistration(GameTestHelper helper) {
        buildFloor(helper);
        Creeper creeper = helper.spawnWithNoFreeWill(EntityTypes.CREEPER, new BlockPos(2, 1, 2));

        helper.assertTrue(ModSounds.CONFETTI.get() != null, "Expected confetti sound event to be registered");

        FireworkExplosion normal = ConfettiHandler.generateExplosion(creeper, false);
        helper.assertValueEqual(normal.shape(), FireworkExplosion.Shape.BURST, "Normal creeper should produce BURST firework shape");
        helper.assertFalse(normal.colors().isEmpty(), "Normal confetti explosion should have colors");

        FireworkExplosion powered = ConfettiHandler.generateExplosion(creeper, true);
        helper.assertValueEqual(powered.shape(), FireworkExplosion.Shape.CREEPER, "Powered creeper should produce CREEPER firework shape");
        helper.assertFalse(powered.colors().isEmpty(), "Powered confetti explosion should have colors");

        try {
            ConfettiHandler.setTestOverrides(100, false);
            helper.assertTrue(ConfettiHandler.willExplodeToConfetti(creeper), "Expected 100% confettiChance to always trigger confetti");

            ConfettiHandler.setTestOverrides(0, false);
            helper.assertFalse(ConfettiHandler.willExplodeToConfetti(creeper), "Expected 0% confettiChance to never trigger confetti");
        } finally {
            ConfettiHandler.clearTestOverrides();
        }

        helper.succeed();
    }
}
