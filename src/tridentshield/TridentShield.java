package tridentshield;

import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

public final class TridentShield implements ClientModInitializer {
    /** The choice is made when the use key is first pressed and kept for as long as it is held. */
    private static boolean held;
    private static boolean useTrident;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (!mc.options.keyUse.isDown()) held = false;
            SlotReturn.tick(mc);
        });
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR,
                Identifier.fromNamespaceAndPath("trident_shield", "pitch"), TridentShield::drawPitch);
    }

    /** Called at the start of Minecraft.startUseItem, which the game repeats while the key is held. */
    public static void onUseKey(Minecraft mc) {
        if (held) return;
        held = true;
        useTrident = mc.options.keyShift.isDown();
    }

    /** If true, the main-hand trident is skipped and the game moves on to the shield by itself. */
    public static boolean skipTrident(Player player, InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND
                && !useTrident
                && player.getMainHandItem().is(Items.TRIDENT)
                && player.getOffhandItem().has(DataComponents.BLOCKS_ATTACKS);
    }

    private static void drawPitch(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || !mc.options.getCameraType().isFirstPerson()) return;
        // The game uses negative values for up; here up is positive. "+ 0.0F" avoids "-0.0".
        float pitch = Math.round(-player.getXRot() * 10.0F) / 10.0F + 0.0F;
        graphics.text(mc.font, String.format(Locale.ROOT, "%.1f°", pitch),
                graphics.guiWidth() / 2 + 11, graphics.guiHeight() / 2 + 7, 0xFFFFFFFF, true);
    }
}
