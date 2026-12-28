package tridentshield.mixin.jab;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tridentshield.JabSound;
import tridentshield.TridentJab;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    @ModifyVariable(method = "swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z",
            at = @At("HEAD"), argsOnly = true)
    private SwingAnimation tridentShield$jab(SwingAnimation animation, InteractionHand hand) {
        return TridentJab.replace((LivingEntity) (Object) this, hand, animation);
    }

    @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z", at = @At("RETURN"))
    private void tridentShield$sound(InteractionHand hand, SwingAnimation animation, boolean self, CallbackInfoReturnable<Boolean> cir) {
        JabSound.onSwing((LivingEntity) (Object) this, hand, cir.getReturnValueZ());
    }

    @Inject(method = "getModifiedSwingDuration", at = @At("HEAD"), cancellable = true)
    private void tridentShield$cooldownDuration(SwingAnimation animation, CallbackInfoReturnable<Integer> cir) {
        if (animation == TridentJab.JAB) cir.setReturnValue(TridentJab.duration((LivingEntity) (Object) this));
    }
}
