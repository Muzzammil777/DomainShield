<p align="center">
  <img src="docs/assets/banner.svg" alt="DomainShield — Your web. Your rules. Private, on-device website blocking." width="920"/>
</p>

<p align="center">
  <a href="https://github.com/Muzzammil777/DomainShield/releases/latest"><strong>Download the signed APK</strong></a> ·
  <a href="#get-started">Get started</a> ·
  <a href="#how-it-works">Architecture</a> ·
  <a href="#contribute">Contribute</a>
</p>

<p align="center">
  <a href="https://github.com/Muzzammil777/DomainShield/actions/workflows/ci.yml"><img src="https://github.com/Muzzammil777/DomainShield/actions/workflows/ci.yml/badge.svg" alt="Android build and core tests"/></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-36c8b9" alt="MIT license"/></a>
  <a href="https://github.com/Muzzammil777/DomainShield/releases/tag/v1.0.0"><img src="https://img.shields.io/badge/release-v1.0.0-36c8b9" alt="Version 1.0.0"/></a>
</p>

# DomainShield

A lightweight, open-source Android website blocker for people who want control over the domains their phone can resolve. DomainShield filters user-selected domains using Android's local VPN interface. No root, account, subscription, analytics or separate server required.

## The experience

<p align="center">
 <img src="docs/assets/walkthrough.gif" alt="Illustrated walkthrough: add a domain, enable the DNS-only VPN with consent, and block matching DNS requests." width="920"/>
</p>

*Animated walkthrough of the v1.0 interaction and DNS flow. It is an illustration, not a live recording or measured traffic result.*

<p align="center"><img src="docs/assets/domainshield-ui.jpg" alt="Actual DomainShield v1.0 app screenshot showing protection status, blocked DNS request count, domain entry and import button." width="280"/><br/><sub>Actual v1.0 device screenshot, captured during troubleshooting; cropped to omit system status and the personal blocklist.</sub></p>

### Simple by design

- **Custom rules.** Block a domain and its subdomains; paste a URL or import a list.
- **Visible protection.** A clear on/off status and pause button put control in your hands.
- **Local storage.** Your domain rules and blocked DNS request count stay on your device.
- **No account.** There is no remote dashboard, browsing-history collection or backend.
- **Dual stack.** IPv4 and IPv6 UDP DNS paths.

The counter measures DNS requests rejected by the filter, not blocked page visits, unique websites, downloads, or people.


## Get started

1. Install the signed APK from [GitHub Releases](https://github.com/Muzzammil777/DomainShield/releases/latest) on Android 10 (API 29) or newer. Android may request permission to install a file from your browser or file manager.
2. Add a domain such as `example.com`, or import one domain or HTTP(S) URL per line.
3. Tap **Enable protection** and accept Android's normal VPN consent prompt.
4. Try a blocked domain in a fresh browser tab. Pause protection at any time from the app or foreground-service notification.

If a blocked page still loads, see [DNS compatibility and troubleshooting](docs/TROUBLESHOOTING.md).

## How it works

```mermaid
flowchart LR
    A["Browser / app"] --> B["DNS query"]
    B --> C["DomainShield local DNS VPN"]
    C --> D{"Matches user rule?"}
    D -->|"Yes"| E["NXDOMAIN reply"]
    D -->|"No"| F["Android network DNS resolver"]
    F --> G["DNS response"]
```

Only packets routed to two synthetic DNS addresses are processed by DomainShield. Allowed DNS queries go through Android's resolver on a non-VPN network. The app does not proxy arbitrary website contents or decrypt HTTPS. See [privacy design](docs/PRIVACY.md).

**Limitations:** DomainShield is a DNS filter, not a complete firewall, parental-control system, or security guarantee. Secure/Private DNS, browser DoH, cached DNS, existing connections, direct IPs, and non-UDP DNS requests can bypass it. Other VPNs may conflict; always-on/lockdown mode is deliberately unsupported.

## Project status & evidence

| Evidence | Status |
| --- | --- |
| Release | [v1.0.0 signed APK and SHA-256 checksum](https://github.com/Muzzammil777/DomainShield/releases/tag/v1.0.0) |
| Build | [GitHub Actions CI](https://github.com/Muzzammil777/DomainShield/actions/workflows/ci.yml) compiles the entire unsigned app |
| Core logic | 35 automated assertions for DNS packets and domain rules; [initial passing CI run](https://github.com/Muzzammil777/DomainShield/actions/runs/51765772133) |
| Device testing | Maintainer-reported functional blocking on iQOO Z-series and vivo T1 after DNS configuration checks |
| Early feedback | The maintainer shared the app with friends and received informal positive feedback. No independent user count, install count, or formal survey is claimed. |

**Test scope:** automated checks cover pure Java core logic and an Android build, not a comprehensive device matrix or end-to-end VPN behavior. The screenshot above documents the actual UI, not successful browser blocking; successful device testing is maintainer-reported. See the [test and evidence notes](docs/VALIDATION.md) for reproducible checks and known gaps.

## Develop locally

Open the project in Android Studio (JDK 17, Android SDK 35, AGP 8.7.3, Gradle 8.9). Sync and choose **Build APK(s)**. Alternatively, with JDK 17+ and Android SDK platform/build-tools 35:

```sh
bash ci/test-core.sh
bash ci/build-unsigned.sh
```

The latter writes `out/DomainShield-unsigned.apk`, which cannot be installed until signed. CI does not access release signing credentials. An independently signed build cannot update the official APK in place. Never commit keystores, passwords, tokens or personal blocklists.

## Roadmap

These are planned improvements, not capabilities of v1.0.

| Priority | Work | Why |
| --- | --- | --- |
| Reliability | DNS compatibility diagnostics and network-change testing | Make bypass conditions and recovery clearer |
| Portability | Blocklist export and import round-trip tests | Let users move their own rules safely |
| Usability | Accessibility, clearer status and error explanations | Improve the experience for more users |
| Focus | Consider optional blocking schedules after reliability work | Support distraction-free time windows |
| Testing | Broader device coverage and malformed-packet tests | Make compatibility claims reproducible |

## Contribute

Try the app, and if something doesn't work, open a [reproducible issue](https://github.com/Muzzammil777/DomainShield/issues/new/choose) with a fictional example domain and your Android version, device and DNS mode. Please do not post personal blocklists, history, credentials or sensitive traffic data.

Small code, test and documentation contributions are welcome. See [contributing guidelines](CONTRIBUTING.md), [security reporting](SECURITY.md) and [privacy design](docs/PRIVACY.md).

DomainShield is [MIT licensed](LICENSE) and provided as-is. It does not promise unbypassable filtering.
