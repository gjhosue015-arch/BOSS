package com.example.vharok.entity;

import com.example.vharok.registry.ModSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Espada negra que cae del cielo e impacta en el aviso del suelo. */
public class FallingBlackSword extends Entity implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public LivingEntity owner;

    public FallingBlackSword(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        this.move(MoverType.SELF, new Vec3(0, -0.9, 0));
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.SQUID_INK, getX(), getY() + 1, getZ(), 0, 0, 0);
            return;
        }
        if (this.onGround() || this.tickCount > 100) {
            ServerLevel sl = (ServerLevel) level();
            sl.playSound(null, blockPosition(), ModSounds.SWORD_IMPACT.get(), SoundSource.HOSTILE, 2f, 1f);
            sl.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 3, .5, .2, .5, 0);
            sl.sendParticles(new DustParticleOptions(new Vector3f(0.55f, 0.1f, 0.9f), 2f),
                    getX(), getY() + .3, getZ(), 40, 1, .3, 1, .1);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(2, 1, 2),
                    t -> !(t instanceof VharokEntity) && !(t instanceof VoidWormEntity))) {
                e.hurt(damageSources().mobAttack(owner), 12f);
            }
            discard();
        }
    }

    @Override protected void defineSynchedData() {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<FallingBlackSword>(this, "main", 0, state ->
                state.setAndContinue(RawAnimation.begin().thenLoop("animation.sword.fall"))));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
