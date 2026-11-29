package com.waifing.waifingattributes.compat;

import com.waifing.waifingattributes.ModAttributes;
import com.waifing.waifingattributes.config.WaifingConfig;
import com.waifing.waifingattributes.util.ChanceUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.FakePlayer;

import java.util.Collection;

/**
 * Chef attributes, shared by every place where food is cooked or crafted.
 *
 *  chef_cooking_quality (SWITCH): the dish always gets the quality of its BEST ingredient. Quality Food averages the
 *                       ingredients and rolls, so 2 gold + 1 iron usually gives iron; a chef gets gold for sure. Never
 *                       above the best ingredient, so a chef cannot create quality out of plain ingredients.
 *  chef_food_amount     (AMOUNT, max 2.0): extra servings, like the other amounts (1.0 = x2, 2.0 = x3; fractions are a chance).
 *  chef_kitchen_helper  (PERCENT): aura of the CHEF. Other players within the configured radius cook with that fraction of the
 *                       chef's attributes: food amount x fraction, and the quality gap to the best ingredient x fraction
 *                       (rounded down, never random, so moving items in a crafting grid cannot reroll it). The best nearby
 *                       chef counts; auras never add up and never beat your own attributes.
 */
public final class ChefQuality {
    /** Best ingredient quality, stored on a Kaleidoscope pot/stockpot dish (cooked with nobody around) until a player takes it. */
    public static final String BEST_TAG = "waifingattributes_best";

    /** Set while Kaleidoscope's pot or stockpot finishes a recipe (see the kaleidoscope mixins). */
    private static final ThreadLocal<Boolean> KITCHEN = ThreadLocal.withInitial(() -> Boolean.FALSE);

    public static void kitchenStart() { KITCHEN.set(Boolean.TRUE); }
    public static void kitchenEnd() { KITCHEN.set(Boolean.FALSE); }

    // ------------------------------------------------------------------ quality

    /**
     * Called right after Quality Food rolled the quality of a crafted or cooked result from its ingredients.
     * With a player (crafting grids): the chef rule is applied now. Without one (Kaleidoscope pot and stockpot cook on their own):
     * the best ingredient is remembered on the dish and the rule is applied when a player takes it out.
     */
    public static void onQualityRolled(ItemStack result, Collection<ItemStack> ingredients, Player player) {
        if (result.isEmpty() || ingredients == null) return;
        int best = 0;
        for (ItemStack s : ingredients) if (s != null && !s.isEmpty()) best = Math.max(best, QualityBoost.level(s));
        if (best <= QualityBoost.level(result)) return;
        if (player instanceof ServerPlayer sp) {
            applyBest(sp, result, best);
        } else if (player == null && KITCHEN.get()) {
            result.getOrCreateTag().putInt(BEST_TAG, best);
        }
    }

    /** A Kaleidoscope dish handed to {@code receiver}: forget the stored best ingredient, applying the chef rule if they can. */
    public static void onDishTaken(ItemStack stack, ServerPlayer receiver) {
        if (stack.isEmpty() || !stack.hasTag() || !stack.getTag().contains(BEST_TAG)) return;
        int best = stack.getTag().getInt(BEST_TAG);
        stack.removeTagKey(BEST_TAG);
        if (receiver != null) applyBest(receiver, stack, best);
    }

    /** Raises {@code stack} toward {@code best}: all the way for a chef, a fraction of the gap for a kitchen helper. */
    private static void applyBest(ServerPlayer p, ItemStack stack, int best) {
        if (p instanceof FakePlayer) return;
        int cur = QualityBoost.level(stack);
        if (best <= cur) return;
        if (p.getAttributeValue(ModAttributes.CHEF_COOKING_QUALITY.get()) > 0.0D) {
            QualityBoost.raiseTo(stack, best);
            return;
        }
        double help = bestHelp(p, ModAttributes.CHEF_COOKING_QUALITY.get(), true);
        int levels = (int) Math.floor((best - cur) * help + 1.0E-6);
        if (levels > 0) QualityBoost.raiseTo(stack, cur + levels);
    }

    // ------------------------------------------------------------------ amount

    /** Extra servings for {@code count} items cooked by {@code p} (own amount or helped). Average = count x amount. */
    public static int extraServings(ServerPlayer p, int count) {
        if (p instanceof FakePlayer || count <= 0) return 0;
        double own = p.getAttributeValue(ModAttributes.CHEF_FOOD_AMOUNT.get());
        double value = Math.max(own, bestHelp(p, ModAttributes.CHEF_FOOD_AMOUNT.get(), false));
        value = Math.min(2.0D, value);
        if (value <= 0.0D) return 0;
        return ChanceUtil.scaleRandom(count, value, p.getRandom());
    }

    // ------------------------------------------------------------------ kitchen helper

    /**
     * Best help another player gives {@code p}: chef_kitchen_helper of that chef x their {@code attr}. For a SWITCH
     * ({@code isSwitch}) the attribute only has to be on, and the result is the helper fraction itself.
     */
    private static double bestHelp(ServerPlayer p, net.minecraft.world.entity.ai.attributes.Attribute attr, boolean isSwitch) {
        double radius = WaifingConfig.CHEF_HELPER_RADIUS.get();
        if (radius <= 0.0D) return 0.0D;
        double best = 0.0D;
        for (Player other : p.level().players()) {
            if (other == p || other instanceof FakePlayer || other.isSpectator() || other.distanceToSqr(p) > radius * radius) continue;
            double help = ChanceUtil.chance(other.getAttributeValue(ModAttributes.CHEF_KITCHEN_HELPER.get()));
            if (help <= 0.0D) continue;
            double v = other.getAttributeValue(attr);
            if (v <= 0.0D) continue;
            best = Math.max(best, isSwitch ? help : v * help);
        }
        return best;
    }

    private ChefQuality() {}
}
