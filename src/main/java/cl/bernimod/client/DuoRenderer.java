package cl.bernimod.client;

import cl.bernimod.BerniMod;
import cl.bernimod.Duo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Dibuja a las dos juntas, una al lado de la otra; en el trompo giran en círculo. */
public class DuoRenderer extends JugadorRenderer<Duo> {
    private static final ResourceLocation CLAUDIA = BerniMod.id("textures/entity/claudia.png");
    private static final ResourceLocation FERNANDA = BerniMod.id("textures/entity/fernanda.png");
    private ResourceLocation actual = CLAUDIA;

    public DuoRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, "claudia");
    }

    @Override
    public void render(Duo e, float yaw, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        float giro = e.girando() ? (e.tickCount + parcial) * 30f : 0f;
        float angulo = (Mth.rotLerp(parcial, e.yBodyRotO, e.yBodyRot) + giro) * Mth.DEG_TO_RAD;
        float dx = Mth.cos(angulo) * 0.5f;
        float dz = Mth.sin(angulo) * 0.5f;
        for (int i = 0; i < 2; i++) {
            int lado = i == 0 ? 1 : -1;
            pose.pushPose();
            pose.translate(dx * lado, 0, dz * lado);
            pose.mulPose(Axis.YP.rotationDegrees(-giro));
            if (i == 1) pose.scale(0.82f, 0.82f, 0.82f);   // Fernanda es más bajita
            actual = i == 0 ? CLAUDIA : FERNANDA;
            super.render(e, yaw, parcial, pose, buffer, luz);
            pose.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(Duo entidad) {
        return actual;
    }
}
