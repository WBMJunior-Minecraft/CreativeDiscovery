# Creative Discovery (working name)

Creative mode, but the creative inventory starts empty. You fill it by finding things.

Pick-block something, craft it, smelt it, pick it up or take it from a chest, and from then on it sits
in your creative tabs with unlimited copies. Everything else stays hidden, so "beat the game in creative"
or "build this contraption in creative" becomes a real challenge.

Minecraft 26.1 to 26.4, on Fabric and NeoForge.

## How it works

- **The server decides.** Anything you really hold counts as discovered. The creative screen's
  "give me this item" request is refused for anything you haven't discovered, so the rules hold
  even for players who join without the mod (they just see the full menu and get refused).
- **With the mod on your game too,** undiscovered items are hidden from every creative tab and from search.
- **Pick-block is the main way in.** In creative, pick-block on a block gives you that block,
  and pick-block on a mob gives you its spawn egg. Both count right away.
- A message above the hotbar shows each new find: `Discovered: Oak Log (12 of 1,500)`.

## Commands

| Command | Who | What it does |
| --- | --- | --- |
| `/discovery` | everyone | How many items you've found, and your latest finds |
| `/discovery progress <player>` | everyone | The same for someone else |
| `/discovery unlock <player> <item>` | operators | Gives a discovery |
| `/discovery forget <player> <item>` | operators | Takes a discovery away, and any copies they hold |
| `/discovery unlockall <player>` | operators | Unlocks every item |
| `/discovery reset <player>` | operators | Starts them over from the starting items |
| `/discovery reload` | operators | Reloads this world's config |

## Settings

Each world has its own `world/creativediscovery/config.json`, made the first time the world loads:

| Setting | Default | Meaning |
| --- | --- | --- |
| `enabled` | `true` | Turns the rules on or off for this world |
| `announceDiscoveries` | `true` | Shows the message above the hotbar for new finds |
| `sharedDiscoveries` | `false` | Every player shares one list, for co-op |
| `forgetOnDeath` | `0` | How many random discoveries you lose when you die (copies you hold go too) |
| `startingItems` | `[]` | Item ids everyone starts with, like `"minecraft:dirt"` |

Discoveries are saved in `world/creativediscovery/discoveries.json`.

## Known limits

- An unlock covers the item, not its variants: finding one potion unlocks every potion, and one
  enchanted book unlocks every enchanted book.
- The creative screen can still edit an unlocked item's data, as in vanilla.

## Building

Java 25. Build one Minecraft version at a time:

```
./gradlew build -Pmc=26.3
```

The versions are in `versions/`. Jars land in `fabric/build/libs` and `neoforge/build/libs`.
GitHub Actions builds all four versions on every push and starts a server on each loader.

## License

Not chosen yet.
