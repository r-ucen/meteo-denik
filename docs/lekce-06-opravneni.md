# Lekce 06 – oprávnění k poloze

## Čtyři stavy žádosti o polohu

| # | Stav | Co uživatel vidí | Co se stane po kliknutí | Screenshot |
|---|---|---|---|---|
| 1 | `NEZNAMY` (ještě jsme se neptali) | Tlačítko „Zjistit moji polohu“ | Zobrazí se systémový dialog | `docs/lekce-06-stav1-neznamy.png` |
| 2 | `ODMITNUTO` (jednou zamítnuto, smíme se zeptat znovu) | Tlačítko „Zjistit moji polohu“; po kliknutí **naše vysvětlení** a tlačítko „Rozumím, pokračovat“ | Až po potvrzení vysvětlení se znovu ukáže systémový dialog | `docs/lekce-06-stav2-odmitnuto.png` |
| 3 | `ODMITNUTO_NATRVALO` (zamítnuto podruhé) | Text, že bez polohy funguje vše ostatní, a tlačítko „Otevřít nastavení“. **Žádný** systémový dialog | Otevře se stránka aplikace v Nastavení | `docs/lekce-06-stav3-natrvalo.png` |
| 4 | `UDELENO` | „Poloha je povolena“ a souřadnice (nebo text, že poloha není k dispozici) | – | `docs/lekce-06-stav4-udeleno.png` |

## Proč `ACCESS_COARSE_LOCATION` a ne `ACCESS_FINE_LOCATION`

MeteoDeník potřebuje polohu jen k tomu, aby našel nejbližší město a ukázal jeho počasí. K tomu stačí přesnost zhruba na kilometry, protože předpověď se u sousedních ulic neliší. `COARSE` dává polohu s přesností přibližně do 2 km (podle sítě a Wi-Fi), `FINE` přesnost v řádu metrů (GPS). Aplikace má žádat o nejmenší oprávnění, které stačí. Uživatel má od API 31 navíc možnost povolit jen přibližnou polohu, takže `COARSE` je pro něj nejméně citlivá a nejsnáze přijatelná volba. Přesná poloha by byla zbytečný zásah do soukromí.

## Kde se které rozhodnutí děje

- **Trvalé zamítnutí se vyhodnocuje v callbacku**, ne při startu. Před prvním dotazem a po prvním zamítnutí vrací `shouldShowRequestPermissionRationale` rozdílné hodnoty, ale „zamítnuto natrvalo“ se od „ještě jsem se neptal“ pozná jen **po** odmítnutí. Při startu jsou oba stavy nerozlišitelné, v obou je rationale `false`.
- **Vysvětlení je před dialogem** (stav 2). Je to jediné místo, kde můžeme konkrétně říct, k čemu polohu chceme.
- **Návrat z Nastavení**: callback spouštěče se nezavolá, když uživatel oprávnění povolí v Nastavení. Proto karta při každém `ON_RESUME` kontrolu zopakuje.
- **Čtení polohy** (`getLastKnownLocation`) je v `try`/`catch (SecurityException)` a před ním se oprávnění kontroluje. Výsledek `null` zobrazí text ze zdrojů.

## Jak stavy projít na emulátoru / telefonu

```
adb shell pm revoke cz.utb.meteodenik android.permission.ACCESS_COARSE_LOCATION
adb shell pm clear-permission-flags cz.utb.meteodenik android.permission.ACCESS_COARSE_LOCATION user-set user-fixed
adb emu geo fix 17.6683 49.2265     # jen emulátor: virtuální poloha
```

## Screenshoty

Čtyři screenshoty výše je potřeba pořídit na zařízení. Zatím nejsou v repozitáři.
