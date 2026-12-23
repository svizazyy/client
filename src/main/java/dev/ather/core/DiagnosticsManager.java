package dev.ather.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class DiagnosticsManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("ATHER");
    private final Deque<String> entries = new ArrayDeque<>();

    public void info(String source, String message) {
        String line = "[INFO] " + source + ": " + message;
        push(line);
        LOGGER.info(line);
    }

    public void warn(String source, String message) {
        String line = "[WARN] " + source + ": " + message;
        push(line);
        LOGGER.warn(line);
    }

    private void push(String line) {
        entries.addFirst(line);
        while (entries.size() > 60) {
            entries.removeLast();
        }
    }

    public List<String> getRecent() {
        return new ArrayList<>(entries);
    }
}
