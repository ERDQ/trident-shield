package tridentshield.mixin;

import tridentshield.TridentShield;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "startUseItem", at = @At("HEAD"))
    private void tridentShield$onUse(CallbackInfo ci) {
        TridentShield.onUseKey((Minecraft) (Object) this);
    }
}
