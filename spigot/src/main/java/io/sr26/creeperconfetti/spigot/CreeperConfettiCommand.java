package io.sr26.creeperconfetti.spigot;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Handles {@code /creeperconfetti} subcommands ({@code info}, {@code reload}, {@code set}).
 */
public class CreeperConfettiCommand implements CommandExecutor, TabCompleter {
    private static final List<String> SETTABLE_OPTIONS = List.of("confettiChance", "cheerChance", "damagePlayers");

    private final CreeperConfettiPlugin plugin;

    public CreeperConfettiCommand(CreeperConfettiPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendUsage(sender, label);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "reload" -> handleReload(sender);
            case "info" -> handleInfo(sender);
            case "set" -> handleSet(sender, label, args);
            default -> sendUsage(sender, label);
        }
        return true;
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("creeperconfetti.reload")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to reload Creeper Confetti.");
            return;
        }
        plugin.reloadPluginConfig();
        sender.sendMessage(ChatColor.GREEN + "Creeper Confetti configuration reloaded.");
    }

    private void handleInfo(CommandSender sender) {
        if (!sender.hasPermission("creeperconfetti.info")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to view Creeper Confetti settings.");
            return;
        }
        SpigotConfig cfg = plugin.getPluginConfig();
        String worlds = cfg.getDisabledWorlds().isEmpty() ? "(none)" : String.join(", ", cfg.getDisabledWorlds());
        String cheerSound = (cfg.getCheerSound() == null || cfg.getCheerSound().isBlank()) ? "(disabled)" : cfg.getCheerSound();
        String twinkleSound = (cfg.getTwinkleSound() == null || cfg.getTwinkleSound().isBlank()) ? "(disabled)" : cfg.getTwinkleSound();

        sender.sendMessage(ChatColor.GOLD + "=== Creeper Confetti v" + plugin.getDescription().getVersion() + " ===");
        sender.sendMessage(ChatColor.YELLOW + "confettiChance: " + ChatColor.WHITE + cfg.getConfettiChance() + "%");
        sender.sendMessage(ChatColor.YELLOW + "cheerChance: " + ChatColor.WHITE + cfg.getCheerChance() + "%");
        sender.sendMessage(ChatColor.YELLOW + "damagePlayers: " + ChatColor.WHITE + cfg.isDamagePlayers());
        sender.sendMessage(ChatColor.YELLOW + "cheerSound: " + ChatColor.WHITE + cheerSound);
        sender.sendMessage(ChatColor.YELLOW + "twinkleSound: " + ChatColor.WHITE + twinkleSound);
        sender.sendMessage(ChatColor.YELLOW + "detonateDelayTicks: " + ChatColor.WHITE + cfg.getDetonateDelayTicks());
        sender.sendMessage(ChatColor.YELLOW + "disabledWorlds: " + ChatColor.WHITE + worlds);
        sender.sendMessage(ChatColor.YELLOW + "colorCombos: " + ChatColor.WHITE + cfg.getColorCombos().size() + " palettes");
    }

    private void handleSet(CommandSender sender, String label, String[] args) {
        if (!sender.hasPermission("creeperconfetti.set")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to modify Creeper Confetti settings.");
            return;
        }
        if (args.length != 3) {
            sender.sendMessage(ChatColor.YELLOW + "Usage: /" + label + " set <confettiChance|cheerChance|damagePlayers> <value>");
            return;
        }

        String option = args[1];
        String rawValue = args[2];

        if (option.equalsIgnoreCase("confettiChance") || option.equalsIgnoreCase("cheerChance")) {
            String key = option.equalsIgnoreCase("confettiChance") ? "confettiChance" : "cheerChance";
            int parsed;
            try {
                parsed = Integer.parseInt(rawValue);
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.RED + "Value must be an integer between 0 and 100.");
                return;
            }
            if (parsed < 0 || parsed > 100) {
                sender.sendMessage(ChatColor.RED + "Value must be between 0 and 100.");
                return;
            }
            plugin.getConfig().set(key, parsed);
            plugin.saveConfig();
            plugin.reloadPluginConfig();
            sender.sendMessage(ChatColor.GREEN + "Set " + key + " to " + parsed + "%.");
        } else if (option.equalsIgnoreCase("damagePlayers")) {
            if (!rawValue.equalsIgnoreCase("true") && !rawValue.equalsIgnoreCase("false")) {
                sender.sendMessage(ChatColor.RED + "Value must be true or false.");
                return;
            }
            boolean parsed = Boolean.parseBoolean(rawValue);
            plugin.getConfig().set("damagePlayers", parsed);
            plugin.saveConfig();
            plugin.reloadPluginConfig();
            sender.sendMessage(ChatColor.GREEN + "Set damagePlayers to " + parsed + ".");
        } else {
            sender.sendMessage(ChatColor.RED + "Unknown option '" + option + "'. Valid options: confettiChance, cheerChance, damagePlayers.");
        }
    }

    private void sendUsage(CommandSender sender, String label) {
        sender.sendMessage(ChatColor.YELLOW + "Usage: /" + label + " <info|reload|set>");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> subs = new ArrayList<>();
            if (sender.hasPermission("creeperconfetti.info")) {
                subs.add("info");
            }
            if (sender.hasPermission("creeperconfetti.reload")) {
                subs.add("reload");
            }
            if (sender.hasPermission("creeperconfetti.set")) {
                subs.add("set");
            }
            return filterPrefix(subs, args[0]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("set") && sender.hasPermission("creeperconfetti.set")) {
            return filterPrefix(SETTABLE_OPTIONS, args[1]);
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("set") && sender.hasPermission("creeperconfetti.set")) {
            if (args[1].equalsIgnoreCase("damagePlayers")) {
                return filterPrefix(List.of("true", "false"), args[2]);
            }
            if (args[1].equalsIgnoreCase("confettiChance") || args[1].equalsIgnoreCase("cheerChance")) {
                return filterPrefix(List.of("0", "25", "50", "75", "100"), args[2]);
            }
        }

        return Collections.emptyList();
    }

    private static List<String> filterPrefix(List<String> candidates, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String candidate : candidates) {
            if (candidate.toLowerCase(Locale.ROOT).startsWith(lower)) {
                matches.add(candidate);
            }
        }
        return matches;
    }
}
