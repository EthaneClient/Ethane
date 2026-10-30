# Ethane

**The best free and open source utility client for Minecraft Fabric 1.21.11.**

Ethane is a Fabric mod: a single `.jar` file that Minecraft loads at startup. Once it is loaded it adds 50+
"modules" (Sprint, KillAura, Scaffold, ESP, ...), a click GUI on `Right Shift`, a HUD, chat commands that start with
`.`, and saved configs.

This README is for anyone who wants to **build Ethane from this source code, open it in an IDE, change it, and ship
their own copy**. It assumes you have never built a Minecraft mod before. Every term is explained the first time it
shows up, and the [Glossary](#glossary) collects them all.

> Just want to play? You don't need any of this. Get the **Ethane Launcher** from [ethane.site](https://ethane.site):
> it installs Java, Minecraft, Fabric and Ethane for you and has a Play button.

---

## Contents

1. [Quick start: from zero to `Ethane.jar` in 5 steps](#1-quick-start-from-zero-to-ethanejar-in-5-steps)
2. [What `build.bat` does](#2-what-buildbat-does)
3. [Opening the project in an IDE](#3-opening-the-project-in-an-ide)
4. [Testing your build in the game](#4-testing-your-build-in-the-game)
5. [The big picture: how a Fabric client works](#5-the-big-picture-how-a-fabric-client-works)
6. [Why the code says `class_310` instead of `MinecraftClient`](#6-why-the-code-says-class_310-instead-of-minecraftclient)
7. [A tour of the folders](#7-a-tour-of-the-folders)
8. [What happens when the game starts](#8-what-happens-when-the-game-starts)
9. [The core systems, one by one](#9-the-core-systems-one-by-one)
10. [Recipes: adding your own things](#10-recipes-adding-your-own-things)
11. [Where Ethane keeps its files](#11-where-ethane-keeps-its-files)
12. [Shipping a new version](#12-shipping-a-new-version)
13. [Troubleshooting](#13-troubleshooting)
14. [Known rough edges](#14-known-rough-edges)
15. [Glossary](#glossary)
16. [License](#license)

---

## 1. Quick start: from zero to `Ethane.jar` in 5 steps

You need a Windows PC and an internet connection. (macOS and Linux work too, see the note at the end of this section.)

### Step 1: Install a JDK 21

Java comes in two flavors. A **JRE** can only *run* Java programs. A **JDK** (Java Development Kit) can also
*build* them. You need a JDK, version **21 or newer**.

1. Go to <https://adoptium.net/temurin/releases/?version=21>.
2. Pick **Windows**, **x64**, **JDK**, and download the `.msi` installer.
3. Run it. On the "Custom Setup" page, click **Set JAVA_HOME variable** and choose *"Will be installed on local hard
   drive"*. This tells other programs (like the build) where Java lives.
4. Click through to Finish.

To check it worked, open a new Command Prompt (`Win + R`, type `cmd`, Enter) and type:

```
java -version
```

You should see something like `openjdk version "21.0.x"`. Any number 21 or higher is fine.

### Step 2: Get the source code

Either:

- **With Git:** `git clone https://github.com/EthaneClient/Ethane.git`
- **Without Git:** on the GitHub page click the green **Code** button, then **Download ZIP**, and unzip it somewhere
  simple like `C:\dev\Ethane`.

> Avoid folders whose path contains special characters or is very long (OneDrive folders can cause trouble too). A
> short path like `C:\dev\Ethane` is the safest.

### Step 3: Double-click `build.bat`

In the project folder, double-click **`build.bat`**. A black window opens and starts working.

**The first build is slow (often 5 to 15 minutes)** because it downloads:

- **Gradle**, the build tool (about 130 MB),
- **Minecraft 1.21.11** itself and its libraries,
- **Fabric Loader** and a few small Fabric API pieces,
- the other libraries Ethane uses.

All of that is cached in your user folder (`%USERPROFILE%\.gradle`), so every build after the first takes well under a
minute.

### Step 4: Collect your jar

When you see

```
  Built out\Ethane.jar
```

your mod is at **`out\Ethane.jar`**.

### Step 5: Use it

Pick one:

- **Normal Minecraft launcher:** install [Fabric Loader](https://fabricmc.net/use/installer/) for Minecraft
  `1.21.11`, put [Fabric API](https://modrinth.com/mod/fabric-api) and your `Ethane.jar` in `.minecraft\mods`, then
  start the Fabric profile.
- **Straight from the source:** run `build.bat run`. That starts a test copy of Minecraft with your build already
  loaded. See [section 4](#4-testing-your-build-in-the-game).

In game, press **Right Shift** to open the click GUI, or type `.toggle sprint` in chat.

> **macOS / Linux:** there is no `build.bat`, but the commands underneath are the same. Open a terminal in the
> project folder and run `./gradlew build` (the jar appears in `build/libs/`) or `./gradlew runClient`.

---

## 2. What `build.bat` does

`build.bat` is a small Windows script that wraps the real build tool (Gradle) so you don't have to learn its commands.

| You type | What happens |
|---|---|
| `build.bat` (or double-click it) | Builds the mod and copies it to `out\Ethane.jar`. |
| `build.bat run` | Builds the mod, then starts Minecraft with it loaded (a "dev client"). |
| `build.bat clean` | Deletes all previous build output first, then builds. Use it when something acts weird. |
| `build.bat /nopause` | Same as `build.bat`, but doesn't wait for a keypress at the end (handy in scripts). You can combine it: `build.bat clean /nopause`. |

Step by step, it:

1. **Checks Java.** It uses `JAVA_HOME` if that is set, otherwise whatever `java` is on your PATH. If Java is missing or
   older than 21, it stops and tells you where to get the right one.
2. **Runs Gradle** through `gradlew.bat`, the "Gradle wrapper". The wrapper is a tiny launcher committed to the repo; it
   downloads the exact Gradle version this project expects (9.1.0, set in `gradle/wrapper/gradle-wrapper.properties`),
   so you never have to install Gradle yourself.
3. **Copies the result.** Gradle writes two jars into `build\libs\`:
   - `dv4d-client-1.0.0.jar`, the actual mod,
   - `dv4d-client-1.0.0-sources.jar`, a zip of the source code (useful for other developers, not for playing).

   `build.bat` copies the first one to `out\Ethane.jar`. (The odd `dv4d-client` name is left over from before the
   project was called Ethane, see [Known rough edges](#14-known-rough-edges).)

If anything fails it prints `[ERROR] Build failed` and leaves the window open so you can read the first error.

---

## 3. Opening the project in an IDE

An **IDE** (Integrated Development Environment) is a code editor that understands Java: it autocompletes, shows errors
as you type, jumps to where something is defined, and can run and debug the game with one click.

### IntelliJ IDEA (recommended)

IntelliJ IDEA **Community Edition** is free and is what most Minecraft modders use.

1. Download it from <https://www.jetbrains.com/idea/download/> (scroll to Community Edition) and install it.
2. **Install the Minecraft Development plugin** (optional but nice): *File → Settings → Plugins*, search
   "Minecraft Development", Install. It understands mixins and Fabric files.
3. **Open the project:** *File → Open...*, select the project folder (the one containing `build.gradle.kts`), click OK.
   If asked, choose **"Open as Project"** and **"Trust Project"**.
4. **Wait for the import.** The status bar at the bottom shows Gradle "syncing". The first time this does the same big
   download as the first `build.bat` (if you already ran `build.bat`, it reuses the cache and is much faster).
5. **Point it at JDK 21.** *File → Project Structure → Project → SDK*: pick your Temurin 21 (or click *Add SDK → JDK* and
   browse to `C:\Program Files\Eclipse Adoptium\jdk-21...`). Also check *Settings → Build, Execution, Deployment → Build
   Tools → Gradle → Gradle JVM* is set to the same JDK.
6. **Turn on Lombok.** The code uses a library called Lombok (see the Glossary). IntelliJ bundles Lombok support; if it
   asks "Enable annotation processing?", click **Enable**.
7. **Run the game from the IDE.** Open the **Gradle** tool window (the elephant icon on the right), expand *Tasks →
   fabric*, and double-click **`runClient`**. Minecraft starts with Ethane loaded. After the first run, IntelliJ also
   remembers it in the Run dropdown at the top so you can press the green ▶ (run) or the bug icon (debug).

   Loom (the Fabric build plugin) also creates a ready-made **Minecraft Client** run configuration when IntelliJ
   imports the project (its `ideaSyncTask`). If it's missing from the Run dropdown, reload the Gradle project (the
   circular-arrows button in the Gradle window).

**Debugging** means running the game in a mode where you can pause it. Click in the gutter left of a line number to
put a red dot (a *breakpoint*) there, then start with the bug icon. When the game reaches that line it freezes and
IntelliJ shows you every variable's value. This is the fastest way to understand what a module is actually doing.

### VS Code

1. Install [VS Code](https://code.visualstudio.com/) and the **Extension Pack for Java** (by Microsoft).
2. *File → Open Folder...* and pick the project folder. The Java extension detects Gradle and imports it.
3. Run the game from a terminal inside VS Code (`` Ctrl + ` ``): `.\gradlew.bat runClient`. (Loom can also generate
   VS Code launch configs with `.\gradlew.bat vscode`.)

VS Code works, but IntelliJ's Gradle and mixin support is noticeably better for this kind of project.

### Making Minecraft's own code readable in the IDE

When you Ctrl+click a Minecraft class such as `class_310`, the IDE shows its *decompiled* code (rebuilt from the
compiled game). To make that look like proper source, run the Gradle task **`genSources`** once (Gradle window →
*Tasks → fabric → genSources*, or `.\gradlew.bat genSources`). Note that because of how this project is set up, the
names you see there are still the `class_310` style ones; [section 6](#6-why-the-code-says-class_310-instead-of-minecraftclient)
explains why and how to translate them.

---

## 4. Testing your build in the game

`build.bat run` (or `runClient` in your IDE) starts a **development copy** of Minecraft:

- It lives in the **`run\`** folder inside the project, completely separate from your normal `.minecraft`. Worlds,
  settings and Ethane configs you make there stay in `run\`.
- You play **offline** with a made-up username (`Player` plus a number), so you can test singleplayer and LAN.
  Online servers that check accounts will refuse the connection; that is expected.
- The game's console output (the *log*) prints into the build window or the IDE's Run panel. `run\logs\latest.log`
  has the same text. Ethane's own messages and errors show up there.
- The run settings in `build.gradle.kts` (the `loom { runs { ... } }` block) give the test game a small fixed memory
  size and a few JVM flags that stop it from crashing on PCs with little RAM. Raise `-Xmx768m` there if you want to
  give it more memory.

To try your jar in a **real** setup instead, copy `out\Ethane.jar` into a Fabric 1.21.11 `mods` folder next to
Fabric API, or into the `mods` folder the Ethane Launcher uses (`%APPDATA%\.ethane\instance\mods`; note the launcher
re-downloads the official `Ethane.jar` when the online release changes, so name your copy something else or
expect it to be replaced).

---

## 5. The big picture: how a Fabric client works

A few ideas make the rest of this README much easier.

**Minecraft is a Java program.** The game you play is a pile of compiled Java classes. Nothing in Minecraft knows
Ethane exists.

**Fabric Loader is the doorman.** When you start the Fabric profile, Fabric Loader starts *first*, looks in the
`mods` folder, reads each mod's `fabric.mod.json` (its ID card), and then lets Minecraft start, with the mods loaded
alongside.

**Mixins are how a mod edits the game.** A mod cannot change Minecraft's files, so Fabric uses a tool called
**Mixin**: the mod says *"when Minecraft runs method X in class Y, also run my code at the start of it"* (or at the
end, or instead of one line). Mixin stitches that in while the game loads. Ethane has a few dozen of these; they live
in `src/main/java/dev/ethane/mixin`.

**Ethane's mixins mostly just raise a flag.** Instead of putting module logic inside mixins, Ethane's mixins announce
"something happened" by sending an **event**: *"a game tick is starting"*, *"a packet is about to be sent"*, *"a key
was pressed"*, *"the HUD is being drawn"*. Modules **listen** for the events they care about. So:

```
Minecraft code runs
   → a mixin catches it and creates an event (e.g. MoveInputEvent)
      → the event dispatcher hands it to every enabled module listening for it
         → Sprint sets "sprint = true", Speed sets "jump = true", ...
   → Minecraft continues, now using the values the modules changed
```

That one pattern is the heart of the whole client. If you understand it, you understand how every module works.

**Gradle + Loom build it.** **Gradle** is the build tool: it downloads libraries and compiles code.
**Fabric Loom** is a Gradle plugin that knows how to download Minecraft, set it up for modding, and package the result
as a Fabric mod.

---

## 6. Why the code says `class_310` instead of `MinecraftClient`

Open almost any file and you will see lines like:

```java
public final class_310 mc = class_310.method_1551();
...
if (this.mc.field_1724 != null) { ... }
```

This is not a mistake, and it compiles fine. Here is why it looks like this.

Mojang ships Minecraft **obfuscated**: every class, method and field is renamed to meaningless short names like
`a`, `b`, `c` so the game is smaller and harder to read. Those names change with every game version. To make modding
possible, the Fabric project publishes **mappings**, translation tables between the scrambled names and readable ones.
There are three layers:

| Layer | Example for "the Minecraft client class" | Notes |
|---|---|---|
| Obfuscated (what Mojang ships) | `fzz` | Changes every version. Useless to humans. |
| **Intermediary** (Fabric) | **`class_310`**, `method_1551`, `field_1724` | Stays the same across versions. Not readable, but stable. **This project uses these.** |
| Named (Yarn or Mojang's official names) | `MinecraftClient` / `Minecraft`, `getInstance()`, `player` | Readable. What most mod source code uses. |

In `build.gradle.kts` the project picks its mappings with:

```kotlin
mappings("net.fabricmc:intermediary:1.21.11:v2")
```

so the source code is written directly against intermediary names. The upside: the code matches exactly what runs in
the finished jar, and porting it to new versions doesn't involve name changes. The downside: it's harder to read. When
you see a `class_`, `method_` or `field_` name, look it up:

- **[Linkie](https://linkie.shedaniel.dev/mappings)**: choose namespace *Yarn* (or *Mojang*), version *1.21.11*, and
  search for the intermediary name. It shows the readable name.
- In IntelliJ, Ctrl+click the name. The decompiled Minecraft code often makes the meaning obvious from context.
- Many files already have a comment next to the line saying what it is, e.g. `// inventory.selectedSlot`.

The names you will meet most often:

| Intermediary | Readable (Yarn) | What it is |
|---|---|---|
| `class_310` | `MinecraftClient` | The whole game client. There is only one. |
| `class_310.method_1551()` | `MinecraftClient.getInstance()` | Gets that one client. Every module has it as `mc`. |
| `mc.field_1724` | `mc.player` | You, the local player (`null` on the main menu). |
| `mc.field_1687` | `mc.world` | The world you're in (`null` on the main menu). |
| `mc.field_1755` | `mc.currentScreen` | The open menu/screen, or `null` while playing. |
| `mc.method_1507(screen)` | `mc.setScreen(screen)` | Opens a screen (`null` closes it). |
| `mc.field_1697` | `mc.runDirectory` | The game folder (`.minecraft` or the launcher's game dir). |
| `class_746` | `ClientPlayerEntity` | The local player's class. |
| `class_1309` | `LivingEntity` | Anything alive: players, mobs. |
| `class_2535` | `ClientConnection` | The network connection to the server. |
| `class_634` | `ClientPlayNetworkHandler` | Handles packets while in a world. |
| `class_2828` | `PlayerMoveC2SPacket` | The "I moved" packet sent to the server. |
| `class_329` | `InGameHud` | The HUD (hotbar, hearts, ...). |
| `class_309` / `class_312` | `Keyboard` / `Mouse` | Raw keyboard and mouse handlers. |
| `class_743` | `KeyboardInput` | Turns key presses into "move forward / jump / sneak". |
| `class_636` | `ClientPlayerInteractionManager` | Attacking, breaking and placing blocks. |
| `class_2960` | `Identifier` | A `namespace:path` resource name like `minecraft:stone`. |
| `class_637` | `ClientCommandSource` | Who is running a chat command (used by `.` commands). |

You can keep writing new code in intermediary names (copy the style of the surrounding code). Converting the whole
project to readable names is possible with Loom's `migrateMappings` task, but it touches every file, so do it as its own
change if you ever decide to.

---

## 7. A tour of the folders

```
Ethane/
├── build.bat                     ← double-click to build (section 2)
├── build.gradle.kts              ← the build recipe: Minecraft version, libraries, what to compile
├── gradle.properties             ← build settings (Gradle memory, version numbers)
├── settings.gradle               ← tells Gradle where to download Fabric's tools from
├── gradlew / gradlew.bat         ← the Gradle wrapper (downloads Gradle for you)
├── gradle/wrapper/               ← wrapper files, including which Gradle version to use
├── LICENSE                       ← CC0: public domain (section 16)
├── out/                          ← (created by build.bat) your finished Ethane.jar
├── build/                        ← (created by Gradle) temporary build output; safe to delete
├── run/                          ← (created by runClient) the test game's folder
└── src/main/
    ├── java/
    │   ├── dev/ethane/           ← THE CLIENT
    │   │   ├── EthaneClient.java     the entry point Fabric calls first
    │   │   ├── Ethane.java           the "main brain": creates and owns everything below
    │   │   ├── event/                the event system: events, dispatcher, @Subscribe
    │   │   ├── feature/
    │   │   │   ├── module/           Module base class, settings ("properties"), and every module
    │   │   │   │   └── defined/      the actual modules, sorted by tab:
    │   │   │   │       ├── combat/       KillAura, Velocity, Criticals, Reach, ...
    │   │   │   │       ├── movement/     Sprint, Speed, Flight, Scaffold, NoSlow, ...
    │   │   │   │       ├── player/       NoFall, BedNuker, Blink, Timer, ...
    │   │   │   │       ├── render/       ClickGUI, ArrayList, ESP, TargetHUD, Interface, ...
    │   │   │   │       └── other/        Disabler, Anti Cheat Sniffer, Crystal Optimizer, ...
    │   │   │   ├── command/          the "." chat commands (.toggle, .bind, .config, ...)
    │   │   │   ├── binding/          keybinds: which key toggles which module
    │   │   │   ├── config/           named configs (.config save/load)
    │   │   │   ├── drag/             HUD pieces you can drag around
    │   │   │   ├── helper/           shared helpers: rotations, timer, notifications, server info
    │   │   │   └── scripting/        Lua scripting (switched off in the build, see section 14)
    │   │   ├── click/                the two click GUI styles: dropdown/ and compact/
    │   │   ├── mixin/                the hooks into Minecraft (section 9.8)
    │   │   ├── ui/                   the custom title screen
    │   │   ├── utils/                small reusable tools: math, rendering, player, chat, saving
    │   │   ├── network/, proto/      optional networking (switched off in the build)
    │   │   └── protection/           an alternate way to start/stop the client
    │   └── dev/aether/           ← THE RENDERER ("Mgfx"): fast shapes, rounded rectangles, fonts
    │       ├── MgfxRenderer.java     entry point the HUD and GUI draw through
    │       ├── builders/             Rectangle, Msdf (text), Texture: "what to draw" descriptions
    │       ├── font/                 loads the Product Sans fonts and lays out text
    │       ├── shader/, helper/      OpenGL shader programs and state helpers
    │       └── renderer/             batching (drawing many shapes in one go)
    └── resources/                ← non-code files packed into the jar
        ├── fabric.mod.json           the mod's ID card for Fabric Loader
        ├── ethane.mixins.json        the list of mixins Fabric should apply
        ├── dv4dclient.accesswidener  lets the code use a few private Minecraft classes
        └── assets/ethane/
            ├── fonts/                Product Sans as MSDF atlases (.png + .json) and icons.ttf
            ├── shaders/              GLSL shaders: rectangle, text, sandbox
            ├── sounds/               enable.wav / disable.wav (module toggle clicks)
            └── textures/             hue.png (color picker)
```

---

## 8. What happens when the game starts

Following one launch from the beginning shows how the pieces connect.

1. **Fabric reads `fabric.mod.json`.** It finds:
   - `"entrypoints": { "client": ["dev.ethane.EthaneClient"] }`: which class to call,
   - `"mixins": ["ethane.mixins.json"]`: which mixin list to apply,
   - `"depends"`: Ethane needs Fabric Loader ≥ 0.17.3, Minecraft ~1.21.11, Java ≥ 21 and Fabric's resource loader.
     If any are missing, Fabric refuses to start and says which one.

2. **Mixins are applied.** As Minecraft's classes load, Mixin patches in every hook listed in
   `ethane.mixins.json` (the `"client"` array). `"defaultRequire": 1` means *"if a hook can't find its target, crash
   immediately"*, so a broken mixin is obvious instead of silently doing nothing.

3. **`EthaneClient.onInitializeClient()` runs.** It only creates the empty `Ethane` object
   (`Ethane.setInstance()`). Nothing heavy happens yet, because at this point Minecraft hasn't loaded its resources
   (fonts, textures) and Ethane needs those.

4. **The first game ticks.** `MinecraftMixin` hooks the start of every client tick (20 times a second). On each tick it
   checks `resourcesReady()`: are Ethane's fonts (or at least vanilla's language file) visible yet? Once they are, it
   calls **`Ethane.runInitializations()`** exactly once. If initialization throws an error, it is printed to the log
   and not retried (so one bug doesn't crash-loop the game).

5. **`runInitializations()` builds the client**, in this order:
   1. Starts the helpers: `ServerObserver`, `NotificationHelper`, `TimerHelper`.
   2. Creates the renderer, `MgfxRenderer`.
   3. Creates **every module** in one long list (`ModuleRepository.from(new AuraModule(), new CriticalsModule(), ...)`).
      Each module's constructor registers it with the event system and sets up its settings. **A module that is not
      in this list does not exist in the game**, even if its file is there.
   4. Loads your saved data from the `ethane` folder: `bindings.json` (keybinds), `config.json` (which modules are on
      and their settings), `draggables.json` (HUD positions).
   5. Registers the chat commands: `.toggle`, `.bind`, `.hide`, `.config`.
   6. Starts an **auto-save** that writes your settings to disk once a minute, but only if something changed.

6. **From now on, every tick:** `MinecraftMixin` fires `PreGameTickEvent`, and it also swaps Minecraft's title screen
   for `EthaneTitleScreen` whenever the main menu opens.

7. **When the game closes,** `Ethane.shutdown()` closes the click GUI and saves everything one last time.

---

## 9. The core systems, one by one

### 9.1 Events: the message system

**Files:** `dev/ethane/event/`

An **event** is a small object describing "something just happened", with fields modules can read and often change.
Examples, all in `event/defined/`:

| Event | Fired from | When | What modules do with it |
|---|---|---|---|
| `PreGameTickEvent` | `MinecraftMixin` | start of every client tick (20/s) | general per-tick logic |
| `PlayerMovementTickEvent` (`PRE`/`POST`) | `LocalPlayerMixin` | around sending your position to the server | change rotations or "on ground" before it's sent; the most-used event |
| `MoveInputEvent` | `KeyboardInputMixin` | when WASD/space/shift are turned into movement | force sprint, jump, sneak, change direction |
| `PlayerSlowDownEvent` | `LocalPlayerMixin` | when using an item would slow you | NoSlow cancels it |
| `PlayerJumpEvent` | `LivingEntityMixin` | when you jump | jump tweaks |
| `AttackEvent` | `MultiPlayerGameModeMixin` | when you hit an entity | Criticals, Keep Sprint, Super Knockback |
| `SendPacketEvent` / `ReceivePacketEvent` | `ConnectionMixin` | every packet out / in | Blink, Fake Lag, Velocity, Disabler (can cancel packets) |
| `KeyPressEvent` | `KeyboardHandlerMixin` | a key is pressed | keybinds |
| `MouseUpdateEvent` | `MouseHandlerMixin` | the mouse moves the camera | rotation smoothing |
| `WebBlockCollisionEvent` | `WebBlockMixin` | you touch a cobweb | No Web |
| `GameSwitchWorldEvent` | `MinecraftMixin` | you join/leave/change world | reset state |
| `Render2DEvent` | `GuiMixin` | the HUD is drawn each frame | ArrayList, TargetHUD, Interface, notifications |

**Listening to an event** is one annotation. Any method with `@Subscribe` and a single event parameter is called
whenever that event is fired:

```java
@Subscribe
private void onInput(MoveInputEvent event) {
    event.setSprint(true);
}
```

**How it works underneath** (`EventRegistry`): when an object calls `EventDispatcher.subscribe(this)` (every module
does this automatically in its constructor), the registry scans the object's class and parent classes for
`@Subscribe` methods, records them by event type, and sorts them by `priority` (higher runs first; default 0). It uses
Java `MethodHandle`s rather than plain reflection, which makes each call nearly as fast as a normal method call. That
matters because some events fire thousands of times a second.

When `EventDispatcher.dispatch(event)` is called, each listener for that event type runs in priority order, with two
rules:

- **Only active listeners run.** Before calling a listener, the dispatcher asks the owning object
  `isHandlingEvents()`. For a module that means *"is it enabled?"*, so disabled modules cost nothing.
- **Cancelling stops the chain.** Events that extend `EventCancellable` (e.g. packets, movement ticks) can be
  cancelled with `event.setCancelled()`. Once one listener cancels, lower-priority listeners are skipped, and the mixin
  that fired the event usually skips Minecraft's original action too (e.g. the packet is never sent).

### 9.2 Modules: the features

**Files:** `feature/module/Module.java`, `feature/module/defined/**`

Every feature is a **module**: a class that extends `Module`. A module has:

- a **name** shown in the GUI (`"Keep Sprint"`), a **description** (the tooltip), and a **category** (`COMBAT`,
  `MOVEMENT`, `PLAYER`, `RENDER`, `OTHER`), which decides its tab in the click GUI;
- an **ID** made automatically from the name, lowercased with spaces removed (`"keepsprint"`). The ID is what you
  type in commands (`.toggle keepsprint`) and what's stored in config files, so renaming a module breaks old configs;
- an **enabled** flag. `setEnabled(true)` calls the module's `onEnable()`, `false` calls `onDisable()`. The base
  class also tells the ArrayList HUD to re-sort and marks settings as "needing a save";
- a **visible** flag: whether it shows up in the ArrayList HUD (`.hide <module>` flips it);
- a list of **properties** (settings), see the next section;
- optionally a **suffix** (`getSuffix()`), the grey text after a module's name in the ArrayList, e.g. `Speed Legit`.

All modules are registered in `Ethane.runInitializations()` into a **`ModuleRepository`**, which can look them up by
class (`getModule(KillAuraModule.class)`) or by ID (`getModule("killaura")`) and list them by category.

Here is a complete, real module: `movement/SprintModule.java`.

```java
public class SprintModule extends Module {
   public SprintModule() {
      super("Sprint", "Automatically sprints.", ModuleCategory.MOVEMENT);
   }

   @Subscribe
   private void onInput(MoveInputEvent event) {
      event.setSprint(true);
   }
}
```

In plain words: "I'm a module called Sprint in the Movement tab. Whenever the game works out your movement keys, and
only while I'm enabled, tell it the sprint key is held."

### 9.3 Properties: module settings

**Files:** `feature/module/property/**`

A **property** is one setting in a module's GUI panel. The value lives inside the property object, and changing it
automatically marks the config as "needs saving".

| Type | Looks like in the GUI | Constructor |
|---|---|---|
| `BooleanProperty` | on/off checkbox | `new BooleanProperty("Lower Case", false)` |
| `NumberProperty` | slider | `new NumberProperty("Range", 3.0, 1.0, 6.0, 0.1)` → name, default, min, max, step. An optional suffix (`"Range", "m", 3.0, ...`) shows units. Values are always rounded to the step and clamped to min/max. |
| `EnumProperty` | a dropdown of fixed choices | `new EnumProperty<>("Sorting", Sorting.LENGTH)` with your own `enum Sorting { LENGTH, ALPHABETICAL }` |
| `ColorProperty` | color picker | see `ColorProperty.java` |
| `ModeProperty` | the special "Mode" dropdown that switches between modes, see 9.4 | |

Create properties as fields, then hand them to the module in the constructor with `addProperties(...)`. Read them
anywhere with `.getValue()`.

Two handy extras:

- **`.hideIf(() -> condition)`** hides a setting from the GUI when it doesn't apply, e.g. only show "Jitter amount"
  while "Jitter" is on: `jitterAmount.hideIf(() -> !jitter.getValue())`.
- **`.id("someId")`** changes the name used in config files (normally the display name). Use it if you want to rename
  a setting on screen without breaking people's saved configs.

### 9.4 Modes: one module, several behaviors

**Files:** `feature/module/property/impl/mode/`, and any `modes/` folder, e.g. `movement/speed/modes/`

Bypass modules need different tricks for different servers' anticheats. Instead of one giant `if/else`, each trick is
its own **mode** class, and the module's "Mode" dropdown picks which one is active.

`movement/speed/SpeedModule.java` is the model to copy:

```java
public class SpeedModule extends Module {
   private final ModeProperty<SpeedModule.Mode> modeProperty = new ModeProperty<>("Mode", this, Mode.LEGIT);

   public SpeedModule() {
      super("Speed", "zoomies", ModuleCategory.MOVEMENT);
      this.addProperties(this.modeProperty);
      this.addModes(this.modeProperty,
            new MotionSpeed(this), new VerusSpeed(this), new LegitSpeed(this),
            new MatrixSpeed(this), new PolarSpeed(this));
   }

   @Override
   public String getSuffix() {               // shows "Speed Legit" in the ArrayList
      return StringUtil.normalizeEnumName(this.modeProperty.getValue().toString());
   }

   public enum Mode { MOTION, VERUS, LEGIT, MATRIX, POLAR }
}
```

And one mode, `modes/LegitSpeed.java`:

```java
public class LegitSpeed extends ModuleMode<SpeedModule> {
   public LegitSpeed(SpeedModule module) { super(module); }

   @Subscribe
   private void onInput(MoveInputEvent event) {
      if (MovementUtil.isMoving()) {
         event.setJump(true);                  // bunny-hop while moving
      }
   }

   @Override
   public Enum<?> getValue() { return SpeedModule.Mode.LEGIT; }   // "I am the LEGIT choice"
}
```

The rules that make it work:

- A mode is an event listener too, but it only receives events **while its module is enabled and it is the selected
  mode**. Switching modes in the GUI calls `onDisable()` on the old mode and `onEnable()` on the new one.
- A mode can have its **own settings**: create them with the constructors that take the mode as `parent`, e.g.
  `new NumberProperty("Boost", this, 1.2, 1.0, 2.0, 0.05)`. They are added to the module automatically and are hidden
  in the GUI unless that mode is selected.

### 9.5 Keybinds

**Files:** `feature/binding/**`

`BindRepository` listens for `KeyPressEvent` and asks the `BindingService`: *"is anything bound to this key?"*. If yes,
it calls `onBindingInteraction()` on each bound thing; for a module, that toggles it. Binds only fire while no menu is
open (`currentScreen == null`), so typing in chat won't toggle modules.

- Keys are stored as **GLFW key codes**, the numbers the game's input library uses (e.g. `344` = Right Shift,
  `82` = R). `BindRepository` builds a name → code table from every `GLFW_KEY_*` constant, which is why `.bind` accepts
  readable names: `.bind killaura R`, `.bind scaffold LEFT_ALT`. Mouse buttons are `MOUSE_0` to `MOUSE_9`;
  `.bind <module> CLEAR` removes a bind.
- The click GUI's default bind (Right Shift) is set in `ClickGUIModule`'s constructor.
- Several modules can share one key.

### 9.6 Chat commands

**Files:** `feature/command/**`, hook in `mixin/network/ClientPacketListenerMixin.java`

When you send a chat message starting with `.`, `ClientPacketListenerMixin` catches it **before** it reaches the
server, strips the dot, and runs it through Ethane's own command system. The server never sees it.

Commands are built with **Brigadier**, the same command library vanilla Minecraft uses for `/` commands, which gives
argument parsing, tab-completion (`CommandSuggestionsMixin` shows suggestions for `.` commands) and error messages for
free.

| Command | Does |
|---|---|
| `.toggle <module>` | turns a module on/off |
| `.bind <module> <key\|clear>` | binds a key |
| `.hide <module>` | hides/shows it in the ArrayList |
| `.config save <name>` / `load <name>` / `list` / `folder` | named configs (see 9.7) |

`ModuleArgumentType` and `BindArgumentType` (in `command/arguments/`) teach Brigadier how to read and auto-complete
module IDs and key names.

### 9.7 Saving: settings, binds, HUD positions and configs

**Files:** `utils/data/SaveUtil.java`, `feature/config/**`

There are two separate save systems.

**Automatic state** (`SaveUtil`) lives in `<game folder>/ethane/`:

| File | Holds |
|---|---|
| `config.json` | every module's enabled/visible flags and all its property values |
| `bindings.json` | key code → modules bound to it |
| `draggables.json` | x/y of each draggable HUD element |

Anything that changes (toggling a module, moving a slider) calls `SaveUtil.markDirty()`. A background thread saves
every minute if something is dirty, and everything is saved again on shutdown. `config.json` is written by **Gson**
(a JSON library); only fields marked `@Expose` are saved, which is why `Module` and `Property` have `@Expose` on
exactly the fields that should persist.

**Named configs** (`ConfigRepository`) live in `<game folder>/ethane/configs/<name>.ethane`. These are what
`.config save` and `.config load` use: a readable, pretty-printed JSON snapshot of every module, including binds
(saved by key name, not number), so you can share a "Hypixel" or "Legit" setup as a single file.

### 9.8 Mixins: the hooks into Minecraft

**Files:** `mixin/**`, listed in `src/main/resources/ethane.mixins.json`

A mixin class is marked `@Mixin(TargetClass.class)` and contains methods marked `@Inject(method = "...", at = @At(...))`
saying where in the target to run. For example, `MinecraftMixin` has
`@Inject(method = "method_1574", at = @At("HEAD"))`: "at the very start (`HEAD`) of `MinecraftClient.tick()`, run this."

There are two kinds:

- **Hook mixins** (`client/`, `input/`, `network/`, `render/`) run Ethane code inside Minecraft's methods; most of them
  fire the events in the table in 9.1.
- **Accessors** (`accessor/`) are interfaces that expose private Minecraft fields or methods, e.g.
  `ServerboundPlayerMovePacketAccessor` lets modules edit the rotation inside a movement packet before it is sent.

**A mixin only does anything if it is listed in `ethane.mixins.json`.** Several files in `mixin/` are not listed (they
were for the older version of the game and haven't been ported yet), and some are excluded from compiling entirely in
`build.gradle.kts`. When you add a mixin, add its path (relative to `dev.ethane.mixin`, e.g. `"render.MyMixin"`) to the
`"client"` array.

The file `dv4dclient.accesswidener` does a similar job to accessors at a larger scale: it tells Fabric to make a few
private Minecraft classes public (`InGameHud$HeartType` and friends).

### 9.9 Drawing: the HUD, the click GUI and the renderer

**Files:** `dev/aether/**` (renderer), `click/**` (GUIs), `feature/drag/**`, `render/` modules

Minecraft's built-in drawing is slow for lots of rounded, blurred, anti-aliased shapes, so Ethane bundles its own small
renderer, **Mgfx** (in the `dev.aether` package):

- You describe a shape with a builder, e.g.
  `Rectangle.builder().xywh(x, y, width, height).color(color)` or
  `Msdf.builder().font(font).text("KillAura").xy(x, y).size(9f).color(color)`,
  and hand it to `event.getContext().drawRectangle(...)` / `.drawFont(...)` inside a `Render2DEvent` listener.
- Shapes are **batched** (collected and drawn together in one go) and drawn with custom **GLSL shaders**
  (`assets/ethane/shaders/`), little programs that run on the graphics card. That's how rounded corners and outlines
  stay crisp at any size.
- Text uses **MSDF fonts** ("multi-channel signed distance field"): each letter is stored once in a special image
  (`fonts/*.png`) plus a layout file (`fonts/*.json`), and the shader turns it into sharp text at any size. The fonts are
  Product Sans Bold and Medium.

On top of that:

- **The click GUI** (`ClickGUIModule`, bound to Right Shift) opens one of two Minecraft screens: `DropdownClickGUI`
  (draggable category panels) or `CompactClickGUI` (one window), chosen by its *Style* setting. (There is also a
  `ClickGUICommand` for `.clickgui dropdown` / `compact`, but it isn't registered in `Ethane.java` yet.) Both are built from `click/framework/Component` pieces, with one component type per property type.
- **The HUD** is drawn by RENDER modules listening to `Render2DEvent`: `InterfaceModule` (watermark),
  `ArrayListModule` (the list of enabled modules with animated slide-in and a color wave), `TargetHUDModule`, plus
  notifications from `NotificationHelper`.
- **Draggables** (`DraggableComponent`) are HUD pieces you can move with the mouse while chat is open; they snap to
  guides and their positions are saved to `draggables.json`.

### 9.10 Helpers and utils

`feature/helper/impl/` holds long-lived services that many modules share:

- **Rotation** (`player/rotation/`): when KillAura or Scaffold need to "look" at something, they ask the rotation
  helper instead of turning your camera. It sends the fake rotation to the server in the movement packet, smooths it
  (several smoothing models in `model/impl/`) so it looks human, and makes your movement follow it (Movement Fix).
- **Timer** (`player/timer/TimerHelper`): speeds up or slows down how many game ticks run per second (Timer, Tick Base).
- **NotificationHelper**: the little "Module enabled" pop-ups.
- **ServerObserver**: keeps track of server info such as which server you're on.

`utils/` is a toolbox of small static helpers: `math/` (rounding, angles, random, and `MovementUtil` with
`isMoving()` and friends), `render/` (colors, animations), `misc/ChatUtil` (`ChatUtil.sendMessage("...")` prints an Ethane-styled chat line
only you can see), `SoundUtil`, `TimerUtil`/`Stopwatch` (for "every 500 ms" logic).

### 9.11 The title screen

`ui/EthaneTitleScreen.java` replaces Minecraft's main menu with Ethane's own. `MinecraftMixin` checks every tick: if the
open screen's class name contains `TitleScreen` and it isn't already Ethane's, it wraps it in `EthaneTitleScreen`.

---

## 10. Recipes: adding your own things

### 10.1 A new module

Say you want **Auto Jump**: jump whenever you're moving.

1. Create `src/main/java/dev/ethane/feature/module/defined/movement/AutoJumpModule.java`:

   ```java
   package dev.ethane.feature.module.defined.movement;

   import dev.ethane.event.defined.press.MoveInputEvent;
   import dev.ethane.event.subscriber.Subscribe;
   import dev.ethane.feature.module.Module;
   import dev.ethane.feature.module.ModuleCategory;
   import dev.ethane.feature.module.property.Property;
   import dev.ethane.feature.module.property.impl.BooleanProperty;
   import dev.ethane.utils.math.MovementUtil;

   public class AutoJumpModule extends Module {
      private final Property<Boolean> onlyForward = new BooleanProperty("Only Forward", false);

      public AutoJumpModule() {
         super("Auto Jump", "Jumps for you while you move.", ModuleCategory.MOVEMENT);
         this.addProperties(this.onlyForward);
      }

      @Subscribe
      private void onInput(MoveInputEvent event) {
         if (!MovementUtil.isMoving()) return;
         if (this.onlyForward.getValue() && event.getForward() <= 0) return;
         event.setJump(true);
      }
   }
   ```

   (Check the exact getter names on the event class you use; IntelliJ's autocomplete after `event.` lists them.)

2. **Register it.** Open `dev/ethane/Ethane.java`, add `new AutoJumpModule(),` to the list inside
   `ModuleRepository.from(...)`, and add the import at the top.
3. `build.bat run`, press Right Shift: it's in the Movement tab. `.toggle autojump` works too.

That's all: the GUI, the ArrayList, saving, binds and commands pick it up automatically.

### 10.2 A new mode for an existing module

1. Add the new value to the module's `Mode` enum, e.g. `enum Mode { ..., MYSERVER }` in `SpeedModule`.
2. Create `speed/modes/MyServerSpeed.java` extending `ModuleMode<SpeedModule>`, return `SpeedModule.Mode.MYSERVER` from
   `getValue()`, and add `@Subscribe` methods with the logic.
3. Add `new MyServerSpeed(this)` to the `addModes(...)` call in `SpeedModule`'s constructor.

### 10.3 A new chat command

1. Create a class in `feature/command/defined/` extending `Command`, call `super("name", "alias1", ...)`, and build the
   arguments in `onCommand(builder)` (copy `ToggleCommand` or `ConfigCommand`).
2. Add `new YourCommand()` to the `CommandRepository.builder().put(...)` call in `Ethane.runInitializations()`.

### 10.4 A new event

1. Create the event class in `event/defined/<area>/`. Extend `EventCancellable` if listeners should be able to stop the
   action.
2. Fire it from a mixin with `EventDispatcher.dispatch(new YourEvent(...))`. If it's cancellable, check
   `event.isCancelled()` afterwards and `ci.cancel()` the original method if so.
3. Listen for it with `@Subscribe` in any module.

### 10.5 A new mixin

1. Find the Minecraft class and method you need (Linkie + `genSources`, see sections 3 and 6), and get its
   intermediary names.
2. Create a class in `mixin/<area>/` annotated `@Mixin(class_XXXX.class)` with an `@Inject` method. Copy the style of
   `MinecraftMixin` or `ConnectionMixin`.
3. Add it to `ethane.mixins.json` under `"client"`.
4. Run the game. If the target name is wrong you'll get a clear crash naming your mixin, because `defaultRequire` is 1.

### 10.6 Changing the version number or the mod's name

- **Version:** `version = "1.0.0"` near the top of `build.gradle.kts`. It's written into `fabric.mod.json` and the jar
  name automatically.
- **Display name / ID / author / description:** `src/main/resources/fabric.mod.json`. If you change `"id"`, keep it
  lowercase with no spaces, and note that `MinecraftMixin.resourcesReady()` also checks the `dv4d-client` asset
  namespace.
- **Jar file name:** `archivesName.set("...")` in `build.gradle.kts` (`build.bat` always copies it to `Ethane.jar`
  regardless).

---

## 11. Where Ethane keeps its files

Everything is inside the **game folder** (`.minecraft`, the Ethane Launcher's `%APPDATA%\.ethane\instance`, or the
project's `run\` folder when testing):

```
<game folder>/
├── mods/Ethane.jar
├── logs/latest.log          the game log: Ethane's errors end up here
└── ethane/
    ├── config.json          module on/off + settings (auto-saved)
    ├── bindings.json        keybinds (auto-saved)
    ├── draggables.json      HUD positions (auto-saved)
    └── configs/
        └── <name>.ethane    configs made with .config save <name>
```

To reset Ethane completely, close the game and delete the `ethane` folder.

---

## 12. Shipping a new version

The Ethane Launcher and the website download the jar from this repo's GitHub release with the tag **`JAR`**:

1. Bump `version` in `build.gradle.kts` (optional, but helps you tell builds apart).
2. Run `build.bat` and check `out\Ethane.jar` works in game.
3. On GitHub: **Releases → `JAR` → Edit**, delete the old `Ethane.jar` asset, upload the new `out\Ethane.jar` with
   exactly that name, and Update release.

Every Ethane Launcher notices the upload the next time someone presses Play and downloads the new jar automatically.
The website's download link always points at `releases/download/JAR/Ethane.jar`, so it serves the new file
immediately.

---

## 13. Troubleshooting

| Problem | Fix |
|---|---|
| `[ERROR] Java was not found` | Install a JDK 21 (section 1, step 1) and open a **new** Command Prompt so it sees `JAVA_HOME`. |
| `Found Java 1.8 / 17, but Ethane needs Java 21` | An older Java is first on your PATH. Set `JAVA_HOME` to the JDK 21 folder (Windows search → "Edit the system environment variables" → Environment Variables). |
| `Unsupported class file major version` | Gradle is running on a Java that's too new or too old for it. Use a JDK 21. |
| The first build hangs at "Configure project" | It's downloading Minecraft; give it time. If it truly stalls, close it and run `build.bat` again (downloads resume). |
| `Could not resolve ...` / download errors | Internet or firewall problem. Retry; corporate networks and some VPNs block Maven. |
| Lots of red errors in IntelliJ but `build.bat` works | The IDE isn't synced or uses the wrong JDK. Gradle window → Reload (circular arrows), and check section 3, step 5. Enable annotation processing for Lombok. |
| `error: cannot find symbol` after you edited code | A typo, a missing `import`, or a wrong intermediary name. The error message gives the file and line. |
| Game crashes at start with `Mixin apply failed` / `InvalidInjectionException` | A mixin's target method name is wrong for 1.21.11. The crash names the mixin. Fix the name or remove it from `ethane.mixins.json`. |
| Your new module doesn't show up | It isn't in the list in `Ethane.runInitializations()`. |
| Your new mixin does nothing | It isn't listed in `ethane.mixins.json`. |
| Things act strangely after big changes | `build.bat clean`. |
| The test game runs out of memory | Raise `-Xmx768m` in `build.gradle.kts` (`loom { runs { ... } }`). |

---

## 14. Known rough edges

Things in the code right now that are worth knowing (and good first contributions):

- **First-run errors in the log.** On a fresh install `SaveUtil.loadBindings()` logs a `FileNotFoundException` (no
  `bindings.json` yet), and `SaveUtil.loadConfig()` logs a Gson `Expected BEGIN_ARRAY but was STRING`: when
  `config.json` doesn't exist, the file name itself gets parsed as JSON. Both are harmless (the files are created on the
  first save), but both methods should simply return when the file isn't there.
- **Some events are never fired.** `Render3DEvent` and `RenderBloomEvent` have listeners (ESP, Trail, the click GUI's
  bloom) but no mixin dispatches them since the 1.21.11 port, so those visuals do nothing until a world-render hook is
  added. `LWJGLInteractionEvent` and `PlayerSafeWalkEvent` are also not fired by anything that's compiled.
- **Two modules are written but not registered:** `SneakModule` and `VClipModule` aren't in the list in
  `Ethane.java`, so they don't appear in game. The same goes for `ClickGUICommand` (`.clickgui`), which isn't in the
  command list.
- **Code excluded from the build.** `build.gradle.kts` leaves out several folders on purpose (the `exclude(...)` lines,
  each with a comment): Lua scripting (needs LuaJ), networking/proto (needs gRPC), the MiniBlox Disabler mode (needs
  ViaFabricPlus), player simulation, and three un-ported mixins. Their files are in the repo but are not compiled.
- **Fabric API is only partly used.** The build depends on four small Fabric API modules instead of the full Fabric API
  (the comment in `build.gradle.kts` explains the mismatch). Players still install the full Fabric API next to Ethane.
- **Old names.** The mod ID is still `dv4d-client`, the display name in `fabric.mod.json` is "D4vd Client", the Gradle
  group/archive is `dev.polymorphism` / `dv4d-client`, and `dv4dclient.json` is an old, unused mixin list. They work,
  but they're leftovers from before the rename.
- **Unused libraries.** The ImGui (`imgui-java-*`) dependencies are declared but no code imports them; they make the
  dev classpath bigger.
- **Decompiler fingerprints.** Many getters carry `@Generated` and some variables are named `var5`, `var15`: parts of
  the code were recovered from a compiled jar. It compiles and runs fine; rename things as you touch them.
- **Stray files:** `Test.java` (a debug helper that prints a class's fields) and `build_errors.txt` (an old compiler
  log) can be deleted.

---

## Glossary

| Term | Meaning |
|---|---|
| **Accessor / Access widener** | Ways to reach private parts of Minecraft's code. Accessors are mixin interfaces; the access widener file makes whole classes/methods public. |
| **Brigadier** | Mojang's command library. Vanilla `/` commands and Ethane's `.` commands both use it. |
| **Category** | A module's tab in the click GUI: Combat, Movement, Player, Render, Other. |
| **Click GUI** | The menu that opens on Right Shift, listing every module and its settings. |
| **Config** | Saved module settings. `config.json` is automatic; `.ethane` files are named snapshots. |
| **Decompiled** | Code rebuilt from a compiled program. Readable, but loses comments and some names. |
| **Event** | An object announcing that something happened in the game, which modules can listen to and modify. |
| **Fabric / Fabric Loader** | The mod loader that starts before Minecraft and loads mods. |
| **Fabric API** | A shared library mod most Fabric mods need. Separate from Fabric Loader. |
| **Fabric Loom** | The Gradle plugin that downloads Minecraft and builds Fabric mods. |
| **GLFW key code** | The number the game uses for each key (Right Shift = 344). |
| **Gradle / Gradle wrapper** | The build tool, and the small script (`gradlew.bat`) that downloads the right Gradle for you. |
| **Gson** | Google's JSON library, used for saving configs. |
| **HUD** | Heads-up display: things drawn over the game (ArrayList, TargetHUD, watermark). |
| **IDE** | A code editor with Java smarts: IntelliJ IDEA, VS Code, Eclipse. |
| **Intermediary names** | Fabric's stable but unreadable names (`class_310`, `method_1551`, `field_1724`). Section 6. |
| **Jar** | A zip of compiled Java code. A Fabric mod is a jar. |
| **JDK / JRE** | Java Development Kit (can build) / Java Runtime Environment (can only run). Building needs a JDK. |
| **Lombok** | A library that writes boring code (getters, setters) for you via annotations. Mostly visible here as `@Generated`. |
| **Mappings** | Translation tables between Minecraft's scrambled names and readable ones. |
| **Mixin** | Code that injects itself into Minecraft's methods at load time. |
| **Mode** | One of several interchangeable behaviors of a module, picked in its Mode dropdown. |
| **Module** | One toggleable feature (Sprint, KillAura...). |
| **MSDF** | A font technique that keeps text sharp at any size. |
| **Packet** | A message between your game and the server (movement, attacks, chat...). |
| **Property** | One setting of a module (checkbox, slider, dropdown, color). |
| **Shader** | A tiny program that runs on the graphics card to draw things. |
| **Tick** | One step of the game's logic. Minecraft runs 20 ticks per second. |

---

## License

Ethane is released under **CC0 1.0 Universal** (see `LICENSE`): it is dedicated to the public domain. You can copy,
modify, rebrand and redistribute it, for any purpose, without asking or crediting anyone.
