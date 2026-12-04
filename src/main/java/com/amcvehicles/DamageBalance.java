package com.amcvehicles;

import minecrafttransportsimulator.systems.ConfigSystem;

/**
 * Wheel damage to creatures (the user's request, 2026-12-04): IV's {@code damage.wheelDamageFactor} (1.0 by default;
 * each wheel hurts a creature it touches by {@code factor x velocity x mass / 1000}) is set to {@link #WHEEL_FACTOR}, in
 * memory only, the same way {@link FuelBalance} does it with lava: set when a server starts (the single player world
 * included), put back when it stops, and put back around IV's own saves of {@code config/mtsconfig.json}
 * ({@code ConfigSystemMixin}), so the file keeps the value the player wrote. Wheel damage is computed on the server,
 * so no client hook is needed.
 */
public final class DamageBalance {
    /** Value of {@code wheelDamageFactor} while a server runs with the mod. */
    public static final double WHEEL_FACTOR = 5.0;

    /** IV's value before {@link #apply}, or {@code null} while the mod has not changed it. */
    private static Double original;

    private DamageBalance() {
    }

    private static boolean loaded() {
        return ConfigSystem.settings != null && ConfigSystem.settings.damage != null
                && ConfigSystem.settings.damage.wheelDamageFactor != null;
    }

    /** Sets the factor to {@link #WHEEL_FACTOR} (remembering IV's value the first time). */
    static void apply(String when) {
        if (!loaded()) {
            AmcVehicles.LOG.warn("[AMCV] IV's damage config is not loaded ({}): wheel damage keeps its factor", when);
            return;
        }
        double was = ConfigSystem.settings.damage.wheelDamageFactor.value;
        if (was == WHEEL_FACTOR) {
            return;
        }
        if (original == null) {
            original = was;
        }
        ConfigSystem.settings.damage.wheelDamageFactor.value = WHEEL_FACTOR;
        AmcVehicles.LOG.info("[AMCV] Wheel damage factor set to {} ({}; was {}); IV's config file is not changed",
                WHEEL_FACTOR, when, was);
    }

    /** Puts IV's value back (when the server stops). */
    static void restore(String when) {
        if (original == null || !loaded()) {
            return;
        }
        ConfigSystem.settings.damage.wheelDamageFactor.value = original;
        AmcVehicles.LOG.info("[AMCV] Wheel damage factor put back to IV's value ({}): {}", when, original);
        original = null;
    }

    /** Before IV writes its config file: IV's own value back in memory. */
    public static void beforeIvSave() {
        if (original != null && loaded()) {
            ConfigSystem.settings.damage.wheelDamageFactor.value = original;
        }
    }

    /** After IV wrote its config file: the mod's factor again. */
    public static void afterIvSave() {
        if (original != null && loaded()) {
            ConfigSystem.settings.damage.wheelDamageFactor.value = WHEEL_FACTOR;
        }
    }
}
