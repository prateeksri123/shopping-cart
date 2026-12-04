#!/usr/bin/env bash
# CASE J1 — Java 8-era JVM flags.
#
# Java 8 : starts (PermSize/MaxPermSize only print "ignoring option" warnings).
# Java 25: refuses to start — "Unrecognized VM option 'UseConcMarkSweepGC'"
#          (CMS removed in 14, ParNew in 10, AggressiveOpts in 12,
#           PermGen options in 17, PrintGCDateStamps in 17).
#          -XX:+PrintGCDetails and -Xloggc still work but are deprecated
#          in favour of unified logging (-Xlog:gc*).
#
# Migration: drop PermGen/CMS/ParNew/AggressiveOpts flags, use G1 (default) or ZGC,
#            replace GC logging with: -Xlog:gc*:file=logs/gc.log:time,uptime
set -euo pipefail

JAR="target/shopping-cart-1.0.0-SNAPSHOT.jar"

exec java \
  -Xms256m -Xmx512m \
  -XX:PermSize=128m -XX:MaxPermSize=256m \
  -XX:+UseConcMarkSweepGC -XX:+UseParNewGC \
  -XX:+UseCMSInitiatingOccupancyOnly -XX:CMSInitiatingOccupancyFraction=70 \
  -XX:+AggressiveOpts \
  -XX:+PrintGCDetails -XX:+PrintGCDateStamps -Xloggc:logs/gc.log \
  -jar "$JAR" "$@"
