# Network play on Minecraft Java 26.3

![French title screen](title-fr.jpg)

**Solo / Couch** keeps the world private. **Host LAN** opens the standard world picker and shares the selected or newly created world when play begins. Only the host can use the new Pause action. The button shows LAN status and displays the world's name and private IPv4 endpoints in chat. Guests do not receive command access from the LAN shortcut. Sharing makes the world reachable on the local network until the world closes or sharing is disabled in Minecraft.

**Join LAN** listens for Minecraft announcements. Pick a world or use Direct Connect with the host address and the port shown by the host. A firewall, guest Wi-Fi or VM NAT can prevent discovery. Use compatible clients and separate licensed accounts on separate devices. Couch players share the host screen.

![Public server browser](servers-fr.jpg)

**Internet servers** preserves Minecraft's safety prompt, account permissions and connection flow. Add a server to Favorites manually or select the star. Manage list opens the vanilla server manager. The public tab contacts the listed servers for status, so those operators can see your IP. Green OK means the advertised protocol matches the client. A successful ping does not guarantee admission. The last 12 successful non-LAN, non-Realm server logins are stored locally in config/couchcraft-recent.json. Clearing history leaves favorites intact.

## Contributing

Update [the bundled catalog](../../src/main/resources/couchcraft-servers.json) by PR. Use Java addresses published by the server operator, a primary language and modes from games, survival and creative. Verify the address before release. Catalog changes ship with the mod. This independent list does not imply endorsement or moderation by Mojang.

Sources include [Play-MC](https://play-mc.fr/), [CubeCraft](https://www.cubecraft.net/play/java/), [EarthMC](https://earthmc.net/docs/ip) and [Hypixel](https://support.hypixel.net/hc/en-us/articles/360019495360-How-to-Join-the-Hypixel-Server).

## TEST verification

The virtual display used a disposable client directory, the TEST mod set, no Microsoft credentials, reduced view distance and no user worlds. The host test ran with a private network namespace.

| Scenario | Result |
| --- | --- |
| New world via Host LAN | Multicast named the world and advertised port 37695. TCP accepted a connection. |
| Same world via Solo | Private until the host opened LAN from Pause. A new announcement and TCP connection used port 39275. |
| Join LAN | A synthetic local announcement appeared with its name and endpoint. |
| Server status | All four entries responded with matching protocols during the test. |
| Filters and favorites | Combined French, minigames and compatible filters, added via star, reopened Favorites and added a manual test entry. |
| Recent servers | Cleared a fixture after confirmation and checked that a favorite remained. |

A second authenticated player, real server admission, automatic history recording after login and physical gamepad navigation still need live validation.
