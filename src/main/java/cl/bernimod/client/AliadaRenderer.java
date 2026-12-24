package cl.bernimod.client;

import cl.bernimod.Aliada;
import cl.bernimod.BerniMod;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** Jesús: modelo de jugador con melena larga y aureola. */
public class AliadaRenderer extends JugadorRenderer<Aliada> {
    public static final ModelLayerLocation CAPA = new ModelLayerLocation(BerniMod.id("jesus"), "main");

    public AliadaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, ctx.bakeLayer(CAPA), "jesus");
    }

    public static LayerDefinition modelo() {
        MeshDefinition malla = PlayerModel.createMesh(CubeDeformation.NONE, false);
        PartDefinition cabeza = malla.getRoot().getChild("head");
        cabeza.addOrReplaceChild("aureola_a",
                CubeListBuilder.create().texOffs(0, 82).addBox(-4f, -11f, -4f, 8, 1, 1), PartPose.ZERO);
        cabeza.addOrReplaceChild("aureola_b",
                CubeListBuilder.create().texOffs(0, 85).addBox(-4f, -11f, 3f, 8, 1, 1), PartPose.ZERO);
        cabeza.addOrReplaceChild("aureola_c",
                CubeListBuilder.create().texOffs(20, 82).addBox(-4f, -11f, -3f, 1, 1, 6), PartPose.ZERO);
        cabeza.addOrReplaceChild("aureola_d",
                CubeListBuilder.create().texOffs(36, 82).addBox(3f, -11f, -3f, 1, 1, 6), PartPose.ZERO);
        PartDefinition cuerpo = malla.getRoot().getChild("body");
        cuerpo.addOrReplaceChild("melena",
                CubeListBuilder.create().texOffs(16, 64).addBox(-4f, 0f, 2.3f, 8, 8, 1), PartPose.ZERO);
        return LayerDefinition.create(malla, 64, 96);
    }
}
