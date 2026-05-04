package dev.dv4dclient.utility.animation;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.MinecraftClient;

/**
 * Smoothly interpolates between two positions (x, y) over time.
 * Designed for UI animations such as arraylist slide or HUD movement.
 */
@Getter
@Setter
public final class Translate {

    private double x, y;

    public Translate(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void animate(double targetX, double targetY, double speed) {
        final double factor = speed * getDeltaTime();
        this.x = approach(x, targetX, factor);
        this.y = approach(y, targetY, factor);
    }

    private double approach(double current, double target, double factor) {
        final double diff = target - current;
        return Math.abs(diff) < 0.001 ? target : current + diff * Math.min(1.0, factor);
    }

    private double getDeltaTime() {
        final int fps = MinecraftClient.getInstance().getCurrentFps();
        return 60.0 / Math.max(fps, 1);
    }

    public void reset(double x, double y) {
        this.x = x;
        this.y = y;
    }
}
