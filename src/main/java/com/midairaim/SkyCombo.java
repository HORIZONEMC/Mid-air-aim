package com.midairaim;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

/**
 * Pearl catch: after you throw a Wind Charge at the ground, look up and throw an
 * Ender Pearl from the hotbar. Retries until the throw really happens.
 */
public final class SkyCombo {
    private enum Phase { IDLE, DELAY, THROW }

    private static Phase phase = Phase.IDLE;
    private static int timer = 0;
    private static int retries = 0;
    private static int savedSlot = -1;
    private static boolean thrown = false;

    private SkyCombo() {}

    public static boolean isActive() { return phase != Phase.IDLE; }

    /** Called when the player uses an item (client side). */
    public static void onWindChargeUse(MinecraftClient mc, ClientPlayerEntity p) {
        AimConfig c = AimConfig.get();
        if (!c.skyEnabled || phase != Phase.IDLE) return;
        if (p.getPitch() < c.windDownPitch) return;                 // must be looking down
        if (!AimController.groundNear(mc, p, 2.0)) return;          // must be at the ground
        trigger(true);
    }

    public static void trigger(boolean withDelay) {
        AimConfig c = AimConfig.get();
        if (!c.skyEnabled || phase != Phase.IDLE) return;
        phase = Phase.DELAY;
        timer = withDelay ? c.skyDelayTicks : 0;
        retries = c.skyRetryTicks;
        savedSlot = -1;
        thrown = false;
    }

    public static void tick(MinecraftClient mc) {
        if (phase == Phase.IDLE) return;
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.interactionManager == null) {
            reset();
            return;
        }

        if (phase == Phase.DELAY) {
            if (timer-- > 0) return;
            phase = Phase.THROW;
        }

        int slot = findHotbar(p, Items.ENDER_PEARL);
        if (slot < 0) {
            p.sendMessage(Text.literal("[MidAirSky] No Ender Pearl in hotbar!"), true);
            finish(p);
            return;
        }

        ItemStack pearl = p.getInventory().getStack(slot);
        boolean cooling = p.getItemCooldownManager().isCoolingDown(pearl);

        if (thrown) {
            if (cooling) { finish(p); return; }   // throw confirmed
            thrown = false;                        // it did not register, try again
        }
        if (cooling) {                             // an earlier pearl is still on cooldown: wait
            if (--retries <= 0) finish(p);
            return;
        }
        if (--retries < 0) {
            p.sendMessage(Text.literal("[MidAirSky] Pearl throw failed"), true);
            finish(p);
            return;
        }

        if (savedSlot < 0) savedSlot = p.getInventory().getSelectedSlot();
        p.getInventory().setSelectedSlot(slot);
        p.setPitch((float) AimConfig.get().skyPitch);

        ActionResult result = mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
        if (result.isAccepted()) p.swingHand(Hand.MAIN_HAND);
        thrown = true;
    }

    private static int findHotbar(ClientPlayerEntity p, Item item) {
        for (int i = 0; i < 9; i++) {
            if (p.getInventory().getStack(i).isOf(item)) return i;
        }
        return -1;
    }

    private static void finish(ClientPlayerEntity p) {
        if (savedSlot >= 0 && savedSlot < 9) p.getInventory().setSelectedSlot(savedSlot);
        reset();
    }

    private static void reset() {
        phase = Phase.IDLE;
        timer = 0;
        retries = 0;
        savedSlot = -1;
        thrown = false;
    }
}
