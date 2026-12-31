package com.maxify;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup(MaxifyConfig.GROUP)
public interface MaxifyConfig extends Config
{
    String GROUP = "maxify";

    @ConfigSection(name = "Appearance", description = "Appearance options", position = 0)
    String APPEARANCE = "appearance";

    @ConfigSection(name = "Melee", description = "Melee options", position = 1)
    String MELEE = "melee";

    @ConfigSection(name = "Ranged", description = "Ranged options", position = 2)
    String RANGED = "ranged";

    @ConfigSection(name = "God capes", description = "God capes options", position = 3)
    String MAGIC = "magic";

    @ConfigSection(name = "Deadman god capes", description = "Deadman god capes options", position = 4)
    String DEADMAN = "deadman";

    @ConfigSection(name = "Ardougne", description = "Ardougne options", position = 5)
    String UTILITY = "utility";

    @ConfigItem(keyName = "icons", name = "Replace item icons", description = "Use max cape item visuals in inventory, bank, equipment and other native item views.", section = APPEARANCE, position = 0)
    default boolean icons() { return true; }

    @ConfigItem(keyName = "worn", name = "Replace worn model", description = "Use the matching max cape model on your local character.", section = APPEARANCE, position = 1)
    default boolean worn() { return true; }

    @ConfigItem(keyName = "locked", name = "Include Trouver-locked items", description = "Apply enabled cape mappings to locked items, without altering their actual locked status.", section = APPEARANCE, position = 2)
    default boolean locked() { return true; }

    @ConfigItem(keyName = "damaged", name = "Include broken and mangled items", description = "Only change damaged items when a matching damaged max cape model exists. Does not repair items.", section = APPEARANCE, position = 3)
    default boolean damaged() { return true; }

    @ConfigItem(keyName = "infernal", name = "Infernal cape", description = "Replace this cape and its supported variants with the matching max cape appearance.", section = MELEE, position = 0)
    default boolean infernal() { return true; }

    @ConfigItem(keyName = "fire", name = "Fire cape", description = "Replace this cape and its supported variants with the matching max cape appearance.", section = MELEE, position = 1)
    default boolean fire() { return true; }

    @ConfigItem(keyName = "mythical", name = "Mythical cape", description = "Replace this cape and its supported variants with the matching max cape appearance.", section = MELEE, position = 2)
    default boolean mythical() { return true; }

    @ConfigItem(keyName = "accumulator", name = "Ava’s accumulator", description = "Replace this cape and its supported variants with the matching max cape appearance.", section = RANGED, position = 3)
    default boolean accumulator() { return true; }

    @ConfigItem(keyName = "assembler", name = "Ava’s assembler", description = "Replace this cape and its supported variants with the matching max cape appearance.", section = RANGED, position = 4)
    default boolean assembler() { return true; }

    @ConfigItem(keyName = "masori", name = "Masori assembler", description = "Replace this cape and its supported variants with the matching max cape appearance.", section = RANGED, position = 5)
    default boolean masori() { return true; }

    @ConfigItem(keyName = "quiver", name = "Dizana’s quiver (all states)", description = "Replace this cape and its supported variants with the matching max cape appearance.", section = RANGED, position = 6)
    default boolean quiver() { return true; }

    @ConfigItem(keyName = "saradomin", name = "Saradomin cape", description = "Replace this cape and its supported variants with the matching max cape appearance.", section = MAGIC, position = 7)
    default boolean saradomin() { return true; }

    @ConfigItem(keyName = "guthix", name = "Guthix cape", description = "Replace this cape and its supported variants with the matching max cape appearance.", section = MAGIC, position = 8)
    default boolean guthix() { return true; }

    @ConfigItem(keyName = "zamorak", name = "Zamorak cape", description = "Replace this cape and its supported variants with the matching max cape appearance.", section = MAGIC, position = 9)
    default boolean zamorak() { return true; }

    @ConfigItem(keyName = "imbuedSaradomin", name = "Imbued Saradomin cape", description = "Replace this cape and its supported variants with the matching max cape appearance.", section = MAGIC, position = 10)
    default boolean imbuedSaradomin() { return true; }

    @ConfigItem(keyName = "imbuedGuthix", name = "Imbued Guthix cape", description = "Replace this cape and its supported variants with the matching max cape appearance.", section = MAGIC, position = 11)
    default boolean imbuedGuthix() { return true; }

    @ConfigItem(keyName = "imbuedZamorak", name = "Imbued Zamorak cape", description = "Replace this cape and its supported variants with the matching max cape appearance.", section = MAGIC, position = 12)
    default boolean imbuedZamorak() { return true; }

    @ConfigItem(keyName = "imbuedAncient", name = "Imbued ancient cape", description = "Replace this cape and its supported variants with the matching max cape appearance.", section = MAGIC, position = 13)
    default boolean imbuedAncient() { return true; }

    @ConfigItem(keyName = "deadmanSaradomin", name = "Deadman Saradomin cape", description = "Use the standard corresponding max cape appearance; no separate Deadman max cape exists.", section = DEADMAN, position = 14)
    default boolean deadmanSaradomin() { return true; }

    @ConfigItem(keyName = "deadmanGuthix", name = "Deadman Guthix cape", description = "Use the standard corresponding max cape appearance; no separate Deadman max cape exists.", section = DEADMAN, position = 15)
    default boolean deadmanGuthix() { return true; }

    @ConfigItem(keyName = "deadmanZamorak", name = "Deadman Zamorak cape", description = "Use the standard corresponding max cape appearance; no separate Deadman max cape exists.", section = DEADMAN, position = 16)
    default boolean deadmanZamorak() { return true; }

    @ConfigItem(keyName = "deadmanAncient", name = "Deadman ancient cape", description = "Use the standard corresponding max cape appearance; no separate Deadman max cape exists.", section = DEADMAN, position = 17)
    default boolean deadmanAncient() { return true; }

    @ConfigItem(keyName = "ardougne", name = "Ardougne cloak 4", description = "Replace this cape and its supported variants with the matching max cape appearance.", section = UTILITY, position = 18)
    default boolean ardougne() { return true; }

    @ConfigItem(keyName = "ardougneLower", name = "Ardougne cloaks 1–3 (extra)", description = "Also show lower-tier Ardougne cloaks as the Ardougne max cape; their stats and teleports stay unchanged.", section = UTILITY, position = 19)
    default boolean ardougneLower() { return false; }

}
