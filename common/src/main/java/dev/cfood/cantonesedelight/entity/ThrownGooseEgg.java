package dev.cfood.cantonesedelight.entity;

import dev.cfood.cantonesedelight.registry.ModEntities;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Thrown goose egg. Follows vanilla {@code ThrownEgg}: the same lobbed arc, break particles and
 * 1/8 hatch roll (1/32 for four), but the hatchling is a domestic gosling instead of a chicken.
 */
public final class ThrownGooseEgg extends ThrowableItemProjectile {
    private static final EntityDimensions ZERO_SIZED_DIMENSIONS = EntityDimensions.fixed(0.0F, 0.0F);

    public ThrownGooseEgg(EntityType<? extends ThrownGooseEgg> type, Level level) { super(type, level); }
    public ThrownGooseEgg(Level level, LivingEntity owner) { super(ModEntities.THROWN_GOOSE_EGG.get(), owner, level); }
    public ThrownGooseEgg(Level level, double x, double y, double z) { super(ModEntities.THROWN_GOOSE_EGG.get(), x, y, z, level); }

    @Override public void handleEntityEvent(byte id) {
        if (id == 3) {
            for (int i = 0; i < 8; i++) {
                level().addParticle(new ItemParticleOption(ParticleTypes.ITEM, getItem()),
                    getX(), getY(), getZ(),
                    (random.nextFloat() - 0.5D) * 0.08D, (random.nextFloat() - 0.5D) * 0.08D, (random.nextFloat() - 0.5D) * 0.08D);
            }
        }
    }

    @Override protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        result.getEntity().hurt(damageSources().thrown(this, getOwner()), 0.0F);
    }

    @Override protected void onHit(HitResult result) {
        super.onHit(result);
        if (level().isClientSide) return;
        if (random.nextInt(8) == 0) {
            int count = random.nextInt(32) == 0 ? 4 : 1;
            for (int i = 0; i < count; i++) {
                var gosling = ModEntities.GOOSE.get().create(level());
                if (gosling == null) continue;
                gosling.setAge(-24000);
                gosling.setDomestic(true);
                gosling.moveTo(getX(), getY(), getZ(), getYRot(), 0.0F);
                if (!gosling.fudgePositionAfterSizeChange(ZERO_SIZED_DIMENSIONS)) break;
                level().addFreshEntity(gosling);
            }
        }
        level().broadcastEntityEvent(this, (byte) 3);
        discard();
    }

    @Override protected Item getDefaultItem() { return ModItems.GOOSE_EGG.get(); }
}
