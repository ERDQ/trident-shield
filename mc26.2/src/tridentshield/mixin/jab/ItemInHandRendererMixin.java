package tridentshield.mixin.jab;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.effects.SpearAnimations;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import tridentshield.JabMotion;
import tridentshield.TridentJab;

@Mixin(ItemInHandRenderer.class)
abstract class ItemInHandRendererMixin {
    @Redirect(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getSwingAnimation()Lnet/minecraft/world/item/component/SwingAnimation;"))
    private SwingAnimation tridentShield$jabFirstPerson(ItemStack stack) {
        return TridentJab.replace(Minecraft.getInstance().player, stack, stack.getSwingAnimation());
    }

    @Redirect(method = "submitArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/effects/SpearAnimations;firstPersonAttack(FLcom/mojang/blaze3d/vertex/PoseStack;ILnet/minecraft/world/entity/HumanoidArm;)V"))
    private void tridentShield$thrust(float swing, PoseStack pose, int side, HumanoidArm arm,
            AbstractClientPlayer player, float a, float b, InteractionHand hand, float c, ItemStack stack) {
        if (stack.is(Items.TRIDENT)) JabMotion.firstPerson(pose, side);
        else SpearAnimations.firstPersonAttack(swing, pose, side, arm);
    }
}
