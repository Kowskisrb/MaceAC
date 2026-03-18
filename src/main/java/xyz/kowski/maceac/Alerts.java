package xyz.kowski.maceac;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;


public final class Alerts {
    private final MaceACPlugin plugin;
    private final Set<UUID> disabledAlerts = new HashSet<>();

    public Alerts(MaceACPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean toggle(Player player) {
        UUID uuid = player.getUniqueId();
        if (disabledAlerts.remove(uuid)) {
            return true;
        }
        disabledAlerts.add(uuid);
        return false;
    }

    public boolean hasAlertsEnabled(Player player) {
        return !disabledAlerts.contains(player.getUniqueId());
    }

    public void broadcastFlag(String playerName, String reason, double reportedFall, double trackedFall,
                              double eventDamage, double expectedDamage) {
        String permission = plugin.getConfig().getString("alerts.permission", "maceac.alert");
        String template = plugin.getConfig().getString("alerts.message",
                "&c&l[MaceAC] &f%player% &7flagged &c%reason%&7");

        String message = colorize(template
                .replace("%player%", playerName)
                .replace("%reason%", reason)
                .replace("%reported_fall%", format(reportedFall))
                .replace("%tracked_fall%", format(trackedFall))
                .replace("%event_damage%", format(eventDamage))
                .replace("%expected_damage%", format(expectedDamage)));

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.hasPermission(permission) && hasAlertsEnabled(online)) {
                online.sendMessage(message);
            }
        }

        plugin.getLogger().warning("[MaceAC] " + playerName + " flagged: " + reason
                + " reportedFall=" + format(reportedFall)
                + " trackedFall=" + format(trackedFall)
                + " eventDamage=" + format(eventDamage)
                + " expectedMax=" + format(expectedDamage));
    }

    public void send(CommandSender sender, String message) {
        sender.sendMessage(colorize(message));
    }

    private static String format(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private static String colorize(String input) {
        return ChatColor.translateAlternateColorCodes('&', input);
    }
}
