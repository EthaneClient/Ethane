package dev.ethane.feature.module.defined.combat;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.defined.render.Render3DEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.helper.impl.player.rotation.RotationHelper;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import dev.ethane.feature.module.property.impl.ColorProperty;
import dev.ethane.utils.math.MathUtil;
import dev.ethane.utils.render.Render3DUtil;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_7923; // Registries
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_408;
import net.minecraft.class_4587;
import dev.ethane.mixin.accessor.CameraAccessor;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class KillAuraModule extends Module {

    // Range
    private final Property<Double> rotationRange  = new NumberProperty("Rotation Range", 5.0, 1.0, 8.0, 0.1);
    private final Property<Double> attackRange     = new NumberProperty("Attack Range",   3.1, 1.0, 6.0, 0.1);
    private final Property<Double> fov             = new NumberProperty("FOV",          180.0, 1.0, 180.0, 1.0);

    // Targeting
    private final Property<Boolean>       throughWalls  = new BooleanProperty("Through Walls", false);
    private final Property<Mode>          targetMode    = new ModeProperty<>("Target Mode", this, Mode.SINGLE);
    private final Property<Sorting>       targetSorting = new ModeProperty<>("Sorting",     this, Sorting.HEALTH);

    // Rotations
    private final Property<RotationMode> rotationMode       = new ModeProperty<>("Rotation Mode", this, RotationMode.SMOOTH);
    private final Property<Double>       smoothSpeed         = new NumberProperty("Smooth Speed",  8.0, 1.0, 50.0, 1.0);
    private final Property<Boolean>      clientSideRotation  = new BooleanProperty("Client Side",  true);
    private final Property<Boolean>      jitterPitch         = new BooleanProperty("Jitter Pitch", true);

    // Attacking
    private final Property<Double>  minCPS      = new NumberProperty("Min CPS",      8.0,  1.0, 20.0, 1.0);
    private final Property<Double>  maxCPS      = new NumberProperty("Max CPS",      12.0, 1.0, 20.0, 1.0);
    private final Property<Boolean> swingMisses = new BooleanProperty("Swing Misses", true);
    private final Property<Boolean> swordOnly   = new BooleanProperty("Swords Only",  false);
    private final Property<Boolean> noGUI       = new BooleanProperty("No GUI",       true);

    // Visuals
    private final Property<Boolean> showTarget = new BooleanProperty("Show Target", true);
    private final Property<Boolean> utahShape  = new BooleanProperty("Utah Shape",  true).hideIf(() -> !showTarget.getValue());
    private final Property<Color>   utahColor  = new ColorProperty("Utah Color",   new Color(220, 20, 60, 255)).hideIf(() -> !utahShape.getValue());

    private class_1309 target         = null;
    private long        lastAttackTime = 0;
    private long        nextAttackDelay = 0;
    private int         switchIndex    = 0;

    public KillAuraModule() {
        super("KillAura", "Now I Am Become Death, the Destroyer of Worlds.", ModuleCategory.COMBAT);
        this.addProperties(
                this.rotationRange, this.attackRange, this.fov,
                this.throughWalls, this.targetMode, this.targetSorting,
                this.rotationMode, this.smoothSpeed, this.clientSideRotation, this.jitterPitch,
                this.minCPS, this.maxCPS, this.swingMisses, this.swordOnly, this.noGUI,
                this.showTarget, this.utahShape, this.utahColor
        );
    }

    @Subscribe
    private void onTick(PreGameTickEvent event) {
        if (mc.field_1724 == null || mc.field_1687 == null) return;
        if (noGUI.getValue() && mc.field_1755 != null) return;
        if (swordOnly.getValue()) {
            String itemId = class_7923.field_41178.method_10221(mc.field_1724.method_6047().method_7909()).toString();
            if (!itemId.contains("sword")) return;
        }

        this.target = findTarget();

        if (this.target != null) {
            rotate(this.target);
            if (shouldAttack()) {
                attack(this.target);
            }
        } else if (swingMisses.getValue() && mc.field_1690.field_1886.method_1434()) {
            mc.field_1724.method_6104(class_1268.field_5808);
        }
    }

    private void rotate(class_1309 target) {
        class_243 aimPoint = MathUtil.getBestAimPointSmart(target.method_5829(), target);

        if (jitterPitch.getValue()) {
            aimPoint = aimPoint.method_1031(0, (Math.random() - 0.5) * 0.1, 0);
        }

        class_241 rotations = MathUtil.getRotations(mc.field_1724.method_33571(), aimPoint);

        float targetYaw   = rotations.field_1343;
        float targetPitch = rotations.field_1342;

        float yaw;
        float pitch;

        switch (rotationMode.getValue()) {
            case SMOOTH -> {
                float currentYaw   = RotationHelper.getClientHandler().getYawOr(mc.field_1724.method_36454());
                float currentPitch = RotationHelper.getClientHandler().getPitchOr(mc.field_1724.method_36455());
                float speed        = smoothSpeed.getValue().floatValue();
                yaw   = currentYaw   + (float) class_3532.method_15350(class_3532.method_15386(targetYaw   - currentYaw),   -speed, speed);
                pitch = currentPitch + (float) class_3532.method_15350(targetPitch - currentPitch, -speed, speed);
            }
            case SNAP, SIMPLE -> {
                yaw   = targetYaw;
                pitch = targetPitch;
            }
            case NONE -> {
                yaw   = mc.field_1724.method_36454();
                pitch = mc.field_1724.method_36455();
            }
            default -> {
                yaw   = targetYaw;
                pitch = targetPitch;
            }
        }

        pitch = (float) class_3532.method_15350(pitch, -90.0f, 90.0f);

        RotationHelper.getClientHandler().setRotation(new class_241(yaw, pitch));

        if (clientSideRotation.getValue()) {
            mc.field_1724.method_36456(yaw);
            mc.field_1724.method_36457(pitch);
        }
    }

    private class_1309 findTarget() {
        List<class_1309> targets = new ArrayList<>();

        for (class_1297 entity : mc.field_1687.method_18112()) {
            if (!(entity instanceof class_1309 living)) continue;
            if (entity == mc.field_1724) continue;
            if (living.method_29504()) continue;                                          
            if (living.method_6032() <= 0) continue;                                     
            if ((double) mc.field_1724.method_5739(living) > rotationRange.getValue()) continue; 
            if (!throughWalls.getValue() && !mc.field_1724.method_6057(living)) continue; 
            if (!isInFOV(living)) continue;
            targets.add(living);
        }

        if (targets.isEmpty()) return null;

        sortTargets(targets);

        switch (targetMode.getValue()) {
            case SWITCH -> {
                if (switchIndex >= targets.size()) switchIndex = 0;
                return targets.get(switchIndex);
            }
            case SINGLE -> {
                if (target != null && targets.contains(target)) return target;
                return targets.get(0);
            }
            default -> { return targets.get(0); } 
        }
    }

    private boolean isInFOV(class_1309 entity) {
        if (fov.getValue() >= 180.0) return true;
        class_241 rotations = MathUtil.getRotations(mc.field_1724.method_33571(), entity.method_33571());
        float yawDiff = Math.abs(class_3532.method_15386(mc.field_1724.method_36454() - rotations.field_1343));
        return yawDiff <= fov.getValue();
    }

    private void sortTargets(List<class_1309> targets) {
        switch (targetSorting.getValue()) {
            case HEALTH    -> targets.sort(Comparator.comparingDouble(class_1309::method_6032));
            case DISTANCE  -> targets.sort(Comparator.comparingDouble(e -> mc.field_1724.method_5739(e)));
            case HURT_TIME -> targets.sort(Comparator.comparingInt(e -> e.field_6008));
        }
    }

    private boolean shouldAttack() {
        if (target == null) return false;
        if ((double) mc.field_1724.method_5739(target) > attackRange.getValue()) return false;
        long now = System.currentTimeMillis();
        return now - lastAttackTime >= nextAttackDelay;
    }

    private void attack(class_1309 target) {
        mc.field_1761.method_2918(mc.field_1724, target);
        mc.field_1724.method_6104(class_1268.field_5808);

        lastAttackTime = System.currentTimeMillis();
        double cps = minCPS.getValue() + Math.random() * (maxCPS.getValue() - minCPS.getValue());
        nextAttackDelay = (long) (1000.0 / cps);

        if (targetMode.getValue() == Mode.SWITCH) {
            switchIndex++;
        }
    }

    @Subscribe
    private void onRender3D(Render3DEvent event) {
        if (!showTarget.getValue() || target == null) return;

        class_4587 matrices = event.getPoseStack();
        class_243 cameraPos = ((CameraAccessor) mc.field_1773.method_19418()).getPos();

        double x = target.method_23317() - cameraPos.field_1352;
        double y = target.method_23318() - cameraPos.field_1351 + 0.05;
        double z = target.method_23321() - cameraPos.field_1350;

        if (utahShape.getValue()) {
            renderUtah(matrices, x, y, z);
        } else {
            renderCircle(matrices, x, y, z);
        }
    }

    private void renderCircle(class_4587 matrices, double x, double y, double z) {
        double radius   = 0.5;
        int    segments = 36;
        for (int i = 0; i < segments; i++) {
            double a1 = (i       * 2 * Math.PI) / segments;
            double a2 = ((i + 1) * 2 * Math.PI) / segments;
            Render3DUtil.drawLine(matrices,
                    x + Math.cos(a1) * radius, y, z + Math.sin(a1) * radius,
                    x + Math.cos(a2) * radius, y, z + Math.sin(a2) * radius,
                    Color.WHITE);
        }
    }

    private void renderUtah(class_4587 matrices, double x, double y, double z) {
        double rotationAngle = (System.currentTimeMillis() * 2.0 * 0.001 * 360) % 360;
        double size = 0.4;
        
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glRotated(-90, 1, 0, 0);
        GL11.glRotated(rotationAngle, 0, 0, 1);
        
        Color c = utahColor.getValue();
        GL11.glColor4f(c.getRed()/255f, c.getGreen()/255f, c.getBlue()/255f, c.getAlpha()/255f);
        GL11.glLineWidth(2.0f);
        GL11.glBegin(GL11.GL_LINE_STRIP);
        
        double[][] points = {
            {-0.5 * size, -0.75 * size},
            { 0.35 * size, -0.75 * size},
            { 0.35 * size, -0.45 * size},
            { 0.5 * size, -0.45 * size},
            { 0.5 * size,  0.75 * size},
            {-0.5 * size,  0.75 * size},
            {-0.5 * size, -0.75 * size}
        };

        for (double[] point : points) {
            GL11.glVertex3d(point[0], point[1], 0);
        }
        
        GL11.glEnd();
        GL11.glPopMatrix();
    }

    @Override
    protected void onEnable() {
        target      = null;
        switchIndex = 0;
        super.onEnable();
    }

    @Override
    protected void onDisable() {
        target = null;
        RotationHelper.getClientHandler().setRotation(null);
        super.onDisable();
    }

    public enum Mode        { SINGLE, SWITCH, BEST }
    public enum Sorting     { HEALTH, DISTANCE, HURT_TIME }
    public enum RotationMode { SIMPLE, SMOOTH, SNAP, NONE }
}