<img src="bilder/kopf.png" alt="WeCook: Rezeptsuche und Rezeptansicht">

# WeCook

Was koche ich heute? WeCook sucht passende Rezepte, zeigt Zutaten und Anleitung und speichert, was dir gefällt, auf dem Handy.

## Was die App kann

- Rezepte über die Spoonacular API suchen
- Zutaten und Anleitung Schritt für Schritt lesen
- Rezepte als Favorit auf dem Gerät speichern

## Zum Projekt

| | |
|---|---|
| **Anlass** | Praxisprojekt in meiner Weiterbildung zum App-Entwickler am Syntax Institut |
| **Ziel** | Eine Android-App, die Daten aus dem Netz lädt und auf dem Gerät speichert |
| **Ergebnis** | Suche, Rezeptansicht und Favoriten |
| **Noch offen** | Anmeldung ist bisher nur als Oberfläche da, die Zutatenliste braucht eine schönere Darstellung |

## Technik

Kotlin nach dem MVVM-Muster. Retrofit und Moshi holen die Rezepte, Room speichert die Favoriten, Coil lädt die Bilder, die Navigation Component verbindet die Ansichten.

## Selbst starten

1. Projekt laden: `git clone https://github.com/Michael-Weichenberger/We-Cook-.git`
2. Den Ordner `android-praxisprojekt-Michael-Weichenberger-main` in Android Studio öffnen.
3. Einen Schlüssel bei [Spoonacular](https://spoonacular.com/food-api) holen und in `local.properties` eintragen: `apiKey="DEIN_SCHLUESSEL"`. Die Datei gehört nicht ins Repository.
4. Debug-Version starten.

---

Michael Weichenberger · [mw-itservices.de](https://mw-itservices.de)
