package com.waifing.waifingattributes.mixin.kaleidoscope;

import com.waifing.waifingattributes.compat.ChefQuality;
import com.waifing.waifingattributes.compat.KitchenTakeOut;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Chef x Kaleidoscope Cookery pot. The dish cooks on its own, so Quality Food rolls its quality with no player:
 * while the recipe finishes, ChefQuality stores the best ingredient on the dish. When a player TAKES a serving out,
 * chef_cooking_quality raises it to that best ingredient and chef_food_amount adds servings (kitchen helpers too).
 * Ingredients put in or taken back are never touched. Applied only with Kaleidoscope Cookery and Quality Food installed
 * (WaifingMixinPlugin); non-required, so a Kaleidoscope update that renames the methods only disables the bonus.
 */
@Pseudo
@Mixin(targets = "com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.PotBlockEntity", remap = false)
public abstract class PotMixin {

    @Inject(method = {"applyRecipe", "applyFlexRecipe"}, at = @At("HEAD"), require = 0)
    private void waifingattributes$cookStart(CallbackInfo ci) {
        ChefQuality.kitchenStart();
    }

    @Inject(method = {"applyRecipe", "applyFlexRecipe"}, at = @At("RETURN"), require = 0)
    private void waifingattributes$cookEnd(CallbackInfo ci) {
        ChefQuality.kitchenEnd();
    }

    @ModifyArg(method = {"takeOutWithoutCarrier", "takeOutWithCarrier"},
            at = @At(value = "INVOKE", target = "Lcom/github/ysbbbbbb/kaleidoscopecookery/util/ItemUtils;getItemToLivingEntity(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)V"),
            index = 1, require = 0)
    private ItemStack waifingattributes$chef(LivingEntity receiver, ItemStack stack) {
        KitchenTakeOut.handOver(receiver, stack, true);
        return stack;
    }
}
