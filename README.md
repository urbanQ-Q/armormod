# Enchant Tracers

Mod Fabric (Minecraft 1.21.4, tylko klient), który rysuje linie (tracery) do graczy
noszących armor z wybranymi enchantami.

Ustawienia: menu ESC -> przycisk **Tracery** (prawy dolny róg).
Config: `config/enchanttracers.json`.

## Instalacja
Fabric Loader >= 0.16.9 + Fabric API, jar do folderu `mods/`.
Gotowy jar: zakładka **Actions** (artifact) lub **Releases**.

## Budowanie lokalnie
```
gradle wrapper   # raz, jeśli nie ma gradlew
./gradlew build
```
Jar: `build/libs/enchant-tracers-<wersja>.jar`
