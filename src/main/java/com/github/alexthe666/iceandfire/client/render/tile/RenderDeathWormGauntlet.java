package com.github.alexthe666.iceandfire.client.render.tile;

import com.github.alexthe666.iceandfire.client.model.ModelDeathWormGauntlet;
import com.github.alexthe666.iceandfire.client.render.entity.RenderDeathWorm;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import com.mojang.blaze3d.vertex.PoseStack;
import org.jetbrains.annotations.NotNull;

public class RenderDeathWormGauntlet extends BlockEntityWithoutLevelRenderer {
    private static final ModelDeathWormGauntlet MODEL = new ModelDeathWormGauntlet();
    private static final RenderType RT_RED = RenderType.entityCutout(RenderDeathWorm.TEXTURE_RED);
    private static final RenderType RT_WHITE = RenderType.entityCutout(RenderDeathWorm.TEXTURE_WHITE);
    private static final RenderType RT_YELLOW = RenderType.entityCutout(RenderDeathWorm.TEXTURE_YELLOW);

    public RenderDeathWormGauntlet(BlockEntityRenderDispatcher p_172550_, EntityModelSet p_172551_) {
        super(p_172550_, p_172551_);
    }

    @Override
    public void renderByItem(ItemStack stack, @NotNull ItemDisplayContext type, @NotNull PoseStack stackIn, @NotNull MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn) {
        RenderType texture;

        if (stack.getItem() == IafItemRegistry.DEATHWORM_GAUNTLET_RED.get()) {
            texture = RT_RED;
        } else if (stack.getItem() == IafItemRegistry.DEATHWORM_GAUNTLET_WHITE.get()) {
            texture = RT_WHITE;
        } else {
            texture = RT_YELLOW;
        }
        stackIn.pushPose();
        stackIn.translate(0.5F, 0.5F, 0.5F);
        stackIn.pushPose();
        stackIn.pushPose();
        MODEL.animate(stack, Minecraft.getInstance().getTimer().getRealtimeDeltaTicks());
        MODEL.renderToBuffer(stackIn, bufferIn.getBuffer(texture), combinedLightIn, combinedOverlayIn, -1);
        stackIn.popPose();
        stackIn.popPose();
        stackIn.popPose();
    }
}
