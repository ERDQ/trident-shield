package tridentshield.mixin.jab;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tridentshield.JabSound;
import tridentshield.TridentJab;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    @Shadow public int swingTime;

    @Shadow public InteractionHand swingingArm;

    @Inject(method = "getCurrentSwingDuration", at = @At("HEAD"), cancellable = true)
    private void tridentShield$cooldownDuration(CallbackInfoReturnable<Integer> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (TridentJab.stabs(self, swingingArm == null ? InteractionHand.MAIN_HAND : swingingArm)) cir.setReturnValue(TridentJab.duration(self));
    }

    /** A swing that just started has its time set to -1. */
    @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Z)V", at = @At("RETURN"))
    private void tridentShield$sound(InteractionHand hand, boolean self, CallbackInfo ci) {
        JabSound.onSwing((LivingEntity) (Object) this, hand, swingTime < 0);
    }
}
