# WeCook

Was koche ich heute? WeCook sucht passende Rezepte, zeigt Zutaten und Anleitung und speichert, was dir gefällt, auf dem Handy.

## Was die App kann

- Rezepte über die Spoonacular API suchen, nach Küche, Ernährungsweise und Zeit filtern
- Beim Start Vorschläge und einen Küchenwitz zeigen
- Zutaten als Liste und die Anleitung Schritt für Schritt lesen
- Rezepte als Favorit speichern, wieder entfernen und ohne Internet lesen
- Helles und dunkles Design

## Zum Projekt

| | |
|---|---|
| **Anlass** | Praxisprojekt in meiner Weiterbildung zum App-Entwickler am Syntax Institut |
| **Ziel** | Eine Android-App, die Daten aus dem Netz lädt und auf dem Gerät speichert |
| **Stand** | Version 2: Oberfläche neu in Jetpack Compose, Datenschicht neu geschrieben |
| **Nicht enthalten** | Benutzerkonten. Die Anmeldung aus Version 1 war nur eine Oberfläche ohne Funktion und ist entfallen |

## Technik

Kotlin mit Jetpack Compose und Material 3. Jeder Bildschirm hat ein ViewModel, das seinen Zustand als `StateFlow` anbietet. Retrofit mit kotlinx.serialization holt die Rezepte, Room speichert die Favoriten, Coil lädt die Bilder, Navigation Compose verbindet die Bildschirme.

```
app/src/main/java/com/example/wecook
├── data
│   ├── remote    Spoonacular-Endpunkte und Antwortmodelle
│   ├── local     Room-Datenbank für Favoriten
│   ├── model     Rezept, Suchfilter, Fehlerarten
│   └── RecipeRepository.kt
└── ui
    ├── discover  Suche, Filter, Vorschläge
    ├── detail    Rezeptansicht
    ├── favorites gespeicherte Rezepte
    ├── components
    └── theme
```

Die Tests unter `app/src/test` laufen ohne Gerät: ViewModels, Repository, Umwandlung der API-Antworten und das Einlesen von JSON.

## Selbst starten

1. Projekt laden: `git clone https://github.com/Michael-Weichenberger/We-Cook-.git`
2. Den Ordner in Android Studio öffnen.
3. Einen Schlüssel bei [Spoonacular](https://spoonacular.com/food-api) holen und in `local.properties` eintragen: `spoonacularApiKey=DEIN_SCHLUESSEL`. Die Datei gehört nicht ins Repository. Ohne Schlüssel startet die App und zeigt einen Hinweis.
4. App starten. Tests: `./gradlew testDebugUnitTest`

---

Michael Weichenberger · [mw-itservices.de](https://mw-itservices.de)
