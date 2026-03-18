package xyz.kowski.maceac.command;

import xyz.kowski.maceac.Alerts;
import xyz.kowski.maceac.MaceACPlugin;
import java.util.ArrayList;
import java.util.List;

import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class Command implements CommandExecutor, TabCompleter {
    private final MaceACPlugin plugin;
    private final Alerts alerts;

    public Command(MaceACPlugin plugin, Alerts alerts) {
        this.plugin = plugin;
        this.alerts = alerts;
    }

    @Override
    public boolean onCommand(CommandSender sender, org.bukkit.command.Command command, String label, String[] args) {
        if (args.length == 0) {
            alerts.send(sender, "&e/maceac reload &7- reload config");
            alerts.send(sender, "&e/maceac alerts &7- toggle alerts");
            return true;
        }

        String sub = args[0].toLowerCase();
        if (sub.equals("reload")) {
            plugin.reloadConfig();
            alerts.send(sender, "&c&lMaceAC &fconfig &areloaded");
            return true;
        }

        if (sub.equals("alerts")) {
            if (!(sender instanceof Player player)) {
                alerts.send(sender, "&cOnly players can toggle alerts");
                return true;
            }
            boolean enabled = alerts.toggle(player);
            alerts.send(sender, enabled ? "&a&lMaceAC &falerts &aenabled" : "&c&lMaceAC &falerts &cdisabled.");
            return true;
        }

        alerts.send(sender, "&cUnknown subcommand");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, org.bukkit.command.Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            if ("reload".startsWith(args[0].toLowerCase())) {
                completions.add("reload");
            }
            if ("alerts".startsWith(args[0].toLowerCase())) {
                completions.add("alerts");
            }
        }
        return completions;
    }
}
