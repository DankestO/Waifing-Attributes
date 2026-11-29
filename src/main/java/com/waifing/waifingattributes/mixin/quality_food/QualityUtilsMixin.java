package com.waifing.waifingattributes.mixin.quality_food;

import com.waifing.waifingattributes.compat.ChefQuality;
import com.waifing.waifingattributes.compat.ExplorerForage;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;

/**
 * Hooks on Quality Food's central quality methods (applied only when Quality Food is installed, see WaifingMixinPlugin).
 * Both run at every RETURN, after Quality Food has decided, and only ever RAISE the quality. Non-required: if a Quality Food
 * update changes a method, that feature turns off and the mod keeps loading.
 *
 *  applyQuality(result, ingredients, player): every crafting grid Quality Food supports and Kaleidoscope's pot and stockpot.
 *      chef_cooking_quality gives the result the quality of the best ingredient.
 *  applyHarvestQuality(stack, state, quality, player, farmland): every harvest and block drop Quality Food handles.
 *      explorer_forage_quality: seeds from grass and ferns get a guaranteed quality, past max_natural_harvest_quality.
 */
@Pseudo
@Mixin(targets = "de.cadentem.quality_food.util.QualityUtils", remap = false)
public abstract class QualityUtilsMixin {

    @Inject(method = "applyQuality(Lnet/minecraft/world/item/ItemStack;Ljava/util/Collection;Lnet/minecraft/world/entity/player/Player;)V",
            at = @At("RETURN"), require = 0)
    private static void waifingattributes$chef(ItemStack result, Collection<ItemStack> ingredients, Player player, CallbackInfo ci) {
        ChefQuality.onQualityRolled(result, ingredients, player);
    }

    @Inject(method = "applyHarvestQuality(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/block/state/BlockState;Lde/cadentem/quality_food/core/Quality;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/block/state/BlockState;)V",
            at = @At("RETURN"), require = 0)
    private static void waifingattributes$forage(ItemStack stack, BlockState state, @org.spongepowered.asm.mixin.injection.Coerce Object quality,
                                                 Player player, BlockState farmland, CallbackInfo ci) {
        ExplorerForage.onHarvest(stack, state, player);
    }
}
