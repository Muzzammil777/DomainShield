# Troubleshooting and verification

If protection says ON but a blocked page still loads, first close that tab and
try a fresh browser session. The counter reflects DNS queries that the filter
handled, not an assurance that all connections to a site were blocked.

1. Check that Android shows DomainShield as the active VPN and no other VPN is
   active. Stop and restart protection if needed.
2. Check that the hostname is in the list and no unexpected subdomain or
   different hostname appears in the browser's address bar.
3. Browser Secure DNS (DNS-over-HTTPS) can bypass a DNS-only local VPN. For a
   short controlled test on your own device, turn that browser setting off;
   if custom Android Private DNS is enabled, test with Automatic instead.
   Be aware those choices can affect DNS privacy, and restore the settings
   when finished if you prefer encrypted DNS.
4. Close cached browser connections, then test again. Test an unrelated
   permitted domain too. Repeat after Wi-Fi/mobile-data changes.
5. Pause DomainShield or stop it in Android VPN settings if unrelated
   networking fails.

The project does not support Android always-on VPN/lockdown, direct IP blocking,
full application filtering, or universal encrypted-DNS filtering.

## Manual smoke test

| Step | Expected |
|---|---|
| Launch on Android 10+ | App opens; protection initially off |
| Add `example.com` | Domain appears; duplicate ignored |
| Add a URL for the same domain | Normalizes to the existing domain |
| Enable VPN | Android system consent; active notification |
| Fresh DNS request for blocked domain | Blocked request counter increments |
| Visit unrelated permitted website | DNS as usual |
| Pause protection | VPN stops; normal resolution returns |
| Switch between Wi-Fi and mobile data | Check allowed and blocked lookups again |

Report actual observed outcomes and include Android version and browser version;
use fictional domains and remove personal details.
