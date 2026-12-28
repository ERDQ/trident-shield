package tridentshield.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tridentshield.JabMotion;
import tridentshield.ThrowPose;

@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin {
    @Inject(method = "setupAttackAnimation", at = @At("HEAD"), cancellable = true)
    private void tridentShield$pose(HumanoidRenderState state, CallbackInfo ci) {
        for (HumanoidArm arm : HumanoidArm.values()) {
            JabMotion.Moment now = JabMotion.current(state, arm);
            if (now == null) continue;
            JabMotion.thirdPerson((HumanoidModel<?>) (Object) this, arm, now, state.ageScale);
            ci.cancel();
            return;
        }
        ThrowPose.poseModel((HumanoidModel<?>) (Object) this, state);
    }
}
