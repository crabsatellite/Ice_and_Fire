package com.github.alexthe666.iceandfire.client.render.tile;

import com.github.alexthe666.iceandfire.client.model.ModelDragonEgg;
import com.github.alexthe666.iceandfire.client.render.entity.RenderDragonEgg;
import com.github.alexthe666.iceandfire.client.render.entity.RenderMyrmexEgg;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityPodium;
import com.github.alexthe666.iceandfire.enums.EnumDragonEgg;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import com.github.alexthe666.iceandfire.item.ItemDragonEgg;
import com.github.alexthe666.iceandfire.item.ItemMyrmexEgg;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.common.NeoForge;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.jetbrains.annotations.NotNull;

public class RenderPodium<T extends TileEntityPodium> implements BlockEntityRenderer<T> {

    private static final RenderType EGG_RT_RED = RenderType.entityCutout(RenderDragonEgg.EGG_RED);
    private static final RenderType EGG_RT_GREEN = RenderType.entityCutout(RenderDragonEgg.EGG_GREEN);
    private static final RenderType EGG_RT_BRONZE = RenderType.entityCutout(RenderDragonEgg.EGG_BRONZE);
    private static final RenderType EGG_RT_GREY = RenderType.entityCutout(RenderDragonEgg.EGG_GREY);
    private static final RenderType EGG_RT_BLUE = RenderType.entityCutout(RenderDragonEgg.EGG_BLUE);
    private static final RenderType EGG_RT_WHITE = RenderType.entityCutout(RenderDragonEgg.EGG_WHITE);
    private static final RenderType EGG_RT_SAPPHIRE = RenderType.entityCutout(RenderDragonEgg.EGG_SAPPHIRE);
    private static final RenderType EGG_RT_SILVER = RenderType.entityCutout(RenderDragonEgg.EGG_SILVER);
    private static final RenderType EGG_RT_ELECTRIC = RenderType.entityCutout(RenderDragonEgg.EGG_ELECTRIC);
    private static final RenderType EGG_RT_AMYTHEST = RenderType.entityCutout(RenderDragonEgg.EGG_AMYTHEST);
    private static final RenderType EGG_RT_COPPER = RenderType.entityCutout(RenderDragonEgg.EGG_COPPER);
    private static final RenderType EGG_RT_BLACK = RenderType.entityCutout(RenderDragonEgg.EGG_BLACK);
    private static final RenderType EGG_RT_MYRMEX_JUNGLE = RenderType.entityCutout(RenderMyrmexEgg.EGG_JUNGLE);
    private static final RenderType EGG_RT_MYRMEX_DESERT = RenderType.entityCutout(RenderMyrmexEgg.EGG_DESERT);

    public RenderPodium(BlockEntityRendererProvider.Context context) {

    }

    protected static RenderType getEggTexture(EnumDragonEgg type) {
        return switch (type) {
            default -> EGG_RT_RED;
            case GREEN -> EGG_RT_GREEN;
            case BRONZE -> EGG_RT_BRONZE;
            case GRAY -> EGG_RT_GREY;
            case BLUE -> EGG_RT_BLUE;
            case WHITE -> EGG_RT_WHITE;
            case SAPPHIRE -> EGG_RT_SAPPHIRE;
            case SILVER -> EGG_RT_SILVER;
            case ELECTRIC -> EGG_RT_ELECTRIC;
            case AMYTHEST -> EGG_RT_AMYTHEST;
            case COPPER -> EGG_RT_COPPER;
            case BLACK -> EGG_RT_BLACK;
        };
    }

    @Override
    public void render(@NotNull T entity, float partialTicks, @NotNull PoseStack matrixStackIn, @NotNull MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn) {
        ModelDragonEgg model = new ModelDragonEgg();
        TileEntityPodium podium = entity;

        if (!podium.getItem(0).isEmpty()) {
            if (podium.getItem(0).getItem() instanceof ItemDragonEgg) {
                ItemDragonEgg item = (ItemDragonEgg) podium.getItem(0).getItem();
                matrixStackIn.pushPose();
                matrixStackIn.translate(0.5F, 0.475F, 0.5F);
                matrixStackIn.pushPose();
                matrixStackIn.pushPose();
                model.renderPodium();
                model.renderToBuffer(matrixStackIn, bufferIn.getBuffer(RenderPodium.getEggTexture(item.type)), combinedLightIn, combinedOverlayIn, -1);
                matrixStackIn.popPose();
                matrixStackIn.popPose();
                matrixStackIn.popPose();
            } else if (podium.getItem(0).getItem() instanceof ItemMyrmexEgg) {
                boolean jungle = podium.getItem(0).getItem() == IafItemRegistry.MYRMEX_JUNGLE_EGG.get();
                matrixStackIn.pushPose();
                matrixStackIn.translate(0.5F, 0.475F, 0.5F);
                matrixStackIn.pushPose();
                matrixStackIn.pushPose();
                model.renderPodium();
                model.renderToBuffer(matrixStackIn, bufferIn.getBuffer(jungle ? EGG_RT_MYRMEX_JUNGLE : EGG_RT_MYRMEX_DESERT), combinedLightIn, combinedOverlayIn, -1);
                matrixStackIn.popPose();
                matrixStackIn.popPose();
                matrixStackIn.popPose();
            } else if (!podium.getItem(0).isEmpty()) {
                //if (net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new RenderPodiumItemEvent(this, podium, f, x, y, z))) {
                matrixStackIn.pushPose();
                float f2 = ((float) podium.prevTicksExisted + (podium.ticksExisted - podium.prevTicksExisted) * partialTicks);
                float f3 = Mth.sin(f2 / 10.0F) * 0.1F + 0.1F;
                matrixStackIn.translate(0.5F, 1.55F + f3, 0.5F);
                float f4 = (f2 / 20.0F);
                matrixStackIn.mulPose(Axis.YP.rotation(f4));
                matrixStackIn.pushPose();
                matrixStackIn.translate(0, 0.2F, 0);
                matrixStackIn.scale(0.65F, 0.65F, 0.65F);
                Minecraft.getInstance().getItemRenderer().renderStatic(podium.getItem(0), ItemDisplayContext.FIXED, combinedLightIn, combinedOverlayIn, matrixStackIn, bufferIn, podium.getLevel(), 0);
                matrixStackIn.popPose();
                matrixStackIn.popPose();
                //}
            }
        }

    }
}
