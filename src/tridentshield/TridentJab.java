package tridentshield;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.SwingAnimation;

/** Makes players swing a trident with the spear's jab animation, in first and third person. Visual only. */
public final class TridentJab {
    /** The duration here is a trident's normal cooldown; the one really used comes from {@link #duration}. */
    public static final SwingAnimation JAB = new SwingAnimation(SwingAnimationType.STAB, 18);

    private TridentJab() {}

    public static SwingAnimation replace(LivingEntity entity, ItemStack stack, SwingAnimation original) {
        return stabs(entity, stack) && original.type() == SwingAnimationType.WHACK ? JAB : original;
    }

    public static SwingAnimation replace(LivingEntity entity, InteractionHand hand, SwingAnimation original) {
        return replace(entity, entity.getItemInHand(hand), original);
    }

    public static boolean stabs(LivingEntity entity, InteractionHand hand) {
        return stabs(entity, entity.getItemInHand(hand));
    }

    private static boolean stabs(LivingEntity entity, ItemStack stack) {
        return entity instanceof Player && entity.level().isClientSide() && stack.is(Items.TRIDENT);
    }

    /** The attack cooldown in ticks, including haste and the like. Servers without a cooldown get the normal swing time. */
    public static int duration(LivingEntity entity) {
        return entity instanceof Player player ? Math.clamp(Math.round(player.getCurrentItemAttackStrengthDelay()), 6, 60) : JAB.duration();
    }

    /**
     * Replaces the reset after an attack, which also lowers the item in first person as if it had been swapped.
     * Spears skip that part as well. The attack cooldown itself is reset either way.
     */
    public static void resetAttack(Player player) {
        if (player.getMainHandItem().is(Items.TRIDENT)) player.resetOnlyAttackStrengthTicker();
        else player.resetAttackStrengthTicker();
    }
}
