package com.wwoqkx.glyphshift;

import com.mojang.logging.LogUtils;
import com.wwoqkx.glyphshift.config.GlyphShiftConfig;
import com.wwoqkx.glyphshift.font.FontPackManager;
import com.wwoqkx.glyphshift.gui.FontStudioScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

public final class GlyphShiftClient implements ClientModInitializer {
    public static final String MOD_ID = "glyphshift";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static GlyphShiftConfig CONFIG;
    private static KeyBinding openGuiKey;
    private static boolean startupPackCheckDone;

    @Override
    public void onInitializeClient() {
        CONFIG = GlyphShiftConfig.load();
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.glyphshift.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.glyphshift.controls"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // The config survives restarts; regenerate and re-enable the generated pack once
            // after the client has started so saved selections are restored automatically.
            if (!startupPackCheckDone) {
                startupPackCheckDone = true;
                if (CONFIG.digits != 0 || CONFIG.russian != 0 || CONFIG.english != 0) {
                    FontPackManager.apply(client, CONFIG);
                }
            }
            while (openGuiKey.wasPressed()) {
                // Never replace inventory, chat, pause menu, or another mod's screen.
                if (client.currentScreen == null) {
                    client.setScreen(new FontStudioScreen(null));
                }
            }
        });

        LOGGER.info("GlyphShift loaded. Open the studio with the configurable keybind (default: Right Shift).");
    }
}
