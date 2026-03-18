package xyz.kowski.maceac;

import xyz.kowski.maceac.check.FallTracker;
import xyz.kowski.maceac.check.DamageListener;
import xyz.kowski.maceac.command.Command;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class MaceACPlugin extends JavaPlugin {
    private FallTracker fallTracker;
    private Alerts alerts;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.fallTracker = new FallTracker(this);
        this.alerts = new Alerts(this);

        getServer().getPluginManager().registerEvents(fallTracker, this);
        getServer().getPluginManager().registerEvents(new DamageListener(this, fallTracker, alerts), this);

        PluginCommand command = getCommand("maceac");
        if (command != null) {
            Command executor = new Command(this, alerts);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }

        getLogger().info("MaceAC enabled.");
    }

    public FallTracker getFallTracker() {
        return fallTracker;
    }

    public Alerts getAlerts() {
        return alerts;
    }
}
