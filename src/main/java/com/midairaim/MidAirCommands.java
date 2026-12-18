package com.midairaim;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class MidAirCommands {
    private MidAirCommands() {}

    public static void register(CommandDispatcher<FabricClientCommandSource> d) {
        d.register(literal("midairaim")
            .then(literal("on").executes(c -> setEnabled(c.getSource(), true)))
            .then(literal("off").executes(c -> setEnabled(c.getSource(), false)))
            .then(literal("toggle").executes(c -> setEnabled(c.getSource(), !AimConfig.get().enabled)))
            .then(literal("status").executes(c -> status(c.getSource())))
            .then(literal("range").then(argument("blocks", DoubleArgumentType.doubleArg(3, 64)).executes(c -> {
                AimConfig.get().range = DoubleArgumentType.getDouble(c, "blocks");
                AimConfig.save();
                c.getSource().sendFeedback(Text.literal("[MidAirAim] Range = " + AimConfig.get().range));
                return 1;
            })))
            .then(literal("sensitivity").then(argument("value", DoubleArgumentType.doubleArg(0.05, 1.0)).executes(c -> {
                AimConfig.get().sensitivity = DoubleArgumentType.getDouble(c, "value");
                AimConfig.save();
                c.getSource().sendFeedback(Text.literal("[MidAirAim] Sensitivity = " + AimConfig.get().sensitivity + " (1.0 = instant)"));
                return 1;
            })))
            .then(literal("target")
                .then(literal("players").executes(c -> setMode(c.getSource(), AimConfig.TargetMode.PLAYERS)))
                .then(literal("mobs").executes(c -> setMode(c.getSource(), AimConfig.TargetMode.MOBS)))
                .then(literal("all").executes(c -> setMode(c.getSource(), AimConfig.TargetMode.ALL))))
            .then(literal("los").executes(c -> {
                AimConfig.get().requireLineOfSight = !AimConfig.get().requireLineOfSight;
                AimConfig.save();
                c.getSource().sendFeedback(Text.literal("[MidAirAim] Line of sight required: " + AimConfig.get().requireLineOfSight));
                return 1;
            }))
            .then(literal("aimpoint").executes(c -> {
                AimConfig.get().aimAtEyes = !AimConfig.get().aimAtEyes;
                AimConfig.save();
                c.getSource().sendFeedback(Text.literal("[MidAirAim] Aiming at " + (AimConfig.get().aimAtEyes ? "eyes" : "body center")));
                return 1;
            })));
    }

    private static int setEnabled(FabricClientCommandSource src, boolean on) {
        AimConfig.get().enabled = on;
        AimConfig.save();
        src.sendFeedback(Text.literal("[MidAirAim] " + (on ? "Enabled" : "Disabled")));
        return 1;
    }

    private static int setMode(FabricClientCommandSource src, AimConfig.TargetMode m) {
        AimConfig.get().targetMode = m;
        AimConfig.save();
        src.sendFeedback(Text.literal("[MidAirAim] Targets: " + m));
        return 1;
    }

    private static int status(FabricClientCommandSource src) {
        AimConfig c = AimConfig.get();
        src.sendFeedback(Text.literal("[MidAirAim] " + (c.enabled ? "ON" : "OFF")
                + " | range " + c.range + " | sens " + c.sensitivity
                + " | targets " + c.targetMode + " | LOS " + c.requireLineOfSight
                + " | aim " + (c.aimAtEyes ? "eyes" : "body")));
        return 1;
    }
}
