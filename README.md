# LPC

LuckPermsChat (LPC) Universal Edition For Folia, Fabric, Paper. One Jar

Chat formatting with LuckPerms and MiniMessage.

| | Minecraft | |
|---|---|---|
| Paper, Folia | 1.16.5 and up | everything |
| Fabric | 1.16 and up | everything |
| Fabric | 1.14 to 1.15.2 | every color becomes the nearest of the 16 old ones |
| Spigot | 1.16 and up | no hover and click |
| Spigot, Paper | 1.7.10 to 1.15.2 | no hover and click, and every color becomes the nearest of the 16 old ones |

Based on [LPC](https://github.com/ThePM2/LPC) by wikmor and PM2.

## Install

Put `LPC.jar` in `plugins/` (Spigot, Paper, Folia; Java 8 or newer) or `mods/` (Fabric; from 1.19 on with [Fabric API](https://modrinth.com/mod/fabric-api)).
On Fabric it runs on dedicated servers only: a client does nothing with it, and AutoModpack leaves it out of the modpack.

[LuckPerms](https://luckperms.net) is optional: when it is there, its prefixes, suffixes, meta and permissions are used.
PlaceholderAPI is used on Spigot and Paper when it is there.

The settings are in `plugins/LPC/config.yml` or `config/lpc/config.yml`. A config.yml from the original LPC works as it is.

## Colors

These work everywhere in formats, prefixes, suffixes and the `username-color` / `message-color` meta, mixed freely:

| | |
|---|---|
| Codes | `&a` `&l` `&r` |
| Hex | `&#ff8800` `&x&f&f&8&8&0&0` `<#ff8800>` |
| Gradient | `<gradient:#ff0000:#0000ff>text</gradient>` |
| Rainbow | `<rainbow>text</rainbow>` |
| Everything else in [MiniMessage](https://docs.papermc.io/adventure/minimessage/format) | `<bold>` `<hover:show_text:'...'>` `<click:suggest_command:'/msg {name} '>` `<sprite:...>` (1.21.9+) |

A gradient may go around `{name}` and `{message}`. A color code ends the bold, italic and gradient before it.

## Commands and permissions

| Permission | |
|---|---|
| `lpc.reload` | `/lpc reload` |
| `lpc.clearchat` | `/lpc clear` |
| `lpc.debug` | `/lpc debug <player>` |
| `lpc.colorcodes` | `&a`, `&l`, ... in chat messages |
| `lpc.rgbcodes` | `&#rrggbb` in chat messages |
| `lpc.minimessage` | color, decoration, gradient and rainbow tags in chat messages (never click or hover) |

Operators have all of them, unless LuckPerms (on Spigot and Paper: any permissions plugin) says otherwise.

## Building

`./gradlew build` (needs Java 17+ to start, downloads the Java it builds with). The jar goes to `../Jar's/` when that
folder exists, else to `build/libs/`.

- `core`: formatting, config and LuckPerms, shared by every platform. Its libraries are relocated into the jar.
- `paper`: the plugin for Spigot, Paper and Folia. `core` and `paper` are Java 8.
- `fabric`: the mod, built once per range of Minecraft versions (`fabric/<first version>`) and nested in the one jar;
  Fabric Loader picks the one that fits. `shared` is in all of them, `layers` in their gradle.properties says what else:
  `legacy` (before 1.19), `modern` (1.19.1 and up), `signed` (chat from 1.19.3 on) and their own folder.
