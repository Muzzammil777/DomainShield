# DomainShield

**Your web. Your rules.** A small, open-source Android website blocker that filters
user-selected domains using the phone's local VPN interface. No root, account,
analytics, subscription, or separate server required.

[![Build and core tests](https://github.com/Muzzammil777/DomainShield/actions/workflows/ci.yml/badge.svg)](https://github.com/Muzzammil777/DomainShield/actions/workflows/ci.yml)
[![MIT license](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

## Get started

1. Download the signed APK from [Releases](https://github.com/Muzzammil777/DomainShield/releases).
2. Install on Android 10 (API 29) or newer. Android may ask for permission to install
   an app from your browser or file manager.
3. Add a website (for example, `example.com`), or import a list with one domain or
   HTTP(S) URL per line.
4. Tap **Enable protection** and accept the normal Android VPN consent dialog.
5. Try the blocked domain in a new browser tab. Pause protection at any time from
   the app or its foreground-service notification.

Matching domains and subdomains are blocked together. The counter represents
blocked **DNS requests**, not unique visits or people.

## Features

- Custom domain list, URL normalization, IDN support and bulk import.
- IPv4 and IPv6 local DNS handling.
- Persistent local blocklist and blocked request count.
- Visible foreground service; pause is always available.
- No browsing-history logging, analytics or backend service.

## How it works

```mermaid
flowchart TD
    A[Android app or browser] --> B[Android DNS request]
    B --> C[DomainShield local DNS VPN]
    C --> D{Domain or subdomain blocked?}
    D -->|Yes| E[NXDOMAIN response]
    D -->|No| F[Android network DNS resolver]
    F --> G[DNS response]
```

Only packets routed to two synthetic DNS addresses are processed by the app.
Allowed DNS requests go through Android's resolver on a non-VPN network. The
app does not proxy arbitrary website contents or decrypt HTTPS.

**Limits:** DomainShield is a DNS filter, not a complete firewall, parental
control system or security guarantee. Secure/Private DNS, browser DoH, cached
answers, existing connections, direct IP addresses and certain non-UDP DNS
requests can bypass it. Another VPN may conflict. Android's always-on/lockdown
mode is deliberately unsupported. See [troubleshooting](docs/TROUBLESHOOTING.md)
and [privacy](docs/PRIVACY.md).

## Compatibility

The initial v1.0 was built for Android 10+ and targets Android 15. The maintainer
reported successful blocking on an iQOO Z-series and vivo T1 phone after
checking DNS settings. This is limited user-reported testing, not a claim of
comprehensive device compatibility. Independent feedback is welcome.

## Develop locally

Open the project in Android Studio (JDK 17, Android SDK 35, AGP 8.7.3,
Gradle 8.9). Sync and choose **Build APK(s)**. Alternatively, with JDK 17 or
newer and SDK platform/build-tools 35 installed:

```sh
bash ci/test-core.sh
bash ci/build-unsigned.sh
```

The latter writes an unsigned APK to `out/DomainShield-unsigned.apk`;
it cannot be installed until signed. CI compiles the full app and tests pure
Java DNS/domain logic, without access to release signing credentials.
An independently signed build cannot update the official signed APK in place.
Never commit keystores, passwords, tokens, or personal blocklists.

## Roadmap

- Improve reliability diagnostics for encrypted DNS and network changes.
- Add blocklist export/import round-trip testing, UI accessibility and
  better status explanations.
- Expand malformed packet tests and test on a broader range of devices.
- Consider optional focus schedules after reliability improvements.

These are planned contributions, not features of v1.0.

See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).
DomainShield is MIT licensed. The app is provided as-is, with no guarantee of
unbypassable filtering.
