package tridentshield.mixin.jab;

import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import tridentshield.TridentJab;

@Mixin(ArmedEntityRenderState.class)
abstract class ArmedEntityRenderStateMixin {
    @Redirect(method = "extractArmedEntityRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getSwingAnimation()Lnet/minecraft/world/item/component/SwingAnimation;"))
    private static SwingAnimation tridentShield$jabThirdPerson(ItemStack stack, LivingEntity entity,
            ArmedEntityRenderState state, ItemModelResolver resolver, float partialTick) {
        return TridentJab.replace(entity, stack, stack.getSwingAnimation());
    }
}
