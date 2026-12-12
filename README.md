# Entity Hunters

An open-world multiplayer horror and entity-hunting plugin for Paper 26.3.

## Build

- Java 25
- Gradle
- Paper API 26.3

Run `gradle build`. The plugin jar is produced in `build/libs`.

## Required server plugins

- ModelEngine
- PacketEvents
- PlaceholderAPI
- MythicMobs

SQLite JDBC, HikariCP, and SLF4J are declared as Paper-managed runtime libraries.

## Optional integration

WorldGuard is the only optional plugin integration. Structure protection is enabled by default when WorldGuard is installed. If WorldGuard is absent, or protection is disabled in `config.yml`, generated structures remain breakable.

## Entity categories

- Anomalies
- Classics
- Realistic
- Ghosts

The project is at its foundation stage. Entity AI, spawning, investigation, capture equipment, containment, leaderboards, and model integrations are planned implementation milestones, not yet completed features.
