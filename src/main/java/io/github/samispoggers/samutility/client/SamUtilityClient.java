package io.github.samispoggers.samutility.client;

import io.github.samispoggers.samutility.config.ConfigManager;
import io.github.samispoggers.samutility.screen.ConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class SamUtilityClient implements ClientModInitializer {
    private static KeyBinding openConfigKey;

    @Override
    public void onInitializeClient() {
        // Load config at startup
        ConfigManager.load();

        // Register keybind
        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.samutility.open_config", // translation key
                InputUtil.Type.KEYSYM,        // key type
                GLFW.GLFW_KEY_RIGHT_SHIFT,    // default key (Right Shift)
                "category.samutility"         // category in controls menu
        ));

        // Handle key press
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openConfigKey.wasPressed()) {
                if (client.currentScreen instanceof ConfigScreen) {
                    client.setScreen(null); // close if already open
                } else {
                    client.setScreen(new ConfigScreen(client.currentScreen, ConfigManager.config.autoMLGEnabled));
                }
            }
        });
    }
}