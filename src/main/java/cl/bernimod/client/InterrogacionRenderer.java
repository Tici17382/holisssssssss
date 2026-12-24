package cl.bernimod.client;

import cl.bernimod.BerniMod;
import cl.bernimod.Incognita;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Un signo de interrogación gigante hecho de cubos. */
public class InterrogacionRenderer extends MobRenderer<Incognita, InterrogacionRenderer.Modelo> {
    public static final ModelLayerLocation CAPA = new ModelLayerLocation(BerniMod.id("incognita"), "main");

    public InterrogacionRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new Modelo(ctx.bakeLayer(CAPA)), 0.6f);
    }

    public static LayerDefinition modelo() {
        MeshDefinition malla = new MeshDefinition();
        malla.getRoot().addOrReplaceChild("signo", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-9, -14, -3, 20, 6, 6)
                .texOffs(0, 0).addBox(-11, -8, -3, 6, 6, 6)
                .texOffs(0, 0).addBox(5, -8, -3, 6, 12, 6)
                .texOffs(0, 0).addBox(-1, 2, -3, 8, 6, 6)
                .texOffs(0, 0).addBox(-3, 6, -3, 6, 8, 6)
                .texOffs(0, 0).addBox(-3, 18, -3, 6, 6, 6), PartPose.ZERO);
        return LayerDefinition.create(malla, 64, 64);
    }

    @Override
    protected void scale(Incognita e, PoseStack pose, float parcial) {
        pose.scale(1.2f, 1.2f, 1.2f);
    }

    @Override
    public ResourceLocation getTextureLocation(Incognita e) {
        return BerniMod.id("textures/entity/incognita.png");
    }

    public static class Modelo extends HierarchicalModel<Incognita> {
        private final ModelPart raiz;

        public Modelo(ModelPart raiz) {
            this.raiz = raiz;
        }

        @Override
        public ModelPart root() {
            return raiz;
        }

        @Override
        public void setupAnim(Incognita e, float a, float b, float edad, float yaw, float pitch) {
            raiz.getChild("signo").y = Mth.sin(edad * 0.1f) * 1.5f - 1.5f;
        }
    }
}
