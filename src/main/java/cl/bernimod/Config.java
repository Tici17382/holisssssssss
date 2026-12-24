package cl.bernimod;

/** Cambia estos números para ajustar la aventura. 20 ticks = 1 segundo. */
public final class Config {
    public static final int PREPARACION = 20 * 60 * 10;
    public static final int CADA_BERNI = 20 * 60 * 3;
    public static final int CADA_LUIS = 20 * 60 * 4;
    public static final int CADA_YUKI = 20 * 60 * 5;
    public static final int CADA_HUEVO = 20 * 30;
    public static final int MAX_BERNIS = 3;
    public static final int MAX_LUIS = 2;
    public static final String NOMBRE_ALIADA = "Jesús";
    public static final double VIDA_ALIADA = 30;   // 15 corazones
    public static final int[] DISTANCIAS = {600, 1200, 2200, 2400};
    public static final String[] JEFES = {"???", "Claudia y Fernanda", "Alejandra", "SOFIDEB"};
    private Config() {}
}
