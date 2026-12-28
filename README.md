# WeCook

Was koche ich heute? WeCook sucht passende Rezepte, zeigt Zutaten und Anleitung und speichert, was dir gefällt, auf dem Handy.

![Entdecken, Rezeptliste, Rezeptansicht und Zubereitung in Hell und Dunkel](bilder/app.jpg)

## Was die App kann

- Rezepte von TheMealDB durchstöbern, nach Namen suchen oder nach Kategorie filtern
- Beim Start einen Zufallsfund als großes Foto zeigen
- Zutaten mit Bild und Menge lesen und abhaken, was schon bereitsteht
- Die Anleitung Schritt für Schritt lesen
- Zum Kochvideo und zum Originalrezept springen
- Rezepte als Favorit speichern, wieder entfernen und ohne Internet lesen
- Helles Design in Leinen und Olivgrün, dunkles in Kerzenlicht
- Gesetzt in der Schrift Fraunces

## Zum Projekt

| | |
|---|---|
| **Anlass** | Praxisprojekt in meiner Weiterbildung zum App-Entwickler am Syntax Institut |
| **Ziel** | Eine Android-App, die Daten aus dem Netz lädt und auf dem Gerät speichert |
| **Stand** | Version 3: Oberfläche in Jetpack Compose, Rezepte und Fotos von TheMealDB |
| **Nicht enthalten** | Benutzerkonten. Die Anmeldung aus Version 1 war nur eine Oberfläche ohne Funktion und ist entfallen |

## Technik

Kotlin mit Jetpack Compose und Material 3. Jeder Bildschirm hat ein ViewModel, das seinen Zustand als `StateFlow` anbietet. Retrofit mit kotlinx.serialization holt die Rezepte, Room speichert die Favoriten, Coil lädt die Bilder, Navigation Compose verbindet die Bildschirme.

```
app/src/main/java/com/example/wecook
├── data
│   ├── remote    TheMealDB-Endpunkte, Antwortmodelle, Bildadressen
│   ├── local     Room-Datenbank für Favoriten
│   ├── model     Rezept, Zutat, Kategorie, Fehlerarten
│   └── RecipeRepository.kt
└── ui
    ├── discover  Suche, Kategorien, Zufallsfund
    ├── detail    Rezeptansicht
    ├── favorites gespeicherte Rezepte
    ├── components
    └── theme
```

Die Tests unter `app/src/test` laufen ohne Gerät: ViewModels, Repository, Umwandlung der API-Antworten und das Einlesen von JSON.

## Selbst starten

1. Projekt laden: `git clone https://github.com/Michael-Weichenberger/We-Cook-.git`
2. Den Ordner in Android Studio öffnen.
3. App starten. Ein API-Schlüssel ist nicht nötig.
4. Tests: `./gradlew testDebugUnitTest`

Die Rezepte kommen über den freien Entwicklerzugang von [TheMealDB](https://www.themealdb.com/api.php) und sind auf Englisch. Für eine Veröffentlichung im Play Store verlangt TheMealDB einen eigenen Zugang.

Die Schrift [Fraunces](https://github.com/undercasetype/Fraunces) steht unter der SIL Open Font License, der Text liegt in [lizenzen/Fraunces-OFL.txt](lizenzen/Fraunces-OFL.txt).

---

Michael Weichenberger · [mw-itservices.de](https://mw-itservices.de)
