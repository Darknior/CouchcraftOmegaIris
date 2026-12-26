# Network play on Minecraft Java 26.3

![French title screen](title-fr.jpg)

**Solo / Couch** keeps the world private. **Host LAN** opens the standard world picker and shares the selected or newly created world when play begins. Only the host can use the new Pause action. The button shows LAN status and displays the world's name and private IPv4 endpoints in chat. Guests do not receive command access from the LAN shortcut. Sharing makes the world reachable on the local network until the world closes or sharing is disabled in Minecraft.

**Join LAN** listens for Minecraft announcements. Pick a world or use Direct Connect with the host address and the port shown by the host. A firewall, guest Wi-Fi or VM NAT can prevent discovery. Use compatible clients and separate licensed accounts on separate devices. Couch players share the host screen.

![Public server browser](servers-fr.jpg)

**Play online** preserves Minecraft's safety prompt, account permissions and connection flow. Add a server to Favorites manually or select the star. Manage list opens the vanilla server manager. Couchcraft fetches [Modrinth Java server projects](https://modrinth.com/news/article/introducing-server-projects/) in the background when Minecraft starts. It requests up to 3,000 vanilla entries, deduplicates addresses and caches the result per game version. Four bundled entries remain available if the service fails. Only the displayed page is queried for status. Those operators can see your IP.

The initial language filter follows EmulationStation, falling back to Minecraft outside Batocera. Country and language are separate. Missing countries are never inferred from languages. Clear filters to browse all entries. Popularity uses verified plays over two weeks. Online player sorting uses the directory snapshot. Ping sorting is local to the page. Compatibility estimates use advertised versions, protocol and successful probes. Green OK means the advertised protocol matches the client. A successful ping does not guarantee admission. The last 12 successful non-LAN, non-Realm server logins are stored locally in config/couchcraft-recent.json. Clearing history leaves favorites intact.

## Contributing

Update [the bundled catalog](../../src/main/resources/couchcraft-servers.json) by PR. Use Java addresses published by the server operator, a primary language and modes from games, survival and creative. Verify the address before release. Changes to this fallback list ship with the mod. This independent list does not imply endorsement or moderation by Mojang.

Sources include [Play-MC](https://play-mc.fr/), [CubeCraft](https://www.cubecraft.net/play/java/), [EarthMC](https://earthmc.net/docs/ip) and [Hypixel](https://support.hypixel.net/hc/en-us/articles/360019495360-How-to-Join-the-Hypixel-Server).

## TEST verification

The updated French browser showed 93 matching entries out of 2,000 including the fallback list. Selecting France reduced the list to one entry with a declared country. Counts vary with Modrinth data. The earlier bundled-list tests follow.


The virtual display used a disposable client directory, the TEST mod set, no Microsoft credentials, reduced view distance and no user worlds. The host test ran with a private network namespace.

| Scenario | Result |
| --- | --- |
| New world via Host LAN | Multicast named the world and advertised port 37695. TCP accepted a connection. |
| Same world via Solo | Private until the host opened LAN from Pause. A new announcement and TCP connection used port 39275. |
| Join LAN | A synthetic local announcement appeared with its name and endpoint. |
| Server status | All four entries responded with matching protocols during the test. |
| Filters and favorites | Combined French, minigames and compatible filters, added via star, reopened Favorites and added a manual test entry. |
| Recent servers | Cleared a fixture after confirmation and checked that a favorite remained. |

A player confirmed Internet play on Batocera. Joining a LAN world with a second licensed account and automatic history recording still need separate validation.
