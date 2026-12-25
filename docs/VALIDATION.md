# Validation & evidence

This document distinguishes reproducible tests, informal device testing and open validation gaps.

## Reproducible automated checks

Run `bash ci/test-core.sh` from the project root with Java installed. The initial release suite contains 35 assertions over domain normalization, matching and DNS/IP packet behavior. Run `bash ci/build-unsigned.sh` with Android SDK platform/build tools 35 to compile and inspect the complete unsigned app. See the [initial passing CI run](https://github.com/Muzzammil777/DomainShield/actions/runs/51765772133). For the original signed version, use the [v1.0.0 release](https://github.com/Muzzammil777/DomainShield/releases/tag/v1.0.0) and its checksum file.

## Early device feedback

The maintainer reported successful blocking on an iQOO Z-series and a vivo T1 phone after checking DNS settings. During troubleshooting a blocked-request counter increased while a cached or encrypted-DNS browser path still loaded a site; a counter increment alone is not evidence that a page was prevented from loading. The maintainer subsequently reported successful blocking. No precise Android versions, independent test logs or repeated trials were captured.

The maintainer also reported sharing the app with friends and receiving informal positive feedback. There is no verified count of users or installs and no formal survey. The cropped screenshot in the README is from the actual v1.0 UI; the animated guide is illustrative.

## Suggested validation for contributors

On your own phone:
1. With DomainShield paused, open a harmless test domain (such as `example.com`) in a fresh tab.
2. Add the domain, enable protection through Android's normal consent flow, and retry using a fresh browser context. Record whether the site actually loads and the blocked DNS counter changes. Check an unrelated allowed website also loads.
3. Test again after switching between Wi-Fi and mobile data; record what happened rather than assuming success.
4. Pause protection, open a fresh browser context and confirm normal resolution. DNS caching can delay changes. Refer to [troubleshooting](TROUBLESHOOTING.md).
5. Record Android version, device, browser, Private DNS and browser Secure DNS mode, pass/fail and exact observed behavior. Do not submit any personal blocklists, browsing history, IP addresses, credentials or sensitive logs.

A failure or bypass is useful feedback. Avoid disabling security settings permanently to increase a reported success rate. Encrypted DNS may provide legitimate privacy protection and can bypass this DNS filter.
