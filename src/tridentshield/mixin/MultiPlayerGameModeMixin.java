package tridentshield.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tridentshield.Riptide;
import tridentshield.TridentJab;
import tridentshield.TridentShield;

@Mixin(MultiPlayerGameMode.class)
abstract class MultiPlayerGameModeMixin {
    @Inject(method = "useItem", at = @At("HEAD"), cancellable = true)
    private void tridentShield$skip(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (TridentShield.skipTrident(player, hand)) cir.setReturnValue(InteractionResult.PASS);
    }

    @Inject(method = "useItem", at = @At("RETURN"))
    private void tridentShield$used(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (player instanceof LocalPlayer local) Riptide.used(local, hand, cir.getReturnValue());
    }

    @Redirect(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;resetAttackStrengthTicker()V"))
    private void tridentShield$keepUpOnHit(Player player) {
        TridentJab.resetAttack(player);
    }

    @Redirect(method = "stopDestroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;resetAttackStrengthTicker()V"))
    private void tridentShield$keepUpAfterBlock(LocalPlayer player) {
        TridentJab.resetAttack(player);
    }
}
