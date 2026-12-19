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

    // --- Mid-air aim ---
    public boolean enabled = true;
    public double range = 12.0;
    public double sensitivity = 1.0;
    public TargetMode targetMode = TargetMode.ALL;
    public boolean requireLineOfSight = true;
    public boolean aimAtEyes = true;
    public int minAirTicks = 2;
    public double groundClearance = 1.0;   // blocks of air needed below you before aiming starts

    // --- Sky pearl catch ---
    public boolean skyEnabled = true;
    public int skyDelayTicks = 1;          // wait after wind charge use before the pearl throw
    public double skyPitch = -80.0;        // look-up angle (-90 = straight up)
    public int skyRetryTicks = 12;         // how long it keeps retrying the pearl throw
    public double windDownPitch = 40.0;    // wind charge counts only if you look down at least this much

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
        groundClearance = Math.max(0.0, Math.min(10.0, groundClearance));
        skyDelayTicks = Math.max(0, Math.min(20, skyDelayTicks));
        skyPitch = Math.max(-90.0, Math.min(-30.0, skyPitch));
        skyRetryTicks = Math.max(1, Math.min(40, skyRetryTicks));
        windDownPitch = Math.max(0.0, Math.min(90.0, windDownPitch));
        if (targetMode == null) targetMode = AimConfig.TargetMode.ALL;
    }
}
