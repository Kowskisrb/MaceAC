package xyz.kowski.maceac.model;

public final class FallSnapshot {
    private double lastGroundY;
    private long lastGroundAt;
    private double apexY;
    private long apexAt;
    private long lastTeleportAt;
    private long lastVehicleAt;
    private long lastGlideAt;
    private long lastRiptideAt;
    private long lastUpdateAt;

    public double getLastGroundY() {
        return lastGroundY;
    }

    public void setLastGroundY(double lastGroundY) {
        this.lastGroundY = lastGroundY;
    }

    public long getLastGroundAt() {
        return lastGroundAt;
    }

    public void setLastGroundAt(long lastGroundAt) {
        this.lastGroundAt = lastGroundAt;
    }

    public double getApexY() {
        return apexY;
    }

    public void setApexY(double apexY) {
        this.apexY = apexY;
    }

    public long getApexAt() {
        return apexAt;
    }

    public void setApexAt(long apexAt) {
        this.apexAt = apexAt;
    }

    public long getLastTeleportAt() {
        return lastTeleportAt;
    }

    public void setLastTeleportAt(long lastTeleportAt) {
        this.lastTeleportAt = lastTeleportAt;
    }

    public long getLastVehicleAt() {
        return lastVehicleAt;
    }

    public void setLastVehicleAt(long lastVehicleAt) {
        this.lastVehicleAt = lastVehicleAt;
    }

    public long getLastGlideAt() {
        return lastGlideAt;
    }

    public void setLastGlideAt(long lastGlideAt) {
        this.lastGlideAt = lastGlideAt;
    }

    public long getLastRiptideAt() {
        return lastRiptideAt;
    }

    public void setLastRiptideAt(long lastRiptideAt) {
        this.lastRiptideAt = lastRiptideAt;
    }

    public long getLastUpdateAt() {
        return lastUpdateAt;
    }

    public void setLastUpdateAt(long lastUpdateAt) {
        this.lastUpdateAt = lastUpdateAt;
    }
}
