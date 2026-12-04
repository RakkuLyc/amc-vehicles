package com.amcvehicles;

import minecrafttransportsimulator.jsondefs.JSONConfigEntry;
import minecrafttransportsimulator.jsondefs.JSONConfigSettings;
import minecrafttransportsimulator.systems.ConfigSystem;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** {@link DamageBalance} with IV's damage config as plain Java objects: apply, restore and the save window. */
class DamageBalanceTest {
    static void config(double factor) {
        JSONConfigSettings s = new JSONConfigSettings();
        s.damage = new JSONConfigSettings.ConfigDamage();
        s.damage.wheelDamageFactor = new JSONConfigEntry<>(factor, "test");
        ConfigSystem.settings = s;
    }

    static double factor() {
        return ConfigSystem.settings.damage.wheelDamageFactor.value;
    }

    @AfterEach
    void forget() {
        DamageBalance.restore("test end");
        ConfigSystem.settings = null;
    }

    @Test
    void appliesAndRestoresIvValue() {
        config(1.0);
        DamageBalance.apply("server starting");
        DamageBalance.apply("again");
        assertEquals(DamageBalance.WHEEL_FACTOR, factor());
        DamageBalance.restore("server stopped");
        assertEquals(1.0, factor());
    }

    @Test
    void fileKeepsIvValueDuringAnIvSave() {
        config(2.5);
        DamageBalance.apply("server starting");
        DamageBalance.beforeIvSave();
        assertEquals(2.5, factor());
        DamageBalance.afterIvSave();
        assertEquals(DamageBalance.WHEEL_FACTOR, factor());
    }
}
