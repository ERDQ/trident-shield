package tridentshield;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Third-person throw: the trident twirls once, settles into a javelin pose aimed where the player looks,
 * trembles when ready, and the arm follows through after the release. Visual only.
 */
public final class ThrowPose {
    private static final float PI = (float) Math.PI;
    private static final float IDLE = PI / 10;
    /** Vanilla needs 10 ticks before a trident can be thrown. */
    private static final float READY = 10;
    private static final float FOLLOW_THROUGH = 8;

    /** Entity id -> { age of the last charging frame, charge ticks, side }. */
    private static final Map<Integer, float[]> LAST_CHARGE = new HashMap<>();

    private ThrowPose() {}

    public static boolean isCharging(ArmedEntityRenderState state, HumanoidArm arm) {
        return state instanceof AvatarRenderState avatar && !avatar.isFallFlying && avatar.swimAmount <= 0
                && (arm == HumanoidArm.RIGHT ? state.rightArmPose : state.leftArmPose) == HumanoidModel.ArmPose.THROW_TRIDENT;
    }

    /** Called before the vanilla attack animation, after the arms were posed. */
    public static void poseModel(HumanoidModel<?> model, HumanoidRenderState state) {
        if (!(state instanceof AvatarRenderState avatar)) return;
        for (HumanoidArm arm : HumanoidArm.values()) {
            if (!isCharging(state, arm)) continue;
            float ticks = state.ticksUsingItem(arm);
            if (LAST_CHARGE.size() > 256) LAST_CHARGE.clear();
            LAST_CHARGE.put(avatar.id, new float[] {state.ageInTicks, ticks, arm == HumanoidArm.RIGHT ? 1 : -1});
            apply(model, state, arm, ticks, -1);
            return;
        }
        float[] last = LAST_CHARGE.get(avatar.id);
        if (last == null) return;
        float since = state.ageInTicks - last[0];
        HumanoidArm arm = last[2] > 0 ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
        ItemStack held = arm == HumanoidArm.RIGHT ? state.rightHandItemStack : state.leftHandItemStack;
        boolean thrown = last[1] >= READY && (held.isEmpty() || held.is(Items.TRIDENT));
        if (since < 0 || since >= FOLLOW_THROUGH || !thrown || avatar.isAutoSpinAttack
                || avatar.isFallFlying || avatar.swimAmount > 0) {
            LAST_CHARGE.remove(avatar.id);
            return;
        }
        apply(model, state, arm, last[1], since);
    }

    /** @param since ticks since the release, or negative while charging */
    private static void apply(HumanoidModel<?> model, HumanoidRenderState state, HumanoidArm side, float ticks, float since) {
        boolean charging = since < 0;
        float s = side == HumanoidArm.RIGHT ? 1 : -1;
        float throwing = charging ? 0 : outCubic(progress(since, 0, 3.2F));
        float keep = charging ? 1 : 1 - smooth(progress(since, 3.5F, FOLLOW_THROUGH));
        float raise = smooth(progress(ticks, 0, 8));
        float tremble = charging ? progress(ticks, READY, 12) * (float) Math.sin(ticks * 2.6F) * 0.015F : 0;
        float pitch = model.head.xRot;
        float yaw = model.head.yRot;
        ModelPart arm = side == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
        ModelPart other = side == HumanoidArm.RIGHT ? model.leftArm : model.rightArm;

        float twist = lerp(0.62F * raise, -0.6F, throwing) * s;
        model.body.yRot = (twist + yaw * 0.4F * raise) * keep;
        float shoulder = 5 * state.ageScale;
        float sin = (float) Math.sin(model.body.yRot) * shoulder;
        float cos = (float) Math.cos(model.body.yRot) * shoulder;
        model.rightArm.x = -cos;
        model.rightArm.z = sin;
        model.leftArm.x = cos;
        model.leftArm.z = -sin;

        float armX = lerp(lerp(-IDLE, -3.72F + pitch * 0.45F, raise) + tremble, -0.75F + pitch * 0.5F, throwing);
        arm.xRot = lerp(arm.xRot, armX, keep);
        arm.yRot = lerp(arm.yRot, twist * 0.35F + yaw * 0.4F * raise, keep);
        arm.zRot = lerp(arm.zRot, lerp(-0.22F * raise, 0.1F, throwing) * s, keep);
        float reach = charging ? raise : keep;
        other.xRot = lerp(other.xRot, lerp(-1.5F + pitch * 0.8F, 0.55F, throwing), reach);
        other.yRot = lerp(other.yRot, lerp(-0.1F * s + yaw * 0.6F, 0.1F * s, throwing), reach);
        other.zRot = lerp(other.zRot, -0.08F * s, reach);

        // Only take a stance when standing still; otherwise leave the walk animation alone.
        float stance = keep * raise * (1 - Math.min(1, state.walkAnimationSpeed * 2)) * (state.isPassenger ? 0 : 1);
        ModelPart back = side == HumanoidArm.RIGHT ? model.rightLeg : model.leftLeg;
        ModelPart front = side == HumanoidArm.RIGHT ? model.leftLeg : model.rightLeg;
        back.xRot += lerp(0.35F, -0.25F, throwing) * stance;
        front.xRot += lerp(-0.35F, 0.3F, throwing) * stance;
    }

    /**
     * Rotation to apply around the grip, in the hand's item space, so that the trident points where the head looks.
     * There the throwing model points to -Y and the idle model to +Y.
     */
    public static Quaternionf itemRotation(float armX, float armY, float armZ, float headX, float headY, float ticks, boolean right) {
        float s = right ? 1 : -1;
        Quaternionf toHand = toHand(armX, armY, armZ);
        Quaternionf head = new Quaternionf().rotationZYX(0, headY, headX);
        Vector3f forward = toHand.transform(head.transform(new Vector3f(0, 0, -1)));
        Vector3f down = toHand.transform(head.transform(new Vector3f(0, 1, 0)));
        Vector3f across = toHand.transform(head.transform(new Vector3f(1, 0, 0)));

        Quaternionf idle = frame(new Vector3f(0, 1, 0), new Vector3f(0.5F, 0, -0.8660254F * s));
        Quaternionf aimed = frame(forward, down);
        Quaternionf model = frame(new Vector3f(0, -1, 0), new Vector3f(0, 0, s));
        Quaternionf result = idle.slerp(aimed, smooth(progress(ticks, 0, 3)));
        float twirl = 2 * PI * smooth(progress(ticks, 1, 7.5F));
        return new Quaternionf().rotationAxis(twirl, across).mul(result).mul(model.invert()).normalize();
    }

    static Quaternionf toHand(float armX, float armY, float armZ) {
        return new Quaternionf().rotationZYX(armZ, armY, armX).rotateX(-PI / 2).rotateY(PI).invert();
    }

    static Quaternionf frame(Vector3f direction, Vector3f prongs) {
        Vector3f d = new Vector3f(direction).normalize();
        Vector3f p = new Vector3f(prongs).sub(new Vector3f(d).mul(d.dot(prongs))).normalize();
        return new Quaternionf().setFromNormalized(new Matrix3f(d, p, new Vector3f(d).cross(p)));
    }

    private static float progress(float t, float from, float to) { return Math.clamp((t - from) / (to - from), 0F, 1F); }
    private static float smooth(float x) { return x * x * (3 - 2 * x); }
    private static float outCubic(float x) { return 1 - (1 - x) * (1 - x) * (1 - x); }
    private static float lerp(float a, float b, float w) { return a + (b - a) * w; }
}
