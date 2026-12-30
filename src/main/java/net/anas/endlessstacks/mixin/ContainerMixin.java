package net.anas.endlessstacks.mixin;

import net.anas.endlessstacks.EndlessStacks;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(Container.class)
public interface ContainerMixin {
    /**
     * @author Zax1eref
     * @reason a slot holds more than 99
     */
    @Overwrite
    default int getMaxStackSize() {
        return EndlessStacks.MAX;
    }
}
