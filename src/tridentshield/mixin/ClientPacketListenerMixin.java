package tridentshield.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.EntityTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tridentshield.SlotReturn;

/** The handlers first run on the network thread and are then repeated on the game thread; only the latter counts. */
@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
    @Inject(method = "handleAddEntity", at = @At("HEAD"))
    private void tridentShield$spawn(ClientboundAddEntityPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isSameThread() && mc.player != null && packet.getType() == EntityTypes.TRIDENT && packet.getData() == mc.player.getId())
            SlotReturn.onSpawn(packet.getId());
    }

    @Inject(method = "handleTakeItemEntity", at = @At("HEAD"))
    private void tridentShield$pickup(ClientboundTakeItemEntityPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isSameThread() && mc.player != null && packet.getPlayerId() == mc.player.getId()) SlotReturn.onPickup(packet.getItemId());
    }

    @Inject(method = {"handleContainerSetSlot", "handleContainerContent", "handleSetPlayerInventory"}, at = @At("TAIL"))
    private void tridentShield$inventory(CallbackInfo ci) {
        SlotReturn.update(Minecraft.getInstance());
    }
}
