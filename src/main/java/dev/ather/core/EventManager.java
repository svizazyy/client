package dev.ather.core;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class EventManager {
    private final List<Consumer<String>> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(Consumer<String> listener) {
        listeners.add(listener);
    }

    public void emit(String eventName) {
        for (Consumer<String> listener : listeners) {
            listener.accept(eventName);
        }
    }
}
