package com.midairaim;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MidAirAimClient implements ClientModInitializer {
    public static final String MOD_ID = "midairaim";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        AimConfig.load();

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.midairaim.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                KeyBinding.Category.create(Identifier.of(MOD_ID, "main"))));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                MidAirCommands.register(dispatcher));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (toggleKey.wasPressed()) {
                AimConfig cfg = AimConfig.get();
                cfg.enabled = !cfg.enabled;
                AimConfig.save();
                if (mc.player != null) {
                    mc.player.sendMessage(Text.literal("[MidAirAim] " + (cfg.enabled ? "Enabled" : "Disabled")), true);
                }
            }
            AimController.tick(mc);
        });

        LOGGER.info("Mid-Air Aim loaded");
    }
}
