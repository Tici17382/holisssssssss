package cl.bernimod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

public class BerniMod implements ModInitializer {
    public static final String ID = "bernimod";
    public static EntityType<Berni> BERNI;
    public static EntityType<Sofideb> SOFIDEB;
    public static EntityType<Incognita> INCOGNITA;
    public static EntityType<Duo> DUO;
    public static EntityType<Alejandra> ALEJANDRA;
    public static EntityType<Luis> LUIS;
    public static EntityType<Hoja> HOJA_VOLADORA;
    public static EntityType<Palabra> PALABRA;
    public static EntityType<Visitante> YUKI;
    public static EntityType<Aliada> ALIADA;
    public static EntityType<HuevoLanzado> HUEVO_LANZADO;
    public static Item HUEVO, HOJA;
    public static SoundEvent MUSICA, DUDAS, AY, ADIOS;

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }

    private static SoundEvent sonido(String nombre) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id(nombre),
                SoundEvent.createVariableRangeEvent(id(nombre)));
    }

    private static <T extends Entity> EntityType<T> entidad(String nombre, EntityType.EntityFactory<T> fabrica,
                                                           MobCategory grupo, float ancho, float alto) {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, id(nombre),
                EntityType.Builder.of(fabrica, grupo).sized(ancho, alto).fireImmune().clientTrackingRange(16).build(nombre));
    }

    @Override
    public void onInitialize() {
        HUEVO = Registry.register(BuiltInRegistries.ITEM, id("huevo_sorpresa"),
                new HuevoItem(new Item.Properties().stacksTo(16)));
        HOJA = Registry.register(BuiltInRegistries.ITEM, id("hoja_clase"), new Item(new Item.Properties()));

        BERNI = entidad("berni", Berni::new, MobCategory.MONSTER, 0.6f, 1.95f);
        SOFIDEB = entidad("sofideb", Sofideb::new, MobCategory.MONSTER, 0.6f, 1.95f);
        INCOGNITA = entidad("incognita", Incognita::new, MobCategory.MONSTER, 1.3f, 2.4f);
        DUO = entidad("claudia_fernanda", Duo::new, MobCategory.MONSTER, 1.7f, 1.95f);
        ALEJANDRA = entidad("alejandra", Alejandra::new, MobCategory.MONSTER, 1.0f, 3.1f);
        LUIS = entidad("luis_dinamarca", Luis::new, MobCategory.MONSTER, 0.6f, 1.95f);
        HOJA_VOLADORA = entidad("hoja_voladora", Hoja::new, MobCategory.MONSTER, 0.4f, 0.8f);
        HUEVO_LANZADO = entidad("huevo_lanzado", HuevoLanzado::new, MobCategory.MISC, 0.25f, 0.25f);
        ALIADA = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("aliada"),
                EntityType.Builder.<Aliada>of(Aliada::new, MobCategory.CREATURE)
                        .sized(0.6f, 1.95f).clientTrackingRange(16).build("aliada"));
        PALABRA = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("palabra"),
                EntityType.Builder.<Palabra>of(Palabra::new, MobCategory.MISC)
                        .sized(0.5f, 0.5f).noSave().clientTrackingRange(8).updateInterval(1).build("palabra"));
        YUKI = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("yuki"),
                EntityType.Builder.<Visitante>of(Visitante::new, MobCategory.MISC)
                        .sized(0.6f, 1.95f).noSave().clientTrackingRange(10).updateInterval(1).build("yuki"));

        MUSICA = sonido("musica_sofideb");
        DUDAS = sonido("dudas");
        AY = sonido("ay");
        ADIOS = sonido("adios");

        FabricDefaultAttributeRegistry.register(BERNI, Berni.atributos());
        FabricDefaultAttributeRegistry.register(SOFIDEB, Jefe.base(800, 0.28, 10));
        FabricDefaultAttributeRegistry.register(INCOGNITA, Jefe.base(180, 0.23, 8));
        FabricDefaultAttributeRegistry.register(DUO, Jefe.base(240, 0.27, 8));
        FabricDefaultAttributeRegistry.register(ALEJANDRA, Jefe.base(400, 0.29, 5));
        FabricDefaultAttributeRegistry.register(LUIS, Luis.atributos());
        FabricDefaultAttributeRegistry.register(HOJA_VOLADORA, Vex.createAttributes());
        FabricDefaultAttributeRegistry.register(ALIADA, Aliada.atributos());
        FabricDefaultAttributeRegistry.register(YUKI, Visitante.atributos());
        PayloadTypeRegistry.playS2C().register(Derrota.TIPO, Derrota.CODEC);

        // Todo daño de BERNI (golpe o estallido sónico) usa el daño fijo del mod
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((victima, fuente, cantidad) -> {
            if (!(fuente.getEntity() instanceof Berni berni) || fuente.is(Golpe.TIPO)) return true;
            if (!(victima instanceof Player || victima instanceof Aliada)) return true;
            Golpe.aplicar(berni, victima);
            return false;
        });

        ServerTickEvents.END_SERVER_TICK.register(Aventura::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> Aventura.limpiar());
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {
            Sofideb.responder(sender, message.signedContent());
            return true;
        });

        // Comandos de prueba (requieren trucos activados)
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> dispatcher.register(
                Commands.literal("berni").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("saltar").executes(c -> {
                            Aventura.saltarPreparacion(c.getSource().getServer());
                            c.getSource().sendSuccess(() -> Component.literal("Preparación saltada"), false);
                            return 1;
                        }))
                        .then(Commands.literal("aparecer").executes(c -> {
                            Aventura.aparecerBerni(c.getSource().getPlayerOrException());
                            return 1;
                        }))
                        .then(Commands.literal("luis").executes(c -> {
                            Aventura.aparecerLuis(c.getSource().getPlayerOrException());
                            return 1;
                        }))
                        .then(Commands.literal("yuki").executes(c -> {
                            Aventura.visitaYuki(c.getSource().getServer());
                            return 1;
                        }))
                        .then(Commands.literal("jefe").executes(c -> {
                            Aventura.irAlJefe(c.getSource().getPlayerOrException());
                            return 1;
                        }))
                        .then(Commands.literal("siguiente").executes(c -> {
                            Aventura.saltarJefe(c.getSource().getServer());
                            return 1;
                        }))
                        .then(Commands.literal("reiniciar").executes(c -> {
                            Escolta.reiniciar(c.getSource().getServer());
                            return 1;
                        }))));
    }
}
