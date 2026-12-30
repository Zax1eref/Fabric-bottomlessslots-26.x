package net.anas.endlessstacks.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.serialization.Codec;
import net.anas.endlessstacks.EndlessStacks;
import net.minecraft.util.ExtraCodecs;
import org.spongepowered.asm.mixin.Mixin;

/** Saves counts above 99. Only stacks ask for 1 to 99. */
@Mixin(ExtraCodecs.class)
public abstract class ExtraCodecsMixin {
    @WrapMethod(method = "intRange")
    private static Codec<Integer> saveGreatCounts(int min, int max, Operation<Codec<Integer>> original) {
        return original.call(min, min == 1 && max == 99 ? EndlessStacks.MAX : max);
    }
}
