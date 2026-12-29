#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."
IDE_HOME=${IDE_HOME:-/opt/rustrover}
GRAMMAR_KIT=${GRAMMAR_KIT:-$HOME/.local/share/JetBrains/RustRover2026.3/grammar-kit}
"$IDE_HOME/jbr/bin/java" -Didea.home.path="$IDE_HOME" -cp "$IDE_HOME/lib/*:$GRAMMAR_KIT/lib/*" org.intellij.grammar.Main src/main/gen src/main/grammar/Dc.bnf
