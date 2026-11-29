package com.waifing.waifingattributes.mixin.kaleidoscope;

import com.waifing.waifingattributes.compat.KitchenTakeOut;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Chef x Kaleidoscope Cookery shawarma spit. onTakeCookedItem calls giveItem twice: first for the COOKED item, second
 * for the raw one when it is taken off early. Only the first call (ordinal 0) gets chef_food_amount.
 */
@Pseudo
@Mixin(targets = "com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.ShawarmaSpitBlockEntity", remap = false)
public abstract class ShawarmaSpitMixin {

    @ModifyArg(method = "onTakeCookedItem",
            at = @At(value = "INVOKE", target = "Lcom/github/ysbbbbbb/kaleidoscopecookery/blockentity/kitchen/ShawarmaSpitBlockEntity;giveItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)V",
                    ordinal = 0),
            index = 3, require = 0)
    private ItemStack waifingattributes$chef(Level level, LivingEntity receiver, ItemStack hand, ItemStack stack) {
        if (receiver instanceof ServerPlayer p) KitchenTakeOut.handOver(p, stack, false);
        return stack;
    }
}
