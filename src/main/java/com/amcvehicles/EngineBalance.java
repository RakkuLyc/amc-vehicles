package com.amcvehicles;

import java.util.Map;

/**
 * Same fuel consumption for the engines of the 8 cars (the user's request, 2026-12-04): the V8 of the Camaro and the
 * Highwayman burns {@link #V8} (its {@code fuelConsumption}, mB per tick at the maximum rpm) and the other four engines
 * the mod uses are raised to it. Pure (no Minecraft classes); {@code PartEngineMixin} applies it when IV sets an
 * engine's values.
 */
public final class EngineBalance {
    /** {@code fuelConsumption} of {@code oamp:enginecamarov8} (checked against the pack by {@code EngineBalanceTest}). */
    static final double V8 = 1.4;

    /** The engines raised to {@link #V8}: pack id and engine name, with the pack's own value (checked by the test). */
    static final Map<String, Double> OWN = Map.of(
            "mtsofficialpack:enginemercedesm102", 0.9,
            "mtsofficialpack:enginefordfe428", 1.35,
            "mtsofficialpack:engineamci4", 0.5,
            "oamp:engineescargoti6", 1.0);

    private EngineBalance() {
    }

    /** The consumption an engine must have, or {@code null} when the mod leaves it as the pack defines it. */
    public static Double consumption(String packId, String systemName) {
        return OWN.containsKey(packId + ":" + systemName) ? V8 : null;
    }
}
