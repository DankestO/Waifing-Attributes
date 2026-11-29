package com.waifing.waifingattributes.mixin.kaleidoscope;

import com.waifing.waifingattributes.compat.KitchenTakeOut;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Chef x Kaleidoscope Cookery steamer. takeFood hands over every slot, cooked or still raw; Kaleidoscope marks a cooked
 * slot with cookingTime == -1 (still set when the item is handed over), so only those get chef_food_amount (one ingredient: Quality Food already keeps its quality).
 */
@Pseudo
@Mixin(targets = "com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.SteamerBlockEntity", remap = false)
public abstract class SteamerMixin {

    @Shadow @Final private NonNullList<ItemStack> items;
    @Shadow @Final private int[] cookingTime;

    @ModifyArg(method = "takeFood",
            at = @At(value = "INVOKE", target = "Lcom/github/ysbbbbbb/kaleidoscopecookery/util/ItemUtils;getItemToLivingEntity(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;I)V",
                    ordinal = 0),
            index = 1, require = 0)
    private ItemStack waifingattributes$chef(LivingEntity receiver, ItemStack stack, int slot) {
        if (!(receiver instanceof ServerPlayer p)) return stack;
        for (int i = 0; i < items.size() && i < cookingTime.length; i++) {
            if (items.get(i) == stack) {
                if (cookingTime[i] == -1) KitchenTakeOut.handOver(p, stack, false);
                break;
            }
        }
        return stack;
    }
}
