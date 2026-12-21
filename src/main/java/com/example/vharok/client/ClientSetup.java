package com.example.vharok.client;

import com.example.vharok.Vharok;
import com.example.vharok.entity.FallingBlackSword;
import com.example.vharok.entity.VharokEntity;
import com.example.vharok.entity.VoidWormEntity;
import com.example.vharok.registry.ModEntities;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

@Mod.EventBusSubscriber(modid = Vharok.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModEntities.VHAROK.get(), ctx -> {
            GeoEntityRenderer<VharokEntity> r = new GeoEntityRenderer<>(ctx,
                    new DefaultedEntityGeoModel<VharokEntity>(new ResourceLocation(Vharok.ID, "vharok")));
            r.addRenderLayer(new AutoGlowingGeoLayer<>(r)); // aura / runas brillantes
            return r;
        });
        e.registerEntityRenderer(ModEntities.WORM.get(), ctx -> new GeoEntityRenderer<>(ctx,
                new DefaultedEntityGeoModel<VoidWormEntity>(new ResourceLocation(Vharok.ID, "void_worm"))));
        e.registerEntityRenderer(ModEntities.SWORD.get(), ctx -> new GeoEntityRenderer<>(ctx,
                new DefaultedEntityGeoModel<FallingBlackSword>(new ResourceLocation(Vharok.ID, "black_sword"))));
    }
}
