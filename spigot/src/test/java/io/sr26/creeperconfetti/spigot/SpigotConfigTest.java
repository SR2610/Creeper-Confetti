package io.sr26.creeperconfetti.spigot;

import org.bukkit.Color;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpigotConfigTest {

    @Test
    void confettiChanceZeroNeverTriggers() {
        for (int i = 0; i < 100; i++) {
            assertFalse(SpigotConfig.willExplodeToConfetti(UUID.randomUUID(), 0));
        }
    }

    @Test
    void confettiChanceHundredAlwaysTriggers() {
        for (int i = 0; i < 100; i++) {
            assertTrue(SpigotConfig.willExplodeToConfetti(UUID.randomUUID(), 100));
        }
    }

    @Test
    void confettiChanceIsDeterministicPerUuid() {
        UUID id = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        boolean first = SpigotConfig.willExplodeToConfetti(id, 50);
        for (int i = 0; i < 20; i++) {
            assertEquals(first, SpigotConfig.willExplodeToConfetti(id, 50));
        }
    }

    @Test
    void parsesValidAndInvalidHexColors() {
        assertEquals(Color.fromRGB(0xE67E22), SpigotConfig.parseHexColor("#E67E22", null));
        assertEquals(Color.fromRGB(0x00E0FF), SpigotConfig.parseHexColor("00E0FF", null));
        assertEquals(Color.WHITE, SpigotConfig.parseHexColor("not-a-color", null));
        assertEquals(Color.WHITE, SpigotConfig.parseHexColor("", null));
    }

    @Test
    void disabledWorldsAreCaseInsensitive() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("disabledWorlds", List.of("World_Nether", "  PvP_Arena  ", ""));

        SpigotConfig config = new SpigotConfig(yaml, null);
        assertTrue(config.isWorldDisabled("world_nether"));
        assertTrue(config.isWorldDisabled("WORLD_NETHER"));
        assertTrue(config.isWorldDisabled("pvp_arena"));
        assertFalse(config.isWorldDisabled("world"));
        assertFalse(config.isWorldDisabled(null));
    }

    @Test
    void clampsOutOfRangeValuesAndUsesDefaults() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("confettiChance", 250);
        yaml.set("cheerChance", -10);
        yaml.set("detonateDelayTicks", -5);

        SpigotConfig config = new SpigotConfig(yaml, null);
        assertEquals(100, config.getConfettiChance());
        assertEquals(0, config.getCheerChance());
        assertEquals(0, config.getDetonateDelayTicks());
        assertEquals("", config.getTwinkleSound());
        assertEquals("entity.player.levelup", config.getCheerSound());
        assertFalse(config.getColorCombos().isEmpty());
    }
}
