<div align="center">
  <p><strong>Русский</strong> · <a href="README.md">English</a></p>
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/logo-dark.svg">
    <source media="(prefers-color-scheme: light)" srcset=".github/logo-light.svg">
    <img alt="DC Lang" src=".github/logo-light.svg" width="420">
  </picture>
  <p>IntelliJ Platform · Проверяйте сообщения и формы .dc прямо во время редактирования.</p>
</div>

<div align="center">

[![release-v0.3.0](https://img.shields.io/badge/release-v0.3.0-5865f2)](https://github.com/Discord-Components-Lang/dc-lang-intellij/releases/tag/v0.3.0) [![Apache 2.0](https://img.shields.io/badge/license-Apache--2.0-286a92)](LICENSE)

<a href="#установка">Установка</a> · <a href="#пример-welcomedc">Пример Welcome.dc</a> · <a href="#сборка-и-тесты">Сборка и тесты</a> · <a href="#модули">Модули</a>
</div>

---

## Установка

Скачайте архив для своей ОС и процессора из [Releases](https://github.com/Discord-Components-Lang/dc-lang-intellij/releases/tag/v0.3.0). Внутри уже есть dcl-lsp. Устанавливать Rust не нужно. В **Settings → Plugins → Install Plugin from Disk** выберите ZIP. Нужна сборка 263+ с модулем LSP. Если установлен плагин 0.4.1, удалите его перед установкой 0.3.0. Идентификатор сохранён.

## Пример Welcome.dc

```dc
message Welcome(name: String) {
    text("Hello, $name!")
}
```

Выберите шаблон в разделённом редакторе. Измените параметры JSON, переключите режим экрана или выберите одну из четырёх тем. Скопируйте JSON с панели превью. При недоступности JCEF включается нативное превью. Локальные файлы поместите в каталог attachments в корне проекта или рядом с шаблоном.

Задайте аргументы `{"name":"Ada"}` и получите **Hello, Ada!**

Сервер поддерживает диагностику, дополнение, справку, сигнатуры, переходы к определениям и ссылкам, переименование, форматирование, семантическую подсветку, исправления, сворачивание и список символов. Переименование действует внутри файла. Обновляйте внешние ключи аргументов отдельно.

[Примеры](examples) · [Справочник](docs/REFERENCE.md) · [Twemoji](https://github.com/jdecked/twemoji) © Twitter и участники, CC BY 4.0

## Сборка и тесты

Для своего сервера протокола 1 задайте абсолютный путь в DCL_LSP. Для сборки из исходников клонируйте [dc-lang-rust](https://github.com/Discord-Components-Lang/dc-lang-rust) рядом с этим репозиторием. Используйте JBR из RustRover 2026.3.1.1 (Java 25). Путь к IDE задаёт -PideHome, к серверу — -PdclServer. ZIP появится в build/distributions.

```sh
cargo build --manifest-path ../dc-lang-rust/Cargo.toml --release --locked -p dc-lang-lsp
JAVA_HOME=/opt/rustrover/jbr ./gradlew sdkTests buildPlugin
```

[Заметки к выпуску](CHANGELOG.md) · [Apache-2.0](LICENSE)


## Повторное использование элементов

```dc
component Greeting(user_name: String) {
    text("Hello, $user_name!")
}
message Welcome(first: String, second: String) {
    Greeting(user_name=first)
    Greeting(user_name=second)
}
```

Передайте `{"first":"Ada","second":"Lin"}` в `Welcome`. Два вызова создают два текста. Компоненты могут вызывать друг друга без рекурсии. Передавайте данные через параметры. В превью и при отправке выбирайте сообщение или форму. Внутри формы вызовы запрещены.

## Модули

Создайте два файла в одном проекте. Сначала сохраните `shared.dc`.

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

Вызовите Ctrl+Пробел в кавычках пути, внутри списка импортов или при вводе вызова. Go to Declaration открывает определение в соседнем файле. Измените BRAND и проверьте превью Main. Импорты доступны только для собственных const, struct и component. Циклы и выход за корень запрещены.
