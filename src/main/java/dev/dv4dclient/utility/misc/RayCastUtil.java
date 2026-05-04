package dev.dv4dclient.utility.misc;

import dev.dv4dclient.utility.interfaces.IMinecraft;
import lombok.experimental.UtilityClass;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.function.Predicate;

@UtilityClass
public class RayCastUtil implements IMinecraft {
    public EntityHitResult raycastEntity(final double maxDistance, final float tickDelta, final float yaw, final float pitch, final Predicate<Entity> predicate) {
        return raycastEntity(maxDistance, RayCastUtil.getCameraPosVec(tickDelta, mc.player), yaw, pitch, predicate);
    }

    public EntityHitResult raycastEntity(final double maxDistance, final Vec3d start, final float yaw, final float pitch, final Predicate<Entity> predicate) {
        final Vec3d rotationVector = RayCastUtil.getRotationVector(pitch, yaw);
        final Vec3d end = start.add(rotationVector.x * maxDistance, rotationVector.y * maxDistance, rotationVector.z * maxDistance);

        final Box box = mc.player.getBoundingBox().stretch(rotationVector.multiply(maxDistance)).expand(1, 1, 1);

        return ProjectileUtil.raycast(mc.player, start, end, box, predicate, MathHelper.square(maxDistance));
    }

    public Vec3d getCameraPosVec(final float tickDelta, final Entity entity) {
        final double x = MathHelper.lerp(tickDelta, entity.lastX, entity.getX());
        final double y = MathHelper.lerp(tickDelta, entity.lastY, entity.getY()) + (double) entity.getStandingEyeHeight();
        final double z = MathHelper.lerp(tickDelta, entity.lastZ, entity.getZ());
        return new Vec3d(x, y, z);
    }

    private Vec3d getRotationVector(float pitch, float yaw) {
        float f = pitch * (float) (Math.PI / 180.0);
        float g = -yaw * (float) (Math.PI / 180.0);
        float h = MathHelper.cos(g);
        float i = MathHelper.sin(g);
        float j = MathHelper.cos(f);
        float k = MathHelper.sin(f);
        return new Vec3d(i * j, -k, h * j);
    }
}
