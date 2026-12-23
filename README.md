# ATHER CLIENT — Poza Grą (Fabric 1.21.4)

Profesjonalny mod kliencki do Minecraft Fabric 1.21.4 wyeksportowany z panelu ATHER CLIENT.

## Zawartość paczki
- **Klawisz GUI**: `Prawy Shift` (`GLFW.GLFW_KEY_RIGHT_SHIFT`) otwiera `AtherClickGuiScreen`
- **Układ zgodny z panelem**: pasek boczny z `ATHER CLIENT / Poza Grą`, wyszukiwarka, 10 zakładek kategorii z licznikami, baner kosmiczny, 4 karty KPI, szybki wybór profili oraz rozwijane ustawienia modułów
- **226 modułów** w `src/main/resources/assets/ather/modules.json`
- **10 profili gotowych** (aktywny startowy: **Pudełko PvP**)
- **Edytor HUD na żywo** (`AtherHudEditorScreen`, domyślny skrót: `H`)
- **6 motywów kosmicznych** (aktywny: **Galaxy Violet**)

## Jak zbudować plik .jar?
1. **GitHub Actions (bez instalowania Javy):** wrzuć zawartość ZIP do repozytorium GitHub → zakładka **Actions** → uruchom *Build ATHER CLIENT 1.21.4* → pobierz gotowy plik `.jar` z Artifacts.
2. **Lokalnie (JDK 21 + Gradle):**
   ```bash
   gradle build
   ```
   Gotowy mod pojawi się w folderze `build/libs/ather-client-fabric-1.21.4-1.0.0.jar`.

## Instalacja w Minecraft
Wrzuć zbudowany plik `.jar` wraz z **Fabric API 1.21.4** do folderu `mods/` i uruchom profil Fabric 1.21.4. W grze naciśnij **Prawy Shift**.
