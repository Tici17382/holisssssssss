package cl.bernimod.client;

import cl.bernimod.BerniMod;
import cl.bernimod.Visitante;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** Yuki: modelo de jugador con orejitas y melena. */
public class YukiRenderer extends JugadorRenderer<Visitante> {
    public static final ModelLayerLocation CAPA = new ModelLayerLocation(BerniMod.id("yuki"), "main");

    public YukiRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, ctx.bakeLayer(CAPA), "yuki");
    }

    public static LayerDefinition modelo() {
        MeshDefinition malla = PlayerModel.createMesh(CubeDeformation.NONE, false);
        PartDefinition cabeza = malla.getRoot().getChild("head");
        cabeza.addOrReplaceChild("oreja_d",
                CubeListBuilder.create().texOffs(0, 64).addBox(-4.5f, -11f, -1f, 3, 3, 1), PartPose.ZERO);
        cabeza.addOrReplaceChild("oreja_i",
                CubeListBuilder.create().texOffs(8, 64).addBox(1.5f, -11f, -1f, 3, 3, 1), PartPose.ZERO);
        PartDefinition cuerpo = malla.getRoot().getChild("body");
        cuerpo.addOrReplaceChild("melena",
                CubeListBuilder.create().texOffs(16, 64).addBox(-4f, 0f, 2.3f, 8, 14, 2), PartPose.ZERO);
        cuerpo.addOrReplaceChild("puntas",
                CubeListBuilder.create().texOffs(36, 64).addBox(-3f, 14f, 2.3f, 6, 5, 2), PartPose.ZERO);
        return LayerDefinition.create(malla, 64, 96);
    }
}
