# InventorySaver

InventorySaver is a Bukkit/Spigot/Paper/Purpur plugin for inventory and ender chest history, restore, editing, search and network sync.

Current package/main class:

```text
cz.laerin.invsave.InventorySaver
```

Current version:

```text
4.1.1-laerin
```

## Features

- Inventory and ender chest history.
- Manual, login, logout, death, autosave and world-change saves.
- Inventory and ender chest view/edit/load tools.
- Online and offline search tools.
- SQLite and MySQL support.
- Optional network sync with MySQL.
- Optional Vault economy sync.
- Admin diagnostics with `/invsave status`.
- Manual plugin-data backup with `/invsave backup`.
- Save all online players with `/invsave saveall`.
- Retention cleanup with `/invsave cleanup`.
- Safer clear command with confirmation and pre-clear backup.
- Compatibility helpers for old and modern Bukkit APIs.

## Build

Requirements:

- JDK 21 for building.
- Java 8 bytecode output for broad server compatibility.

Build with Gradle:

```powershell
.\gradlew.bat jar
```

On Linux/macOS:

```bash
chmod +x gradlew
./gradlew jar
```

The compiled plugin jar will be generated in:

```text
build/libs/
```

## Install

1. Build the jar.
2. Copy the generated `InventorySaver-<version>.jar` into the server `plugins/` folder.
3. Restart the server.
4. Edit the generated config files in `plugins/InventorySaver/`.
5. Restart again after database or sync changes.

Avoid using `/reload` for plugin updates, especially on Paper/Purpur.

## Source Layout

```text
src/main/java       Java source
src/main/resources  plugin.yml, config.yml, messages.yml and menu files
gradle/wrapper      Gradle wrapper files
```

The root folder intentionally does not contain Bukkit runtime files such as `plugin.yml`, `config.yml` or `messages.yml`; those belong in `src/main/resources`.

## Main Commands

```text
/invsave
/invsave status
/invsave backup
/invsave cleanup
/invsave save <player> [enderchest]
/invsave saveall [all|inventory|enderchest]
/invsave history <player> [enderchest]
/invsave view <player> [enderchest]
/invsave edit <player> [enderchest]
/invsave load <player> <id> [enderchest]
/invsave clear <player> [enderchest] confirm
/invsave search <online|offline> <item|material>
/invsave tasks <list|stop>
/invsave sync ...
```

## Notes

- Paper/Purpur 1.21.x changed several internals. The plugin avoids direct modern-only API calls where possible and uses reflection for compatibility-sensitive features.
- Offline player NMS access is best-effort across versions. Test before using on production networks.
- Keep a backup before replacing old production builds.

## License

No open-source license has been added yet. Add a `LICENSE` file before publishing publicly if you want other people to reuse or redistribute the code under specific terms.
