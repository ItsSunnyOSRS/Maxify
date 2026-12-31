package com.maxify;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import static net.runelite.api.gameval.ItemID.*;

public class CapeMappingsTest
{
    private static class Defaults implements MaxifyConfig {}

    @Test public void allSourcesAreUniqueAndNoTargetsAreSources()
    {
        Set<Integer> sources = new HashSet<>();
        for (CapeMappings.Mapping mapping : CapeMappings.ALL)
        {
            assertTrue("Duplicate source " + mapping.source, sources.add(mapping.source));
            assertNotEquals(mapping.source, mapping.target);
        }
        assertEquals(52, sources.size());
        for (CapeMappings.Mapping mapping : CapeMappings.ALL)
        {
            assertFalse("Cascading replacement: " + mapping.target, sources.contains(mapping.target));
        }
    }

    @Test public void allQuiverStatesMappedAndKeepDamagedState()
    {
        Map<Integer, CapeMappings.Mapping> m = CapeMappings.enabled(new Defaults());
        assertTarget(m, DIZANAS_QUIVER_UNCHARGED, SKILLCAPE_MAX_DIZANAS);
        assertTarget(m, DIZANAS_QUIVER_CHARGED, SKILLCAPE_MAX_DIZANAS);
        assertTarget(m, DIZANAS_QUIVER_INFINITE, SKILLCAPE_MAX_DIZANAS);
        assertTarget(m, DIZANAS_QUIVER_UNCHARGED_TROUVER, SKILLCAPE_MAX_DIZANAS_TROUVER);
        assertTarget(m, DIZANAS_QUIVER_CHARGED_TROUVER, SKILLCAPE_MAX_DIZANAS_TROUVER);
        assertTarget(m, DIZANAS_QUIVER_INFINITE_TROUVER, SKILLCAPE_MAX_DIZANAS_TROUVER);
        assertTarget(m, DIZANAS_QUIVER_BROKEN, SKILLCAPE_MAX_DIZANAS_BROKEN);
        assertTarget(m, DIZANAS_QUIVER_INFINITE_BROKEN, SKILLCAPE_MAX_DIZANAS_BROKEN);
        assertTarget(m, DIZANAS_QUIVER_TROUVER_BROKEN, SKILLCAPE_MAX_DIZANAS_TROUVER_BROKEN);
        assertTarget(m, DIZANAS_QUIVER_TROUVER_MANGLED, SKILLCAPE_MAX_DIZANAS_TROUVER_MANGLED);
        assertTarget(m, DIZANAS_QUIVER_INFINITE_TROUVER_BROKEN, SKILLCAPE_MAX_DIZANAS_TROUVER_BROKEN);
        assertTarget(m, DIZANAS_QUIVER_INFINITE_TROUVER_MANGLED, SKILLCAPE_MAX_DIZANAS_TROUVER_MANGLED);
        assertTrue(m.get(DIZANAS_QUIVER_TROUVER_MANGLED).state.damaged);
    }

    @Test public void everyDeadmanGodCapeTargetsMatchingStandardMaxCape()
    {
        Map<Integer, CapeMappings.Mapping> m = CapeMappings.enabled(new Defaults());
        assertTarget(m, DEADMAN_MA2_ZAROS_CAPE, SKILLCAPE_MAX_ZAROS);
        assertTarget(m, DEADMAN_MA2_SARADOMIN_CAPE, SKILLCAPE_MAX_SARADOMIN2);
        assertTarget(m, DEADMAN_MA2_GUTHIX_CAPE, SKILLCAPE_MAX_GUTHIX2);
        assertTarget(m, DEADMAN_MA2_ZAMORAK_CAPE, SKILLCAPE_MAX_ZAMORAK2);
        assertTarget(m, MA2_ZAROS_CAPE_TROUVER, SKILLCAPE_MAX_ZAROS);
    }

    @Test public void familyToggleDisablesAllItsVariantsWithoutAffectingOthers()
    {
        Map<Integer, CapeMappings.Mapping> m = CapeMappings.enabled(new Defaults() {
            @Override public boolean quiver() { return false; }
            @Override public boolean deadmanAncient() { return false; }
        });
        for (CapeMappings.Mapping mapping : m.values())
            assertNotEquals(CapeMappings.Family.QUIVER, mapping.family);
        assertFalse(m.containsKey(DEADMAN_MA2_ZAROS_CAPE));
        assertTrue(m.containsKey(MA2_ZAROS_CAPE));
        assertTrue(m.containsKey(INFERNAL_CAPE_TROUVER));
    }

    @Test public void lockedAndDamagedTogglesFilterCorrectly()
    {
        Map<Integer, CapeMappings.Mapping> noLocks = CapeMappings.enabled(new Defaults() {
            @Override public boolean locked() { return false; }
        });
        for (CapeMappings.Mapping mapping : noLocks.values()) assertFalse(mapping.state.locked);
        assertTrue(noLocks.containsKey(INFERNAL_CAPE));
        assertTrue(noLocks.containsKey(DIZANAS_QUIVER_BROKEN));
        Map<Integer, CapeMappings.Mapping> noDamage = CapeMappings.enabled(new Defaults() {
            @Override public boolean damaged() { return false; }
        });
        for (CapeMappings.Mapping mapping : noDamage.values()) assertFalse(mapping.state.damaged);
        assertTrue(noDamage.containsKey(INFERNAL_CAPE_TROUVER));
    }

    @Test public void optionalLowerArdougneCloaksAndRealMythicalCape()
    {
        Map<Integer, CapeMappings.Mapping> defaults = CapeMappings.enabled(new Defaults());
        assertFalse(defaults.containsKey(ARDY_CAPE_EASY));
        assertTarget(defaults, ARDY_CAPE_ELITE, SKILLCAPE_MAX_ARDY);
        assertTarget(defaults, MYTHICAL_CAPE, SKILLCAPE_MAX_MYTHICAL);
        assertFalse(defaults.containsKey(POH_TROPHY_MYTHICAL_CAPE));
        Map<Integer, CapeMappings.Mapping> lower = CapeMappings.enabled(new Defaults() {
            @Override public boolean ardougneLower() { return true; }
        });
        assertTarget(lower, ARDY_CAPE_EASY, SKILLCAPE_MAX_ARDY);
        assertTarget(lower, ARDY_CAPE_MEDIUM, SKILLCAPE_MAX_ARDY);
        assertTarget(lower, ARDY_CAPE_HARD, SKILLCAPE_MAX_ARDY);
    }

    private static void assertTarget(Map<Integer, CapeMappings.Mapping> map, int source, int target)
    {
        assertNotNull("Missing source " + source, map.get(source));
        assertEquals("Wrong target for " + source, target, map.get(source).target);
    }
}
