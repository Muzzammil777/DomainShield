# Privacy and data handling

DomainShield v1.0 uses Android's local VPN permission to receive UDP DNS
questions addressed to two synthetic DNS servers. It does not intercept HTTPS
content, install certificates, or route generic web traffic through a remote server.

The app stores its custom blocklist, blocked DNS request counter and error
status in Android private preferences. No visited-domain history is stored.
There is no telemetry, account, cloud sync or analytics code. Allowed DNS questions
are forwarded to the network's Android DNS resolver, whose provider may retain
its own logs. The app does not control that provider.

The VPN is user-initiated and shows an ongoing notification with a stop action.
You can pause it immediately. Android can revoke permission; this will stop
protection. Clearing app storage or uninstalling removes local data.

When filing an issue, do not include your own blocklist, browsing history,
IP addresses, screenshots containing personal details, or credentials.
