package tridentshield;

import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.SwingAnimationType;

final class SwingInfo {
    private SwingInfo() {}

    /** Progress of a stab with this arm, or 0. */
    static float stab(ArmedEntityRenderState state, HumanoidArm arm) {
        return state.attackTime > 0 && state.attackArm == arm && state.swingAnimationType == SwingAnimationType.STAB
                ? state.attackTime : 0;
    }
}
