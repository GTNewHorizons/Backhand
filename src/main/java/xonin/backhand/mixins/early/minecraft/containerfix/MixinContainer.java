package xonin.backhand.mixins.early.minecraft.containerfix;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import xonin.backhand.Backhand;
import xonin.backhand.api.core.BackhandUtils;
import xonin.backhand.hooks.containerfix.IContainerHook;

@Mixin(Container.class)
public class MixinContainer implements IContainerHook {

    @Shadow
    public List<Slot> inventorySlots;

    @Unique
    private boolean backhand$openedWithOffhand;

    @Override
    public final boolean backhand$wasOpenedWithOffhand() {
        return backhand$openedWithOffhand;
    }

    @Override
    public final void backhand$setOpenedWithOffhand() {
        backhand$openedWithOffhand = true;
    }

    @Inject(method = "addCraftingToCrafters", at = @At("HEAD"))
    private void backhand$setupOffhand(ICrafting p_75132_1_, CallbackInfo ci) {
        if (p_75132_1_ instanceof EntityPlayerMP player) {
            if (BackhandUtils.isUsingOffhand(player)) {
                backhand$setOpenedWithOffhand();
            }
        }
    }

    // Number key swap, 9 is the hotbar size
    @ModifyExpressionValue(method = "slotClick", at = @At(value = "CONSTANT", args = "intValue=9"))
    private int backhand$allowOffhandSwap(int original, int slotId, int clickedButton, int mode, EntityPlayer player) {
        if (clickedButton == BackhandUtils.getOffhandSlot(player) && !Backhand.isOffhandBlacklisted(
            inventorySlots.get(slotId)
                .getStack())) {
            return clickedButton + 1;
        }
        return original;
    }
}
