package dev.dv4dclient.mixin.chat;

import dev.dv4dclient.client.command.repository.CommandRepository;
import dev.dv4dclient.utility.interfaces.IMinecraft;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestions;
import lombok.NoArgsConstructor;
import net.minecraft.client.gui.screen.ChatInputSuggestor;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.command.CommandSource;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.CompletableFuture;

@NoArgsConstructor
@Mixin(ChatInputSuggestor.class)
public abstract class ChatInputSuggestorMixin implements IMinecraft {

    @Shadow
    private @Nullable ParseResults<CommandSource> parse;

    @Shadow
    @Final
    TextFieldWidget textField;

    @Shadow
    @Nullable
    private ChatInputSuggestor.SuggestionWindow window;

    @Shadow
    boolean completingSuggestions;

    @Shadow
    @Nullable
    private CompletableFuture<Suggestions> pendingSuggestions;

    @Shadow
    protected abstract void showCommandSuggestions();

    @Inject(method = "refresh", at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/StringReader;canRead()Z", remap = false), cancellable = true)
    private void refresh(CallbackInfo ci, @Local StringReader reader) {
        if (reader.canRead(1) && reader.getString().startsWith(".", reader.getCursor())) {
            reader.setCursor(reader.getCursor() + 1);

            if (this.parse == null) {
                this.parse = CommandRepository.DISPATCHER.parse(reader, mc.getNetworkHandler().getCommandSource());
            }

            int cursor = textField.getCursor();
            if (cursor >= 1 && (this.window == null || !this.completingSuggestions)) {
                this.pendingSuggestions = CommandRepository.DISPATCHER.getCompletionSuggestions(this.parse, cursor);

                this.pendingSuggestions.thenRun(() -> {
                    if (this.pendingSuggestions.isDone()) {
                        this.showCommandSuggestions();
                    }
                });
            }

            ci.cancel();
        }
    }
}
