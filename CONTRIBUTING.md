# Contributing to DomainShield

Small, tested improvements are welcome. Discuss broader architectural changes in
an issue first. Open a pull request against main with a clear description,
reproduction steps, tests and limitations.

Run `bash ci/test-core.sh` and, if you have Android SDK 35 and a JDK,
`bash ci/build-unsigned.sh` before submitting code. Test on a physical
phone or emulator when touching VPN lifecycle or the Android UI.
Do not disable Android consent, notifications or the ability to pause protection.
Do not introduce traffic monitoring, hidden blocklists, data collection or
remote services without a documented discussion and explicit opt-in.

Do not include personal domains, logs, app data, signing secrets or real traffic
captures in issues or pull requests. See [SECURITY.md](SECURITY.md) for
responsible handling of security-sensitive findings.
