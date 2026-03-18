package xyz.kowski.maceac.check;

import xyz.kowski.maceac.Alerts;
import xyz.kowski.maceac.MaceACPlugin;
import xyz.kowski.maceac.model.FallSnapshot;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

public final class DamageListener implements Listener {
    private static final double MACE_BASE_DAMAGE = 5.0D;

    private final MaceACPlugin plugin;
    private final FallTracker fallTracker;
    private final Alerts alerts;

    public DamageListener(MaceACPlugin plugin, FallTracker fallTracker, Alerts alerts) {
        this.plugin = plugin;
        this.fallTracker = fallTracker;
        this.alerts = alerts;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMaceDamage(EntityDamageByEntityEvent event) {
        Entity damager = event.getDamager();
        if (!(damager instanceof Player player)) {
            return;
        }

        if (!plugin.getConfig().getBoolean("enabled", true)) {
            return;
        }

        if (player.hasPermission("maceac.bypass")) {
            return;
        }

        ItemStack mainHand = player.getInventory().getItemInMainHand();
        if (mainHand.getType() != Material.MACE) {
            return;
        }

        FallSnapshot snapshot = fallTracker.getSnapshot(player);
        long now = System.currentTimeMillis();
        if (shouldIgnore(snapshot, now)) {
            return;
        }

        double minSmash = plugin.getConfig().getDouble("checks.minimum-smash-fall-distance", 1.5D);
        double fallTolerance = plugin.getConfig().getDouble("checks.fall-distance-tolerance", 1.35D);
        double damageTolerance = plugin.getConfig().getDouble("checks.damage-tolerance", 1.75D);
        double hardCap = plugin.getConfig().getDouble("checks.hard-cap-damage", 250.0D);

        double minimumCooldownForSmash = plugin.getConfig().getDouble("checks.minimum-cooldown-for-smash", 0.9D);
        double smashDamageBuffer = plugin.getConfig().getDouble("checks.smash-damage-buffer", 1.0D);

        double reportedFall = player.getFallDistance();
        double trackedFall = Math.max(0.0D, snapshot.getApexY() - player.getLocation().getY());
        double attackCooldown = player.getAttackCooldown();
        double eventDamage = event.getDamage();

        double expectedDamage = computeExpectedDamage(mainHand, trackedFall + fallTolerance);
        double nonSmashMaxDamage = MACE_BASE_DAMAGE + smashDamageBuffer;

        boolean reportedLooksLikeSmash = reportedFall >= minSmash;
        boolean trackedLooksLikeSmash = trackedFall >= minSmash;
        boolean damageLooksLikeSmash = eventDamage > nonSmashMaxDamage;

        boolean attemptedSmash = reportedLooksLikeSmash || trackedLooksLikeSmash || damageLooksLikeSmash;

        String reason = null;


        if (attemptedSmash && attackCooldown < minimumCooldownForSmash) {
            reason = "smash during cooldown";
        } else if (reportedLooksLikeSmash && reportedFall > trackedFall + fallTolerance) {
            reason = "spoofed fall distance";
        } else if (eventDamage > expectedDamage + damageTolerance) {
            reason = "impossible mace damage";
        } else if (hardCap > 0.0D && eventDamage > hardCap) {
            reason = "hard cap exceeded";
        }

        if (reason == null) {
            return;
        }

        if (plugin.getConfig().getBoolean("checks.cancel-illegal-hit", true)) {
            event.setCancelled(true);
        }
        if (plugin.getConfig().getBoolean("checks.reset-fall-distance-on-cancel", true)) {
            player.setFallDistance(0.0F);
        }

        alerts.broadcastFlag(player.getName(), reason, reportedFall, trackedFall, eventDamage, expectedDamage);
    }

    private boolean shouldIgnore(FallSnapshot snapshot, long now) {
        long maxTrackingAge = plugin.getConfig().getLong("checks.max-tracking-age-ms", 4000L);
        if (now - snapshot.getLastUpdateAt() > maxTrackingAge) {
            return true;
        }

        if (now - snapshot.getLastTeleportAt() <= plugin.getConfig().getLong("checks.recent-teleport-grace-ms", 2000L)) {
            return true;
        }
        if (now - snapshot.getLastVehicleAt() <= plugin.getConfig().getLong("checks.recent-vehicle-grace-ms", 1500L)) {
            return true;
        }
        if (now - snapshot.getLastGlideAt() <= plugin.getConfig().getLong("checks.recent-glide-grace-ms", 1500L)) {
            return true;
        }
        return now - snapshot.getLastRiptideAt() <= plugin.getConfig().getLong("checks.recent-riptide-grace-ms", 1500L);
    }

    private double computeExpectedDamage(ItemStack mace, double effectiveFallDistance) {
        double smashBonus = computeSmashBonus(effectiveFallDistance);
        int densityLevel = mace.getEnchantmentLevel(Enchantment.DENSITY);
        double densityBonus = effectiveFallDistance * (0.5D * densityLevel);
        return MACE_BASE_DAMAGE + smashBonus + densityBonus;
    }

    private double computeSmashBonus(double fallDistance) {
        if (fallDistance <= 1.5D) {
            return 0.0D;
        }

        double bonus = 0.0D;
        double remaining = fallDistance;

        double firstSegment = Math.min(remaining, 3.0D);
        bonus += firstSegment * 4.0D;
        remaining -= firstSegment;

        if (remaining > 0.0D) {
            double secondSegment = Math.min(remaining, 5.0D);
            bonus += secondSegment * 2.0D;
            remaining -= secondSegment;
        }

        if (remaining > 0.0D) {
            bonus += remaining;
        }

        return bonus;
    }
}