#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
SRC_DIR="$SCRIPT_DIR/src"
TESTS_DIR="$SCRIPT_DIR/tests"
SOOT_JAR="$SRC_DIR/soot-4.6.0-jar-with-dependencies.jar"

BUILD_DIR="$SCRIPT_DIR/build"
OUT_DIR="$SCRIPT_DIR/out"

echo "=== Cleaning all .class files ==="

find "$SRC_DIR" -name "*.class" -delete 2>/dev/null || true
find "$TESTS_DIR" -name "*.class" -delete 2>/dev/null || true

rm -rf "$BUILD_DIR" "$OUT_DIR"
mkdir -p "$BUILD_DIR" "$OUT_DIR"

cd "$SRC_DIR"
javac -cp ".:$SOOT_JAR" *.java

for i in {1..10}
do
    TEST="Test$i"
    TEST_BUILD="$BUILD_DIR/${TEST}_build"
    TEST_OUT="$OUT_DIR/$TEST"

    echo "======================================="
    echo "$TEST"
    echo "======================================="

    mkdir -p "$TEST_BUILD"

    # Compile test
    javac -d "$TEST_BUILD" "$TESTS_DIR/$TEST.java" 2>/dev/null || {
        echo "Compilation failed for $TEST"
        echo ""
        continue
    }

    # BEFORE
    BEFORE_OUTPUT=$(java -Xint -cp "$TEST_BUILD" "$TEST" 2>/dev/null)
    BEFORE_TIME=$(echo "$BEFORE_OUTPUT" | grep "Time(ms)" | awk '{print $2}')

    # TRANSFORM (capture only useful output)
    cd "$SRC_DIR"
    TRANSFORM_OUTPUT=$(java -cp ".:$SOOT_JAR" Main "$TEST" "$TEST_BUILD" "$TEST_OUT" 2>/dev/null)

    DEV_COUNT=$(echo "$TRANSFORM_OUTPUT" | grep "\[TOTAL_DEVIRTUALIZED\]" | awk '{print $2}')
    DEV_COUNT=${DEV_COUNT:-0}

    # AFTER
    AFTER_OUTPUT=$(java -Xint -cp "$TEST_OUT" "$TEST" 2>/dev/null)
    AFTER_TIME=$(echo "$AFTER_OUTPUT" | grep "Time(ms)" | awk '{print $2}')

    # Compute improvement
    if [ -n "$BEFORE_TIME" ] && [ -n "$AFTER_TIME" ] && [ "$BEFORE_TIME" -ne 0 ]; then
        DIFF=$((BEFORE_TIME - AFTER_TIME))
        PERCENT=$((DIFF * 100 / BEFORE_TIME))

        if [ "$PERCENT" -ge 0 ]; then
            SIGN="+"
        else
            SIGN=""
        fi

        echo "Before: ${BEFORE_TIME} ms"
        echo "After : ${AFTER_TIME} ms"
        echo "Change: ${SIGN}${PERCENT} %"
        echo "Devirtualized call sites: $DEV_COUNT"
    else
        echo "Could not extract timing"
    fi

    echo ""
done
