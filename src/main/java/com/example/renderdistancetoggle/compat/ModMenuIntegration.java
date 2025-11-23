package com.example.renderdistancetoggle.compat;

import com.example.renderdistancetoggle.config.ModConfig;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            ModConfig config = ModConfig.getInstance();
            int bobbyMax = getBobbyMaxRenderDistance();
            
            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Text.literal("Render Distance Toggle Config"));

            ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));
            ConfigEntryBuilder entryBuilder = builder.entryBuilder();

            general.addEntry(entryBuilder.startIntSlider(Text.literal("Low Render Distance"), config.lowDistance, 2, 64)
                    .setDefaultValue(24)
                    .setTooltip(Text.literal("Render distance when toggled to 'Low'"))
                    .setSaveConsumer(newValue -> config.lowDistance = newValue)
                    .build());

            general.addEntry(entryBuilder.startIntSlider(Text.literal("High Render Distance"), config.highDistance, 2, bobbyMax)
                    .setDefaultValue(192)
                    .setTooltip(Text.literal("Render distance when toggled to 'High'\nWith Shaders: capped at 64\nWithout Shaders: capped at " + bobbyMax + " (Bobby setting)"))
                    .setSaveConsumer(newValue -> config.highDistance = newValue)
                    .build());

            general.addEntry(entryBuilder.startIntSlider(Text.literal("Toggle Delay (Ticks)"), config.toggleDelay, 5, 20)
                    .setDefaultValue(5)
                    .setTooltip(Text.literal("Delay in ticks before toggling (to allow Iris to process key press)"))
                    .setSaveConsumer(newValue -> config.toggleDelay = newValue)
                    .build());

            builder.setSavingRunnable(() -> {
                ModConfig.save();
                // Just save the config, don't try to apply distances automatically
                // The user can toggle to see the new settings take effect
            });

            return builder.build();
        };
    }
    
    private int getBobbyMaxRenderDistance() {
        try {
            java.nio.file.Path bobbyConfig = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("bobby.conf");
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
        return 192; // Default fallback
    }
    
    private boolean isShadersEnabled() {
        if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("iris")) {
            return net.irisshaders.iris.api.v0.IrisApi.getInstance().isShaderPackInUse();
        }
        return false;
    }
}
