package com.amcvehicles;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** {@link EngineBalance} against the engine files of the pack jars in libs/: the V8's value and each engine's own. */
class EngineBalanceTest {
    static double pack(String pack, String engine) throws IOException {
        String json = CarsTest.read(pack, "assets/" + pack + "/jsondefs/parts/" + engine + ".json")
                .replaceAll("//[^\\n]*", "");
        Matcher m = Pattern.compile("\"fuelConsumption\"\\s*:\\s*([0-9.]+)").matcher(json);
        assertTrue(m.find(), engine);
        return Double.parseDouble(m.group(1));
    }

    @Test
    void v8ValueAndEachOwnValueMatchThePacks() throws IOException {
        assertEquals(EngineBalance.V8, pack(Cars.OAMP, "enginecamarov8"));
        assertEquals(EngineBalance.V8, pack(Cars.OAMP, "enginehighwaymanv8"));
        for (var e : EngineBalance.OWN.entrySet()) {
            String[] id = e.getKey().split(":");
            assertEquals(e.getValue(), pack(id[0], id[1]), e.getKey());
        }
    }

    @Test
    void onlyTheListedEnginesChange() {
        assertEquals(EngineBalance.V8, EngineBalance.consumption("mtsofficialpack", "engineamci4"));
        assertNull(EngineBalance.consumption("oamp", "enginecamarov8"));
        assertNull(EngineBalance.consumption("mtsofficialpack", "enginedetroitdiesel"));
    }
}
