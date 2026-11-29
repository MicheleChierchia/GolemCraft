package com.golemcraft.golemcraftmod.events;

import com.golemcraft.golemcraftmod.GolemCraft;

import com.golemcraft.golemcraftmod.client.renderer.FlowerGolemRenderer;
import com.golemcraft.golemcraftmod.registry.ModEntities;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = GolemCraft.MODID, value = Dist.CLIENT)
public class ClientEvents {
    
    public static final ModelLayerLocation FLOWER_GOLEM_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(GolemCraft.MODID, "flower_golem"), "main");
    public static final ModelLayerLocation FARMER_GOLEM_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(GolemCraft.MODID, "farmer_golem"), "main");
    public static final ModelLayerLocation FISHERMAN_GOLEM_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(GolemCraft.MODID, "fisherman_golem"), "main");
    public static final ModelLayerLocation LUMBERJACK_GOLEM_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(GolemCraft.MODID, "lumberjack_golem"), "main");
    public static final ModelLayerLocation DEPTH_GOLEM_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(GolemCraft.MODID, "depth_golem"), "main");
    public static final ModelLayerLocation EXPLORER_GOLEM_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(GolemCraft.MODID, "explorer_golem"), "main");
    public static final ModelLayerLocation LEVELER_GOLEM_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(GolemCraft.MODID, "leveler_golem"), "main");
    public static final ModelLayerLocation TOTEM_GOLEM_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(GolemCraft.MODID, "totem_golem"), "main");
    public static final ModelLayerLocation BEEKEEPER_GOLEM_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(GolemCraft.MODID, "beekeeper_golem"), "main");
    public static final ModelLayerLocation ALCHEMIST_GOLEM_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(GolemCraft.MODID, "alchemist_golem"), "main");
    public static final ModelLayerLocation ALCHEMIST_GOLEM_ROBE_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(GolemCraft.MODID, "alchemist_golem"), "robe");
    public static final ModelLayerLocation MARINE_GOLEM_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(GolemCraft.MODID, "marine_golem"), "main");
    public static final ModelLayerLocation NAVIGATOR_GOLEM_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(GolemCraft.MODID, "navigator_golem"), "main");

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.FLOWER_GOLEM.get(), FlowerGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.BASE_GOLEM.get(), com.golemcraft.golemcraftmod.client.renderer.BaseGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.FARMER_GOLEM.get(), com.golemcraft.golemcraftmod.client.renderer.FarmerGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.FISHERMAN_GOLEM.get(), com.golemcraft.golemcraftmod.client.renderer.FishermanGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.SOLDIER_GOLEM.get(), com.golemcraft.golemcraftmod.client.renderer.SoldierGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.LUMBERJACK_GOLEM.get(), com.golemcraft.golemcraftmod.client.renderer.LumberjackGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.DEPTH_GOLEM.get(), com.golemcraft.golemcraftmod.client.renderer.DepthGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.EXPLORER_GOLEM.get(), com.golemcraft.golemcraftmod.client.renderer.ExplorerGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.LEVELER_GOLEM.get(), com.golemcraft.golemcraftmod.client.renderer.LevelerGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.TOTEM_GOLEM.get(), com.golemcraft.golemcraftmod.client.renderer.TotemGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.BEEKEEPER_GOLEM.get(), com.golemcraft.golemcraftmod.client.renderer.BeekeeperGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.ALCHEMIST_GOLEM.get(), com.golemcraft.golemcraftmod.client.renderer.AlchemistGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.MARINE_GOLEM.get(), com.golemcraft.golemcraftmod.client.renderer.MarineGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.NAVIGATOR_GOLEM.get(), com.golemcraft.golemcraftmod.client.renderer.NavigatorGolemRenderer::new);
        event.registerBlockEntityRenderer(com.golemcraft.golemcraftmod.registry.ModBlockEntities.GOLEM_BEACON.get(), com.golemcraft.golemcraftmod.client.renderer.GolemBeaconRenderer::new);
        event.registerEntityRenderer(ModEntities.SONIC_BOOM_PROJECTILE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.HONEY_SPIT_PROJECTILE.get(), com.golemcraft.golemcraftmod.client.renderer.HoneySpitRenderer::new);
        event.registerEntityRenderer(ModEntities.GOLEM_FISHING_HOOK.get(), com.golemcraft.golemcraftmod.client.renderer.GolemFishingHookRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FLOWER_GOLEM_LAYER, com.golemcraft.golemcraftmod.client.model.BaseGolemModel::createBodyLayer);
        event.registerLayerDefinition(FARMER_GOLEM_LAYER, com.golemcraft.golemcraftmod.client.model.BaseGolemModel::createFarmerBodyLayer);
        event.registerLayerDefinition(FISHERMAN_GOLEM_LAYER, com.golemcraft.golemcraftmod.client.model.BaseGolemModel::createFishermanBodyLayer);
        event.registerLayerDefinition(LUMBERJACK_GOLEM_LAYER, com.golemcraft.golemcraftmod.client.model.BaseGolemModel::createLumberjackBodyLayer);
        event.registerLayerDefinition(DEPTH_GOLEM_LAYER, com.golemcraft.golemcraftmod.client.model.DepthGolemModel::createDepthBodyLayer);
        event.registerLayerDefinition(EXPLORER_GOLEM_LAYER, com.golemcraft.golemcraftmod.client.model.BaseGolemModel::createExplorerBodyLayer);
        event.registerLayerDefinition(LEVELER_GOLEM_LAYER, com.golemcraft.golemcraftmod.client.model.BaseGolemModel::createLevelerBodyLayer);
        event.registerLayerDefinition(TOTEM_GOLEM_LAYER, com.golemcraft.golemcraftmod.client.model.BaseGolemModel::createBodyLayer);
        event.registerLayerDefinition(BEEKEEPER_GOLEM_LAYER, com.golemcraft.golemcraftmod.client.model.BaseGolemModel::createBeekeeperBodyLayer);
        event.registerLayerDefinition(ALCHEMIST_GOLEM_LAYER, com.golemcraft.golemcraftmod.client.model.AlchemistGolemModel::createAlchemistBodyLayer);
        event.registerLayerDefinition(ALCHEMIST_GOLEM_ROBE_LAYER, com.golemcraft.golemcraftmod.client.model.AlchemistGolemModel::createAlchemistRobeLayer);
        event.registerLayerDefinition(MARINE_GOLEM_LAYER, com.golemcraft.golemcraftmod.client.model.BaseGolemModel::createBodyLayer);
        event.registerLayerDefinition(NAVIGATOR_GOLEM_LAYER, com.golemcraft.golemcraftmod.client.model.NavigatorGolemModel::createNavigatorBodyLayer);
    }
    
    public static class ModelLayers {}


    @SubscribeEvent
    public static void registerScreens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) {
        event.register(com.golemcraft.golemcraftmod.registry.ModBlockEntities.GOLEM_BEACON_MENU.get(), com.golemcraft.golemcraftmod.client.screen.GolemBeaconScreen::new);
    }

}
