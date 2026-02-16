# APlugin Agent Guide

This document is designed to help AI agents adapt to the `APlugin` codebase efficiently.

## 1. Project Overview

**Name**: APlugin
**Type**: Minecraft Server Plugin (Paper/Spigot)
**Target Version**: Minecraft 1.20.4
**Description**: A collection of utility and fun mechanics including self-destruction, kill-tracking weapons, and message spoofing.

## 2. Tech Stack & Environment

- **Language**: Java (JDK 17 or higher recommended for MC 1.20+)
- **Build System**: Gradle (Kotlin DSL `build.gradle.kts`)
- **Dependencies**:
  - `io.papermc.paper:paper-api:1.20.4-R0.1-SNAPSHOT`
  - Shadow Jar plugin for shading dependencies if necessary.

## 3. Project Structure

The project follows the standard Gradle/Maven directory layout:

```
d:\Code_Project\Personal\APlugin\
├── src\
│   └── main\
│       ├── java\io\github\aimony\
│       │   ├── APlugin.java           // Main entry point (extends JavaPlugin)
│       │   ├── TripleSlashCommandListener.java // /// 命令拦截器
│       │   ├── boom\                   // Module: 爆炸功能
│       │   │   ├── BoomCommand.java
│       │   │   ├── ExplosionHandler.java
│       │   │   ├── BoomTimerTask.java
│       │   │   ├── DetonatorItem.java
│       │   │   └── DetonatorListener.java
│       │   ├── fakemsg\               // Module: Fake Message logic
│       │   └── soulsword\             // Module: Soul Sword/Tracker logic
│       └── resources\
│           └── plugin.yml             // Plugin configuration (commands, permissions)
├── build.gradle.kts                   // Build configuration
├── settings.gradle.kts
└── AGENTS.md                          // This file
```

## 4. Key Features & Modules

### A. Boom Module (`/boom`)

- **Package**: `io.github.aimony.boom`
- **Function**: 提供多种爆炸玩法。
- **Variants**:
  - `/boom`: 立即自爆，不破坏方块。
  - `/boom block`: 立即自爆，破坏方块。
  - `/boom timer <秒数>`: 定时炸弹模式，玩家头上出现倒计时，归零时爆炸。
  - `/boom give`: 获取远程引爆器物品，右键标记目标，左键引爆。
- **Permissions**: `aplugin.boom`
- **Key Files**:
  - `BoomCommand.java` — 命令分发器
  - `ExplosionHandler.java` — 爆炸逻辑（原地自爆 + 远程引爆）
  - `BoomTimerTask.java` — 定时炸弹倒计时任务（ArmorStand 全息文字 + BukkitRunnable）
  - `DetonatorItem.java` — 引爆器物品工具类（创建、识别）
  - `DetonatorListener.java` — 引爆器交互监听器（右键标记、左键引爆）

### B. Soul Tracker Module (`/st`)

- **Package**: `io.github.aimony.soulsword`
- **Function**: Provides a custom sword ("Soul Eater") that tracks kill counts.
- **Command**: `/st give` (gives the sword to the player).
- **Permissions**: `aplugin.soultracker`
- **Key Files**: Likely involves `SoulSwordUtil` (mentioned in open files).

### C. Fake Message Module (`/fakemsg`)

- **Package**: `io.github.aimony.fakemsg`
- **Function**: Allows sending chat messages appearing to be from another user.
- **Command**: `/fakemsg <player> <message>`
- **Permissions**: `aplugin.fakemsg`

### D. Triple Slash Commands (`///`)

- **Pattern**: The plugin supports a "hidden" command style using `///` prefix (e.g., `///boom`, `///st`).
- **Implementation**: These are likely intercepted via a Chat Listener rather than standard command registration, allowing them to look like chat to the client but be processed as commands by the server.

## 5. Development Tasks & Workflows

### Building the Project

Run the following command in the root directory:

```bash
./gradlew build
```

Artifacts are generated in `build/libs/`.

### Adding New Features

1.  **Command Registration**: Add the command to `plugin.yml` under `commands` section.
2.  **Permissions**: Define new permissions in `plugin.yml` under `permissions`.
3.  **Triple Slash Support**: If the feature needs `///` support, ensure it's added to the relevant listener (e.g., `TripleSlashCommandListener` if it exists, or check `AsyncPlayerChatEvent` handlers).
4.  **Update AGENTS.md**: Whenever a new component or major feature is added, YOU MUST update `AGENTS.md` to reflect the changes. Keep the documentation in sync with the code.

## 6. Common Patterns

- **User Feedback**: Use Adventure API (Components) for sending colored/formatted messages to players.
- **Safety Checks**: Ensure commands like `/boom` check if the sender is a Player (not Console) and has appropriate permissions.
