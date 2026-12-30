package net.anas.endlessstacks;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;

public final class EndlessStacks {
    /**
     * Two full slots together still fit into an int. With the greatest int instead, the game would add 1 to a full
     * slot, get a negative number and delete everything in it.
     */
    public static final int MAX = 1_000_000_000;

    private EndlessStacks() {
    }

    public static int limit(ItemInstance item) {
        int usual = usual(item);
        // Every tool wears down by itself. What is put into one of several bundles or boxes, or written into one of
        // several books, would be in all of them. A furnace throws the empty bucket away while there is more lava in it.
        if (item.get(DataComponents.MAX_DAMAGE) != null || item.get(DataComponents.BUNDLE_CONTENTS) != null
            || item.get(DataComponents.WRITABLE_BOOK_CONTENT) != null || item.is(Items.LAVA_BUCKET)
            || !item.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).equals(ItemContainerContents.EMPTY)) {
            return usual;
        }
        // Other mods count on it when they allow only one of their items in a slot.
        return usual > 1 || item.typeHolder().is(key -> key.identifier().getNamespace().equals(Identifier.DEFAULT_NAMESPACE)) ? MAX : usual;
    }

    /** What the game without this mod allows: 64, 16 or 1. */
    public static int usual(ItemInstance item) {
        return item.getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
    }

    /** 1234 is "1.2K", 12345 is "12K". Never more than there is. */
    public static String shorten(int count) {
        if (count < 1000) {
            return String.valueOf(count);
        }
        int unit = count < 1_000_000 ? 1000 : count < 1_000_000_000 ? 1_000_000 : 1_000_000_000;
        int whole = count / unit;
        int tenth = count / (unit / 10) % 10;
        return whole + (whole < 10 && tenth > 0 ? "." + tenth : "") + (unit == 1000 ? "K" : unit == 1_000_000 ? "M" : "B");
    }
}
