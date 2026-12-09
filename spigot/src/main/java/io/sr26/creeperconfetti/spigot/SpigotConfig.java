package io.sr26.creeperconfetti.spigot;

import org.bukkit.Color;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * Immutable snapshot of the Spigot/Paper plugin configuration loaded from {@code config.yml}.
 */
public class SpigotConfig {
    private static final List<Color> FALLBACK_COMBO = List.of(
            Color.fromRGB(0xE67E22),
            Color.fromRGB(0x00E0FF),
            Color.fromRGB(0x0FFF00),
            Color.fromRGB(0xFF00FF),
            Color.fromRGB(0xFFFF00)
    );

    private final int confettiChance;
    private final int cheerChance;
    private final boolean damagePlayers;
    private final String cheerSound;
    private final String twinkleSound;
    private final int detonateDelayTicks;
    private final Set<String> disabledWorlds;
    private final List<List<Color>> colorCombos;

    public SpigotConfig(FileConfiguration config, Logger logger) {
        this.confettiChance = clampPercentage(config.getInt("confettiChance", 100));
        this.cheerChance = clampPercentage(config.getInt("cheerChance", 5));
        this.damagePlayers = config.getBoolean("damagePlayers", false);
        this.cheerSound = config.getString("cheerSound", "entity.player.levelup");
        this.twinkleSound = config.getString("twinkleSound", "");
        this.detonateDelayTicks = Math.max(0, config.getInt("detonateDelayTicks", 0));
        this.disabledWorlds = parseDisabledWorlds(config.getStringList("disabledWorlds"));
        this.colorCombos = parseColorCombos(config.getList("colorCombos"), logger);
    }

    public int getConfettiChance() {
        return confettiChance;
    }

    public int getCheerChance() {
        return cheerChance;
    }

    public boolean isDamagePlayers() {
        return damagePlayers;
    }

    public String getCheerSound() {
        return cheerSound;
    }

    public String getTwinkleSound() {
        return twinkleSound;
    }

    public int getDetonateDelayTicks() {
        return detonateDelayTicks;
    }

    public Set<String> getDisabledWorlds() {
        return disabledWorlds;
    }

    public boolean isWorldDisabled(String worldName) {
        return worldName != null && disabledWorlds.contains(worldName.toLowerCase(Locale.ROOT));
    }

    public List<List<Color>> getColorCombos() {
        return colorCombos;
    }

    public static boolean willExplodeToConfetti(UUID entityId, int confettiChance) {
        Random rand = new Random(entityId.getMostSignificantBits() & Long.MAX_VALUE);
        int randomNum = rand.nextInt(100);
        return randomNum < confettiChance && confettiChance != 0;
    }

    static Color parseHexColor(String hex, Logger logger) {
        if (hex == null || hex.isBlank()) {
            return Color.WHITE;
        }
        String cleaned = hex.trim().replace("#", "");
        try {
            int rgb = Integer.parseInt(cleaned, 16) & 0xFFFFFF;
            return Color.fromRGB(rgb);
        } catch (NumberFormatException e) {
            if (logger != null) {
                logger.warning("Invalid hex color '" + hex + "' in config.yml; defaulting to #FFFFFF.");
            }
            return Color.WHITE;
        }
    }

    static Set<String> parseDisabledWorlds(List<String> rawWorlds) {
        Set<String> normalized = new HashSet<>();
        if (rawWorlds != null) {
            for (String world : rawWorlds) {
                if (world != null && !world.isBlank()) {
                    normalized.add(world.trim().toLowerCase(Locale.ROOT));
                }
            }
        }
        return Set.copyOf(normalized);
    }

    private static int clampPercentage(int value) {
        return Math.max(0, Math.min(100, value));
    }

    private static List<List<Color>> parseColorCombos(List<?> rawCombos, Logger logger) {
        List<List<Color>> combos = new ArrayList<>();
        if (rawCombos != null) {
            for (Object entry : rawCombos) {
                if (entry instanceof List<?> rawColors) {
                    List<Color> colors = new ArrayList<>();
                    for (Object rawColor : rawColors) {
                        if (rawColor != null) {
                            colors.add(parseHexColor(rawColor.toString(), logger));
                        }
                    }
                    if (!colors.isEmpty()) {
                        combos.add(List.copyOf(colors));
                    }
                }
            }
        }
        if (combos.isEmpty()) {
            combos.add(FALLBACK_COMBO);
        }
        return List.copyOf(combos);
    }
}
