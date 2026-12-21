package com.example.vharok.block;

import com.example.vharok.entity.VharokEntity;
import com.example.vharok.registry.ModEntities;
import com.example.vharok.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

public class AltarBlock extends Block {
    public AltarBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(-1.0f, 3600000.0f)
                .lightLevel(s -> 8)
                .noLootTable());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        ServerLevel sl = (ServerLevel) level;

        if (!sl.getEntitiesOfClass(VharokEntity.class, new AABB(pos).inflate(80)).isEmpty()) {
            player.displayClientMessage(Component.literal("Una presencia ya habita aqui..."), true);
            return InteractionResult.SUCCESS;
        }

        VharokEntity boss = ModEntities.VHAROK.get().create(sl);
        if (boss == null) return InteractionResult.FAIL;
        boss.moveTo(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 0f, 0f);
        sl.addFreshEntity(boss);

        sl.playSound(null, pos, ModSounds.SPAWN.get(), SoundSource.HOSTILE, 4f, 1f);
        // "temblor"/pausa breve para los jugadores cercanos
        for (Player p : sl.getEntitiesOfClass(Player.class, new AABB(pos).inflate(30))) {
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 10, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
        }
        return InteractionResult.CONSUME;
    }
}
