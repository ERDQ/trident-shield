package tridentshield.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import tridentshield.Riptide;

@Mixin(LocalPlayer.class)
abstract class LocalPlayerMixin {
    @Redirect(method = "onSyncedDataUpdated", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;stopUsingItem()V"))
    private void tridentShield$keepCharging(LocalPlayer player) {
        if (!Riptide.ignoreServerStop(player)) player.stopUsingItem();
    }
}
