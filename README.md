![ItemHighlighter](docs/img/page/title.png)

<p align="center">
  <a href="https://www.curseforge.com/minecraft/mc-mods/item-highlighter-mod"><img src="https://img.shields.io/curseforge/dt/1730603?style=flat-square&logo=curseforge&logoColor=white&label=downloads&color=F16436" alt="CurseForge downloads"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/item-highlighter-mod/files"><img src="https://img.shields.io/badge/Minecraft-26.1%20--%2026.4-62B47A?style=flat-square" alt="Minecraft 26.1 to 26.4"></a>
  <img src="https://img.shields.io/badge/loaders-Fabric%2C%20Forge%2C%20NeoForge-1E88E5?style=flat-square" alt="Fabric, Forge, NeoForge">
  <img src="https://img.shields.io/badge/side-client%20only-8E44AD?style=flat-square" alt="Client only">
  <img src="https://img.shields.io/badge/Java-25-E76F00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 25">
  <a href="https://www.curseforge.com/minecraft/mc-mods/mycel"><img src="https://img.shields.io/badge/requires-Mycel-F16436?style=flat-square&logo=curseforge&logoColor=white" alt="Requires Mycel"></a>
  <a href="https://wiki.mycelium-gg.org/itemhighlighter/"><img src="https://img.shields.io/badge/docs-wiki-0A7BBB?style=flat-square" alt="Docs on the wiki"></a>
  <a href="https://github.com/MyCelium-GG/Item-Highlighter/blob/main/LICENSE"><img src="https://img.shields.io/github/license/MyCelium-GG/Item-Highlighter?style=flat-square&color=F2C14E" alt="License"></a>
</p>

<p align="center">
  <a href="https://wiki.mycelium-gg.org/itemhighlighter/"><img src="docs/img/page/b-wiki.png" alt="Wiki" height="45"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/mycel"><img src="docs/img/page/b-mycel.png" alt="Get Mycel" height="45"></a>
</p>

![Highlighted items lying in the world with glowing outlines](docs/img/page/world-glow.png)

![What it does](docs/img/page/h-what-it-does.png)

Twenty full chests, and somewhere in there are your diamonds. ItemHighlighter lets you give any item a color, and from then on you spot it right away. It glows softly in your hotbar and in every inventory, and the icon and number stay easy to read.

It also gets a glowing outline when it lies on the ground or hangs in an item frame.

![A chest of mining loot where the highlighted diamonds and emeralds glow in their own colors](docs/img/page/chest.png)

![How to use it](docs/img/page/h-how-to-use-it.png)

Point at an item in any inventory, press **H** and choose a color. That's all. Press H in the world to mark the item you're holding, or search for items you don't even have yet.

Shift + H marks or unmarks an item with your last color. Your choices are saved.

![Colors and effects](docs/img/page/h-colors-and-effects.png)

Choose from a palette, use the color picker or type a hex code, and see the result right away. Each item can have its own effect: solid, pulse, rainbow, candy cane or Christmas lights. In a slot you can show it as a glow, a frame or a filled square.

![The highlight menu with item search, color palette and color picker](docs/img/page/menu.png)

![Commands](docs/img/page/h-commands.png)

- `/hl`: opens the menu
- `/hl #FF0000`: gives the item in your hand that color
- `/hl clear`: removes its highlight
- `/hl list`: shows everything you've highlighted

![How to install](docs/img/page/h-how-to-install.png)

Put ItemHighlighter and Mycel, the small library all our mods use, into your mods folder. On Fabric you also need Fabric API. It runs only in your own game, so it works on every server.

- **Minecraft**: 26.1 to 26.4
- **Loaders**: Fabric, Forge and NeoForge
- **Java**: 25
- **Languages**: English, German, Spanish, French, Dutch, Brazilian Portuguese, Russian, Polish, Italian, Japanese, Simplified Chinese

![Settings](docs/img/page/h-settings.png)

The settings are in `config/itemhighlighter.json`. You can also change them in game: from the mod list, on Fabric with Mod Menu, or with `/mycel set itemhighlighter`.

| Key | Default | What it does |
| --- | --- | --- |
| `enabled` | `true` | Master switch. Set it to `false` and the mod does nothing at all until you flip it back. |
| `defaultColor` | `0xFFA657` | The color an item starts on in the menu before you pick one, as packed hex RGB (`0x000000`–`0xFFFFFF`). |
| `showTooltipLine` | `true` | Append the colored `★ Highlighted` line to highlighted items' tooltips. Turn it off to keep just the glow. |
| `hotbarHighlight` | `true` | Show the glow behind highlighted items in the hotbar, offhand, inventories, and containers. Turn it off to keep just the tooltip line and world glow. The menu has a switch for it. |
| `slotStyle` | `GLOW` | What a highlighted slot looks like: `GLOW` (a soft glow with a bright edge), `FRAME` (only the edge) or `FILL` (an evenly tinted slot). The menu has a button for it. |
| `worldGlow` | `true` | Give highlighted dropped items and item frames a glowing outline in the world, in the highlight's exact color. The menu has a switch for it. |
| `animations` | `true` | Let the pulse, rainbow, candy cane and Christmas lights effects move. When off they stand still. |
| `matchComponents` | `false` | Only highlight stacks identical to the held one (same enchantments, custom name, damage, and other components). Off means every item of the same type highlights. Highlights made in one mode only match in that mode. |

![Anonymous stats](docs/img/page/h-anonymous-stats.png)

ItemHighlighter can send anonymous stats and errors in its own code. In your own game a screen asks you first, and nothing is sent before you agree. On servers it is on unless the owner sets `shareStats` and `shareErrors` to `false` in `config/mycel.json`. Nothing is sent on the very first start. [What is sent](https://wiki.mycelium-gg.org/privacy#stats-itemhighlighter)

Every detail is on the wiki.

<p align="center">
  <a href="https://wiki.mycelium-gg.org/itemhighlighter/"><img src="docs/img/page/b-wiki.png" alt="Wiki" height="45"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/mycel"><img src="docs/img/page/b-mycel.png" alt="Get Mycel" height="45"></a>
</p>

![More from MyCelium](docs/img/page/h-more-from-mycelium.png)

<p align="center">
  <a href="https://www.curseforge.com/minecraft/mc-mods/brewing-plus"><img src="docs/img/page/b-brewing.png" alt="Brewing+" height="45"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/better-server-list"><img src="docs/img/page/b-better-server-list.png" alt="Better Server List" height="45"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/auto-block-refiller"><img src="docs/img/page/b-autoblockrefiller.png" alt="AutoBlockRefiller" height="45"></a>
</p>
