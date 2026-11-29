package com.waifing.waifingattributes.rogue;

import com.waifing.waifingattributes.ModAttributes;
import com.waifing.waifingattributes.WaifingAttributesMod;
import com.waifing.waifingattributes.compat.IronsSummons;
import com.waifing.waifingattributes.util.ChanceUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Stealth and combat attributes. All event driven (no ticks); with the attribute at 0 each handler leaves right away.
 *
 *  rogue_stealth    (PERCENT): mobs see you from a shorter distance. Vanilla detection range is range x visibility of the target and
 *                   Forge lets us scale that visibility (LivingVisibilityEvent): 0.5 = mobs notice you from half the distance.
 *  hunter_ambush    (AMOUNT, max 4.0): surprise hit. Extra damage on a mob that has no target and that nobody hurt in the last 5 seconds
 *                   (vanilla forgets the attacker after 100 ticks). The hit itself makes the mob aware, so it is one hit per encounter,
 *                   whoever lands it: it does not scale in multiplayer. Never against players.
 *  rogue_backstab   (AMOUNT, max 1.0): extra damage when the hit comes from behind (within 60 degrees). Melee and instant spells are judged
 *                   by your position, projectiles (arrows, bullets, spell projectiles) by their flight direction. Works on players too.
 *                   Backstab and ambush ADD UP: 1 + 1.0 + 4.0 = x6 at most.
 *  tamer_pet_damage (AMOUNT, max 3.0): extra damage of your pets (any OwnableEntity whose owner is you). Iron's summons are excluded:
 *                   they scale with irons_spellbooks:summon_damage. Pet health lives in {@link PetHealthHandler}.
 *  explorer_fall    (PERCENT): less fall damage, 1.0 = none.
 */
@Mod.EventBusSubscriber(modid = WaifingAttributesMod.MODID)
public final class RogueHandler {

    @SubscribeEvent
    public static void onVisibility(LivingEvent.LivingVisibilityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p instanceof FakePlayer) return;
        double stealth = ChanceUtil.chance(p.getAttributeValue(ModAttributes.ROGUE_STEALTH.get()));
        if (stealth > 0.0D) event.modifyVisibility(1.0D - stealth);
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        DamageSource src = event.getSource();
        if (src.is(DamageTypes.THORNS)) return;
        Entity attacker = src.getEntity();
        LivingEntity target = event.getEntity();

        if (attacker instanceof ServerPlayer p && !(p instanceof FakePlayer)) {
            double mult = 1.0D;
            double back = p.getAttributeValue(ModAttributes.ROGUE_BACKSTAB.get());
            if (back > 0.0D && fromBehind(src, p, target)) mult += back;
            double ambush = p.getAttributeValue(ModAttributes.HUNTER_AMBUSH.get());
            if (ambush > 0.0D && target instanceof Mob mob && mob.getTarget() == null && mob.getLastHurtByMob() == null) mult += ambush;
            if (mult > 1.0D) event.setAmount((float) (event.getAmount() * mult));
        } else if (attacker instanceof OwnableEntity pet && !IronsSummons.isSummon(attacker) && pet.getOwner() instanceof ServerPlayer owner) {
            double bonus = owner.getAttributeValue(ModAttributes.TAMER_PET_DAMAGE.get());
            if (bonus > 0.0D) event.setAmount((float) (event.getAmount() * (1.0D + bonus)));
        }
    }

    /** The damage travels the way the target faces = it comes from behind (within 60 degrees). */
    private static boolean fromBehind(DamageSource src, ServerPlayer p, LivingEntity target) {
        double dx, dz;
        Entity direct = src.getDirectEntity();
        Vec3 motion = direct instanceof Projectile ? direct.getDeltaMovement() : Vec3.ZERO;
        if (motion.x * motion.x + motion.z * motion.z > 1.0E-4D) { dx = motion.x; dz = motion.z; }
        else { dx = target.getX() - p.getX(); dz = target.getZ() - p.getZ(); }
        Vec3 look = target.getViewVector(1.0F);
        double len = Math.sqrt(dx * dx + dz * dz) * Math.sqrt(look.x * look.x + look.z * look.z);
        if (len < 1.0E-6D) return false;
        return (look.x * dx + look.z * dz) / len > 0.5D;
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p instanceof FakePlayer) return;
        double f = ChanceUtil.chance(p.getAttributeValue(ModAttributes.EXPLORER_FALL.get()));
        if (f > 0.0D) event.setDamageMultiplier((float) (event.getDamageMultiplier() * (1.0D - f)));
    }

    private RogueHandler() {}
}
