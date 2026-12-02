package net.donila.friend.client;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.owner.Цвета;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.util.Identifier;

/** Цветной ошейник на шее Бори. */
@Environment(EnvType.CLIENT)
public final class CollarLayer extends FeatureRenderer<WalkerEntity, PlayerEntityModel<WalkerEntity>> {
    private static final Identifier ТКАНЬ = McFriend.id("textures/entity/collar.png");
    private static final int СВЕТ = 15728880;

    public CollarLayer(FeatureRendererContext<WalkerEntity, PlayerEntityModel<WalkerEntity>> context) {
        super(context);
    }

    @Override
    public void render(
        MatrixStack pose,
        VertexConsumerProvider buffers,
        int packedLight,
        WalkerEntity who,
        float limbSwing,
        float limbSwingAmount,
        float partialTick,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        if (!(who instanceof BoryaEntity боря) || who.isInvisible()) {
            return;
        }

        int цвет = боря.цветОшейника();
        int аргб = 0xFF000000 | Цвета.красный(цвет) << 16 | Цвета.зелёный(цвет) << 8 | Цвета.синий(цвет);
        VertexConsumer buffer = buffers.getBuffer(RenderLayer.getEntityCutoutNoCull(ТКАНЬ));
        pose.push();
        this.getContextModel().body.rotate(pose);
        Entry место = pose.peek();
        float x0 = -4.35F / 16.0F;
        float x1 = 4.35F / 16.0F;
        float y0 = -0.65F / 16.0F;
        float y1 = 0.85F / 16.0F;
        float z0 = -2.35F / 16.0F;
        float z1 = 2.35F / 16.0F;
        this.сторона(buffer, место, аргб, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0, 0.0F, 0.0F, -1.0F);
        this.сторона(buffer, место, аргб, x1, y0, z1, x1, y1, z1, x0, y1, z1, x0, y0, z1, 0.0F, 0.0F, 1.0F);
        this.сторона(buffer, место, аргб, x0, y0, z1, x0, y1, z1, x0, y1, z0, x0, y0, z0, -1.0F, 0.0F, 0.0F);
        this.сторона(buffer, место, аргб, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1, 1.0F, 0.0F, 0.0F);
        this.сторона(buffer, место, аргб, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, 0.0F, 1.0F, 0.0F);
        pose.pop();
    }

    private void сторона(
        VertexConsumer buffer,
        Entry место,
        int цвет,
        float xa,
        float ya,
        float za,
        float xb,
        float yb,
        float zb,
        float xc,
        float yc,
        float zc,
        float xd,
        float yd,
        float zd,
        float nx,
        float ny,
        float nz
    ) {
        this.точка(buffer, место, цвет, xa, ya, za, 0.0F, 1.0F, nx, ny, nz);
        this.точка(buffer, место, цвет, xb, yb, zb, 0.0F, 0.0F, nx, ny, nz);
        this.точка(buffer, место, цвет, xc, yc, zc, 1.0F, 0.0F, nx, ny, nz);
        this.точка(buffer, место, цвет, xd, yd, zd, 1.0F, 1.0F, nx, ny, nz);
    }

    private void точка(
        VertexConsumer buffer,
        Entry место,
        int цвет,
        float x,
        float y,
        float z,
        float u,
        float v,
        float nx,
        float ny,
        float nz
    ) {
        buffer.vertex(место, x, y, z)
            .color(цвет)
            .texture(u, v)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(СВЕТ)
            .normal(место, nx, ny, nz);
    }
}
