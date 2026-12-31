# Maxify

Maxify is a cosmetic RuneLite plugin that displays supported capes and quivers as their corresponding max cape appearances. The changes are local to your client and do not confer max cape ownership, stats, benefits or item charges.

## Features

- Replace the worn cape model and the inventory, bank and equipment icons independently.
- Enable or disable each cape family separately.
- Include Trouver-locked, broken and mangled variants where matching native item definitions are available.
- All six usable Dizana's quiver states and six damaged states.
- Reuses native game models and sprites. No game assets are bundled.
- No custom item names, server requests, account data collection, automated actions, or modifications to actual items.

## Supported cape families

| Family | Cosmetic target |
| --- | --- |
| Infernal cape | Infernal max cape |
| Fire cape | Fire max cape |
| Mythical cape | Mythical max cape |
| Ava's accumulator | Accumulator max cape |
| Ava's assembler | Assembler max cape |
| Masori assembler | Masori assembler max cape |
| Dizana's quiver | Dizana's max cape |
| Saradomin, Guthix and Zamorak capes | Corresponding god max cape |
| Imbued Saradomin, Guthix, Zamorak and ancient capes | Corresponding imbued god max cape |
| Deadman imbued god capes | Corresponding standard imbued god max cape |
| Ardougne cloak 4 | Ardougne max cape |
| Ardougne cloaks 1–3 (optional) | Ardougne max cape |

There are 52 explicitly mapped item variants; 49 are enabled by default. See [CAPE-MAPPINGS.csv](CAPE-MAPPINGS.csv) for exact item IDs and states.

## Important distinctions

- The four Deadman imbued god capes use their standard imbued max cape appearances. There are no separate Deadman max cape item definitions in the API version used for development.
- The locked imbued ancient cape uses the standard ancient max cape artwork because we did not identify a distinct locked max cape definition. Its actual locked state and real item name are preserved.
- Broken and mangled variants are only changed where a matching damaged max cape exists. These items never receive a worn appearance.
- Dizana's quiver keeps its actual charge state and additional ammo slot.
- Bank placeholders are changed where corresponding source and target placeholders exist. Third-party overlay images or unusual interface variants may behave differently.
- The plugin affects only the local player's worn appearance. Other players do not see the change.

## Configuration

Open Maxify in the RuneLite plugin configuration panel. Independently toggle **Replace worn model**, **Replace item icons**, **Include Trouver-locked items**, and **Include broken and mangled items**. Each supported cape family also has its own switch. Disable the plugin to restore the original appearance.

## Developer setup

This is a Gradle Java project with Java 11-compatible plugin bytecode. The Gradle wrapper supports Java 26. For local testing on macOS with Temurin 26:

```sh
export JAVA_HOME=$(/usr/libexec/java_home -v 26)
./gradlew test
./gradlew run
```

Use RuneLite's [official development Jagex account authentication](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts) if needed.

The worn model uses the public local-player appearance API. The icon implementation requests the native target sprite with the appropriate shadow, outline and quantity arguments and copies its exact pixels into the corresponding source sprite buffer before rendering. The original item definitions, IDs, names, clicks, quantities and actual stats are not changed. The code uses no reflection and does not require additional runtime libraries.

## Verification

The v0.5.0 source has been tested in a local RuneLite development client on macOS by the project owner, who reported that the replacement appearances and icons work. The Java sources also compiled against RuneLite 1.13.10 using Temurin 26 with Java 11-compatible bytecode, and all eleven unit tests passed. Plugin Hub review and CI are separate and their approval is not implied by the local tests.

## Credits

The cache-update timing and native shadow variants were informed by [Pernixify](https://github.com/blazemondota2/pernix-transmog) by blazemondota2. Maxify uses its own fixed cape mappings and transfers already-rendered target sprites instead of drawing custom models or icons. The plugin's source and repository documentation were developed with ChatGPT's assistance.

The original Maxify logo is a repository listing icon, not an in-game item asset.

## Licence

BSD 2-Clause. See [LICENSE](LICENSE).
