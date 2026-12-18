# Changelog

All notable changes to ItemHighlighter are documented here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).
ItemHighlighter is versioned semantically (`MAJOR.MINOR.PATCH`).
It runs on Minecraft 26.4 (Fabric only for now), 26.3, 26.2 and 26.1 (Fabric + Forge + NeoForge, Java 25) and requires
 [Mycel](https://github.com/MyCelium-GG/MyCel-Lib) (`my.celium.org`).

## [1.5.4] - 2026-12-18

### Changed
- NeoForge and Forge: also for Minecraft 26.4.1.
- Requires Mycel 1.9.2 or newer.

### Fixed
- Forge 26.4: no more crash at startup on Forge 26.4-67.0.6 and newer, which includes Forge for 26.4.1 (Forge removed the call the mod used to add its settings screen).

## [1.5.3] - 2026-12-17

### Changed
- Fabric: also for Minecraft 26.4.1 (the 26.4 jar runs on it unchanged).
- Requires Mycel 1.9.1 or newer.

## [1.5.2] - 2026-12-11

### Added
- Forge support on Minecraft 26.4.

### Changed
- Requires Mycel 1.8.2 or newer.

## [1.5.1] - 2026-12-09

### Added
- NeoForge support on Minecraft 26.4.

### Changed
- Requires Mycel 1.8.1 or newer.

## [1.5.0] - 2026-12-08

### Added
- Minecraft 26.4 support on Fabric. Forge and NeoForge follow as soon as they support 26.4.

### Changed
- Requires Mycel 1.8.0 or newer.

## [1.4.0] - 2026-12-02

### Added
- Effects for each item: solid, pulse, rainbow and, for Christmas, candy cane and Christmas lights. The menu shows them live; they move in slots and on world outlines. Turn the motion off with `animations`.
- Slot styles: glow, frame or fill (`slotStyle`).
- Shift + the highlight key over an item in any inventory marks it with the highlight you used last, or unmarks it.
- The highlight and inventory keys close the menu.

### Changed
- The menu looks like a vanilla screen now: a grey window with inventory slots, normal Minecraft buttons and the creative inventory's scrollbar. Your highlights and all items have a tab each.
- World outlines show the exact color you picked instead of the closest of 16.
- A softer slot glow, drawn behind the item, so icons, counts and durability bars look exactly as in vanilla.

### Fixed
- Left-handed players: the offhand slot's highlight was on the wrong side of the hotbar.
- World outlines no longer change an item's team or glowing state on your client.

## [1.3.0] - 2026-11-19

### Added
- In 11 languages: English, German, Spanish, French, Dutch, Brazilian Portuguese, Russian, Polish, Italian, Japanese and Simplified Chinese.
- Installed without Mycel, the game still starts: the mod stays off and tells you in chat that Mycel is missing, with a download link.

### Changed
- Needs Mycel 1.7.0.

## [1.2.2] - 2026-11-04

### Changed
- Built for Mycel 1.6.1: chat messages get the new MyCelium look, and Mycel can share anonymous stats if you agree. What is sent: https://wiki.mycelium-gg.org/privacy#mycel-stats

### Added
- Anonymous stats (how many and which items get highlighted) so we know what to improve. They follow your answer on Mycel's stats screen; nothing else is asked. What is sent: https://wiki.mycelium-gg.org/privacy#stats-itemhighlighter

## [1.2.1] - 2026-11-02

### Changed
- Settings screen: on/off settings now show their real state when it opens (fixed in Mycel).
- Built against the newest Fabric API, Forge and NeoForge, including the first stable NeoForge for 26.3.

## [1.2.0] - 2026-10-31

### Added

- A menu, on **H** or `/hl`: your highlighted items, a search over every item,
  a color palette, picker and hex field with a live preview, and switches for
  the slot glow and world glow. Hover an item in any inventory and press H to
  color that one.
- `worldGlow` config to turn off the outline around dropped items and item
  frames.

### Changed

- New look in slots: a soft glow from the slot's edge replaces the outline and
  tint drawn over the item. Items and stack counts stay fully readable, and
  blocks no longer get a plain box.
- `/hl` with no color opens the menu instead of using `defaultColor`.
- Recoloring an item keeps its place in the list.

### Fixed

- Highlights drew over the stack count.

## [1.1.0] - 2026-10-28

### Added

- Minecraft 26.2 and 26.1 (26.1, 26.1.1, 26.1.2) support. Each release now
  has jars for 26.3, 26.2 and 26.1 on Fabric, Forge and NeoForge; pick the
  ones named for your Minecraft.

### Changed

- Requires Mycel 1.5.1 (for the same Minecraft version).

## [1.0.5] - 2026-10-26

### Added

- An icon in the mod list on Fabric, Forge and NeoForge.

### Changed

- Requires Mycel 1.4.1.

## [1.0.4] - 2026-10-25

### Changed

- Requires Mycel 1.4.0. Operators now get one chat line per session when a
  MyCelium mod has an update, and `/mycel mods` marks it.

### Fixed

- A highlight file that could not be read was replaced by an empty one on
  the next highlight. It is now kept as `itemhighlighter_data.json.broken`,
  and saves are atomic, so a crash mid-save can no longer corrupt the file.

## [1.0.3] - 2026-10-23

### Changed

- Requires Mycel 1.3.1.
- New default highlight color: wiki orange `#FFA657` instead of legacy
  yellow `#FFFF55`. Existing configs keep the color they have.

## [1.0.2] - 2026-10-19

### Changed

- Updated Mycel lib to 1.3.0: Mycel's chat messages now use the MyCelium wiki's
  red style.
- Checks for new versions through the MyCelium wiki (one log line when an
  update is out; turn off with `enableUpdateChecker` in `config/mycel.json`).

### Fixed

- Highlighted entities now actually glow on the client. The glow flag is set
  directly instead of through `setGlowingTag`, which could never turn it on.

## [1.0.1] - 2026-10-10

### Changed

- Updated Mycel lib to 1.2.1.

## [1.0.0] - 2026-10-10

### Added

- Initial release.
- `/hl` client command (no permissions needed): `/hl #RRGGBB` highlights
  the held item type (legacy `&`/`§` codes work too), `/hl` uses the
  configured `defaultColor`, `/hl clear` removes the held item's highlight,
  `/hl list` shows every highlighted item with a color swatch.
- Per-item-type highlights with custom colors, persisted across restarts in
  `config/itemhighlighter_data.json` (up to 256 items, oldest dropped first).
- `matchComponents` config: when true, only stacks identical to the
  highlighted one match (same enchantments, custom name, damage and other
  components); when false, every item of the same type highlights.
- Glowing world outline for dropped items and item frames holding
  highlighted items, using vanilla's own glow rendering (nearest of the 16
  palette colors; the exact color still shows in the hotbar, tooltip and
  `/hl list`).
- Texture-hugging tint over highlighted item sprites in the hotbar, offhand,
  inventories and containers: opaque texels tinted, crisp outline plus soft
  halo on adjacent transparent texels, empty sprite corners untouched.
- Colored `★ Highlighted` tooltip line on highlighted items everywhere
  (inventory, chests, recipe book, creative menu); rarity colors and other
  tooltip lines untouched.
- Config (`config/itemhighlighter.json`): `enabled`, `defaultColor`
  (`0xFFFF55`), `showTooltipLine`, `hotbarHighlight`, `matchComponents`.
  Reload live with `/mycel reload itemhighlighter`; config screen available
  from the mod list on Forge and NeoForge.
- Client-side only, no keybinds. Built on Mycel 1.2.1
  (`com.github.MyCelium-GG:MyCel-Lib:1.2.1` via JitPack).
