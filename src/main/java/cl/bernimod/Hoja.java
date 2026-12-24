package cl.bernimod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Hoja del libro de clases: vuela y ataca como un vex. */
public class Hoja extends Vex implements ItemSupplier {
    public Hoja(EntityType<? extends Hoja> tipo, Level nivel) {
        super(tipo, nivel);
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(BerniMod.HOJA);
    }
}
