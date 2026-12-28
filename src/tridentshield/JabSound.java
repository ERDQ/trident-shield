package tridentshield;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

/** Plays the spear's thrust sound for trident jabs. Heard only by players with the mod; nothing is sent. */
public final class JabSound {
    /** True while the local player's left click is handled, so that mining and opening doors stay silent. */
    public static boolean attacking;
    /** Entity id -> age at its last swing request. Mining repeats these every few ticks. */
    private static final Map<Integer, Integer> LAST_SWING = new HashMap<>();
    private static final int MINING_GAP = 5;

    private JabSound() {}

    /** @param started false if the game ignored the request because a swing is still running */
    public static void onSwing(LivingEntity entity, InteractionHand hand, boolean started) {
        if (!(entity instanceof Player) || !entity.level().isClientSide()) return;
        if (started) JabMotion.onSwing((Player) entity, hand);
        boolean attack;
        if (entity == Minecraft.getInstance().player) {
            attack = attacking;
        } else {
            if (LAST_SWING.size() > 256) LAST_SWING.clear();
            Integer last = LAST_SWING.put(entity.getId(), entity.tickCount);
            attack = last == null || Math.abs(entity.tickCount - last) > MINING_GAP;
        }
        if (attack && started && entity.getItemInHand(hand).is(Items.TRIDENT)) {
            entity.level().playLocalSound(entity, SoundEvents.SPEAR_ATTACK.value(), entity.getSoundSource(),
                    1, 0.95F + entity.getRandom().nextFloat() * 0.1F);
        }
    }
}
