package tridentshield.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tridentshield.JabMotion;
import tridentshield.JabSound;
import tridentshield.Riptide;
import tridentshield.SlotReturn;
import tridentshield.TridentJab;
import tridentshield.TridentShield;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Shadow private int rightClickDelay;

    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void tridentShield$riptideTick(CallbackInfo ci) {
        if (Riptide.tick((Minecraft) (Object) this)) rightClickDelay = 0;
    }

    @Redirect(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;releaseUsingItem(Lnet/minecraft/world/entity/player/Player;)V"))
    private void tridentShield$release(MultiPlayerGameMode gameMode, Player player) {
        if (Riptide.delayRelease((LocalPlayer) player)) return;
        SlotReturn.onRelease((LocalPlayer) player);
        gameMode.releaseUsingItem(player);
        Riptide.released();
    }

    @Inject(method = "startUseItem", at = @At("HEAD"))
    private void tridentShield$onUse(CallbackInfo ci) {
        TridentShield.onUseKey((Minecraft) (Object) this);
        Riptide.useStarts();
    }

    @Inject(method = "startAttack", at = @At("HEAD"))
    private void tridentShield$attackStarts(CallbackInfoReturnable<Boolean> cir) {
        JabSound.attacking = true;
        JabMotion.beforeAttack((Minecraft) (Object) this);
    }

    @Inject(method = "startAttack", at = @At("RETURN"))
    private void tridentShield$attackDone(CallbackInfoReturnable<Boolean> cir) {
        JabSound.attacking = false;
    }

    @Redirect(method = "startAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;resetAttackStrengthTicker()V"))
    private void tridentShield$keepUpOnMiss(LocalPlayer player) {
        TridentJab.resetAttack(player);
    }
}
