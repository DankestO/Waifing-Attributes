package com.waifing.waifingattributes.compat;

import com.waifing.waifingattributes.WaifingAttributesMod;
import com.waifing.waifingattributes.config.WaifingConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * chef_food_amount on CRAFTED foods (config chef.craftedFoods, empty by default). When this event fires Quality Food has already
 * given the result its quality (and the chef rule its best ingredient), so the extra servings are exact copies.
 * Furnaces: mixin.FurnaceResultSlotMixin. Kaleidoscope Cookery: mixin.kaleidoscope.
 */
@Mod.EventBusSubscriber(modid = WaifingAttributesMod.MODID)
public final class CookeryQuality {

    @SubscribeEvent
    public static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack stack = event.getCrafting();
        if (stack.isEmpty() || !WaifingConfig.isCraftedFood(stack)) return;
        give(player, stack, ChefQuality.extraServings(player, stack.getCount()));
    }

    /** Gives {@code extra} copies of {@code template} (stack sizes respected); what does not fit is dropped at the player. */
    public static void give(ServerPlayer player, ItemStack template, int extra) {
        int max = Math.max(1, template.getMaxStackSize());
        while (extra > 0) {
            ItemStack copy = template.copy();
            copy.setCount(Math.min(max, extra));
            extra -= copy.getCount();
            if (!player.getInventory().add(copy) && !copy.isEmpty()) player.drop(copy, false);
        }
    }

    private CookeryQuality() {}
}
