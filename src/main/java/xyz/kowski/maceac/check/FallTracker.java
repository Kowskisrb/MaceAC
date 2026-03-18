package xyz.kowski.maceac.check;

import xyz.kowski.maceac.MaceACPlugin;
import xyz.kowski.maceac.model.FallSnapshot;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRiptideEvent;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;

public final class FallTracker implements Listener {
    private final MaceACPlugin plugin;
    private final Map<UUID, FallSnapshot> snapshots = new ConcurrentHashMap<>();

    public FallTracker(MaceACPlugin plugin) {
        this.plugin = plugin;
    }

    public FallSnapshot getSnapshot(Player player) {
        return snapshots.computeIfAbsent(player.getUniqueId(), uuid -> createSnapshot(player));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        snapshots.put(event.getPlayer().getUniqueId(), createSnapshot(event.getPlayer()));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        snapshots.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() == null) {
            return;
        }
        if (event.getFrom().getX() == event.getTo().getX()
                && event.getFrom().getY() == event.getTo().getY()
                && event.getFrom().getZ() == event.getTo().getZ()) {
            return;
        }

        Player player = event.getPlayer();
        FallSnapshot snapshot = getSnapshot(player);
        long now = System.currentTimeMillis();
        snapshot.setLastUpdateAt(now);

        double currentY = event.getTo().getY();
        if (player.isOnGround()) {
            snapshot.setLastGroundY(currentY);
            snapshot.setLastGroundAt(now);
            snapshot.setApexY(currentY);
            snapshot.setApexAt(now);
            return;
        }

        if (currentY > snapshot.getApexY()) {
            snapshot.setApexY(currentY);
            snapshot.setApexAt(now);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        FallSnapshot snapshot = getSnapshot(event.getPlayer());
        long now = System.currentTimeMillis();
        double toY = event.getTo() != null ? event.getTo().getY() : event.getPlayer().getLocation().getY();
        snapshot.setLastTeleportAt(now);
        snapshot.setLastUpdateAt(now);
        snapshot.setLastGroundY(toY);
        snapshot.setLastGroundAt(now);
        snapshot.setApexY(toY);
        snapshot.setApexAt(now);
    }

    @EventHandler(ignoreCancelled = true)
    public void onGlide(EntityToggleGlideEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (!event.isGliding()) {
            return;
        }

        FallSnapshot snapshot = getSnapshot(player);
        long now = System.currentTimeMillis();
        snapshot.setLastGlideAt(now);
        snapshot.setLastUpdateAt(now);
    }

    @EventHandler(ignoreCancelled = true)
    public void onRiptide(PlayerRiptideEvent event) {
        FallSnapshot snapshot = getSnapshot(event.getPlayer());
        long now = System.currentTimeMillis();
        snapshot.setLastRiptideAt(now);
        snapshot.setLastUpdateAt(now);
    }

    @EventHandler(ignoreCancelled = true)
    public void onVehicleEnter(VehicleEnterEvent event) {
        if (!(event.getEntered() instanceof Player player)) {
            return;
        }
        FallSnapshot snapshot = getSnapshot(player);
        long now = System.currentTimeMillis();
        snapshot.setLastVehicleAt(now);
        snapshot.setLastUpdateAt(now);
    }

    @EventHandler(ignoreCancelled = true)
    public void onVehicleExit(VehicleExitEvent event) {
        if (!(event.getExited() instanceof Player player)) {
            return;
        }
        FallSnapshot snapshot = getSnapshot(player);
        long now = System.currentTimeMillis();
        snapshot.setLastVehicleAt(now);
        snapshot.setLastUpdateAt(now);
    }

    private FallSnapshot createSnapshot(Player player) {
        long now = System.currentTimeMillis();
        double y = player.getLocation().getY();
        FallSnapshot snapshot = new FallSnapshot();
        snapshot.setLastGroundY(y);
        snapshot.setLastGroundAt(now);
        snapshot.setApexY(y);
        snapshot.setApexAt(now);
        snapshot.setLastUpdateAt(now);
        return snapshot;
    }
}
