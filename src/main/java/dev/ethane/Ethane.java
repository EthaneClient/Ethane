package dev.ethane;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import dev.aether.MgfxRenderer;
import dev.ethane.feature.binding.repository.BindRepository;
import dev.ethane.feature.command.defined.ConfigCommand;
import dev.ethane.feature.command.defined.module.BindCommand;
import dev.ethane.feature.command.defined.module.HideCommand;
import dev.ethane.feature.command.defined.module.ToggleCommand;
import dev.ethane.feature.command.repository.CommandRepository;
import dev.ethane.feature.config.ConfigRepository;
import dev.ethane.feature.drag.DraggableRepository;
import dev.ethane.feature.helper.impl.ServerObserver;
import dev.ethane.feature.helper.impl.notification.NotificationHelper;
import dev.ethane.feature.helper.impl.player.timer.TimerHelper;
import dev.ethane.feature.module.defined.combat.AuraModule;
import dev.ethane.feature.module.defined.combat.AutoShieldBreakModule;
import dev.ethane.feature.module.defined.combat.SuperKnockbackModule;
import dev.ethane.feature.module.defined.combat.criticals.CriticalsModule;
import dev.ethane.feature.module.defined.combat.velocity.VelocityModule;
import dev.ethane.feature.module.defined.movement.ScaffoldModule;
import dev.ethane.feature.module.defined.movement.FastStopModule;
import dev.ethane.feature.module.defined.movement.MovementFixModule;
import dev.ethane.feature.module.defined.movement.KeepSprintModule;
import dev.ethane.feature.module.defined.movement.NoJumpDelayModule;
import dev.ethane.feature.module.defined.movement.SprintModule;
import dev.ethane.feature.module.defined.movement.flight.FlightModule;
import dev.ethane.feature.module.defined.movement.noSlow.NoSlowModule;
import dev.ethane.feature.module.defined.movement.noWeb.NoWebModule;
import dev.ethane.feature.module.defined.movement.speed.SpeedModule;
import dev.ethane.feature.module.defined.other.AntiCheatSnifferModule;
import dev.ethane.feature.module.defined.other.CrystalOptimizerModule;
import dev.ethane.feature.module.defined.combat.ReachModule;
import dev.ethane.feature.module.defined.other.disabler.DisablerModule;
import dev.ethane.feature.module.defined.player.AntiFireballModule;
import dev.ethane.feature.module.defined.player.BedNukerModule;
import dev.ethane.feature.module.defined.player.BlinkModule;
import dev.ethane.feature.module.defined.player.ChestStealerModule;
import dev.ethane.feature.module.defined.player.InventoryManagerModule;
import dev.ethane.feature.module.defined.player.NoFallModule;
import dev.ethane.feature.module.defined.render.AnimationsModule;
import dev.ethane.feature.module.defined.render.TargetHUDModule;
import dev.ethane.feature.module.defined.player.BedNukerModule;
import dev.ethane.feature.module.defined.combat.KillAuraModule;
import dev.ethane.feature.module.defined.combat.WTapModule;
import dev.ethane.feature.module.defined.movement.AntiWebModule;
import dev.ethane.feature.module.defined.movement.InventoryMoveModule;
import dev.ethane.feature.module.defined.player.AutoGGModule;
import dev.ethane.feature.module.defined.render.BedESPModule;
import dev.ethane.feature.module.defined.render.TrailModule;
import dev.ethane.feature.module.defined.render.XrayModule;
import dev.ethane.feature.module.defined.render.FullbrightModule;
import dev.ethane.feature.module.defined.render.NametagsModule;
import dev.ethane.feature.module.defined.player.AntiAimModule;
import dev.ethane.feature.module.defined.combat.AutoPotModule;
import dev.ethane.feature.module.defined.combat.BacktrackModule;
import dev.ethane.feature.module.defined.combat.FakeLagModule;
import dev.ethane.feature.module.defined.combat.TickBaseModule;
import dev.ethane.feature.module.defined.movement.SpidermanModule;
import dev.ethane.feature.module.defined.player.AntiVoidModule;
import dev.ethane.feature.module.defined.player.AutoToolModule;
import dev.ethane.feature.module.defined.player.FastPlaceModule;
import dev.ethane.feature.module.defined.player.NoClipModule;
import dev.ethane.feature.module.defined.render.KillEffectModule;
import dev.ethane.feature.module.defined.render.ZoomModule;
import dev.ethane.feature.module.defined.render.*;
import dev.ethane.feature.module.defined.combat.AutoSoupModule;
import dev.ethane.feature.module.defined.other.AntiLogBypassModule;
import dev.ethane.feature.module.defined.player.MileyCyrusModule;
import dev.ethane.feature.module.defined.player.TimerModule;
import dev.ethane.feature.module.repository.ModuleRepository;
import dev.ethane.utils.data.SaveUtil;
import lombok.Generated;
import net.fabricmc.loader.api.FabricLoader;

public class Ethane {
    private static Ethane instance;
    private final BindRepository bindRepository;
    private final DraggableRepository draggableRepository;
    private final ConfigRepository configRepository;
    private ModuleRepository moduleRepository;
    private CommandRepository commandRepository;
    private MgfxRenderer renderer;
    private final ScheduledExecutorService autoSaveExecutor = Executors.newSingleThreadScheduledExecutor();

    private Ethane() {
        instance = this;
        this.bindRepository = new BindRepository();
        this.draggableRepository = new DraggableRepository();
        this.configRepository = new ConfigRepository(FabricLoader.getInstance().getGameDir().toFile());
    }

    public static Ethane getInstance() {
        return instance;
    }

    public void runInitializations() {
        System.setProperty("java.net.preferIPv4Stack", "true");
        ServerObserver.setInstance();
        NotificationHelper.setInstance();
        TimerHelper.setInstance();
        if (this.renderer == null) {
            this.renderer = new MgfxRenderer();
        }

        if (this.moduleRepository == null) {
            this.moduleRepository = ModuleRepository.from(
                    new AuraModule(),
                    new CriticalsModule(),
                    new VelocityModule(),
                    new AutoShieldBreakModule(),
                    new SuperKnockbackModule(),
                    new ReachModule(),
                    new NoFallModule(),
                    new AntiFireballModule(),
                    new BedNukerModule(),
                    new DisablerModule(),
                    new ChestStealerModule(),
                    new InventoryManagerModule(),
                    new BlinkModule(),
                    new SprintModule(),
                    new FastStopModule(),
                    new NoWebModule(),
                    new NoSlowModule(),
                    new SpeedModule(),
                    new FlightModule(),
                    new NoJumpDelayModule(),
                    new KeepSprintModule(),
                    new MovementFixModule(),
                    new ArrayListModule(),
                    new CameraClipModule(),
                    new AnimationsModule(),
                    new ChatFixerModule(),
                    new NoRenderModule(),
                    new ScoreboardModule(),
                    new NoFOVModule(),
                    new ClickGUIModule(),
                    new InterfaceModule(),
                    new TargetHUDModule(),
                    new ScaffoldModule(),
                    new ESPModule(),
                    new BedESPModule(),
                    new BedNukerModule(),
                    new TrailModule(),
                    new XrayModule(),
                    new KillAuraModule(),
                    new InventoryMoveModule(),
                    new AntiWebModule(),
                    new WTapModule(),
                    new AutoGGModule(),
                    new FullbrightModule(),
                    new NametagsModule(),
                    new AntiAimModule(),
                    new AutoPotModule(),
                    new BacktrackModule(),
                    new FakeLagModule(),
                    new TickBaseModule(),
                    new SpidermanModule(),
                    new AntiVoidModule(),
                    new AutoToolModule(),
                    new FastPlaceModule(),
                    new NoClipModule(),
                    new KillEffectModule(),
                    new ZoomModule(),
                    new AntiCheatSnifferModule(),
                    new CrystalOptimizerModule(),
                    new AutoSoupModule(),
                    new AntiLogBypassModule(),
                    new MileyCyrusModule(),
                    new TimerModule()
            );
        }

        SaveUtil.loadBindings();
        SaveUtil.loadConfig();
        SaveUtil.loadDraggables();

        if (this.commandRepository == null) {
            this.commandRepository = CommandRepository.builder()
                    .put(new ToggleCommand(), new BindCommand(), new HideCommand(), new ConfigCommand())
                    .build();
        }

        this.autoSaveExecutor.scheduleAtFixedRate(SaveUtil::saveAllAsync, 1L, 1L, TimeUnit.MINUTES);
    }

    public void shutdown() {
        if (this.moduleRepository != null) {
            ClickGUIModule clickGUIModule = this.moduleRepository.getModule(ClickGUIModule.class);
            if (clickGUIModule != null) {
                clickGUIModule.setEnabled(false);
            }
        }

        SaveUtil.saveAll();
    }

    public static void setInstance() {
        instance = new Ethane();
    }

    @Generated
    public BindRepository getBindRepository() {
        return this.bindRepository;
    }

    @Generated
    public DraggableRepository getDraggableRepository() {
        return this.draggableRepository;
    }

    @Generated
    public ConfigRepository getConfigRepository() {
        return this.configRepository;
    }

    @Generated
    public ModuleRepository getModuleRepository() {
        return this.moduleRepository;
    }

    @Generated
    public CommandRepository getCommandRepository() {
        return this.commandRepository;
    }

    @Generated
    public MgfxRenderer getRenderer() {
        return this.renderer;
    }
}