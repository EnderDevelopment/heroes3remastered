# Helden 3 – Hero Class Minecraft Mod

Helden 3 is a server-side Minecraft mod (Fabric) that adds a hero class system inspired by the classic Helden project. Players pick one of five hero classes – warrior, mage, archer, healer or assassin – receive passive potion effects and can trigger a unique active ability via the `/hero` command, each with its own cooldown. Hero choices and cooldowns are saved per world in NBT format and survive restarts. The mod adds no items or blocks and is purely command- and effect-based.

## Install

1. Install the Fabric Loader for Minecraft 26.3 (see https://fabricmc.net/use/).
2. Drop the Fabric API jar into your `mods` folder.
3. Drop the built `helden-3.0.0.jar` into your `mods` folder.
4. Start the server/client. Hero data is stored per world in `data/helden3.nbt`.

## Use

1. Join the world; you get a welcome message explaining the commands.
2. Run `/hero list` to see all hero classes with their passives and abilities.
3. Run `/hero choose <class>` (e.g. `/hero choose warrior`) to pick a class.
4. Run `/hero info` to see your current class, ability and cooldown status.
5. Run `/hero ability` to trigger your active ability when it is off cooldown.
6. Run `/hero clear` to remove your own class. Moderators and above can run `/hero clear <player>` to remove another player's class.

### Hero classes

| Class | Passive effects | Active ability (cooldown) |
| --- | --- | --- |
| Warrior | Strength II, Resistance I, Regeneration I | War Cry (60s): Strength III, Resistance II, Regeneration II for 15s. |
| Mage | Speed II, Fire Resistance, Night Vision | Frost Nova (45s): freezes enemies within 6 blocks (Slowness III, Weakness). |
| Archer | Jump Boost II, Speed I, Slow Falling | Battle Dash (40s): Speed III and Jump Boost III for 15s. |
| Healer | Regeneration II, Absorption II, Water Breathing | Healing Light (50s): full instant heal plus Absorption IV for 20s. |
| Assassin | Speed III, Night Vision, Jump Boost I | Shadow Step (10s invisibility and 15s Speed II). |

Passive effects are refreshed every 30 seconds and only re-applied shortly before they expire, so potions you drink yourself are not overridden.

### Technical notes

- Hero choices and cooldowns are saved per world and survive restarts.
- Server-side only in behavior; adds no items or blocks.
- Built for exactly one target: Fabric 26.3. Other loaders or versions are not supported.

---

More Minecraft mod projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/330874ce-bd80-4e1c-94cf-e5b534164eae?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=330874ce-bd80-4e1c-94cf-e5b534164eae
