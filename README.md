# Trident Shield

A small client-side Fabric mod for Minecraft **26.2** and **26.3**.

In vanilla, a trident in your main hand always takes the right click, so you cannot raise the shield in your off hand. With this mod:

| Input | Result |
|---|---|
| Right click | Raises the shield |
| Sneak + right click | Uses the trident |

- The choice is made when you press the button. Sneaking or standing up while holding it changes nothing.
- While the shield is on cooldown (disabled by an axe), a plain right click does nothing, so you don't throw the trident by accident.
- Without a shield in the off hand, the trident works as in vanilla.
- Your pitch is shown in degrees at the lower right of the crosshair: 0 is the horizon, positive is up.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api).
2. Download the jar for your Minecraft version from [Releases](https://github.com/ERDQ/trident-shield/releases) and put it in your `mods` folder.

The server does not need the mod. Some servers restrict client mods, so check the rules first.

## Status

Raising the shield, charging the trident and keeping the choice while sneaking changes were checked on a 26.3 server with an earlier build. The 26.2 build, a full throw, the axe cooldown and the empty off hand have not been tested in game.

## Made with AI

The idea and design are ERDQ's; the code was written by Claude (Anthropic) with Claude Code.

---

## Türkçe

Ana elinde trident, diğer elinde kalkan varken **sağ tık** kalkanı kaldırır, **eğilirken sağ tık** tridenti kullanır. Baktığın yukarı/aşağı açı imlecin sağ altında derece olarak yazar (yukarısı artı).

Kurulum: Fabric Loader ve Fabric API'yi kur, sürümüne uygun jar dosyasını Releases sayfasından indirip `mods` klasörüne koy. Sunucuya kurmak gerekmez.

Fikir ve tasarım ERDQ'ye ait, kodu Claude (Anthropic) yazdı.

## License

MIT
