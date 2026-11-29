package com.golemcraft.golemcraftmod.client.renderer;

import com.golemcraft.golemcraftmod.GolemCraft;
import com.golemcraft.golemcraftmod.client.model.NavigatorGolemModel;
import com.golemcraft.golemcraftmod.entity.BaseGolemEntity;
import com.golemcraft.golemcraftmod.entity.NavigatorGolemEntity;
import com.golemcraft.golemcraftmod.events.ClientEvents;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class NavigatorGolemRenderer extends BaseGolemRenderer {

    private static final Identifier NAVIGATOR_TEXTURE =
            Identifier.fromNamespaceAndPath(GolemCraft.MODID, "textures/entity/navigator_golem.png");

    public NavigatorGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new NavigatorGolemModel(context.bakeLayer(ClientEvents.NAVIGATOR_GOLEM_LAYER)));
        this.addLayer(new GolemEyesLayer(
                this,
                Identifier.fromNamespaceAndPath(GolemCraft.MODID, "textures/entity/navigator_golem_eyes.png"),
                state -> true));
    }

    @Override
    public void extractRenderState(BaseGolemEntity entity, BaseGolemRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        if (entity instanceof NavigatorGolemEntity nav) {
            state.isWaiting = nav.isStaying();
        }
    }

    @Override
    public Identifier getTextureLocation(BaseGolemRenderState state) {
        return NAVIGATOR_TEXTURE;
    }
}
