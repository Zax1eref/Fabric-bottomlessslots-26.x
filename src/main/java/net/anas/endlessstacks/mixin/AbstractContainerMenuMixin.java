package net.anas.endlessstacks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.anas.endlessstacks.EndlessStacks;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {
    /** Comparators measure as before, or every item sorter would stop: from the usual full stack on, a slot counts as full. */
    @WrapOperation(method = "getRedstoneSignalFromContainer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Container;getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I"))
    private static int measureAsBefore(Container container, ItemStack stack, Operation<Integer> original) {
        return Math.max(stack.getCount(), Math.min(original.call(container, stack), EndlessStacks.usual(stack)));
    }

    /** The game divides with a float, which is wrong by up to 32 items for great counts. */
    @ModifyReturnValue(method = "getQuickCraftPlaceCount", at = @At("RETURN"))
    private static int divideExactly(int count, int slots, int type, ItemStack stack) {
        return type == 0 ? stack.getCount() / slots : count;
    }

    /** One click crafts until the ingredients are used up. A million times would stop the whole game. */
    // shortcut: 1000 crafts per click, craft many at once in one step if that is too few
    @WrapOperation(method = "doClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;quickMoveStack(Lnet/minecraft/world/entity/player/Player;I)Lnet/minecraft/world/item/ItemStack;", ordinal = 1))
    private ItemStack stopCrafting(AbstractContainerMenu menu, Player player, int slot, Operation<ItemStack> original, @Share("crafts") LocalIntRef crafts) {
        crafts.set(crafts.get() + 1);
        return crafts.get() < 1000 ? original.call(menu, player, slot) : ItemStack.EMPTY;
    }

    /** The same while throwing the results out, where every craft is an item on the ground. */
    @WrapOperation(method = "doClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;safeTake(IILnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/item/ItemStack;", ordinal = 1))
    private ItemStack stopThrowing(Slot slot, int amount, int most, Player player, Operation<ItemStack> original, @Share("throws") LocalIntRef thrown) {
        thrown.set(thrown.get() + 1);
        return thrown.get() < 64 ? original.call(slot, amount, most, player) : ItemStack.EMPTY;
    }
}
