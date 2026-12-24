package cl.bernimod;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

/** La compañera a la que hay que proteger. Solo ataca a SOFIDEB. */
public class Aliada extends PathfinderMob {
    // Citas de la Biblia, versión Reina-Valera 1909
    private static final String[] CHARLAS = {
            "%s: Jehová es mi pastor; nada me faltará. (Salmos 23:1)",
            "%s, amarás á tu prójimo como á ti mismo. (Marcos 12:31)",
            "%s: Pedid, y se os dará; buscad, y hallaréis. (Mateo 7:7)",
            "Recuerda, %s: Dios es amor. (1 Juan 4:8)",
            "%s: En todo tiempo ama el amigo. (Proverbios 17:17)",
            "%s: Dios es nuestro amparo y fortaleza. (Salmos 46:1)",
            "Ánimo, %s: Todo lo puedo en Cristo que me fortalece. (Filipenses 4:13)"
    };
    private boolean saludo, avisoVida;
    private int ultimoGolpe = -100, ultimoDano, silencio, charla = 1200, aviso;

    public Aliada(EntityType<? extends Aliada> tipo, Level nivel) {
        super(tipo, nivel);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, Config.VIDA_ALIADA)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(2, new Seguir());
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8f));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Sofideb.class, true));
    }

    private class Seguir extends Goal {
        private Player dueno;
        private int espera;

        Seguir() {
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!(level() instanceof ServerLevel mundo)) return false;
            Datos d = Datos.de(mundo);
            dueno = d.dueno == null ? null : mundo.getPlayerByUUID(d.dueno);
            return dueno != null && !dueno.isSpectator() && distanceToSqr(dueno) > 12;
        }

        @Override
        public boolean canContinueToUse() {
            return dueno != null && dueno.isAlive() && distanceToSqr(dueno) > 6;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            getLookControl().setLookAt(dueno);
            if (--espera <= 0) {
                espera = 10;
                getNavigation().moveTo(dueno, 1.25);
            }
        }

        @Override
        public void stop() {
            espera = 0;
            getNavigation().stop();
        }
    }

    public void decir(String texto) {
        if (!(level() instanceof ServerLevel mundo)) return;
        for (ServerPlayer p : mundo.getServer().getPlayerList().getPlayers()) {
            p.sendSystemMessage(Component.literal("§d<" + Config.NOMBRE_ALIADA + " ♥> §f" + texto));
        }
    }

    private static String chan(Player p) {
        return p.getName().getString() + "-chan";
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel mundo) || !isAlive()) return;
        Datos d = Datos.de(mundo);
        if (!getUUID().equals(d.aliada)) {
            discard();   // solo puede existir una
            return;
        }
        if (tickCount - ultimoDano > 200 && tickCount % 100 == 0) heal(1);
        if (getHealth() > 10) avisoVida = false;
        if (tickCount % 20 != 0) return;

        Player dueno = d.dueno == null ? null : mundo.getPlayerByUUID(d.dueno);
        if (dueno == null) return;
        if (!saludo) {
            saludo = true;
            decir("Paz á vosotros, " + chan(dueno) + ". Soy " + Config.NOMBRE_ALIADA + ". (Juan 20:19)");
        }
        silencio -= 20;
        aviso -= 20;
        charla -= 20;
        if (silencio > 0) return;

        if (aviso <= 0 && (!mundo.getEntitiesOfClass(Berni.class, getBoundingBox().inflate(24)).isEmpty()
                || !mundo.getEntitiesOfClass(Luis.class, getBoundingBox().inflate(24)).isEmpty())) {
            decir(chan(dueno) + "... Aunque ande en valle de sombra de muerte, no temeré mal alguno. (Salmos 23:4)");
            aviso = 600;
        } else if (aviso <= 0 && !mundo.getEntitiesOfClass(Jefe.class, getBoundingBox().inflate(32)).isEmpty()) {
            decir(chan(dueno) + ": Mira que te mando que te esfuerces y seas valiente: no temas ni desmayes. (Josué 1:9)");
            aviso = 900;
        } else if (dueno.isAlive() && dueno.getHealth() < 8 && aviso <= 0) {
            decir(chan(dueno) + ": Venid á mí todos los que estáis trabajados y cargados, que yo os haré descansar. (Mateo 11:28)");
            aviso = 400;
        } else if (charla <= 0) {
            var jugadores = mundo.getServer().getPlayerList().getPlayers();
            Player alguien = jugadores.get(random.nextInt(jugadores.size()));
            decir(String.format(CHARLAS[random.nextInt(CHARLAS.length)], chan(alguien)));
            charla = 1200 + random.nextInt(800);
        } else {
            return;
        }
        silencio = 100;
    }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        // Los golpes de jugadores suenan, pero no le quitan vida
        if (fuente.getEntity() instanceof Player p) {
            if (!level().isClientSide() && tickCount - ultimoGolpe > 20) {
                ultimoGolpe = tickCount;
                playSound(BerniMod.AY, 1f, 1f);
                decir("¡Ay, " + chan(p) + "! A cualquiera que te hiriere en tu mejilla diestra, vuélvele también la otra. (Mateo 5:39)");
            }
            return false;
        }
        // Solo BERNI y Luis (y sus hojas) pueden dañarla. Los jefes no.
        var autor = fuente.getEntity();
        if (!(autor instanceof Berni || autor instanceof Luis || autor instanceof Hoja)
                && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        boolean herida = super.hurt(fuente, dano);
        if (herida && !level().isClientSide() && isAlive()) {
            ultimoDano = tickCount;
            if (getHealth() <= 6 && !avisoVida) {
                avisoVida = true;
                decir("Jehová es mi luz y mi salvación: ¿de quién temeré? (Salmos 27:1) ...ayúdenme, porfi.");
            } else if (silencio <= 0) {
                decir("¡Ay! Eso dolió...");
                silencio = 100;
            }
        }
        return herida;
    }

    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand mano) {
        if (mano != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        ItemStack pila = p.getItemInHand(mano);
        EquipmentSlot hueco = null;
        if (pila.getItem() instanceof ArmorItem armadura) hueco = armadura.getEquipmentSlot();
        else if (pila.getItem() instanceof SwordItem || pila.getItem() instanceof AxeItem) hueco = EquipmentSlot.MAINHAND;

        if (hueco != null && hueco != EquipmentSlot.BODY) {
            if (!level().isClientSide()) {
                ItemStack anterior = getItemBySlot(hueco).copy();
                setItemSlot(hueco, pila.copyWithCount(1));
                setDropChance(hueco, 2f);
                pila.consume(1, p);
                devolver(p, anterior);
                decir("Gracias, " + chan(p) + ". Vestíos de toda la armadura de Dios. (Efesios 6:11)");
            }
            return InteractionResult.sidedSuccess(level().isClientSide());
        }
        if (pila.isEmpty()) {
            if (!level().isClientSide()) {
                if (p.isShiftKeyDown()) {
                    for (EquipmentSlot s : EquipmentSlot.values()) {
                        ItemStack puesto = getItemBySlot(s).copy();
                        setItemSlot(s, ItemStack.EMPTY);
                        devolver(p, puesto);
                    }
                    decir("Toma tus cosas, " + chan(p) + ".");
                } else {
                    decir("El que no ama, no conoce á Dios; porque Dios es amor, " + chan(p) + ". (1 Juan 4:8) ♥");
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide());
        }
        return InteractionResult.PASS;
    }

    private static void devolver(Player p, ItemStack pila) {
        if (!pila.isEmpty() && !p.getInventory().add(pila)) p.drop(pila, false);
    }

    @Override
    public void die(DamageSource fuente) {
        super.die(fuente);
        if (level() instanceof ServerLevel mundo && getUUID().equals(Datos.de(mundo).aliada)) {
            Escolta.derrota(mundo);
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fuente) {
        return BerniMod.AY;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return BerniMod.ADIOS;
    }

    @Override
    public boolean causeFallDamage(float distancia, float factor, DamageSource fuente) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return false;
    }
}
