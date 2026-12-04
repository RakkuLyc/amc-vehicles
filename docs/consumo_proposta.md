# Fuel scarcity proposal (2026-12-04) — notes, not committed, nothing in the code changed

## Confirmed (measured / read from code)
- IV drain per tick (decompiled `PartEngine`, case 3): `fuelConsumption * fuelUsageFactor / lavaPotency * rpm/maxRPM` mB.
  Linear in 1/potency; also burns at idle (idleRPM/maxRPM ~ 6-11%). `fuelUsageFactor` = 1.0 in the instance's mtsconfig.json
  (it would also change real gasoline of other mods; the lava potency changes only lava).
- Engine `fuelConsumption` (mB per tick at max rpm): M102 (Mercedes) 0.9, FE428 (Mustang) 1.35, AMC I4 (Scout) 0.5,
  Escargot I6 1.0, Camaro/Highwayman V8 1.4. Relative to the Mercedes at the same rpm fraction: 1.5x, 0.56x, 1.11x, 1.56x.
  (Not mapped car by car from each car's default engine: to do. Cruise rpm per car needs the gear/wheel physics: not derived.)
- AMC 2.0.0-e8, cellSize 1876, 5 seeds x 7 synthetic terrains, 6,407 highways (`tools/medidas/Meas2.java`, run against
  AMC's build/classes + test classes, 13x13 cells):
  highway only (exit to exit) mean 1,459 / median 1,342 (p10 1,104, p90 2,211);
  with the street legs centre->exit (Manhattan, approximation) centre to centre: mean 2,339 / median 2,191 (p10 1,982, p90 3,060).
  Flat/hills/mountains/canyons are equal; islands and rivers a little longer. Real terrain not measured.
- Gas stations per city on 2.0.0 (574 flat cities): 1.31 large + 1.66 small (the 0.1.0 planner had 0.61 + 1.21).
  Pumps 1.31*8 + 1.66*2 = 13.8 per city; x1.25 buckets = ~17.3 buckets; full jerry cans (chest 10%/barrel 5%): 1.31*1.7 +
  1.66*0.25 = ~2.6 per city. Supply ~ 20 buckets per city (the old "~9" is stale).
- Gas-station `.nbt` files: SHA-256 equal between AMC 0.1.0 and 2.0.0-e8 (10 of 10): the pump positions are valid.

## Hypothesis (not proven)
- B = blocks per bucket at lava 1.0 in this instance is unknown. The user's old note (2026-11-16, older AMC, "city" not
  defined) says ~1.3 city per bucket: 1.3 x 1,342 = ~1,750 (if "city" = highway) up to 1.3 x 2,191 = ~2,850 (if road).
  Use B in 1,750..2,850 until measured with the test jar (lava 1.0, one highway of known length, tank before/after).

## Table (buckets needed to cross one hop of 2,191 blocks = 2191 / (B x potency); supply ~20 per city)
| potency | buckets/hop (B 2,850 .. 1,750) | supply / need |
|---|---|---|
| 1.0  | 0.8 .. 1.3  | 26 .. 16 |
| 0.35 | 2.2 .. 3.6  | 7.5 .. 4.6 |
| 0.15 | 5.1 .. 8.3  | 3.9 .. 2.4 |
| 0.10 | 7.7 .. 12.5 | 2.6 .. 1.6 |
| 0.05 | 15.4 .. 25  | 1.3 .. 0.8 |
A car starts with 2,250 mB (15% of 15,000) = 2.25 buckets.
