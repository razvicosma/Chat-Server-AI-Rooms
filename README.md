# Chat Server with AI Rooms

A multi-room chat server and terminal client in Java. Rooms can include an AI participant: a Llama 3 model that runs locally through Ollama and answers in the conversation.

University group project for the Parallel and Distributed Computing course (CPD) at the University of Porto, spring 2025, by Răzvan-Claudiu Cosma, Codruta Jucan and George Tofan.

## What it does

- **Encrypted connections.** Client and server talk over TLS sockets.
- **One virtual thread per client.** AI replies are also generated in their own virtual thread, so a slow answer does not block the room.
- **Rooms.** Users can list, create, join and leave rooms, and see when others enter or leave.
- **AI rooms.** Each AI room has its own prompt. After every message, the model receives the prompt and the conversation so far, and its reply goes to everyone in the room.
- **Reconnection.** Logging in returns a token that is valid for 3 minutes. If the connection drops, the client reconnects with the token and rejoins the room.
- **Manual locking.** Shared state is protected with `ReentrantLock` and `synchronized`, without Java's concurrent collections.

## Run it

You need Java 21 or later, on Linux or macOS. AI rooms also need [Ollama](https://ollama.com) with the `llama3` model.

```bash
cd src
./setup.sh        # once: creates a TLS key, .env and two demo users
./run_server.sh   # first terminal
./run_client.sh   # one more terminal per user
```

For AI rooms:

```bash
ollama run llama3
```

## Commands

| Command | Action |
|---|---|
| `/list` | List the rooms |
| `/create <name>` | Create a room |
| `/createai <name> <prompt>` | Create an AI room |
| `/join <name>` | Join a room |
| `/leave` | Leave the current room |
| `/logout` | Log out |

## Limits

This is coursework, not a production server. Passwords are stored in plain text in a local file, the server creates the token file itself (so client and server share a folder), and there is no command for registering users: add them to `src/server/users.txt` as `name:password`.
