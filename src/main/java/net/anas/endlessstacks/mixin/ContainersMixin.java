package net.anas.endlessstacks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Containers.class)
public abstract class ContainersMixin {
    /** The game drops 10 to 30 at a time, which would be millions of items on the ground when a full chest breaks. */
    @WrapOperation(method = "dropItemStack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;split(I)Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack dropGreatStacksInOnePiece(ItemStack stack, int amount, Operation<ItemStack> original) {
        return original.call(stack, stack.getCount() > 64 ? stack.getCount() : amount);
    }
}
