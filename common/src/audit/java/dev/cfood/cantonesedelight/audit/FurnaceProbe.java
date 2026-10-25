package dev.cfood.cantonesedelight.audit;

/** Isolated honey-bottle proxy for seawater; never included in the production JAR. */
public final class FurnaceProbe {
    public static boolean enabled;
    public static final ThreadLocal<Integer> before = new ThreadLocal<>();
    private FurnaceProbe() {}
}
