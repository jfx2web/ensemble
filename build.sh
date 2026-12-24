#!/usr/bin/env bash
# build.sh [text]: builds the site into target/site (see Build.java). With a text only the samples whose path matches it.
cd "$(dirname "$0")" || exit 1; mkdir -p target; [ -f local.sh ] && . ./local.sh # ENSEMBLE_SRC and the like, for this machine
[ -f target/cp.txt ] || mvn -q -o dependency:build-classpath -Dmdep.outputFile=target/cp.txt || exit 1
for i in 1 2 3; do
  java -Xmx1300m -cp "$(cat target/cp.txt)" src/build/jfx2web/ensemble/build/Build.java "$@"; r=$?
  [ $r = 3 ] || exit $r # 3: TeaVM has to be started again, what is compiled stays
done; exit 1
