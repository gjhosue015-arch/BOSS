package com.example.vharok.item;

import com.example.vharok.Vharok;
import com.example.vharok.registry.ModSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Katana negra: stats de Netherite + corte morado proyectado (clic derecho). */
public class BlackKatanaItem extends SwordItem implements GeoItem {
    private static final DustParticleOptions PURPLE =
            new DustParticleOptions(new Vector3f(0.55f, 0.1f, 0.9f), 1.6f);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Supplier<Object> renderProvider = GeoItem.makeRenderer(this);

    public BlackKatanaItem() {
        super(Tiers.NETHERITE, 3, -2.4f, new Item.Properties().fireResistant());
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.level() instanceof ServerLevel sl) {
            triggerAnim(attacker, GeoItem.getOrAssignId(stack, sl), "main", "swing");
            sl.playSound(null, attacker.blockPosition(), ModSounds.KATANA_SWING.get(), SoundSource.PLAYERS, 1f, 1f);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.pass(stack);

        if (level instanceof ServerLevel sl) {
            triggerAnim(player, GeoItem.getOrAssignId(stack, sl), "main", "slash");
            sl.playSound(null, player.blockPosition(), ModSounds.KATANA_SLASH.get(), SoundSource.PLAYERS, 1.2f, 1f);

            Vec3 eye = player.getEyePosition();
            Vec3 dir = player.getLookAngle();
            Set<LivingEntity> hit = new HashSet<>();
            for (int i = 1; i <= 10; i++) {
                Vec3 pt = eye.add(dir.scale(i));
                sl.sendParticles(PURPLE, pt.x, pt.y, pt.z, 6, 0.1, 0.5, 0.1, 0);
                sl.sendParticles(ParticleTypes.SWEEP_ATTACK, pt.x, pt.y, pt.z, 1, 0, 0, 0, 0);
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(pt, pt).inflate(1.0),
                        t -> t != player)) {
                    if (hit.add(e)) e.hurt(sl.damageSources().playerAttack(player), 8f);
                }
            }
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
        player.getCooldowns().addCooldown(this, 30);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    // ---- GECKOLIB ----
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<BlackKatanaItem>(this, "main", 0, state -> PlayState.STOP)
                .triggerableAnim("swing", RawAnimation.begin().then("animation.katana.swing", Animation.LoopType.PLAY_ONCE))
                .triggerableAnim("slash", RawAnimation.begin().then("animation.katana.slash", Animation.LoopType.PLAY_ONCE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void createRenderer(Consumer<Object> consumer) {
    }

    @Override
    public Supplier<Object> getRenderProvider() {
        return renderProvider;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private GeoItemRenderer<BlackKatanaItem> renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new GeoItemRenderer<>(
                            new DefaultedItemGeoModel<>(new ResourceLocation(Vharok.ID, "black_katana")));
                    this.renderer.addRenderLayer(new AutoGlowingGeoLayer<>(this.renderer)); // aura
                }
                return this.renderer;
            }
        });
    }
}
