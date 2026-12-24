package cl.bernimod.client;

import cl.bernimod.BerniMod;
import cl.bernimod.Palabra;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** Solo dibuja el texto. */
public class PalabraRenderer extends EntityRenderer<Palabra> {
    public PalabraRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    protected boolean shouldShowName(Palabra p) {
        return p.isCustomNameVisible();
    }

    @Override
    public ResourceLocation getTextureLocation(Palabra p) {
        return BerniMod.id("textures/item/huevo.png");
    }
}
