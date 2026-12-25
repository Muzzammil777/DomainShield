#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
src=app/src/main/java/com/muzzammil/domainshield
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
if command -v javac >/dev/null; then
  javac -encoding UTF-8 -d "$tmp" "$src/DomainRules.java" "$src/DnsPacket.java" "$src/IpUdp.java" tests/CoreTests.java
else
  : "${ECJ_JAR:?Install a JDK or set ECJ_JAR to Eclipse Java compiler}"
  java -jar "$ECJ_JAR" -1.8 -encoding UTF-8 -proc:none -d "$tmp" "$src/DomainRules.java" "$src/DnsPacket.java" "$src/IpUdp.java" tests/CoreTests.java
fi
java -cp "$tmp" com.muzzammil.domainshield.CoreTests
