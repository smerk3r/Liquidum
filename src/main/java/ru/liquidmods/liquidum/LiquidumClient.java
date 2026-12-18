package ru.liquidmods.liquidum;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LiquidumClient implements ClientModInitializer {
    public static final String MOD_ID = "liquidum";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static LiquidumConfig CONFIG;
    private static KeyBinding openSettings;

    @Override
    public void onInitializeClient() {
        CONFIG = LiquidumConfig.load();

        ClientChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
            if (CONFIG.cacheEnabled) {
                ChunkSnapshotCache.capture(world, chunk);
            }
        });

        openSettings = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.liquidum.open_settings",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openSettings.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new LiquidumScreen());
                }
            }
        });

        LOGGER.info("Liquidum initialized. Sodium is required.");
    }

    public static Text statusText() {
        return Text.literal("Liquidum cache: " + (CONFIG.cacheEnabled ? "ON" : "OFF"));
    }
}
