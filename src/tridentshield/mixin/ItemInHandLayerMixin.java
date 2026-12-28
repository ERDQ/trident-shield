package tridentshield.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.effects.SpearAnimations;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tridentshield.JabMotion;
import tridentshield.ThrowPose;

@Mixin(ItemInHandLayer.class)
abstract class ItemInHandLayerMixin {
    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    private void tridentShield$aimTrident(ArmedEntityRenderState state, ItemStackRenderState item, ItemStack stack,
            HumanoidArm arm, PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        JabMotion.Moment now = JabMotion.current(state, arm);
        if (now == null && !ThrowPose.isCharging(state, arm)) return;
        if (!(((RenderLayer<?, ?>) (Object) this).getParentModel() instanceof HumanoidModel<?> model)) return;
        ModelPart part = arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
        if (now != null) {
            pose.rotateAround(JabMotion.itemRotation(part, model.head, now, arm == HumanoidArm.RIGHT), 0, 0, 1 / 16F);
            return;
        }
        pose.rotateAround(ThrowPose.itemRotation(part.xRot, part.yRot, part.zRot, model.head.xRot, model.head.yRot,
                state.ticksUsingItem(arm), arm == HumanoidArm.RIGHT), 0, 0, 1 / 16F);
    }

    /** The spear's own item turn is replaced by the one above. */
    @Redirect(method = "submitArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/effects/SpearAnimations;thirdPersonAttackItem(Lnet/minecraft/client/renderer/entity/state/ArmedEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private void tridentShield$ownStab(ArmedEntityRenderState state, PoseStack pose, ArmedEntityRenderState sameState,
            ItemStackRenderState item, ItemStack stack, HumanoidArm arm) {
        if (JabMotion.current(state, arm) == null) SpearAnimations.thirdPersonAttackItem(state, pose);
    }
}
