package com.waifing.waifingattributes.rogue;

import com.waifing.waifingattributes.ModAttributes;
import com.waifing.waifingattributes.WaifingAttributesMod;
import com.waifing.waifingattributes.compat.IronsSummons;
import com.waifing.waifingattributes.util.ChanceUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.AnimalTameEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

/**
 * tamer_pet_health (PERCENT, max 1.0): your pets get +value of their base max health (1.0 = double). A MULTIPLY_BASE modifier
 * with a fixed UUID on the pet's max health; it is saved with the pet, so it stays while the owner is offline.
 *
 * The value follows the owner's attribute and is refreshed, never per tick, when: the pet is tamed, the pet is loaded with
 * its owner online, the owner logs in (pets loaded around them), the owner right-clicks the pet, or the pet gets hurt.
 * The health RATIO is kept on every change (a pet at full health stays at full health). Iron's Spellbooks summons are excluded.
 */
@Mod.EventBusSubscriber(modid = WaifingAttributesMod.MODID)
public final class PetHealthHandler {
    private static final UUID ID = UUID.fromString("6f1c3b52-8e4a-4d2b-9a7e-3c5d1e2f4a60");

    @SubscribeEvent
    public static void onTame(AnimalTameEvent event) {
        if (event.getTamer() instanceof ServerPlayer p && !(p instanceof FakePlayer)) refresh(event.getAnimal(), p);
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        Entity e = event.getEntity();
        ServerPlayer owner = ownerOf(e);
        if (owner != null) refresh((LivingEntity) e, owner);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p instanceof FakePlayer) return;
        UUID id = p.getUUID();
        for (LivingEntity pet : p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(128.0D),
                le -> le instanceof OwnableEntity o && id.equals(o.getOwnerUUID()))) {
            refresh(pet, p);
        }
    }

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Entity e = event.getTarget();
        if (e instanceof LivingEntity le && e instanceof OwnableEntity o && p.getUUID().equals(o.getOwnerUUID())) refresh(le, p);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity e = event.getEntity();
        if (!(e instanceof OwnableEntity) || e.level().isClientSide()) return;
        ServerPlayer owner = ownerOf(e);
        if (owner != null) refresh(e, owner);
    }

    /** Online owner of a pet (any dimension), or null. */
    private static ServerPlayer ownerOf(Entity e) {
        if (!(e instanceof LivingEntity) || !(e instanceof OwnableEntity o) || e instanceof Player || IronsSummons.isSummon(e)) return null;
        UUID id = o.getOwnerUUID();
        MinecraftServer server = e.getServer();
        if (id == null || server == null) return null;
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        return p instanceof FakePlayer ? null : p;
    }

    private static void refresh(LivingEntity pet, ServerPlayer owner) {
        if (IronsSummons.isSummon(pet) || !pet.isAlive()) return;
        AttributeInstance inst = pet.getAttribute(Attributes.MAX_HEALTH);
        if (inst == null) return;
        double want = ChanceUtil.chance(owner.getAttributeValue(ModAttributes.TAMER_PET_HEALTH.get()));
        AttributeModifier cur = inst.getModifier(ID);
        double have = cur == null ? 0.0D : cur.getAmount();
        if (Math.abs(want - have) < 1.0E-6D) return;

        float oldMax = pet.getMaxHealth();
        float ratio = oldMax > 0.0F ? Math.min(1.0F, pet.getHealth() / oldMax) : 1.0F;
        if (cur != null) inst.removeModifier(ID);
        if (want > 0.0D) inst.addPermanentModifier(new AttributeModifier(ID, "waifingattributes:tamer_pet_health", want, AttributeModifier.Operation.MULTIPLY_BASE));
        pet.setHealth(Math.max(0.5F, ratio * pet.getMaxHealth()));
    }

    private PetHealthHandler() {}
}
