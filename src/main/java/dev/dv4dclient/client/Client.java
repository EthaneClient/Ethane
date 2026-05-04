package dev.dv4dclient.client;

import dev.dv4dclient.client.command.impl.module.BindCommand;
import dev.dv4dclient.client.command.repository.CommandRepository;
import dev.dv4dclient.client.module.binding.repository.BindingRepository;
import dev.dv4dclient.client.module.impl.combat.PiercingModule;
import dev.dv4dclient.client.module.impl.combat.ReachModule;
import dev.dv4dclient.client.module.impl.misc.DeveloperModule;
import dev.dv4dclient.client.module.impl.movement.SafeWalkModule;
import dev.dv4dclient.client.module.impl.movement.noSlowdown.NoSlowdownModule;
import dev.dv4dclient.client.module.impl.movement.speed.SpeedModule;
import dev.dv4dclient.client.module.impl.visual.*;
import dev.dv4dclient.client.module.repository.ModuleRepository;
import dev.dv4dclient.utility.data.DataUtil;
import dev.dv4dclient.utility.helper.defined.MouseHelper;
import dev.dv4dclient.utility.imgui.ImGuiImpl;
import lombok.AccessLevel;
import lombok.Getter;
import net.minecraft.client.MinecraftClient;

import java.io.File;

@Getter
public final class Client {
    @Getter(AccessLevel.PUBLIC)
    private static Client instance;

    public static final File DIRECTORY = new File(MinecraftClient.getInstance().runDirectory, "/dv4d/");

    private final BindingRepository bindingRepository = new BindingRepository();
    private ModuleRepository moduleRepository;
    private CommandRepository commandRepository;

    private Client() {}

    public static void createInstance() {
        instance = new Client();
    }

    public void runInitializations() {
        ImGuiImpl.create(MinecraftClient.getInstance().getWindow().getHandle());

        System.setProperty("java.net.preferIPv4Stack", "true");
        MouseHelper.create();

        initializeModules();
        initializeCommands();

        DataUtil.loadConfig("default");
        DataUtil.loadBindings();

        Runtime.getRuntime().addShutdownHook(new Thread(this::onShutdown));
    }

    private void initializeModules() {
        if (moduleRepository != null) return;

        moduleRepository = ModuleRepository.with(
                // Combat
                new PiercingModule(),
                new ReachModule(),

                // Movement
                new SpeedModule(),
                new NoSlowdownModule(),
                new SafeWalkModule(),

                // Visual
                new ClickGuiModule(),
                new OverlayModule(),
                new AnimationsModule(),
                new CapeModule(),
                new FreeLookModule(),
                new ESPModule(),

                // Misc
                new DeveloperModule()
        );
    }

    private void initializeCommands() {
        if (commandRepository != null) return;

        commandRepository = CommandRepository.builder()
                .putAll(new BindCommand())
                .build();
    }

    private void onShutdown() {
        DataUtil.saveBindings();
        DataUtil.saveConfig("default");
    }
}
