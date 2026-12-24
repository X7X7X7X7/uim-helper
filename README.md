# UIM Helper

Step-by-step routes for Ultimate Ironmen, for getting useful items from scratch.

Without a bank, replacing something like a salve amulet or a Dramen staff means remembering every tool,
shop and shortcut along the way. UIM Helper lists what you need, then guides you to each thing in order.

## Features

- **Item checklist** showing what you're carrying and where to get the rest.
- **Ordered steps** with travel suggestions for each stop.
- **Highlights** for the NPC, object, ground item or inventory item the current step uses.
- **Directions** from a hint arrow and a world map marker, plus a line to follow through confusing tunnels.
- **Automatic progress** based on your inventory, worn equipment and location. Start part way through and the
  steps you've already covered are ticked off.

## Tasks

| Task | Levels | Quests |
|---|---|---|
| Craft Sapphire lantern | 20 Crafting, 49 Firemaking | Sins of the Father |
| Get Ice gloves | 50 Mining | None |
| Make Salve amulet (e) | None | Haunted Mine, Lair of Tarn Razorlor |
| Get Ava's accumulator | 50 Ranged | Animal Magnetism |
| Craft Dramen staff | 36 Woodcutting, 31 Crafting | Lost City |
| Make Slayer ring | 75 Crafting, 40 Mining, 40 Smithing | None |
| Make Ring of recoil | 7 Magic, 20 Crafting, 40 Mining, 40 Smithing | None |
| Make Bracelet of slaughter | 49 Magic, 38 Crafting, 40 Mining, 20 Smithing | Shilo Village |
| Make Sunlight crossbow, with moonlight antler bolts | 91 Hunter (72 for only the crossbow), 74 Fletching | Children of the Sun |
| Make Purging staff | 74 Crafting, 55 Smithing | While Guthix Sleeps |
| Make Scorching bow | 85 Fletching, 75 Woodcutting | While Guthix Sleeps |
| Make Sapphire bolts (e) | 53 Smithing, 56 Fletching, 20 Crafting, 7 Magic | None |
| Make Ruby bolts (e) | 73 Smithing, 63 Fletching, 34 Crafting, 49 Magic | None |
| Make Diamond bolts (e) | 73 Smithing, 65 Fletching, 43 Crafting, 57 Magic | None |
| Craft Small fur pouch | 31 Hunter, 35 Crafting | None |
| Craft Medium fur pouch | 41 Hunter, 50 Crafting | None |
| Craft Large fur pouch | 55 Hunter, 65 Crafting | None |

These are the requirements for the route itself. Some of the suggested teleports have their own.
Crafting a Slayer ring also needs the Ring bling Slayer unlock. The Purging staff and Scorching bow routes assume
you already have a tormented synapse. The bolt routes need Karamja gloves and access to the inner part of Mor Ul Rek,
which takes a fire cape.

### Bolt calculator

Each bolt task has a box for how many bolts you want. It works out the chaos runes, Tokkul, ore, coal, gems, feathers
and enchanting runes for that many. Chaos runes are
counted at 9 Tokkul each, which is what the TzHaar rune shop pays when you sell them all in one world.

## How to use it

1. Click the lantern icon in the RuneLite sidebar.
2. Pick a task. Its notes cover anything to know before you set off.
3. Follow the highlighted step. The next one appears when you've done it.

Click a step in the sidebar to skip it, and click it again to undo. **Stop and go back** returns to the list.

Only your inventory and worn equipment are counted. Items in a looting bag, a fur pouch or other storage are not.

## Settings

| Setting | What it does |
|---|---|
| Gem shop | Buy gems in Al Kharid or Aldarin |
| Cosmic rune shop | Buy cosmic runes from Ali in Al Kharid (needs part of Rogue Trader) or in Tal Teklan |
| Chaos rune shop | Buy chaos runes in Varrock or Prifddinas for the bolt tasks |
| Moonlight bolts | How many moonlight antler bolts to make with the sunlight crossbow. Set to 0 for only the crossbow |
| Highlight colour | Colour of all highlights and path lines |
| Show hint arrow | Point the game's hint arrow at the current step |
| Mark on world map | Mark the current step on the world map |
| Use Shortest Path plugin | Draw a route to each step. Needs the Shortest Path plugin from the Plugin Hub |

## Suggestions and problems

Open an issue on this repository. For a problem with a route, include the task, the step and what happened.

## Adding a task

1. Create a class in `com.uimhelper.tasks` that builds a `UimTask`, using `SapphireLanternTask` as a model.
2. Give each step a `doneWhen` that stays true after a later step uses up its result. For example, "has the
   cut gem *or* has the finished lantern".
3. Add it to `TaskRegistry`, and play it through in `RouteTest`.

Start RuneLite with the plugin loaded by running `./gradlew run`.

## Credits

The step, requirement and highlight design follows
[Quest Helper](https://github.com/Zoinkwiz/quest-helper) by Zoinkwiz, which was also a source for some
locations. Item, shop and route details come from the
[Old School RuneScape Wiki](https://oldschool.runescape.wiki).

Licensed under the [BSD 2-Clause License](LICENSE).
