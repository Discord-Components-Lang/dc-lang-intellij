<div align="center">
  <p><a href="README.ru.md">Русский</a> · <strong>English</strong></p>
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/logo-dark.svg">
    <source media="(prefers-color-scheme: light)" srcset=".github/logo-light.svg">
    <img alt="DC Lang" src=".github/logo-light.svg" width="420">
  </picture>
  <p>IntelliJ Platform · Preview .dc messages and modals as you type.</p>
</div>

<div align="center">

[![release-v0.3.0](https://img.shields.io/badge/release-v0.3.0-5865f2)](https://github.com/Discord-Components-Lang/dc-lang-intellij/releases/tag/v0.3.0) [![Apache 2.0](https://img.shields.io/badge/license-Apache--2.0-286a92)](LICENSE)

<a href="#install">Install</a> · <a href="#try-welcomedc">Try Welcome.dc</a> · <a href="#build-and-test">Build and test</a> · <a href="#modules">Modules</a>
</div>

---

## Install

Download the archive for your OS and CPU from [Releases](https://github.com/Discord-Components-Lang/dc-lang-intellij/releases/tag/v0.3.0). It includes dcl-lsp. No Rust installation is needed. Use **Settings → Plugins → Install Plugin from Disk** and select the ZIP. Requires build 263+ with the platform LSP module. If 0.4.1 is installed, remove it before installing 0.3.0. Both use the same plugin ID.

## Try Welcome.dc

```dc
message Welcome(name: String) {
    text("Hello, $name!")
}
```

Select a template in the split editor. Edit the JSON parameters, switch between desktop and mobile or choose one of four themes. Copy JSON from the toolbar. JCEF falls back to a native preview. Place local media in an attachments directory at the project root or beside the template.

Set the arguments to `{"name":"Ada"}` to see **Hello, Ada!**

The server provides diagnostics, completion, hover, signatures, definitions, references, rename, formatting, semantic tokens, quick fixes, folding and document symbols. Rename is local to the file. Update external argument keys separately.

[Examples](examples) · [Component reference](docs/REFERENCE.md) · [Twemoji](https://github.com/jdecked/twemoji) © Twitter and contributors, CC BY 4.0

## Build and test

Set DCL_LSP to an absolute path for a custom protocol 1 server. To build from source, clone [dc-lang-rust](https://github.com/Discord-Components-Lang/dc-lang-rust) beside this repository. Use the RustRover 2026.3.1.1 JBR (Java 25). Set -PideHome to the IDE directory and -PdclServer to the server binary if needed. The ZIP appears in build/distributions.

```sh
cargo build --manifest-path ../dc-lang-rust/Cargo.toml --release --locked -p dc-lang-lsp
JAVA_HOME=/opt/rustrover/jbr ./gradlew sdkTests buildPlugin
```

[Release notes](CHANGELOG.md) · [Apache-2.0](LICENSE)


## Reusable message elements

```dc
component Greeting(user_name: String) {
    text("Hello, $user_name!")
}
message Welcome(first: String, second: String) {
    Greeting(user_name=first)
    Greeting(user_name=second)
}
```

Pass `{"first":"Ada","second":"Lin"}` to `Welcome` to produce two text elements. Components can call other components without recursion. Pass caller data explicitly. Only messages and modals appear as preview and render targets. Calls inside modals are invalid.

## Modules

Create two files in the same project. Save `shared.dc` first.

```dc
const BRAND = "DC"
struct Player { name: String }
component Greeting(player: Player) { text("$BRAND ${player.name}") }
```

`main.dc`

```dc
import { BRAND, Player, Greeting } from "./shared.dc"
message Main(player: Player) { text(BRAND) Greeting(player) }
```

Use Ctrl+Space in the quoted path, import list or call. Go to Declaration opens the source declaration. Edit BRAND and check the Main preview. Only local const, struct and component declarations can be imported. Cycles and paths outside the project are rejected.
