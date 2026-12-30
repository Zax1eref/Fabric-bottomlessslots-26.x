package net.anas.endlessstacks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.anas.endlessstacks.EndlessStacks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MerchantOffer.class)
public abstract class MerchantOfferMixin {
    /** A full stack is the most a trade can cost, so without this prices would rise without end. */
    @WrapOperation(method = "getModifiedCostCount", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private int keepTheHighestPrice(ItemStack cost, Operation<Integer> original) {
        return EndlessStacks.usual(cost);
    }
}
