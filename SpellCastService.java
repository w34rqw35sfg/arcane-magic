package com.ultimatearcane.magic.magic;

import com.ultimatearcane.magic.ManaService;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;

public final class SpellCastService {
    private SpellCastService() {}

    public static boolean cast(ServerPlayerEntity player, SpellType spell) {
        if (player.getItemCooldownManager().isCoolingDown(player.getMainHandStack().getItem())) return false;
        if (!ManaService.spend(player, spell.manaCost())) {
            player.sendMessage(net.minecraft.text.Text.literal("§5Not enough mana. §d" + ManaService.get(player) + "/" + ManaService.MAX_MANA), true);
            return false;
        }
        player.getItemCooldownManager().set(player.getMainHandStack().getItem(), spell.cooldown());
        ServerWorld world = player.getServerWorld();
        Vec3d origin = player.getEyePos();
        Vec3d direction = player.getRotationVec(1.0f).normalize();
        switch (spell) {
            case FIREBOLT -> firebolt(world, player, origin, direction);
            case FROST_NOVA -> frostNova(world, player);
            case VOID_LANCE -> voidLance(world, player, origin, direction);
        }
        player.sendMessage(net.minecraft.text.Text.literal("§d" + spell.displayName() + " §7• §b" + ManaService.get(player) + " mana"), true);
        return true;
    }

    private static void firebolt(ServerWorld world, ServerPlayerEntity caster, Vec3d origin, Vec3d direction) {
        Vec3d end = origin.add(direction.multiply(18));
        for (int i = 1; i <= 28; i++) {
            Vec3d p = origin.lerp(end, i / 28.0);
            world.spawnParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 5, .12, .12, .12, .015);
            if (i % 3 == 0) world.spawnParticles(ParticleTypes.LAVA, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        world.spawnParticles(ParticleTypes.EXPLOSION, end.x, end.y, end.z, 1, 0, 0, 0, 0);
        world.playSound(null, caster.getBlockPos(), SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 1.1f, .8f);
        hitFirst(world, caster, origin, direction, 18, 1.2, 7.0f, false);
    }

    private static void frostNova(ServerWorld world, ServerPlayerEntity caster) {
        Vec3d center = caster.getPos();
        for (int ring = 1; ring <= 4; ring++) {
            double radius = ring * 1.45;
            for (int i = 0; i < 48; i++) {
                double angle = (Math.PI * 2 * i / 48.0) + ring * .18;
                double x = center.x + Math.cos(angle) * radius;
                double z = center.z + Math.sin(angle) * radius;
                world.spawnParticles(ParticleTypes.SNOWFLAKE, x, center.y + .15 * ring, z, 3, .08, .12, .08, .01);
                if (i % 6 == 0) world.spawnParticles(ParticleTypes.END_ROD, x, center.y + .2, z, 1, 0, .15, 0, .01);
            }
        }
        world.spawnParticles(ParticleTypes.SNOWFLAKE, center.x, center.y + 1, center.z, 100, 2.2, 1, 2.2, .08);
        world.playSound(null, caster.getBlockPos(), SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.PLAYERS, 1.5f, .65f);
        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, caster.getBoundingBox().expand(5), e -> e != caster && e.isAlive())) {
            target.damage(world.getDamageSources().freeze(), 4.0f);
            target.setFrozenTicks(Math.max(target.getFrozenTicks(), 100));
            Vec3d knock = target.getPos().subtract(center).normalize().multiply(.7);
            target.addVelocity(knock.x, .25, knock.z);
            target.velocityModified = true;
        }
    }

    private static void voidLance(ServerWorld world, ServerPlayerEntity caster, Vec3d origin, Vec3d direction) {
        Vec3d end = origin.add(direction.multiply(22));
        for (int i = 1; i <= 36; i++) {
            Vec3d p = origin.lerp(end, i / 36.0);
            double pulse = .10 + .07 * Math.sin(i * .9);
            world.spawnParticles(ParticleTypes.PORTAL, p.x, p.y, p.z, 7, pulse, pulse, pulse, .04);
            if (i % 4 == 0) world.spawnParticles(ParticleTypes.REVERSE_PORTAL, p.x, p.y, p.z, 2, .12, .12, .12, .01);
        }
        world.spawnParticles(ParticleTypes.DRAGON_BREATH, end.x, end.y, end.z, 45, .55, .55, .55, .025);
        world.playSound(null, caster.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.3f, .55f);
        hitFirst(world, caster, origin, direction, 22, .9, 10.0f, true);
    }

    private static void hitFirst(ServerWorld world, ServerPlayerEntity caster, Vec3d origin, Vec3d direction,
                                 double range, double radius, float damage, boolean voidPull) {
        Box search = new Box(origin, origin.add(direction.multiply(range))).expand(radius);
        LivingEntity target = world.getEntitiesByClass(LivingEntity.class, search,
                        e -> e != caster && e.isAlive())
                .stream().filter(e -> {
                    Vec3d to = e.getBoundingBox().getCenter().subtract(origin);
                    double along = to.dotProduct(direction);
                    return along > 0 && along <= range && to.subtract(direction.multiply(along)).length() <= radius;
                }).min(Comparator.comparingDouble(e -> e.squaredDistanceTo(caster))).orElse(null);
        if (target != null) {
            target.damage(world.getDamageSources().magic(), damage);
            if (voidPull) {
                Vec3d pull = caster.getPos().subtract(target.getPos()).normalize().multiply(.8);
                target.addVelocity(pull.x, .15, pull.z);
                target.velocityModified = true;
            }
        }
    }
}
