package com.waifing.waifingattributes.compat;

import com.waifing.waifingattributes.ModAttributes;
import com.waifing.waifingattributes.block.ExtraBlockDropsHandler;
import com.waifing.waifingattributes.config.WaifingConfig;
import com.waifing.waifingattributes.util.ChanceUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.FakePlayer;

/**
 * explorer_forage_quality (AMOUNT, max 3; needs Quality Food): seeds (config explorer.forageItems) dropped by wild plants
 * (explorer.forageBlocks: grass, tall grass, ferns) that an explorer breaks ALWAYS get that quality: 1 = iron, 2 = gold, 3 = diamond.
 * It runs after Quality Food decided the drop's quality, so it also works with max_natural_harvest_quality = NONE.
 * Only raises, never lowers. Automation and other players never get it (a real, non-fake player must break the block).
 */
public final class ExplorerForage {

    public static void onHarvest(ItemStack stack, BlockState state, Player player) {
        if (!(player instanceof ServerPlayer p) || p instanceof FakePlayer || stack == null || stack.isEmpty() || state == null) return;
        int levels = ChanceUtil.levels(p.getAttributeValue(ModAttributes.EXPLORER_FORAGE_QUALITY.get()));
        if (levels <= 0) return;
        if (!ExtraBlockDropsHandler.isForageBlock(state) || !WaifingConfig.isForageItem(stack)) return;
        QualityBoost.raiseTo(stack, levels);
    }

    private ExplorerForage() {}
}
