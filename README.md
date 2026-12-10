# Creative Discovery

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
| `creativeTakesDamage` | `false` | Creative players take damage, get hungry and are attacked by mobs, so they can die. Flight and the creative inventory stay |
| `forgetCarriedOnDeath` | `false` | Dying forgets every item you were carrying, and those items are lost instead of dropped |
| `forgetOnDeath` | `0` | How many random discoveries you lose when you die (copies you hold go too) |
| `startingItems` | `[]` | Item ids everyone starts with, like `"minecraft:dirt"` |

Discoveries are saved in `world/creativediscovery/discoveries.json`.

Starting items are never forgotten. With `sharedDiscoveries` on, anything forgotten is forgotten for
everyone, and copies other players hold go too.

## Challenge settings

`creativeTakesDamage` and `forgetCarriedOnDeath` are made to be used together: creative still lets you
fly and build, but mobs, lava, falls and hunger can kill you, and everything you had on you has to be
found again.

- Fall damage only counts once you stop flying: flying itself resets the fall.
- Players who join without the mod still take damage, but their game doesn't show the health bar.

## Known limits

- An unlock covers the item, not its variants: finding one potion unlocks every potion, and one
  enchanted book unlocks every enchanted book.
- The creative screen can still edit an unlocked item's data, as in vanilla.
- With `creativeTakesDamage`, a few game checks still look at the game mode rather than at damage,
  so some mobs and events may still treat you as a creative player.

## Building

Java 25. Build one Minecraft version at a time:

```
./gradlew build -Pmc=26.3
```

The versions are in `versions/`. Jars land in `fabric/build/libs` and `neoforge/build/libs`.
GitHub Actions builds all four versions on every push and starts a server on each loader.

## License

Not chosen yet.
