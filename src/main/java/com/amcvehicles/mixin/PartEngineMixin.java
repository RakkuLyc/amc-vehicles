package com.amcvehicles.mixin;

import com.amcvehicles.AmcVehicles;
import com.amcvehicles.EngineBalance;
import minecrafttransportsimulator.baseclasses.ComputedVariable;
import minecrafttransportsimulator.entities.instances.PartEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * All the engines of the 8 cars burn the V8's fuel ({@link EngineBalance}): after IV sets an engine's values from its
 * pack definition, {@code fuelConsumption} is replaced for the engines the mod lists. The variable is not saved with the
 * part, so it is set again every time the engine loads (cars already in a world included).
 */
@Mixin(value = PartEngine.class, remap = false)
public abstract class PartEngineMixin {
    /** Engines already logged (one line each, not one per engine instance). */
    private static final java.util.Set<String> LOGGED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    @Shadow
    private ComputedVariable fuelConsumptionVar;

    @Inject(method = "setVariableDefaults", at = @At("RETURN"))
    private void amcvehicles$sameConsumption(CallbackInfo ci) {
        PartEngine self = (PartEngine) (Object) this;
        Double value = EngineBalance.consumption(self.definition.packID, self.definition.systemName);
        if (value != null) {
            if (LOGGED.add(self.definition.packID + ":" + self.definition.systemName)) {
                AmcVehicles.LOG.info("[AMCV] Engine {}:{} burns {} (the pack says {})", self.definition.packID,
                        self.definition.systemName, value, fuelConsumptionVar.currentValue);
            }
            fuelConsumptionVar.setTo(value, false);
        }
    }
}
