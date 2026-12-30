package net.anas.endlessstacks.mixin.client;

import net.anas.endlessstacks.EndlessStacks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin {
    @Shadow
    @Final
    private Matrix3x2fStack pose;

    @Shadow
    public abstract void text(Font font, String text, int x, int y, int color, boolean shadow);

    /** Smaller from 100 on and half as big from a million on, so that it does not cover the item or the slot next to it. */
    @Inject(method = "itemCount", at = @At("HEAD"), cancellable = true)
    private void fitIntoTheSlot(Font font, ItemStack stack, int x, int y, String text, CallbackInfo info) {
        if (text != null || stack.getCount() < 100) {
            return;
        }
        String amount = EndlessStacks.shorten(stack.getCount());
        int pixels = Minecraft.getInstance().getWindow().getGuiScale();
        // Whole pixels: between them K looks like M.
        float scale = Math.max(1, stack.getCount() < 1_000_000 ? pixels * 3 / 4 : pixels / 2F) / pixels;
        pose.pushMatrix();
        pose.translate(x + 17, y + 17);
        pose.scale(scale, scale);
        text(font, amount, -font.width(amount), -8, -1, true);
        pose.popMatrix();
        info.cancel();
    }
}
