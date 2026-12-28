package tridentshield;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Trident melee motions: a stab coming in from the right, and one from above for critical hits. Visual only. */
public final class JabMotion {
    /** The separate motion from above for critical hits is switched off; every hit uses the stab from the right. */
    private static final boolean CRITICAL_MOTION = false;
    /** Entity id -> its latest stab. */
    private static final Map<Integer, Stab> STABS = new HashMap<>();
    private static boolean localCritical;

    /**
     * A stab lasts exactly as long as the attack cooldown. The game accepts the next swing halfway through, so a stab
     * also remembers how far out the previous one still was and continues from there instead of jumping back.
     */
    private record Stab(HumanoidArm arm, int start, int duration, float ready, float strike, boolean critical) {
        /** @param age the entity's age in ticks, with the partial tick; returns null once the stab is over */
        Moment at(float age) {
            float swing = (age - start) / duration;
            // A stab starts with the entity's next tick; until then it waits at its first position.
            return age < start - 1 || swing >= 1 ? null : moment(Math.max(swing, 0), critical, ready, strike);
        }
    }

    /** One moment of a stab: how far the trident has left its rest position, and how far it has been thrust. */
    public record Moment(float ready, float strike, float turn, boolean critical) {}
    private static final Moment REST_MOMENT = new Moment(0, 0, 0, false);

    /** Tip position (relative to the eye), shaft direction and prong direction in first person, right hand. */
    private record Key(Vector3f tip, Quaternionf turn) {
        Key(float x, float y, float z, Vector3f shaft, Vector3f prongs) { this(new Vector3f(x, y, z), ThrowPose.frame(shaft, prongs)); }
    }
    private static final Key REST = new Key(0.8725F, 0.1046F, -1.005F, new Vector3f(0, 0.9063F, -0.4226F), new Vector3f(0, 0.4226F, 0.9063F));
    private static final Key SIDE_START = new Key(1.02F, -0.05F, -1.15F, new Vector3f(-0.40F, 0.10F, -0.90F), new Vector3f(0, 1, 0));
    private static final Key SIDE_END = new Key(1.02F, -0.06F, -1.60F, new Vector3f(-0.36F, 0.09F, -0.93F), new Vector3f(0, 1, 0));
    private static final Key TOP_START = new Key(0.40F, 0.62F, -1.25F, new Vector3f(-0.12F, -0.12F, -1), new Vector3f(1, 0, 0));
    private static final Key TOP_END = new Key(0, -0.55F, -1.50F, new Vector3f(-0.08F, -0.90F, -0.42F), new Vector3f(1, 0, 0));

    private JabMotion() {}

    /** The trident is back at rest at 0.96, just as the cooldown is full. */
    public static Moment moment(float swing, boolean critical, float fromReady, float fromStrike) {
        float ready = lerp(fromReady, 1, smooth(progress(swing, 0, critical ? 0.12F : 0.10F)))
                * (1 - smooth(progress(swing, critical ? 0.52F : 0.46F, 0.96F)));
        float x = progress(swing, critical ? 0.11F : 0.09F, critical ? 0.28F : 0.26F);
        float strike = Math.max(1 - (1 - x) * (1 - x), fromStrike * (1 - smooth(progress(swing, 0, 0.10F))));
        // After a critical hit the trident levels out first, so it does not flip over on its way back.
        float turn = strike * (critical ? 1 - smooth(progress(swing, 0.46F, 0.72F)) : 1);
        return new Moment(ready, strike, turn, critical);
    }

    public static void firstPerson(PoseStack pose, int side) {
        Minecraft mc = Minecraft.getInstance();
        Stab stab = mc.player == null ? null : STABS.get(mc.player.getId());
        if (stab == null || stab.arm != (side > 0 ? HumanoidArm.RIGHT : HumanoidArm.LEFT)) return;
        Moment now = stab.at(mc.player.tickCount + mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
        if (now != null) firstPerson(now, pose, side);
    }

    public static void firstPerson(Moment now, PoseStack pose, int side) {
        boolean critical = now.critical;
        float ready = now.ready, strike = now.strike;
        Key from = critical ? TOP_START : SIDE_START, to = critical ? TOP_END : SIDE_END;
        Vector3f move = new Vector3f(from.tip).lerp(to.tip, strike);
        move.z -= 0.2F * (float) Math.sin(Math.PI * strike);
        move.sub(REST.tip).mul(ready);
        Quaternionf turn = new Quaternionf(REST.turn).slerp(new Quaternionf(from.turn).slerp(to.turn, now.turn), ready)
                .mul(new Quaternionf(REST.turn).invert());
        if (side < 0) turn.set(turn.x, -turn.y, -turn.z, turn.w);
        pose.translate(side * move.x, move.y, move.z);
        // The pose stack is at the hand, which is held at (0.56, -0.52, -0.72) from the eye.
        pose.rotateAround(turn, side * (REST.tip.x - 0.56F), REST.tip.y + 0.52F, REST.tip.z + 0.72F);
    }

    /** The current moment if this arm is stabbing with a trident in a pose we can animate, otherwise null. */
    public static Moment current(ArmedEntityRenderState state, HumanoidArm arm) {
        if (!(state instanceof AvatarRenderState avatar) || avatar.isFallFlying || avatar.swimAmount > 0) return null;
        if (!(arm == HumanoidArm.RIGHT ? state.rightHandItemStack : state.leftHandItemStack).is(Items.TRIDENT)) return null;
        Stab stab = STABS.get(avatar.id);
        Moment now = stab == null || stab.arm != arm ? null : stab.at(state.ageInTicks);
        // The game's own swing ends a tick later than ours; do not let the spear animation show in between.
        return now == null && SwingInfo.stab(state, arm) > 0 ? REST_MOMENT : now;
    }

    public static void thirdPerson(HumanoidModel<?> model, HumanoidArm side, Moment now, float scale) {
        float s = side == HumanoidArm.RIGHT ? 1 : -1;
        boolean critical = now.critical;
        float ready = now.ready, strike = now.strike;
        float pitch = model.head.xRot, yaw = model.head.yRot;
        ModelPart arm = side == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
        ModelPart other = side == HumanoidArm.RIGHT ? model.leftArm : model.rightArm;

        float twist = (critical ? lerp(0.30F, -0.25F, strike) : lerp(0.55F, -0.30F, strike)) * s * ready;
        model.body.yRot = twist;
        float sin = (float) Math.sin(twist) * 5 * scale, cos = (float) Math.cos(twist) * 5 * scale;
        model.rightArm.x = -cos;
        model.rightArm.z = sin;
        model.leftArm.x = cos;
        model.leftArm.z = -sin;

        float x = critical ? lerp(-2.85F, -0.85F, strike) : lerp(-1.20F, -1.45F, strike);
        float y = critical ? lerp(0.05F, -0.20F, strike) : lerp(0.85F, 0.10F, strike);
        arm.xRot = lerp((float) -Math.PI / 10, x + pitch * (critical ? 0.5F : 0.9F), ready);
        arm.yRot = (y * s + yaw * 0.7F) * ready;
        arm.zRot = 0;
        other.yRot += twist;
        other.xRot = lerp(other.xRot, critical ? lerp(-1.0F, 0.4F, strike) : lerp(-0.5F, 0.3F, strike), ready);
    }

    /** Turns the held trident, in the hand's item space, so that it points along the stab. */
    public static Quaternionf itemRotation(ModelPart arm, ModelPart head, Moment now, boolean right) {
        boolean critical = now.critical;
        float s = right ? 1 : -1, strike = now.turn;
        // Model space: -Z is forward, +Y is down, +X is the player's left.
        Vector3f shaft = critical ? new Vector3f(0, 0.10F, -1).lerp(new Vector3f(0, 0.88F, -0.48F), strike)
                : new Vector3f(0.30F * s, 0, -0.95F).lerp(new Vector3f(0.22F * s, 0, -0.97F), strike);
        Vector3f prongs = critical ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0);
        Quaternionf toHand = ThrowPose.toHand(arm.xRot, arm.yRot, arm.zRot);
        Quaternionf look = new Quaternionf().rotationZYX(0, head.yRot, head.xRot);
        Quaternionf aimed = ThrowPose.frame(toHand.transform(look.transform(shaft)), toHand.transform(look.transform(prongs)));
        Quaternionf idle = ThrowPose.frame(new Vector3f(0, 1, 0), new Vector3f(0.5F, 0, -0.8660254F * s));
        return new Quaternionf(idle).slerp(aimed, now.ready).mul(idle.invert()).normalize();
    }

    /** Before the local player's attack is carried out, because the attack itself resets the cooldown. */
    public static void beforeAttack(Minecraft mc) {
        Player player = mc.player;
        localCritical = player != null && mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity
                && player.getAttackStrengthScale(0.5F) > 0.9F && player.fallDistance > 0 && canBeCritical(player);
    }

    /** A swing has just started. */
    public static void onSwing(Player player, InteractionHand hand) {
        if (!TridentJab.stabs(player, hand)) {
            STABS.remove(player.getId());
            return;
        }
        if (STABS.size() > 256) STABS.clear();
        // Other players' critical hits are not announced, so go by whether they are falling.
        boolean critical = CRITICAL_MOTION && (player == Minecraft.getInstance().player ? localCritical && JabSound.attacking
                : player.getY() - player.yo < -0.02 && canBeCritical(player));
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        int start = player.tickCount + 1;
        Stab last = STABS.get(player.getId());
        Moment from = last == null || last.arm != arm ? null : last.at(start);
        if (from == null) from = REST_MOMENT;
        STABS.put(player.getId(), new Stab(arm, start, TridentJab.duration(player), from.ready, from.ready > 0 ? from.strike : 0, critical));
    }

    private static boolean canBeCritical(Player player) {
        return !player.onGround() && !player.onClimbable() && !player.isInWater() && !player.isPassenger() && !player.isSprinting()
                && !player.getAbilities().flying;
    }

    private static float progress(float t, float from, float to) { return Math.clamp((t - from) / (to - from), 0F, 1F); }
    private static float smooth(float x) { return x * x * (3 - 2 * x); }
    private static float lerp(float a, float b, float w) { return a + (b - a) * w; }
}
