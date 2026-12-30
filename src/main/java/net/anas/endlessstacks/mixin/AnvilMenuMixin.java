package net.anas.endlessstacks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
    /** Enchanted books stack now, and the anvil would take all of them for one enchantment. */
    @WrapOperation(method = "onTake", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Container;setItem(ILnet/minecraft/world/item/ItemStack;)V", ordinal = 2))
    private void takeOneBook(Container slots, int slot, ItemStack empty, Operation<Void> original) {
        ItemStack books = slots.getItem(slot);
        books.shrink(1);
        original.call(slots, slot, books);
    }
}
