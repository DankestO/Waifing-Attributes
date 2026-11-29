package com.waifing.waifingattributes.compat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** What the Kaleidoscope Cookery mixins do with a cooked dish right before it is handed to someone. */
public final class KitchenTakeOut {

    /**
     * @param quality true for the pot and stockpot (several ingredients: chef_cooking_quality), false for the steamer and the
     *                shawarma spit (one ingredient, Quality Food already keeps its quality).
     */
    public static void handOver(LivingEntity receiver, ItemStack stack, boolean quality) {
        ServerPlayer p = receiver instanceof ServerPlayer sp ? sp : null;
        if (quality) ChefQuality.onDishTaken(stack, p); // also clears the stored best ingredient for anyone else
        if (p == null || stack.isEmpty() || !stack.isEdible()) return;
        int extra = ChefQuality.extraServings(p, stack.getCount());
        if (extra <= 0) return;
        int room = stack.getMaxStackSize() - stack.getCount();
        int grow = Math.max(0, Math.min(room, extra));
        if (extra > grow) CookeryQuality.give(p, stack, extra - grow);
        stack.grow(grow);
    }

    private KitchenTakeOut() {}
}
