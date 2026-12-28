package tridentshield;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * Keeps a riptide charge alive when tridents are chained quickly.
 *
 * <p>Vanilla loses charge ticks in two ways, and a release before {@link #FULL} ticks launches nothing:
 * the server's "not using" flag for the previous launch arrives after the key was pressed again and cancels the
 * new charge, and a press made just before touching water is only retried every 4 ticks.
 * The launch itself still follows the vanilla rules: a full charge, in water or rain at the moment of launch.
 */
public final class Riptide {
    /** Ticks a trident must be held, from TridentItem.releaseUsing. */
    private static final int FULL = 10;

    private static int keyTicks;
    private static boolean wasWet;
    /** The latest use of the key reached a riptide trident, and it refused for being dry. */
    private static boolean refused;

    private Riptide() {}

    /** Called once per tick before the keys are handled. Returns true if the use key should be retried right now. */
    public static boolean tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null) return false;
        // The tick in which the key comes up still counts, so keyTicks is reset only after the release was handled.
        if (mc.options.keyUse.isDown()) keyTicks++;
        else if (!player.isUsingItem()) keyTicks = 0;
        boolean wet = player.isInWaterOrRain();
        boolean justWet = wet && !wasWet;
        wasWet = wet;
        // Without "refused", placing water with a bucket would count as getting wet and scoop it up again.
        return justWet && refused && mc.options.keyUse.isDown() && !player.isUsingItem();
    }

    /** The game starts handling a press (or a repeat) of the use key. */
    public static void useStarts() {
        refused = false;
    }

    /** An item was used with the given result. */
    public static void used(LocalPlayer player, InteractionHand hand, InteractionResult result) {
        if (result instanceof InteractionResult.Fail && isRiptide(player, hand) && !player.isInWaterOrRain()) refused = true;
    }

    /** True while the player held the key long enough, but the charge started late: the release then waits for it. */
    public static boolean delayRelease(LocalPlayer player) {
        return isRiptide(player, player.getUsedItemHand()) && keyTicks >= FULL && player.getTicksUsingItem() < FULL;
    }

    /** The use key was released and handled; the next press starts counting from zero, even one tick later. */
    public static void released() {
        keyTicks = 0;
    }

    /** True if the server's "not using" flag is about an earlier use and must not cancel the current one. */
    public static boolean ignoreServerStop(LocalPlayer player) {
        return Minecraft.getInstance().options.keyUse.isDown() && player.getItemInHand(player.getUsedItemHand()).is(Items.TRIDENT);
    }

    private static boolean isRiptide(LocalPlayer player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        return stack.is(Items.TRIDENT) && EnchantmentHelper.getTridentSpinAttackStrength(stack, player) > 0.0F;
    }
}
