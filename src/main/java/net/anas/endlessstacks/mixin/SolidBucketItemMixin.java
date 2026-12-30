package net.anas.endlessstacks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SolidBucketItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SolidBucketItem.class)
public abstract class SolidBucketItemMixin {
    /** The game puts an empty bucket in the hand in place of all buckets of powder snow. */
    @WrapOperation(method = "useOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BucketItem;getEmptySuccessItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack keepTheOthers(ItemStack buckets, Player player, Operation<ItemStack> original) {
        ItemStack empty = original.call(buckets, player);
        if (buckets.isEmpty() || empty == buckets) {
            return empty;
        }
        if (!player.getInventory().add(empty)) {
            player.drop(empty, false, Prediction.PREDICTED);
        }
        return buckets;
    }
}
