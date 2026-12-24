package cl.bernimod.client;

import cl.bernimod.Alejandra;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class AlejandraRenderer extends JugadorRenderer<Alejandra> {
    public AlejandraRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, "alejandra");
    }

    @Override
    protected void scale(Alejandra entidad, PoseStack pose, float parcial) {
        pose.scale(1.6f, 1.6f, 1.6f);
    }
}
