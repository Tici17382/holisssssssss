package cl.bernimod.client;

import cl.bernimod.BerniMod;
import cl.bernimod.Derrota;
import cl.bernimod.Jefe;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.world.entity.Entity;

public class BerniModClient implements ClientModInitializer {
    private static SoundInstance musica;
    private static int revisar;

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(AliadaRenderer.CAPA, AliadaRenderer::modelo);
        EntityModelLayerRegistry.registerModelLayer(YukiRenderer.CAPA, YukiRenderer::modelo);
        EntityModelLayerRegistry.registerModelLayer(InterrogacionRenderer.CAPA, InterrogacionRenderer::modelo);

        EntityRendererRegistry.register(BerniMod.BERNI, ctx -> new JugadorRenderer<>(ctx, "berni"));
        EntityRendererRegistry.register(BerniMod.SOFIDEB, ctx -> new JugadorRenderer<>(ctx, "sofideb"));
        EntityRendererRegistry.register(BerniMod.LUIS, ctx -> new JugadorRenderer<>(ctx, "luis"));
        EntityRendererRegistry.register(BerniMod.ALEJANDRA, AlejandraRenderer::new);
        EntityRendererRegistry.register(BerniMod.DUO, DuoRenderer::new);
        EntityRendererRegistry.register(BerniMod.INCOGNITA, InterrogacionRenderer::new);
        EntityRendererRegistry.register(BerniMod.ALIADA, AliadaRenderer::new);
        EntityRendererRegistry.register(BerniMod.YUKI, YukiRenderer::new);
        EntityRendererRegistry.register(BerniMod.PALABRA, PalabraRenderer::new);
        EntityRendererRegistry.register(BerniMod.HOJA_VOLADORA, ctx -> new ThrownItemRenderer<>(ctx, 2.0f, false));
        EntityRendererRegistry.register(BerniMod.HUEVO_LANZADO, ThrownItemRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(Derrota.TIPO, (aviso, contexto) ->
                contexto.client().execute(() -> contexto.client().setScreen(new PantallaDerrota())));
        ClientTickEvents.END_CLIENT_TICK.register(BerniModClient::musicaDeBatalla);
    }

    private static void musicaDeBatalla(Minecraft mc) {
        boolean cerca = false;
        if (mc.level != null && mc.player != null) {
            for (Entity e : mc.level.entitiesForRendering()) {
                if (e instanceof Jefe j && j.isAlive() && j.enBatalla() && j.distanceTo(mc.player) < 48) cerca = true;
            }
        }
        if (cerca) {
            mc.getMusicManager().stopPlaying();
            // Si la pista termina, vuelve a empezar (con un margen para que cargue)
            if (--revisar <= 0 && (musica == null || !mc.getSoundManager().isActive(musica))) {
                musica = SimpleSoundInstance.forMusic(BerniMod.MUSICA);
                mc.getSoundManager().play(musica);
                revisar = 60;
            }
        } else if (musica != null) {
            mc.getSoundManager().stop(musica);
            musica = null;
            revisar = 0;
        }
    }
}
