package com.dhivakar.ai.service.mcp;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicReference;

@Component
public class McpToolCallbackRegistry {

    private final AtomicReference<ToolCallback[]> callbacks =
            new AtomicReference<>(new ToolCallback[0]);

    public void update(ToolCallback[] refreshedCallbacks) {
        callbacks.set(refreshedCallbacks.clone());
    }

    public ToolCallback[] getCallbacks() {
        return callbacks.get().clone();
    }
}

