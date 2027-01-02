package xonin.backhand.mixins.early.minecraft;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import xonin.backhand.CommonProxy;
import xonin.backhand.api.core.BackhandUtils;

@Mixin(Item.class)
public abstract class MixinItem {

    @Inject(method = "onItemRightClick", at = @At("HEAD"))
    private void backhand$markFellThrough(ItemStack stack, World world, EntityPlayer player,
        CallbackInfoReturnable<ItemStack> cir) {
        if (world.isRemote && !BackhandUtils.isUsingOffhand(player)) {
            CommonProxy.mainhandUseFellThrough = true;
        }
    }
}
