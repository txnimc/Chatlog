# Chatlog

Keeps a much longer chat history and holds on to it when you disconnect, switch worlds or restart the game.

- **Longer history:** keeps 2000 chat messages instead of vanilla's 100, and 500 of your own sent messages and
  commands for the up arrow (both up to 32768).
- **Kept on disconnect:** leaving a world or server no longer wipes the chat. Older chat stays faded until you open
  the chat, and a line with the world or server name and the time marks where each new session starts.
- **Saved between restarts:** the chat and your sent messages are written to `chatlog/history.json` in the game
  folder, so they are still there next time you play.
- Client-side only. Every option is in `config/chatlog-client.toml`. F3+D still clears the chat.
- Requires [TxniLib](https://modrinth.com/mod/txnilib) (and Fabric API on Fabric).

Built from one source tree for Fabric, NeoForge and Forge across Minecraft versions with
[Stonecutter](https://stonecutter.kikugie.dev/). See
`dev/playtest/README.md` for the automated playtests.

| Minecraft | Loaders |
|---|---|
| 26.4.1 | Fabric, NeoForge |
| 26.1.2 | Fabric, NeoForge |
| 1.21.1 | Fabric, NeoForge |
| 1.20.1 | Fabric, Forge |

## Building

Needs JDK 25 for Gradle (other JDKs are downloaded as needed).

```
./gradlew dist          # all jars into dist/
./gradlew :26.4.1-fabric:runClient
```
