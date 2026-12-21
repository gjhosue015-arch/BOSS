package com.example.vharok.entity;

import com.example.vharok.registry.ModEntities;
import com.example.vharok.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundSource;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;

/** Vharok, el Demonio Runico: jefe principal (100 HP). */
public class VharokEntity extends Monster implements GeoEntity {
    private static final int MAX_WORMS = 8; // limite anti-lag
    private static final DustParticleOptions PURPLE =
            new DustParticleOptions(new Vector3f(0.55f, 0.1f, 0.9f), 2.0f);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bar = new ServerBossEvent(Component.literal("Vharok"),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);

    private int spawnTicks = 80;
    private int portalCd = 140, rainCd = 220;
    private int portalWarm = 0, rainWarm = 0;
    private final List<BlockPos> marks = new ArrayList<>();

    public VharokEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 200;
        this.setNoAi(true); // congelado durante la cinematica
    }

    public static AttributeSupplier.Builder attrs() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 100.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true) {
            @Override
            protected void checkAndPerformAttack(LivingEntity target, double dist) {
                if (dist <= this.getAttackReachSqr(target) && this.isTimeToAttack()) {
                    VharokEntity.this.triggerAnim("main", "melee");
                    VharokEntity.this.level().playSound(null, VharokEntity.this.blockPosition(),
                            ModSounds.ATTACK.get(), SoundSource.HOSTILE, 2f, 1f);
                }
                super.checkAndPerformAttack(target, dist);
            }
        });
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 32f));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || isDeadOrDying()) return;
        ServerLevel sl = (ServerLevel) level();

        // ---- CINEMATICA DE APARICION ----
        if (spawnTicks > 0) {
            if (spawnTicks == 80) triggerAnim("main", "spawn");
            setInvulnerable(true);
            if (spawnTicks % 10 == 0)
                sl.playSound(null, blockPosition(), ModSounds.RUMBLE.get(), SoundSource.HOSTILE, 3f, 0.8f);
            sl.sendParticles(PURPLE, getX(), getY() + 1, getZ(), 25, 1.5, 1.5, 1.5, 0);
            sl.sendParticles(ParticleTypes.PORTAL, getX(), getY() + 1, getZ(), 40, 1, 1.5, 1, 0.5);
            if (--spawnTicks == 0) {
                setInvulnerable(false);
                setNoAi(false);
            }
            return;
        }

        // ---- HABILIDADES ----
        if (getTarget() != null) {
            if (portalWarm == 0 && rainWarm == 0 && --portalCd <= 0) startPortals();
            if (portalWarm == 0 && rainWarm == 0 && --rainCd <= 0) startRain();
        }
        if (portalWarm > 0) {
            for (BlockPos p : marks)
                sl.sendParticles(ParticleTypes.PORTAL, p.getX() + .5, p.getY() + 1, p.getZ() + .5, 12, .5, 1, .5, .2);
            if (--portalWarm == 0) {
                spawnWorms(sl);
                marks.clear();
                portalCd = 240;
            }
        }
        if (rainWarm > 0) {
            for (BlockPos p : marks) ring(sl, p); // aviso en el suelo
            if (--rainWarm == 0) {
                dropSwords(sl);
                marks.clear();
                rainCd = 300;
            }
        }
    }

    private void startPortals() {
        triggerAnim("main", "portal");
        playSound(ModSounds.PORTAL.get(), 3f, 1f);
        portalWarm = 40;
        marks.clear();
        for (int i = 0; i < 3; i++)
            marks.add(blockPosition().offset(random.nextInt(11) - 5, 0, random.nextInt(11) - 5));
    }

    private void spawnWorms(ServerLevel sl) {
        int alive = sl.getEntitiesOfClass(VoidWormEntity.class, getBoundingBox().inflate(40)).size();
        for (BlockPos p : marks) {
            if (alive >= MAX_WORMS) break;
            VoidWormEntity w = ModEntities.WORM.get().create(sl);
            if (w == null) continue;
            w.moveTo(p.getX() + .5, p.getY(), p.getZ() + .5, random.nextFloat() * 360f, 0f);
            w.setTarget(getTarget());
            sl.addFreshEntity(w);
            alive++;
        }
    }

    private void startRain() {
        LivingEntity t = getTarget();
        if (t == null) return;
        triggerAnim("main", "rain");
        playSound(ModSounds.SWORD_WARN.get(), 3f, 1f);
        rainWarm = 50;
        marks.clear();
        marks.add(t.blockPosition());
        for (int i = 0; i < 9; i++)
            marks.add(t.blockPosition().offset(random.nextInt(13) - 6, 0, random.nextInt(13) - 6));
    }

    private void ring(ServerLevel sl, BlockPos p) {
        for (int a = 0; a < 16; a++) {
            double r = a * Math.PI / 8;
            sl.sendParticles(PURPLE, p.getX() + .5 + Math.cos(r) * 1.8, p.getY() + 1.1,
                    p.getZ() + .5 + Math.sin(r) * 1.8, 1, 0, 0, 0, 0);
        }
    }

    private void dropSwords(ServerLevel sl) {
        for (BlockPos p : marks) {
            FallingBlackSword s = ModEntities.SWORD.get().create(sl);
            if (s == null) continue;
            s.moveTo(p.getX() + .5, p.getY() + 20, p.getZ() + .5);
            s.owner = this;
            sl.addFreshEntity(s);
        }
    }

    // ---- BARRA DE JEFE ----
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bar.setProgress(this.getHealth() / this.getMaxHealth());
        for (ServerPlayer p : ((ServerLevel) level()).players()) {
            if (distanceToSqr(p) < 48 * 48) bar.addPlayer(p);
            else bar.removePlayer(p);
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        bar.removeAllPlayers();
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        bar.removeAllPlayers();
    }

    // Muerte lenta para que se vea la animacion
    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.deathTime >= 80 && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override protected SoundEvent getAmbientSound() { return ModSounds.AMBIENT.get(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return ModSounds.DEATH.get(); }

    // ---- GECKOLIB ----
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<VharokEntity>(this, "main", 5, state -> {
            if (this.isDeadOrDying())
                return state.setAndContinue(RawAnimation.begin().thenPlayAndHold("animation.vharok.death"));
            if (state.isMoving())
                return state.setAndContinue(RawAnimation.begin().thenLoop("animation.vharok.walk"));
            return state.setAndContinue(RawAnimation.begin().thenLoop("animation.vharok.idle"));
        })
                .triggerableAnim("spawn", RawAnimation.begin().then("animation.vharok.spawn", Animation.LoopType.PLAY_ONCE))
                .triggerableAnim("melee", RawAnimation.begin().then("animation.vharok.melee", Animation.LoopType.PLAY_ONCE))
                .triggerableAnim("portal", RawAnimation.begin().then("animation.vharok.portal", Animation.LoopType.PLAY_ONCE))
                .triggerableAnim("rain", RawAnimation.begin().then("animation.vharok.rain", Animation.LoopType.PLAY_ONCE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
