# Ars Facio

A NeoForge 1.21.1 add-on for Ars Nouveau and Create, made for the Create: Mint & Machine modpack. Mod ID: `ars_facio`.

Ars Facio adds glyphs for the Create jobs no other spell does, including the jobs of machines from Create's add-ons. Each glyph uses the machines' own recipes, so a spell gives exactly what the machine would, and no machine is needed to cast it. Learning a glyph at the Scribe's Table takes the machine it replaces as an ingredient, once.

| Glyph | Tier | Does the job of | Learned with |
|---|---|---|---|
| **Saw** | 2 | Mechanical Saw; with a knife among the items, Slice & Dice's Slicer; Diesel Generators' Wire Cutters | Mechanical Saw |
| **Pour** | 2 | Spout: cast on a fluid container, and the items around it are filled from it. With **Dampen**, Item Drain | Spout, Item Drain |
| **Roll** | 2 | Crafts & Additions' Rolling Mill | Rolling Mill |
| **Charge** | 2 | Tesla Coil charging, New Age energising, TFMG polarizing, Northstar circuit engraving. Mana pays instead of electricity | Tesla Coil (or New Age's Energiser) |
| **Assemble** | 3 | Mechanical Crafter: one item per filled square of the pattern, biggest recipe first | 2 Mechanical Crafters |
| **Melt** | 2 | Metallurgy's foundry, alloying and industrial crucible: cast on a fluid container with the items beside it | Foundry Basin |
| **Cast** | 2 | Metallurgy's casting table and basin, TFMG's casting basin, Diesel Generators' moulds and compression moulding: cast on molten metal with the mould beside it | Casting Table (or TFMG's Casting Basin) |
| **Grind** | 2 | Metallurgy's and Vintage Grinder's belt grinders, Enchantment Industry's grindstone | Mechanical Belt Grinder (or Vintage Grinder's) |
| **Sift** | 2 | Create Sifter: the mesh lies among the items; waterlogged recipes need the target in water | Sifter |
| **Hammer** | 2 | Diesel Generators' hammer, Dreams & Desires' hydraulic press | Hammer (or Hydraulic Press) |
| **Cultivate** | 2 | Create Cultivation's tank | Cultivation Tank |
| **Distil** | 3 | TFMG's and Diesel Generators' distillation, Diesel Generators' fermenting | Steel Distillation Controller (or Diesel Generators') |
| **Kiln** | 3 | TFMG's coke oven, blast furnace and blast stove | Coke Oven |
| **Alchemy** | 3 | TFMG's chemical vat, Northstar's electrolysis | Steel Chemical Vat (or Electrolysis Machine) |

- Glyphs work on items lying on the ground around the target, and on the fluid container the spell hits (and the containers next to it). **AOE** reaches further and handles more items per cast.
- Saw, Pour, Roll, Charge and Assemble give their results at once. The other glyphs take as long as the machine would: the results appear when it would have finished.
- **Heat:** Melt, Cast, Hammer and Distil take **Superheat** (Ars Technica) for superheated recipes, or a **Smelt** right after the glyph for heated ones.
- A glyph is only registered when one of the mods it serves is installed. Each glyph's recipe types are data (`data/<namespace>/arcane_jobs/*.json`), so a datapack can add more.
- Glyph recipes with "(or …)" have a second recipe that only loads when the first machine's mod is missing.

**Whirl** (Ars Technica) takes more glyphs after it, for the fans from Create's add-ons. Each item goes through whichever of these fans has a recipe for it:
- **Freeze**: freezing (Create Dragons Plus, Dreams & Desires). **Blink**: ending and dragon breathing. **Crush**: sanding. **Ignite**: seething.
- **Wither**: glooming. **Exchange**: transmutation. **Lightning**: channeling. **Conjure Magelight**: starlight infusion.
- **Wololo**: coloring, in the colour of a dye the caster holds (or carries, for turrets: the first dye in an adjacent inventory).

The pairings are data too (`data/<namespace>/whirl_catalysts/*.json`).

Needs Ars Nouveau 5.14+ and Create 6.0+. Ars Technica (2.7+) is optional: without it, the Whirl pairings and Superheat aren't there.

## Not covered
- Create Winery's maturing: it isn't a Create processing recipe.
- Metallurgy's entity melting, Cultivation's stacking and the Mechanical Extruder: they work on placed blocks or entities, not items.
- Power Grid's heater fans.
- TFMG's winding: its spools hold 1,000 units of wire and the machine uses part of a spool, which a spell can't measure.
- Northstar's ice box: its recipes depend on the machine's temperature setting.
- Not checked: the parts and size a TFMG chemical vat recipe asks for (electrodes, mixer, vat size and heat level). Alchemy runs the recipe without them.

## Reporting a problem

Open an issue at [TheSkyFell/ars-facio/issues](https://github.com/TheSkyFell/ars-facio/issues/new/choose). The form asks for the mod and NeoForge versions and a link to the game log (`logs/latest.log`) or crash report.

## Building

```
./gradlew build
```

The jar lands in `build/libs/`. GitHub Actions builds every push; the latest jar and build log are pushed to the `ci-output` branch and attached to each run as an artifact.

Other mods' classes come from `stubs/`: compile-only stand-ins whose signatures are copied from the exact versions in the modpack. They are never packaged, and CI fails if a stub class ends up in the jar. If a mod this depends on changes its API, update the matching stub. Mods without a stable API (Create Metallurgy, Create Sifter, Slice & Dice, Diesel Generators) are reached by reflection, and TFMG only through Create's processing recipes.

`tools/glyph_textures.py` draws the glyph icons.

MIT-licensed (`LICENSE`).
