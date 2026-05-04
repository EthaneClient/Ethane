package dev.dv4dclient.utility.player.movement;

import dev.dv4dclient.utility.interfaces.IMinecraft;
import lombok.Getter;
import lombok.experimental.UtilityClass;

@UtilityClass @Getter
public class PlayerMovementUtils implements IMinecraft {
    //fucking beautiful
    public float direction(float yaw, boolean rad) {
        var input = mc.player.input.playerInput;
        boolean forward = input.forward(), back = input.backward(), left = input.left(), right = input.right();

        if (back) yaw += 180;
        if (left ^ right) {
            float sign = right ? 45 : -45;
            if (back) sign = -sign;
            yaw += (forward || back) ? sign
                    : sign * 2;
        }
        return rad ? (float) Math.toRadians(yaw) : yaw;
    }

    public void strafe(final double speed) {
        final float direction = direction(mc.player.getYaw(), true);

        if (isMoving()) {
            mc.player.setVelocity(-Math.sin(direction) * speed, mc.player.getVelocity().y, Math.cos(direction) * speed);
        } else {
            mc.player.setVelocity(0, mc.player.getVelocity().y, 0);
        }
    }

    public boolean isMoving() {
        return mc.player.input.getMovementInput().y != 0 || mc.player.input.getMovementInput().x != 0;
    }
}
