package com.mintmachine.facio.glyph;

import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;
import com.hollingsworth.arsnouveau.api.spell.SpellSchool;
import com.hollingsworth.arsnouveau.api.spell.SpellTier;

import java.util.List;
import java.util.Set;

import static com.hollingsworth.arsnouveau.api.spell.SpellSchools.CONJURATION;
import static com.hollingsworth.arsnouveau.api.spell.SpellSchools.ELEMENTAL_AIR;
import static com.hollingsworth.arsnouveau.api.spell.SpellSchools.ELEMENTAL_EARTH;
import static com.hollingsworth.arsnouveau.api.spell.SpellSchools.ELEMENTAL_FIRE;
import static com.hollingsworth.arsnouveau.api.spell.SpellSchools.ELEMENTAL_WATER;
import static com.hollingsworth.arsnouveau.api.spell.SpellSchools.MANIPULATION;

/**
 * The glyphs this mod adds to Ars Nouveau. Each job glyph's recipe types are data
 * ({@code data/ars_facio/arcane_jobs/}); it is only registered when one of the mods it serves is installed.
 */
public final class ArcaneGlyphs {
    private ArcaneGlyphs() {}

    private static Set<SpellSchool> schools(SpellSchool... s) {
        return Set.of(s);
    }

    // Quick jobs: results come at once, like Ars Technica's own glyphs.
    public static final JobEffect SAW = new JobEffect(
            "glyph_saw",
            "Saw",
            30,
            SpellTier.TWO,
            schools(MANIPULATION),
            false,
            false,
            List.of("create"),
            "Saws the items lying around the target exactly as a Mechanical Saw would: stripping logs, planks, food"
                + " and every other saw recipe. With a knife lying among them it also slices as Slice & Dice's Slicer"
                + " does, and it cuts wire as Diesel Generators' Wire Cutters do.");
    public static final JobEffect ROLL = new JobEffect(
            "glyph_roll",
            "Roll",
            30,
            SpellTier.TWO,
            schools(MANIPULATION, ELEMENTAL_EARTH),
            false,
            false,
            List.of("createaddition"),
            "Rolls the items lying around the target as Crafts & Additions' Rolling Mill does: rods from ingots, wires"
                    + " from sheets.");
    public static final JobEffect CHARGE = new JobEffect(
            "glyph_charge",
            "Charge",
            50,
            SpellTier.TWO,
            schools(MANIPULATION, ELEMENTAL_AIR),
            false,
            false,
            List.of("createaddition", "create_new_age", "tfmg", "northstar"),
            "Does electrical work on the items lying around the target: charging as Crafts & Additions' Tesla Coil"
                + " does, energising as New Age's Energiser does, polarizing as TFMG's Polarizer does and engraving as"
                + " Northstar's Circuit Engraver does. The spell's mana stands in for the electricity.");

    // Machine jobs: results take the machine's processing time.
    public static final JobEffect MELT = new JobEffect(
            "glyph_melt",
            "Melt",
            40,
            SpellTier.TWO,
            schools(MANIPULATION, ELEMENTAL_FIRE),
            true,
            true,
            List.of("createmetallurgy"),
            "Cast on a fluid container with items beside it: melts them into it as Create Metallurgy's foundry and"
                + " industrial crucible do, and alloys the molten metals in it. Most melting needs heat: follow Melt"
                + " with Smelt, or add Superheat.");
    public static final JobEffect CAST = new JobEffect(
            "glyph_cast",
            "Cast",
            40,
            SpellTier.TWO,
            schools(MANIPULATION, ELEMENTAL_EARTH),
            true,
            true,
            List.of("createmetallurgy", "tfmg", "createdieselgenerators"),
            "Cast on a fluid container holding molten metal, with the mould lying beside it: casts as Metallurgy's"
                    + " casting table and basin, TFMG's casting basin and Diesel Generators' moulds do. It also does"
                    + " Diesel Generators' compression moulding, some of which needs heat.");
    public static final JobEffect GRIND = new JobEffect(
            "glyph_grind",
            "Grind",
            30,
            SpellTier.TWO,
            schools(MANIPULATION, ELEMENTAL_EARTH),
            false,
            true,
            List.of("createmetallurgy", "vintage_grinder", "create_enchantment_industry"),
            "Grinds the items lying around the target as Metallurgy's and Vintage Grinder's belt grinders and"
                    + " Enchantment Industry's grindstone do.");
    public static final JobEffect SIFT = new JobEffect(
            "glyph_sift",
            "Sift",
            30,
            SpellTier.TWO,
            schools(MANIPULATION, ELEMENTAL_AIR),
            false,
            true,
            List.of("createsifter"),
            "Sifts the items lying around the target as Create Sifter does. The mesh has to lie among them, and"
                    + " waterlogged recipes need the target to be in water.");
    public static final JobEffect HAMMER = new JobEffect(
            "glyph_hammer",
            "Hammer",
            40,
            SpellTier.TWO,
            schools(MANIPULATION, ELEMENTAL_EARTH),
            true,
            true,
            List.of("createdieselgenerators", "dndesires"),
            "Hammers and compacts the items lying around the target as Diesel Generators' hammer and Dreams & Desires'"
                    + " hydraulic press do. Some compacting needs heat.");
    public static final JobEffect CULTIVATE = new JobEffect(
            "glyph_cultivate",
            "Cultivate",
            30,
            SpellTier.TWO,
            schools(MANIPULATION, ELEMENTAL_EARTH),
            false,
            true,
            List.of("create_cultivation"),
            "Grows crops from the seeds lying around the target as Create Cultivation's tank does, in the same time."
                    + " Cast it on a fluid container for recipes that need watering.");
    public static final JobEffect DISTIL = new JobEffect(
            "glyph_distil",
            "Distil",
            75,
            SpellTier.THREE,
            schools(MANIPULATION, ELEMENTAL_WATER, ELEMENTAL_FIRE),
            true,
            true,
            List.of("tfmg", "createdieselgenerators"),
            "Cast on a fluid container: distils what is in it as TFMG's and Diesel Generators' distillation towers do,"
                    + " and ferments as Diesel Generators' basin lid and bulk fermenter do. The products go into that"
                    + " container or the ones next to it, so leave room. Some recipes need heat.");
    public static final JobEffect KILN = new JobEffect(
            "glyph_kiln",
            "Kiln",
            75,
            SpellTier.THREE,
            schools(MANIPULATION, ELEMENTAL_FIRE),
            false,
            true,
            List.of("tfmg"),
            "Does the work of TFMG's furnaces: the coke oven, the blast furnace and the blast stove. Cast it on the"
                    + " ingredients, or on a fluid container for recipes that use fluids.");
    public static final JobEffect ALCHEMY = new JobEffect(
            "glyph_alchemy",
            "Alchemy",
            75,
            SpellTier.THREE,
            schools(MANIPULATION, CONJURATION),
            false,
            true,
            List.of("tfmg", "northstar"),
            "Does chemistry as TFMG's chemical vat and Northstar's electrolysis machine do. Cast it on a fluid"
                + " container with the items beside it; the products go into that container or the ones next to it.");

    public static final List<JobEffect> JOBS =
            List.of(SAW, ROLL, CHARGE, MELT, CAST, GRIND, SIFT, HAMMER, CULTIVATE, DISTIL, KILN, ALCHEMY);

    public static void register() {
        for (JobEffect job : JOBS) {
            if (job.available()) {
                GlyphRegistry.registerSpell(job);
            }
        }
        GlyphRegistry.registerSpell(EffectPour.INSTANCE);
        GlyphRegistry.registerSpell(EffectAssemble.INSTANCE);
    }
}
