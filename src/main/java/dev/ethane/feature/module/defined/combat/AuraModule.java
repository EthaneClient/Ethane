package dev.ethane.feature.module.defined.combat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.helper.impl.player.rotation.RotationHelper;
import dev.ethane.feature.helper.impl.player.rotation.model.IRotationModel;
import dev.ethane.feature.helper.impl.player.rotation.model.impl.AdaptiveRotationModel;
import dev.ethane.feature.helper.impl.player.rotation.model.impl.AdvancedRotationModel;
import dev.ethane.feature.helper.impl.player.rotation.model.impl.LinearRotationModel;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.EnumProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.utils.injection.LocalPlayerExtension;
import dev.ethane.utils.math.MathUtil;
import dev.ethane.utils.misc.Stopwatch;
import lombok.Generated;
import net.minecraft.class_1268;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2560;
import net.minecraft.class_2879;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_5134;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public class AuraModule extends Module {
   private final Property<Boolean> hitSelect = new BooleanProperty("Hit select", false);
   private final Property<Boolean> perfectCriticals = new BooleanProperty("Perfect criticals", false).hideIf(() -> !this.hitSelect.getValue());
   private final Property<AuraModule.Rotations> rotationsProperty = new EnumProperty<>("Rotations", AuraModule.Rotations.ADAPTIVE);
   private final Property<AuraModule.Mode> modeProperty = new EnumProperty<>("Mode", AuraModule.Mode.SINGLE);
   private final Property<AuraModule.ClickingMode> clickingModeProperty = new EnumProperty<>("Clicking mode", AuraModule.ClickingMode.NORMAL)
      .hideIf(this.hitSelect::getValue);
   private final Property<Double> gravity = new NumberProperty("Gravity", 9.0, 1.0, 20.0, 0.5)
      .hideIf(() -> this.rotationsProperty.getValue() != AuraModule.Rotations.ADVANCED);
   private final Property<Double> wind = new NumberProperty("Wind", 3.0, 1.0, 10.0, 0.5)
      .hideIf(() -> this.rotationsProperty.getValue() != AuraModule.Rotations.ADVANCED);
   private final Property<Double> yawInfluenceOnPitch = new NumberProperty("Yaw Influence %", 14.0, 0.0, 100.0, 1.0)
      .hideIf(() -> this.rotationsProperty.getValue() != AuraModule.Rotations.ADVANCED);
   private final Property<Double> yawInfluenceCap = new NumberProperty("Yaw Influence Cap", 50.0, 0.0, 180.0, 1.0)
      .hideIf(() -> this.rotationsProperty.getValue() != AuraModule.Rotations.ADVANCED);
   private final Property<Double> pitchInfluenceOnYaw = new NumberProperty("Pitch Influence %", 15.0, 0.0, 100.0, 1.0)
      .hideIf(() -> this.rotationsProperty.getValue() != AuraModule.Rotations.ADVANCED);
   private final Property<Double> pitchInfluenceCap = new NumberProperty("Pitch Influence Cap", 30.0, 0.0, 180.0, 1.0)
      .hideIf(() -> this.rotationsProperty.getValue() != AuraModule.Rotations.ADVANCED);
   private final AdvancedRotationModel advancedRotationModel = new AdvancedRotationModel();
   private final List<Integer> recentlyAimedParts = new ArrayList<>();
   private float historyHitboxExclusionRadius = 0.0F;
   private int targetTicks = 0;
   private final Property<Double> minCps = new NumberProperty("Min CPS", 8.0, 1.0, 20.0, 0.5).hideIf(this.hitSelect::getValue);
   private final Property<Double> maxCps = new NumberProperty("Max CPS", 12.0, 1.0, 20.0, 0.5).hideIf(this.hitSelect::getValue);
   private final Property<Double> reach = new NumberProperty("Reach", 4.5, 3.0, 6.0, 0.1);
   private final Property<Boolean> dynamicReach = new BooleanProperty("Dynamic reach", false);
   private final Property<Double> hurtReach = new NumberProperty("Hurt reach", 4.5, 3.0, 6.0, 0.1).hideIf(() -> !this.dynamicReach.getValue());
   private final Property<AuraModule.HitSelectMode> hitSelectModeProperty = new EnumProperty<>("Hit select mode", AuraModule.HitSelectMode.ALWAYS)
      .hideIf(() -> !this.hitSelect.getValue());
   private final Property<Boolean> swingProperty = new BooleanProperty("Swing", true);
   private final Property<Boolean> lockView = new BooleanProperty("Lock view", false);
   private final Property<Boolean> rayCastProperty = new BooleanProperty("Ray cast", true);
   private class_1309 target;
   private final Stopwatch stopwatch = new Stopwatch();
   private int butterflyClicks;
   private long nextClickDelay = -1L;

   public AuraModule() {
      super("Aura", "Attacks nearby players.", ModuleCategory.COMBAT);
      this.addProperties(
         new Property[]{
            this.hitSelectModeProperty,
            this.rotationsProperty,
            this.clickingModeProperty,
            this.minCps,
            this.maxCps,
            this.modeProperty,
            this.reach,
            this.dynamicReach,
            this.hurtReach,
            this.gravity,
            this.wind,
            this.yawInfluenceOnPitch,
            this.yawInfluenceCap,
            this.pitchInfluenceOnYaw,
            this.pitchInfluenceCap,
            this.hitSelect,
            this.perfectCriticals,
            this.swingProperty,
            this.lockView,
            this.rayCastProperty
         }
      );
   }

   @Override
   public void onDisable() {
      RotationHelper.getClientHandler().setDisabled(false);
      super.onDisable();
   }

   @Override
   public String getSuffix() {
      return this.modeProperty.getValue().toString();
   }

   @Subscribe
   private void onTick(PreGameTickEvent event) {
      if (this.mc.field_1724 != null) {
         RotationHelper.getClientHandler().setDisabled(this.lockView.getValue());
         List<class_1309> targets = this.getTargets();
         if (targets.isEmpty()) {
            this.target = null;
            this.targetTicks = 0;
         } else {
            class_1309 newTarget = targets.getFirst();
            if (this.rotationsProperty.getValue() != AuraModule.Rotations.ADVANCED) {
               this.targetTicks = 0;
               this.recentlyAimedParts.clear();
               this.historyHitboxExclusionRadius = 0.0F;
            }

            if (this.target != newTarget && this.rotationsProperty.getValue() == AuraModule.Rotations.ADVANCED) {
               this.targetTicks = 0;
               this.recentlyAimedParts.clear();
               this.advancedRotationModel.reset();
            }

            this.target = newTarget;
            if (this.target != null) {
               this.targetTicks++;
            }

            if (this.rotationsProperty.getValue() == AuraModule.Rotations.ADVANCED && this.targetTicks <= 1) {
               this.historyHitboxExclusionRadius = MathUtil.getBiasedRandomFloat(0.03F, 0.135F, 0.6F);
            } else if (this.rotationsProperty.getValue() != AuraModule.Rotations.ADVANCED) {
               this.historyHitboxExclusionRadius = 0.0F;
            }

            if (this.rotationsProperty.getValue() != AuraModule.Rotations.NONE) {
               class_238 boundingBox = this.target.method_5829();
               class_243 bestAimPoint = MathUtil.getBestAimPointSmart(
                  boundingBox,
                  this.target,
                  this.rotationsProperty.getValue() == AuraModule.Rotations.ADVANCED ? this.recentlyAimedParts : Collections.emptyList(),
                  2.0
               );
               if (this.historyHitboxExclusionRadius > 0.0F) {
                  double randomTheta = ThreadLocalRandom.current().nextDouble(0.0, Math.PI * 2);
                  bestAimPoint = bestAimPoint.method_1031(
                     Math.cos(randomTheta) * this.historyHitboxExclusionRadius,
                     (ThreadLocalRandom.current().nextDouble() - 0.5) * this.historyHitboxExclusionRadius,
                     Math.sin(randomTheta) * this.historyHitboxExclusionRadius
                  );
               }

               if (this.rotationsProperty.getValue() == AuraModule.Rotations.ADVANCED) {
                  int gridIdx = MathUtil.getGridIndex(bestAimPoint, boundingBox);
                  if (gridIdx != -1 && !this.recentlyAimedParts.contains(gridIdx)) {
                     this.recentlyAimedParts.add(gridIdx);
                     if (this.recentlyAimedParts.size() > 8) {
                        this.recentlyAimedParts.remove(0);
                     }
                  }
               }

               class_241 rotation = MathUtil.getRotations(this.mc.field_1724.method_33571(), bestAimPoint);
               if (this.rotationsProperty.getValue() == AuraModule.Rotations.ADVANCED) {
                  this.advancedRotationModel.setGravity(this.gravity.getValue());
                  this.advancedRotationModel.setWind(this.wind.getValue());
                  this.advancedRotationModel.setRandomStrength(1.25);
                  this.advancedRotationModel.setStartSmoothingTicks(3);
                  this.advancedRotationModel.setCorrelationStrength(1.0);
                  this.advancedRotationModel.setYawInfluenceOnPitch(this.yawInfluenceOnPitch.getValue());
                  this.advancedRotationModel.setYawInfluenceCap(this.yawInfluenceCap.getValue());
                  this.advancedRotationModel.setPitchInfluenceOnYaw(this.pitchInfluenceOnYaw.getValue());
                  this.advancedRotationModel.setPitchInfluenceCap(this.pitchInfluenceCap.getValue());
                  this.advancedRotationModel.setAccelerationHistorySize(10);
                  this.advancedRotationModel.setAccelerationInfluence(30.0);
                  RotationHelper.getHandler().rotate(rotation, this.advancedRotationModel);
               } else {
                  RotationHelper.getHandler()
                     .rotate(
                        rotation,
                        (IRotationModel)(this.rotationsProperty.getValue() == AuraModule.Rotations.ADAPTIVE
                           ? new AdaptiveRotationModel()
                           : new LinearRotationModel())
                     );
               }
            }

            assert this.mc.field_1761 != null;

            if (!this.hitSelect.getValue()) {
               if (this.stopwatch.elapsed(this.getClickDelay()) && this.isFacingTarget(this.target)) {
                  this.mc.field_1761.method_2918(this.mc.field_1724, this.target);
                  this.swing(true);
                  this.nextClickDelay = -1L;
                  this.stopwatch.reset();
               }
            } else {
               float attackCooldown = this.mc.field_1724.method_7261(0.5F);
               float attackDamage = (float)this.mc.field_1724.method_45325(class_5134.field_23721);
               float dmg = attackDamage * (0.2F + attackCooldown * attackCooldown * 0.8F);
               boolean ready = dmg >= 0.985F;
               if (ready && this.perfectCriticals.getValue() && !this.delayForCrit()) {
                  ready = false;
               }

               if (this.hitSelectModeProperty.getValue() == AuraModule.HitSelectMode.ALWAYS) {
                  if (ready && this.isFacingTarget(this.target)) {
                     this.mc.field_1761.method_2918(this.mc.field_1724, this.target);
                     this.swing(true);
                  }
               } else if (this.hitSelectModeProperty.getValue() == AuraModule.HitSelectMode.SERVER) {
                  if (ready && this.isFacingTarget(this.target)) {
                     this.mc.field_1761.method_2918(this.mc.field_1724, this.target);
                     this.swing(true);
                  } else if (!ready) {
                     this.swing(false);
                  }
               }
            }
         }
      }
   }

   private long getClickDelay() {
      if (this.nextClickDelay != -1L) {
         return this.nextClickDelay;
      } else {
         double min = this.minCps.getValue();
         double max = this.maxCps.getValue();
         double meanCps = (min + max) / 2.0;
         double stdDevCps = (max - min) / 4.0;
         double cps = ThreadLocalRandom.current().nextGaussian() * stdDevCps + meanCps;
         cps = Math.clamp(cps, min, max);
         long delay = (long)(1000.0 / cps);
         if (this.clickingModeProperty.getValue() == AuraModule.ClickingMode.BUTTERFLY) {
            if (this.butterflyClicks > 0) {
               delay = ThreadLocalRandom.current().nextLong(5L, 40L);
               this.butterflyClicks--;
            } else {
               delay = (long)(1000.0 / (cps * 0.5));
               if (ThreadLocalRandom.current().nextDouble() < 0.8) {
                  this.butterflyClicks = 1;
               }
            }
         } else {
            delay += (long)(ThreadLocalRandom.current().nextGaussian() * 15.0);
         }

         return this.nextClickDelay = Math.max(0L, delay);
      }
   }

   private boolean isFacingTarget(class_1309 target) {
      if (!this.rayCastProperty.getValue()) {
         return true;
      } else {
         class_243 eyePos = this.mc.field_1724.method_33571();
         class_243 viewVec = this.mc.field_1724.method_5828(1.0F);
         double currentReach = this.reach.getValue();
         if (this.dynamicReach.getValue() && this.mc.field_1724.field_6235 != 0) {
            currentReach = this.hurtReach.getValue();
         }

         class_243 endPos = eyePos.method_1019(viewVec.method_1021(currentReach));
         Optional<class_243> entityHit = target.method_5829().method_992(eyePos, endPos);
         if (entityHit.isEmpty()) {
            return false;
         } else {
            class_3965 blockHit = this.mc
               .field_1687
               .method_17742(new class_3959(eyePos, endPos, class_3960.field_17558, class_242.field_1348, this.mc.field_1724));
            return blockHit.method_17783() != class_240.field_1333 ? blockHit.method_17784().method_1025(eyePos) > entityHit.get().method_1025(eyePos) : true;
         }
      }
   }

   private boolean delayForCrit() {
      boolean[] conditions = new boolean[]{
         this.mc.field_1724.method_5771(),
         this.mc.field_1724.method_5799(),
         this.mc.field_1724.method_5782(),
         this.mc.field_1687.method_8320(this.mc.field_1724.method_23314()).method_26204() instanceof class_2560,
         this.mc.field_1724.method_6059(class_1294.field_5902),
         this.mc.field_1724.method_6059(class_1294.field_5919),
         this.mc.field_1724.method_6059(class_1294.field_5906),
         this.mc.field_1724.method_6101(),
         this.mc.field_1724.method_5740(),
         this.mc.field_1724.method_5765(),
         this.mc.field_1724.method_31549().field_7479,
         this.mc.field_1724.method_24828()
      };
      boolean canCrit = true;

      for (boolean condition : conditions) {
         if (condition) {
            canCrit = false;
            break;
         }
      }

      if (!canCrit) {
         return true;
      } else {
         return this.mc.field_1724.field_6017 > 1.0 && this.mc.field_1724.field_6017 < 1.14
            ? false
            : !this.mc.field_1724.method_24828() && this.mc.field_1724.field_6017 > 0.25;
      }
   }

   private void swing(boolean packet) {
      assert this.mc.field_1724 != null;

      if (packet) {
         if (this.swingProperty.getValue()) {
            this.mc.field_1724.method_6104(class_1268.field_5808);
         } else {
            this.mc.method_1562().method_48296().method_10743(new class_2879(class_1268.field_5808));
         }
      } else {
         ((LocalPlayerExtension)this.mc.field_1724).ethane$swingClient(class_1268.field_5808);
      }
   }

   private List<class_1309> getTargets() {
      List<class_1309> targets = new ArrayList<>();

      assert this.mc.field_1687 != null;

      for (class_1297 entity : this.mc.field_1687.method_18112()) {
         if (entity instanceof class_1657 player && entity.method_5805()) {
            assert this.mc.field_1724 != null;

            double reach = this.mc.field_1724.field_6235 == 0 ? this.reach.getValue() : this.hurtReach.getValue();
            if (!this.dynamicReach.getValue()) {
               reach = this.reach.getValue();
            }

            if (!(MathUtil.distance(entity, this.mc.field_1724) > reach)
               && entity.field_6012 >= 5
               && !(entity.method_5829().method_995() <= 0.075)
               && this.mc.field_1724 != entity) {
               targets.add(player);
            }
         }
      }

      targets.sort(Comparator.comparingDouble(entityx -> MathUtil.distance(entityx, this.mc.field_1724)));
      return targets;
   }

   private static enum ClickingMode {
      NORMAL("Normal"),
      BUTTERFLY("Butterfly");

      private final String name;

      @Override
      public String toString() {
         return this.name;
      }

      @Generated
      private ClickingMode(final String name) {
         this.name = name;
      }
   }

   private static enum HitSelectMode {
      ALWAYS("Always"),
      SERVER("Server");

      private final String name;

      @Override
      public String toString() {
         return this.name;
      }

      @Generated
      private HitSelectMode(final String name) {
         this.name = name;
      }
   }

   private static enum Mode {
      SINGLE("Single");

      private final String name;

      @Override
      public String toString() {
         return this.name;
      }

      @Generated
      private Mode(final String name) {
         this.name = name;
      }
   }

   private static enum Rotations {
      NONE("None"),
      LINEAR("Linear"),
      ADAPTIVE("Adaptive"),
      ADVANCED("Advanced");

      private final String name;

      @Override
      public String toString() {
         return this.name;
      }

      @Generated
      private Rotations(final String name) {
         this.name = name;
      }
   }
}
