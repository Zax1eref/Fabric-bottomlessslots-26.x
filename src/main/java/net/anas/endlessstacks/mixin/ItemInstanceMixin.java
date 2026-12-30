package net.anas.endlessstacks.mixin;

import net.anas.endlessstacks.EndlessStacks;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import org.spongepowered.asm.mixin.Mixin;

/** Both inherit this method from an interface, so here it is added to them. */
@Mixin({ItemStack.class, ItemStackTemplate.class})
public abstract class ItemInstanceMixin implements ItemInstance {
    @Override
    public int getMaxStackSize() {
        return EndlessStacks.limit(this);
    }
}
