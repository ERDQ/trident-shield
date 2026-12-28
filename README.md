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
- A **loyalty** trident returns to the slot you threw it from, or to your off hand if you threw it from there. If another item has taken that hotbar slot, the two trade places; an off hand that is in use again is left alone. While a chest is open, the move waits until you close it.
- **Riptide** launches you even when you chain throws quickly with high ping. In vanilla, the server's late "stopped using" message for the last launch can cancel the new charge, so the server launches the trident but you stay where you are. The vanilla rules still apply: a full charge, in water or rain.
- Tridents attack with the spear's jab animation, and throws have a new third-person animation. Both are visual and only you see them.
- Your pitch is shown in degrees at the lower right of the crosshair: 0 is the horizon, positive is up.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api).
2. Download the jar for your Minecraft version from [Releases](https://github.com/ERDQ/trident-shield/releases) and put it in your `mods` folder.

The server does not need the mod. The slot return is an ordinary inventory swap made for you, which an anti-cheat may notice. Some servers restrict client mods, so check the rules first.

## Status

1.5.0: slot return and chained riptide were tested on a vanilla 26.3 server with 150 ms of added latency, with both the 26.2 build (through a protocol translator) and the 26.3 build. Not tested on Paper or with an anti-cheat.

1.5.1: fixes placed water being scooped straight back into the bucket while a riptide trident is in the off hand. Checked with both builds on the same server.

Raising the shield, charging the trident and keeping the choice while sneaking changes were checked on a 26.3 server with an earlier build. The axe cooldown has not been tested in game.

## Made with AI

The idea and design are ERDQ's; the code was written by Claude (Anthropic) with Claude Code.

---

## Türkçe

Ana elinde trident, diğer elinde kalkan varken **sağ tık** kalkanı kaldırır, **eğilirken sağ tık** tridenti kullanır. Baktığın yukarı/aşağı açı imlecin sağ altında derece olarak yazar (yukarısı artı).

- Trident, mızrağın dürtme animasyonuyla vurur; fırlatmanın üçüncü şahıs animasyonu da yenidir. İkisi de yalnızca görüntüdür ve sadece sende görünür.
- **Sadakatli** trident, fırlattığın slota döner; sol elden attıysan sol ele döner. O hotbar slotuna başka eşya girdiyse ikisi yer değiştirir, sol elin yeniden doluysa ona dokunulmaz. Sandık açıkken bekler, kapatınca taşınır.
- **Riptide**, yüksek pingde arka arkaya atınca da seni fırlatır. Vanilla'da önceki atışın geç gelen "kullanım bitti" bilgisi yeni şarjı iptal edebiliyordu. Oyunun kuralları aynı: tam şarj, suda ya da yağmurda.

Kurulum: Fabric Loader ve Fabric API'yi kur, sürümüne uygun jar dosyasını Releases sayfasından indirip `mods` klasörüne koy. Sunucuya kurmak gerekmez.

Fikir ve tasarım ERDQ'ye ait, kodu Claude (Anthropic) yazdı.

## License

MIT
