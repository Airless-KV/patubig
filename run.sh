#!/usr/bin/env bash
# Runner script for Patubig Console Application
set -e
DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" >/dev/null 2>&1 && pwd )"
cd "$DIR"

if [ ! -f "patubig.jar" ]; then
    echo "Building Patubig..."
    mkdir -p bin
    javac -d bin -sourcepath src src/com/patubig/Main.java
    jar cfe patubig.jar com.patubig.Main -C bin com
fi

java -jar patubig.jar
