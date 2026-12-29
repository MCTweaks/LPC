# LPC

LuckPermsChat (LPC) Universal For Folia, Fabric, Paper. One Jar

Chat formatting with LuckPerms and MiniMessage, for Minecraft 1.20.1 and up.

Based on [LPC](https://github.com/ThePM2/LPC) by wikmor and PM2.

## Install

Put `LPC.jar` in `plugins/` (Paper, Folia) or `mods/` (Fabric, with [Fabric API](https://modrinth.com/mod/fabric-api)).
On Fabric only the server needs it.

[LuckPerms](https://luckperms.net) is optional: when it is there, its prefixes, suffixes, meta and permissions are used.
PlaceholderAPI is used on Paper when it is there.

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

Operators have all of them, unless LuckPerms (on Paper: any permissions plugin) says otherwise.

## Building

`./gradlew build` (needs Java 17+ to start, downloads the Java it builds with). The jar goes to `../Jar's/` when that
folder exists, else to `build/libs/`.

- `core`: formatting, config and LuckPerms, shared by every platform. Its libraries are relocated into the jar.
- `paper`: the Paper and Folia plugin.
- `fabric`: the mod, built once per range of Minecraft versions (`fabric/<first version>`) and nested in the one jar;
  Fabric Loader picks the one that fits. `Compat` holds what differs between them.
