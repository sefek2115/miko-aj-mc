# 🎅 Santa Sleigh (Fabric, Minecraft 26.1.2, Java 25)

Lekki mod **tylko kliencki**: raz na godzinę po niebie przelatuje Święty Mikołaj z saniami i reniferami.
To **nie jest encja** – to jedna mała tekstura (192×64, ~50 KB w pamięci GPU) rysowana na ekranie
i „przyklejona” do kierunku na niebie, więc po obróceniu głowy sanie zostają na swoim miejscu na niebie.

* zero encji, zero pakietów, zero kodu po stronie serwera
* sprawdzenie nieba co 0,5 s, reszta to kilka mnożeń na klatkę (a poza przelotem – jedno porównanie czasu)
* przelot o pełnej godzinie według zegara systemowego (każdy gracz widzi go w tym samym momencie)
* Mikołaj widoczny tylko w Overworldzie i pod otwartym niebem (da się wyłączyć w configu)

## Instalacja
Wrzuć `santa-sleigh-*.jar` do folderu `mods` razem z **Fabric API**.
Na serwerze mod nie jest wymagany (można go tam wrzucić – po prostu się nie załaduje, bo jest kliencki).

## Konfiguracja
`config/santa-sleigh.properties` (tworzy się przy pierwszym uruchomieniu):

| klucz | domyślnie | opis |
|---|---|---|
| `enabled` | `true` | włącz/wyłącz |
| `intervalMinutes` | `60` | co ile minut przelot (do testów wpisz `1`) |
| `durationSeconds` | `40` | czas trwania przelotu |
| `scalePercent` | `100` | rozmiar sań w % |
| `requireSkyAccess` | `true` | tylko gdy gracz widzi niebo |

## Budowanie przez GitHub Actions
1. Wrzuć cały projekt do repozytorium na GitHubie.
2. Każdy push uruchamia workflow **build** → jar znajdziesz w *Actions → (run) → Artifacts*.
3. Wydanie: `git tag v1.0.0 && git push --tags` → jar pojawi się w *Releases*.

## Budowanie lokalnie
JDK 25 + Gradle 9.x: `gradle build` → `build/libs/santa-sleigh-1.0.0.jar`
(opcjonalnie `gradle wrapper --gradle-version 9.5.1` i commit plików wrappera).

## Własna tekstura
Podmień `src/main/resources/assets/santasleigh/textures/gui/santa_sleigh.png` (192×64, przezroczyste tło,
sanie skierowane w prawo) albo uruchom `python3 tools/generate_texture.py`.
