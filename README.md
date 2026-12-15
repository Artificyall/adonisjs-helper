# AdonisJS Helper

A JetBrains IDE plugin for [AdonisJS](https://adonisjs.com) developers: create a new AdonisJS project from the IDE, and browse your application's routes in a tool window.

## Features

### New project wizard

**File → New → AdonisJS Project** (or the **New Project** button in the AdonisJS tool window) opens a dialog that runs the official `create-adonisjs` initializer in the IDE terminal:

- **Starter kit**: `web`, `api`, `slim` or `inertia`
- **Database**: SQLite, PostgreSQL, MySQL or MSSQL
- **Auth guard**: session, access tokens or basic auth
- **Package manager**: npm, pnpm, yarn or bun
- Optional `git init`

### Routes explorer

When the opened project contains an AdonisJS app, the **AdonisJS** tool window (right side bar) lists every route by calling `node ace list:routes --json`:

- HTTP methods shown as colored badges, with a pattern, handler and route name for each route
- Columns you can sort, and a filter by method (GET, POST, PUT, PATCH, DELETE)
- **Monorepo support**: apps are found up to 3 levels deep (an `ace` file next to an `adonisrc` file), and a selector lets you switch between them
- A **Refresh** button

## Requirements

- An IntelliJ-based IDE, 2023.3 to 2025.3 (IntelliJ IDEA, WebStorm, PhpStorm…), with the bundled **Terminal** plugin enabled
- Node.js available in `PATH` (or in `/usr/local/bin`, `/opt/homebrew/bin`)

## Installation

1. Build the plugin (see [Development](#development)): the zip lands in `build/distributions/`.
2. In the IDE: **Settings → Plugins → ⚙ → Install Plugin from Disk…** and pick the zip.

## Security

- **The project name is checked against an allowlist** (letters, digits, `.`, `_`, `-`) before anything is typed into the terminal. Every other value comes from a fixed list, so no user input can be interpreted by the shell.
- **The routes explorer runs the project's own `ace` file**, so it only runs once the project is [trusted](https://www.jetbrains.com/help/idea/project-security.html) in the IDE.
- Text read from the project (routes, `ace` errors) is shown as plain text, never rendered as HTML.

## Development

```sh
./gradlew test         # unit tests
./gradlew runIde       # starts a sandboxed IDE with the plugin installed
./gradlew buildPlugin  # build/distributions/adonisjs-jetbrains-plugin-<version>.zip
```

Built with Kotlin and the [IntelliJ Platform Gradle plugin](https://github.com/JetBrains/gradle-intellij-plugin). JDK 17 is downloaded automatically through Gradle toolchains.

```
src/main/kotlin/com/artificyal/adonisjs/
├── AdonisProjectAction.kt       File → New entry
├── AdonisProjectDialog.kt       wizard UI and validation
├── TerminalRunner.kt            builds the create-adonisjs command and runs it in the terminal
├── ProjectNames.kt              allowlist for project names
├── AdonisToolWindowFactory.kt   tool window: welcome panel or routes explorer
├── AdonisProjectService.kt      finds AdonisJS apps in the project
├── RouteService.kt              runs `node ace list:routes --json`
└── RoutesPanel.kt               routes table, method badges and filter
```

## License

[MIT](LICENSE)
