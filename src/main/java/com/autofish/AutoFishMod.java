package com.autofish;

import com.autofish.handler.GameDetector;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AutoFishMod implements ClientModInitializer {

    public static final String MOD_ID = "autofish";
    public static final Logger LOGGER  = LoggerFactory.getLogger(MOD_ID);

    // [G] toggle on/off
    public static KeyBinding toggleKey;
    public static volatile boolean enabled = true;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autofish.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.autofish"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // toggle
            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.sendMessage(
                        Text.literal(enabled
                            ? "§a[AutoFish] §fON  (G to toggle)"
                            : "§c[AutoFish] §fOFF (G to toggle)"), true);
                }
            }
            // tick detector
            GameDetector.tick(client);
        });

        LOGGER.info("[AutoFish] Loaded! Press G to toggle.");
    }
}
