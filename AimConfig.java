package com.midairaim;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Simple JSON config stored in config/midairaim.json. */
public final class AimConfig {
    public enum TargetMode { PLAYERS, MOBS, ALL }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("midairaim.json");
    private static AimConfig instance = new AimConfig();

    public boolean enabled = true;
    public double range = 12.0;          // blocks
    public double sensitivity = 1.0;     // 0.05 (slow) .. 1.0 (instant)
    public TargetMode targetMode = TargetMode.ALL;
    public boolean requireLineOfSight = true;
    public boolean aimAtEyes = true;     // false = aim at body center
    public int minAirTicks = 2;          // ticks airborne before aiming starts (avoids step/stair flicker)

    public static AimConfig get() { return instance; }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                AimConfig loaded = GSON.fromJson(Files.readString(FILE), AimConfig.class);
                if (loaded != null) instance = loaded;
            }
        } catch (Exception e) {
            MidAirAimClient.LOGGER.warn("Could not read config, using defaults", e);
        }
        instance.clamp();
        save();
    }

    public static void save() {
        instance.clamp();
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException e) {
            MidAirAimClient.LOGGER.warn("Could not save config", e);
        }
    }

    private void clamp() {
        range = Math.max(3.0, Math.min(64.0, range));
        sensitivity = Math.max(0.05, Math.min(1.0, sensitivity));
        minAirTicks = Math.max(0, Math.min(20, minAirTicks));
        if (targetMode == null) targetMode = TargetMode.ALL;
    }
}
