package com.example.renderdistancetoggle.client;

import com.example.renderdistancetoggle.config.ModConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RenderDistanceToggleClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("renderdistancetoggle");
    private KeyBinding irisToggleKey = null;
    private boolean wasIrisKeyPressed = false;
    private int toggleDelay = -1;
    private int tickCounter = 0;

    @Override
    public void onInitializeClient() {
        LOGGER.info("RenderDistanceToggle initializing...");
        
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            tickCounter++;
            
            // Try to find Iris keybinding once per second
            if (irisToggleKey == null && tickCounter % 20 == 0 && FabricLoader.getInstance().isModLoaded("iris")) {
                irisToggleKey = findIrisToggleKey();
                if (irisToggleKey != null) {
                    LOGGER.info("Found Iris toggle key!");
                }
            }
            
            // Monitor Iris key if we found it
            if (irisToggleKey != null) {
                boolean isCurrentlyPressed = irisToggleKey.isPressed();
                
                // Detect rising edge (key just pressed)
                if (isCurrentlyPressed && !wasIrisKeyPressed) {
                    toggleDelay = ModConfig.getInstance().toggleDelay;
                    LOGGER.debug("Iris key pressed, scheduling toggle in {} ticks", toggleDelay);
                }
                
                wasIrisKeyPressed = isCurrentlyPressed;
            }

            if (toggleDelay > 0) {
                toggleDelay--;
                if (toggleDelay == 0) {
                    toggleRenderDistance(client);
                }
            }
        });
    }
    
    private KeyBinding findIrisToggleKey() {
        try {
            // Try to find Iris's keybinding through reflection
            Class<?> irisClass = Class.forName("net.irisshaders.iris.Iris");
            
            // Look for static fields that might hold keybindings
            for (java.lang.reflect.Field field : irisClass.getDeclaredFields()) {
                if (KeyBinding.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    Object value = field.get(null);
                    if (value instanceof KeyBinding kb) {
                        String name = field.getName().toLowerCase();
                        if (name.contains("shader") || name.contains("toggle")) {
                            LOGGER.info("Found potential Iris keybinding field: {}", field.getName());
                            return kb;
                        }
                    }
                }
            }
            
            LOGGER.warn("Could not find Iris toggle keybinding via reflection");
        } catch (Exception e) {
            LOGGER.warn("Failed to detect Iris keybinding: {}", e.getMessage());
        }
        return null;
    }

    private void toggleRenderDistance(MinecraftClient client) {
        if (client.options == null) return;

        ModConfig config = ModConfig.getInstance();
        boolean shadersEnabled = isShadersEnabled();
        int bobbyMax = getBobbyMaxRenderDistance();
        
        int lowDistance = config.lowDistance;
        int highDistance = config.highDistance;
        
        // Apply limits based on shader state
        if (shadersEnabled) {
            // With shaders: max is 64
            highDistance = Math.min(highDistance, 64);
        } else {
            // Without shaders: max is Bobby's max-render-distance
            highDistance = Math.min(highDistance, bobbyMax);
        }
        
        // Clamp low distance too
        lowDistance = Math.min(lowDistance, highDistance);

        int currentDistance = client.options.getViewDistance().getValue();

        int newDistance;
        // If we are closer to the high distance (or above), switch to low.
        // Otherwise switch to high.
        if (currentDistance >= highDistance || currentDistance > lowDistance + (highDistance - lowDistance) / 2) {
            newDistance = lowDistance;
        } else {
            newDistance = highDistance;
        }

        client.options.getViewDistance().setValue(newDistance);
        client.options.write(); // Save options

        if (client.player != null) {
            String state = shadersEnabled ? "Enabled" : "Disabled";
            int effectiveMax = shadersEnabled ? 64 : bobbyMax;
            client.player.sendMessage(Text.literal("Render Distance: " + newDistance + " (Max: " + effectiveMax + ") | Shaders: " + state), true);
        }
    }

    private boolean isShadersEnabled() {
        if (FabricLoader.getInstance().isModLoaded("iris")) {
            return IrisHelper.isShaderPackInUse();
        }
        return false;
    }

    private int getBobbyMaxRenderDistance() {
        try {
            java.nio.file.Path bobbyConfig = FabricLoader.getInstance().getConfigDir().resolve("bobby.conf");
            if (java.nio.file.Files.exists(bobbyConfig)) {
                String content = java.nio.file.Files.readString(bobbyConfig);
                for (String line : content.split("\\n")) {
                    if (line.trim().startsWith("max-render-distance=")) {
                        String value = line.split("=")[1].trim();
                        return Integer.parseInt(value);
                    }
                }
            }
        } catch (Exception e) {
            // If we can't read Bobby config, return a safe default
        }
        return 32; // Default Minecraft max without Bobby
    }

    private static class IrisHelper {
        static boolean isShaderPackInUse() {
            return net.irisshaders.iris.api.v0.IrisApi.getInstance().isShaderPackInUse();
        }
    }
}
