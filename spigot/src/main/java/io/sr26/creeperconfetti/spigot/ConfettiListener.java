package io.sr26.creeperconfetti.spigot;

import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Firework;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Intercepts creeper explosions and replaces them with harmless confetti fireworks.
 */
public class ConfettiListener implements Listener {
    private final CreeperConfettiPlugin plugin;

    public ConfettiListener(CreeperConfettiPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onExplosionPrime(ExplosionPrimeEvent event) {
        if (!(event.getEntity() instanceof Creeper creeper)) {
            return;
        }

        SpigotConfig config = plugin.getPluginConfig();
        World world = creeper.getWorld();
        if (config.isWorldDisabled(world.getName())) {
            return;
        }

        if (!SpigotConfig.willExplodeToConfetti(creeper.getUniqueId(), config.getConfettiChance())) {
            return;
        }

        event.setCancelled(true);

        Location loc = creeper.getLocation();

        if (config.isDamagePlayers()) {
            float radius = creeper.isPowered() ? 6.0F : 3.0F;
            world.createExplosion(loc, radius, false, false, creeper);
        }

        ThreadLocalRandom rand = ThreadLocalRandom.current();
        String cheerSound = config.getCheerSound();
        if (cheerSound != null && !cheerSound.isBlank() && rand.nextInt(100) < config.getCheerChance()) {
            world.playSound(loc, cheerSound, SoundCategory.HOSTILE, 2.0F, 1.0F);
        }

        String twinkleSound = config.getTwinkleSound();
        if (twinkleSound != null && !twinkleSound.isBlank()) {
            world.playSound(loc, twinkleSound, SoundCategory.HOSTILE, 1.0F, 1.0F);
        }

        spawnConfettiFirework(world, loc.clone().add(0, 0.5, 0), false, config);
        if (creeper.isPowered()) {
            spawnConfettiFirework(world, loc.clone().add(0, 2.5, 0), true, config);
        }

        creeper.remove();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onConfettiFireworkDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Firework firework
                && firework.getPersistentDataContainer().has(plugin.getConfettiFireworkKey(), PersistentDataType.BYTE)) {
            event.setCancelled(true);
        }
    }

    private void spawnConfettiFirework(World world, Location location, boolean powered, SpigotConfig config) {
        List<List<Color>> combos = config.getColorCombos();
        List<Color> colors = combos.get(ThreadLocalRandom.current().nextInt(combos.size()));

        FireworkEffect effect = FireworkEffect.builder()
                .with(powered ? FireworkEffect.Type.CREEPER : FireworkEffect.Type.BURST)
                .withColor(colors)
                .flicker(true)
                .trail(false)
                .build();

        Firework firework = world.spawn(location, Firework.class, fw -> {
            FireworkMeta meta = fw.getFireworkMeta();
            meta.clearEffects();
            meta.addEffect(effect);
            meta.setPower(0);
            fw.setFireworkMeta(meta);
            fw.setSilent(true);
            fw.getPersistentDataContainer().set(plugin.getConfettiFireworkKey(), PersistentDataType.BYTE, (byte) 1);
        });

        int delay = config.getDetonateDelayTicks();
        if (delay <= 0) {
            firework.detonate();
        } else {
            try {
                plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                    if (firework.isValid()) {
                        firework.detonate();
                    }
                }, delay);
            } catch (UnsupportedOperationException e) {
                // Folia does not support the global Bukkit scheduler; detonate immediately on the entity's region thread.
                firework.detonate();
            }
        }
    }
}
