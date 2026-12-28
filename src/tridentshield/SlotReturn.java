package tridentshield;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * Puts a loyalty trident back into the slot it was thrown from.
 *
 * <p>The server always drops it into the first free slot. When that happens, this makes the same swap the player
 * could make in the inventory screen: hotbar key (or off-hand key) over the slot where the trident landed.
 * It runs while the packet that brings the trident is handled, so the wrong slot is never drawn.
 */
public final class SlotReturn {
    private static final int HOTBAR = 9;
    private static final int UNSEEN = Integer.MIN_VALUE;
    /** A throw the server did not accept never shows up as an entity; forget it after this many ticks. */
    private static final int THROW_TIMEOUT = 60;
    private static final int PICKUP_TIMEOUT = 40;
    /** The slot update and the pickup packet belong together, in either order; allow this many ticks between them. */
    private static final int LANDED_TIMEOUT = 5;

    private static final class Thrown {
        final int slot;
        final ItemStack stack;
        int entity = UNSEEN;
        int wait = THROW_TIMEOUT;
        boolean pickedUp;
        /** Inventory slot where it landed, or -1 while unknown. */
        int landed = -1;

        Thrown(int slot, ItemStack stack) {
            this.slot = slot;
            this.stack = stack;
        }
    }

    /** A trident that just appeared in the inventory and was not matched to a pickup yet. */
    private static final class Landed {
        final int slot;
        int wait = LANDED_TIMEOUT;

        Landed(int slot) {
            this.slot = slot;
        }
    }

    /** Tridents that never come back (lost in the void) stay in the list; keep only this many. */
    private static final int MAX_THROWN = 32;

    private static final List<Thrown> THROWN = new ArrayList<>();
    private static final List<Landed> LANDED = new ArrayList<>();
    private static ClientLevel level;
    /** Inventory of the previous tick, to see in which slot a trident appeared. */
    private static ItemStack[] before = new ItemStack[0];

    private SlotReturn() {}

    /** The player lets go of the use key. */
    public static void onRelease(LocalPlayer player) {
        InteractionHand hand = player.getUsedItemHand();
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isUsingItem() || !stack.is(Items.TRIDENT) || player.getTicksUsingItem() < 10 || player.hasInfiniteMaterials()) return;
        var loyalty = player.registryAccess().get(Enchantments.LOYALTY);
        if (loyalty.isEmpty() || EnchantmentHelper.getItemEnchantmentLevel(loyalty.get(), stack) == 0) return;
        if (EnchantmentHelper.getTridentSpinAttackStrength(stack, player) > 0.0F) return;
        int slot = hand == InteractionHand.OFF_HAND ? Inventory.SLOT_OFFHAND : player.getInventory().getSelectedSlot();
        if (THROWN.size() >= MAX_THROWN) THROWN.removeFirst();
        THROWN.add(new Thrown(slot, stack.copy()));
    }

    /** A trident entity owned by the player appeared. */
    public static void onSpawn(int entity) {
        for (Thrown t : THROWN) if (t.entity == entity) return;
        for (Thrown t : THROWN) {
            if (t.entity == UNSEEN) {
                t.entity = entity;
                return;
            }
        }
    }

    /** The player picked an entity up. */
    public static void onPickup(int entity) {
        for (Thrown t : THROWN) {
            if (t.entity == entity) {
                t.pickedUp = true;
                t.wait = PICKUP_TIMEOUT;
            }
        }
        update(Minecraft.getInstance());
    }

    public static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level != level || player.isDeadOrDying()) {
            // Another world or a death: entity ids and slots mean nothing any more.
            level = mc.level;
            THROWN.clear();
            LANDED.clear();
            before = new ItemStack[0];
            return;
        }
        for (Iterator<Thrown> it = THROWN.iterator(); it.hasNext();) {
            Thrown t = it.next();
            if (t.landed < 0 && (t.entity == UNSEEN || t.pickedUp) && --t.wait <= 0) it.remove();
        }
        LANDED.removeIf(l -> --l.wait <= 0); // moved by the player, not picked up
        update(mc);
    }

    /** Looks for a trident that just landed and moves it. Called after every inventory packet and once per tick. */
    public static void update(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level != level) return;
        Inventory inventory = player.getInventory();
        int size = Inventory.SLOT_OFFHAND + 1;
        if (before.length == size && !THROWN.isEmpty()) findLanded(inventory);
        for (Iterator<Thrown> it = THROWN.iterator(); it.hasNext();) {
            Thrown t = it.next();
            if (t.landed < 0) continue;
            if (!same(inventory.getItem(t.landed), t.stack) || moveBack(mc, player, t)) it.remove();
        }
        if (THROWN.isEmpty()) {
            LANDED.clear();
            before = new ItemStack[0];
            return;
        }
        before = new ItemStack[size];
        for (int i = 0; i < size; i++) before[i] = inventory.getItem(i).copy();
    }

    private static void findLanded(Inventory inventory) {
        for (int i = 0; i < before.length; i++) {
            ItemStack now = inventory.getItem(i);
            if (now.is(Items.TRIDENT) && !same(now, before[i])) LANDED.add(new Landed(i));
        }
        // Only a trident that was really picked up may claim a slot: an identical one can still be in the air.
        for (Thrown t : THROWN) {
            if (!t.pickedUp || t.landed >= 0) continue;
            for (Iterator<Landed> it = LANDED.iterator(); it.hasNext();) {
                int slot = it.next().slot;
                if (!same(inventory.getItem(slot), t.stack)) continue;
                t.landed = slot;
                it.remove();
                break;
            }
        }
    }

    /** Same trident, ignoring wear: throwing it costs durability. */
    private static boolean same(ItemStack a, ItemStack b) {
        if (!a.is(Items.TRIDENT) || !b.is(Items.TRIDENT)) return false;
        ItemStack x = a.copy(), y = b.copy();
        x.remove(DataComponents.DAMAGE);
        y.remove(DataComponents.DAMAGE);
        return ItemStack.isSameItemSameComponents(x, y);
    }

    /** Returns true when there is nothing left to do for this trident. */
    private static boolean moveBack(Minecraft mc, LocalPlayer player, Thrown t) {
        if (t.landed == t.slot) return true;
        ItemStack occupant = player.getInventory().getItem(t.slot);
        // Picked-up items never land in the off hand by themselves, so whatever is there was put there on purpose.
        if (t.slot == Inventory.SLOT_OFFHAND && !occupant.isEmpty()) return true;
        // Wait while a chest is open, something is on the cursor, or the item to be moved is being used.
        if (player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty() || player.isUsingItem()) return false;
        int menuSlot = t.landed < HOTBAR ? 36 + t.landed : t.landed == Inventory.SLOT_OFFHAND ? 45 : t.landed;
        mc.gameMode.handleContainerInput(player.inventoryMenu.containerId, menuSlot, t.slot, ContainerInput.SWAP, player);
        return true;
    }
}
