package com.maxify;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import static net.runelite.api.gameval.ItemID.*;
import static com.maxify.CapeMappings.State.*;

/** One-way appearance mappings to existing in-game max cape item definitions. */
final class CapeMappings
{
    enum State
    {
        NORMAL(false, false), LOCKED(true, false),
        DAMAGED(false, true), LOCKED_DAMAGED(true, true);
        final boolean locked, damaged;
        State(boolean locked, boolean damaged)
        {
            this.locked = locked;
            this.damaged = damaged;
        }
    }

    enum Family
    {
        INFERNAL, FIRE, MYTHICAL, ACCUMULATOR, ASSEMBLER, MASORI, QUIVER, SARADOMIN, GUTHIX, ZAMORAK, IMBUED_SARADOMIN, IMBUED_GUTHIX, IMBUED_ZAMORAK, IMBUED_ANCIENT, DEADMAN_SARADOMIN, DEADMAN_GUTHIX, DEADMAN_ZAMORAK, DEADMAN_ANCIENT, ARDOUGNE, ARDOUGNE_LOWER;

        boolean enabled(MaxifyConfig config)
        {
            switch (this)
            {
                case INFERNAL: return config.infernal();
                case FIRE: return config.fire();
                case MYTHICAL: return config.mythical();
                case ACCUMULATOR: return config.accumulator();
                case ASSEMBLER: return config.assembler();
                case MASORI: return config.masori();
                case QUIVER: return config.quiver();
                case SARADOMIN: return config.saradomin();
                case GUTHIX: return config.guthix();
                case ZAMORAK: return config.zamorak();
                case IMBUED_SARADOMIN: return config.imbuedSaradomin();
                case IMBUED_GUTHIX: return config.imbuedGuthix();
                case IMBUED_ZAMORAK: return config.imbuedZamorak();
                case IMBUED_ANCIENT: return config.imbuedAncient();
                case DEADMAN_SARADOMIN: return config.deadmanSaradomin();
                case DEADMAN_GUTHIX: return config.deadmanGuthix();
                case DEADMAN_ZAMORAK: return config.deadmanZamorak();
                case DEADMAN_ANCIENT: return config.deadmanAncient();
                case ARDOUGNE: return config.ardougne();
                case ARDOUGNE_LOWER: return config.ardougneLower();
                default: throw new AssertionError(this);
            }
        }
    }

    static final class Mapping
    {
        final Family family;
        final int source, target;
        final State state;
        Mapping(Family family, int source, int target, State state)
        {
            this.family = family;
            this.source = source;
            this.target = target;
            this.state = state;
        }
        boolean enabled(MaxifyConfig config)
        {
            return family.enabled(config) && (!state.locked || config.locked())
                && (!state.damaged || config.damaged());
        }
    }

    private static Mapping cape(Family family, int source, int target, State state)
    {
        return new Mapping(family, source, target, state);
    }

    static final List<Mapping> ALL = List.of(
        cape(Family.INFERNAL, INFERNAL_CAPE, SKILLCAPE_MAX_INFERNALCAPE, NORMAL),
        cape(Family.INFERNAL, INFERNAL_CAPE_TROUVER, SKILLCAPE_MAX_INFERNALCAPE_TROUVER, LOCKED),
        cape(Family.INFERNAL, INFERNAL_CAPE_BROKEN, SKILLCAPE_MAX_INFERNALCAPE_BROKEN, DAMAGED),
        cape(Family.INFERNAL, INFERNAL_CAPE_TROUVER_BROKEN, SKILLCAPE_MAX_INFERNALCAPE_TROUVER_BROKEN, LOCKED_DAMAGED),
        cape(Family.INFERNAL, INFERNAL_CAPE_TROUVER_MANGLED, SKILLCAPE_MAX_INFERNALCAPE_TROUVER_MANGLED, LOCKED_DAMAGED),
        cape(Family.FIRE, TZHAAR_CAPE_FIRE, SKILLCAPE_MAX_FIRECAPE, NORMAL),
        cape(Family.FIRE, TZHAAR_CAPE_FIRE_TROUVER, SKILLCAPE_MAX_FIRECAPE_TROUVER, LOCKED),
        cape(Family.FIRE, TZHAAR_CAPE_FIRE_BROKEN, SKILLCAPE_MAX_FIRECAPE_BROKEN, DAMAGED),
        cape(Family.MYTHICAL, MYTHICAL_CAPE, SKILLCAPE_MAX_MYTHICAL, NORMAL),
        cape(Family.ACCUMULATOR, ANMA_50_REWARD, SKILLCAPE_MAX_ANMA, NORMAL),
        cape(Family.ASSEMBLER, AVAS_ASSEMBLER, SKILLCAPE_MAX_ASSEMBLER, NORMAL),
        cape(Family.ASSEMBLER, AVAS_ASSEMBLER_TROUVER, SKILLCAPE_MAX_ASSEMBLER_TROUVER, LOCKED),
        cape(Family.ASSEMBLER, AVAS_ASSEMBLER_BROKEN, SKILLCAPE_MAX_ASSEMBLER_BROKEN, DAMAGED),
        cape(Family.MASORI, AVAS_ASSEMBLER_MASORI, SKILLCAPE_MAX_ASSEMBLER_MASORI, NORMAL),
        cape(Family.MASORI, AVAS_ASSEMBLER_MASORI_TROUVER, SKILLCAPE_MAX_ASSEMBLER_MASORI_TROUVER, LOCKED),
        cape(Family.MASORI, AVAS_ASSEMBLER_MASORI_BROKEN, SKILLCAPE_MAX_ASSEMBLER_MASORI_BROKEN, DAMAGED),
        cape(Family.QUIVER, DIZANAS_QUIVER_UNCHARGED, SKILLCAPE_MAX_DIZANAS, NORMAL),
        cape(Family.QUIVER, DIZANAS_QUIVER_CHARGED, SKILLCAPE_MAX_DIZANAS, NORMAL),
        cape(Family.QUIVER, DIZANAS_QUIVER_INFINITE, SKILLCAPE_MAX_DIZANAS, NORMAL),
        cape(Family.QUIVER, DIZANAS_QUIVER_UNCHARGED_TROUVER, SKILLCAPE_MAX_DIZANAS_TROUVER, LOCKED),
        cape(Family.QUIVER, DIZANAS_QUIVER_CHARGED_TROUVER, SKILLCAPE_MAX_DIZANAS_TROUVER, LOCKED),
        cape(Family.QUIVER, DIZANAS_QUIVER_INFINITE_TROUVER, SKILLCAPE_MAX_DIZANAS_TROUVER, LOCKED),
        cape(Family.QUIVER, DIZANAS_QUIVER_BROKEN, SKILLCAPE_MAX_DIZANAS_BROKEN, DAMAGED),
        cape(Family.QUIVER, DIZANAS_QUIVER_INFINITE_BROKEN, SKILLCAPE_MAX_DIZANAS_BROKEN, DAMAGED),
        cape(Family.QUIVER, DIZANAS_QUIVER_TROUVER_BROKEN, SKILLCAPE_MAX_DIZANAS_TROUVER_BROKEN, LOCKED_DAMAGED),
        cape(Family.QUIVER, DIZANAS_QUIVER_INFINITE_TROUVER_BROKEN, SKILLCAPE_MAX_DIZANAS_TROUVER_BROKEN, LOCKED_DAMAGED),
        cape(Family.QUIVER, DIZANAS_QUIVER_TROUVER_MANGLED, SKILLCAPE_MAX_DIZANAS_TROUVER_MANGLED, LOCKED_DAMAGED),
        cape(Family.QUIVER, DIZANAS_QUIVER_INFINITE_TROUVER_MANGLED, SKILLCAPE_MAX_DIZANAS_TROUVER_MANGLED, LOCKED_DAMAGED),
        cape(Family.SARADOMIN, SARADOMIN_CAPE, SKILLCAPE_MAX_SARADOMIN, NORMAL),
        cape(Family.IMBUED_SARADOMIN, MA2_SARADOMIN_CAPE, SKILLCAPE_MAX_SARADOMIN2, NORMAL),
        cape(Family.IMBUED_SARADOMIN, MA2_SARADOMIN_CAPE_TROUVER, SKILLCAPE_MAX_SARADOMIN2_TROUVER, LOCKED),
        cape(Family.IMBUED_SARADOMIN, MA2_SARADOMIN_CAPE_BROKEN, SKILLCAPE_MAX_SARADOMIN2_BROKEN, DAMAGED),
        cape(Family.DEADMAN_SARADOMIN, DEADMAN_MA2_SARADOMIN_CAPE, SKILLCAPE_MAX_SARADOMIN2, NORMAL),
        cape(Family.GUTHIX, GUTHIX_CAPE, SKILLCAPE_MAX_GUTHIX, NORMAL),
        cape(Family.IMBUED_GUTHIX, MA2_GUTHIX_CAPE, SKILLCAPE_MAX_GUTHIX2, NORMAL),
        cape(Family.IMBUED_GUTHIX, MA2_GUTHIX_CAPE_TROUVER, SKILLCAPE_MAX_GUTHIX2_TROUVER, LOCKED),
        cape(Family.IMBUED_GUTHIX, MA2_GUTHIX_CAPE_BROKEN, SKILLCAPE_MAX_GUTHIX2_BROKEN, DAMAGED),
        cape(Family.DEADMAN_GUTHIX, DEADMAN_MA2_GUTHIX_CAPE, SKILLCAPE_MAX_GUTHIX2, NORMAL),
        cape(Family.ZAMORAK, ZAMORAK_CAPE, SKILLCAPE_MAX_ZAMORAK, NORMAL),
        cape(Family.IMBUED_ZAMORAK, MA2_ZAMORAK_CAPE, SKILLCAPE_MAX_ZAMORAK2, NORMAL),
        cape(Family.IMBUED_ZAMORAK, MA2_ZAMORAK_CAPE_TROUVER, SKILLCAPE_MAX_ZAMORAK2_TROUVER, LOCKED),
        cape(Family.IMBUED_ZAMORAK, MA2_ZAMORAK_CAPE_BROKEN, SKILLCAPE_MAX_ZAMORAK2_BROKEN, DAMAGED),
        cape(Family.DEADMAN_ZAMORAK, DEADMAN_MA2_ZAMORAK_CAPE, SKILLCAPE_MAX_ZAMORAK2, NORMAL),
        cape(Family.IMBUED_ANCIENT, MA2_ZAROS_CAPE, SKILLCAPE_MAX_ZAROS, NORMAL),
        cape(Family.IMBUED_ANCIENT, MA2_ZAROS_CAPE_DARKER, SKILLCAPE_MAX_ZAROS, NORMAL),
        cape(Family.IMBUED_ANCIENT, MA2_ZAROS_CAPE_TROUVER, SKILLCAPE_MAX_ZAROS, LOCKED),
        cape(Family.IMBUED_ANCIENT, MA2_ZAROS_CAPE_BROKEN, SKILLCAPE_MAX_ZAROS_BROKEN, DAMAGED),
        cape(Family.DEADMAN_ANCIENT, DEADMAN_MA2_ZAROS_CAPE, SKILLCAPE_MAX_ZAROS, NORMAL),
        cape(Family.ARDOUGNE, ARDY_CAPE_ELITE, SKILLCAPE_MAX_ARDY, NORMAL),
        cape(Family.ARDOUGNE_LOWER, ARDY_CAPE_EASY, SKILLCAPE_MAX_ARDY, NORMAL),
        cape(Family.ARDOUGNE_LOWER, ARDY_CAPE_MEDIUM, SKILLCAPE_MAX_ARDY, NORMAL),
        cape(Family.ARDOUGNE_LOWER, ARDY_CAPE_HARD, SKILLCAPE_MAX_ARDY, NORMAL)
    );

    static Map<Integer, Mapping> enabled(MaxifyConfig config)
    {
        Map<Integer, Mapping> selected = new LinkedHashMap<>();
        for (Mapping mapping : ALL)
        {
            if (mapping.enabled(config) && selected.put(mapping.source, mapping) != null)
                throw new IllegalStateException("Duplicate source " + mapping.source);
        }
        return Collections.unmodifiableMap(selected);
    }
    private CapeMappings() {}
}
