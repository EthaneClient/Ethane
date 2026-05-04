package dev.dv4dclient.client.module.binding;

import dev.dv4dclient.client.module.binding.type.InputType;
import dev.dv4dclient.utility.interfaces.IMinecraft;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.ibm.icu.impl.Pair;
import lombok.Getter;

import java.util.Map;
import java.util.Optional;

@Getter
public final class BindingService implements IMinecraft {
    private final Multimap<Pair<Integer, InputType>, IBindable> map = HashMultimap.create();

    public void register(final int code, final IBindable bindable, final InputType inputType) {
        map.put(Pair.of(code, inputType), bindable);
    }

    public void clearBindings(final IBindable bindable) {
        map.entries().removeIf(entry -> entry.getValue() == bindable);
    }

    public void dispatch(final int code, final InputType inputType) {
        // I guess the most optimal way to stop keybinds from being pressed while in a GUI (e.g. chat, inventory, main menu)
        if (mc.currentScreen != null) {
            return;
        }

        map.get(Pair.of(code, inputType)).forEach(bindable -> {
            if (bindable != null) {
                bindable.onBindingInteraction();
            }
        });
    }

    public Optional<Pair<Integer, InputType>> getKey(final IBindable bindable) {
        return map.entries().stream()
                .filter(entry -> {
                    assert entry.getValue() != null;
                    return entry.getValue().equals(bindable);
                })
                .map(Map.Entry::getKey)
                .findFirst();
    }
}
