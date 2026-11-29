package com.waifing.waifingattributes.mixin;

import com.waifing.waifingattributes.compat.ChefQuality;
import com.waifing.waifingattributes.compat.CookeryQuality;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * chef_food_amount in furnaces, smokers and blast furnaces: extra servings of the FOOD a player takes out of the result slot
 * (click or shift-click). Priority 1500: it runs after Quality Food's own hook on the same method (priority 1000), so the copies
 * carry the quality the taken food got. Hoppers never trigger it (they do not use the slot).
 */
@Mixin(value = FurnaceResultSlot.class, priority = 1500)
public abstract class FurnaceResultSlotMixin {
    @Shadow @Final private Player player;
    @Shadow private int removeCount;

    @Unique private int waifingattributes$taken;

    @Inject(method = "checkTakeAchievements(Lnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"))
    private void waifingattributes$count(ItemStack stack, CallbackInfo ci) {
        this.waifingattributes$taken = this.removeCount;
    }

    @Inject(method = "checkTakeAchievements(Lnet/minecraft/world/item/ItemStack;)V", at = @At("RETURN"))
    private void waifingattributes$servings(ItemStack stack, CallbackInfo ci) {
        int taken = this.waifingattributes$taken;
        this.waifingattributes$taken = 0;
        if (taken <= 0 || stack.isEmpty() || !stack.isEdible() || !(this.player instanceof ServerPlayer sp)) return;
        CookeryQuality.give(sp, stack, ChefQuality.extraServings(sp, taken));
    }
}
