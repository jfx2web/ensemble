#!/usr/bin/env bash
# check.sh <Measure|Check|Shots|Server> [arguments]: runs one of the programs in src/check.
cd "$(dirname "$0")" || exit 1; n=$1; shift
java -Xmx400m -cp "$(cat target/cp.txt)" "src/check/jfx2web/ensemble/check/$n.java" "$@"
