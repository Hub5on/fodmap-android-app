# FODMAP Android

Polskojęzyczny przewodnik low FODMAP z katalogiem offline i skanerem kodów kreskowych.

## Funkcje
- 61 wpisów w katalogu składników (offline), wyszukiwarka nazw PL/EN i numerów E, filtry grup i ryzyka; jedna wspólna baza reguł z analizą składu. Źródła: [Monash — dodatki](https://www.monashfodmap.com/blog/food-additives-and-fodmaps/), [etykiety](https://www.monashfodmap.com/blog/update-label-reading/), [słodziki](https://www.monashfodmap.com/blog/sweeteners-and-low-fodmap-diet/). Wpisy niskiego ryzyka nie gwarantują bezpieczeństwa całego produktu.
- 181 pozycji katalogu, wyszukiwanie, kategorie, filtry, ilustracje i opisy.
- Skanowanie EAN/UPC kamerą w pionie (ZXing) i ręczne wpisywanie kodu.
- Open Food Facts API v2: nazwa, marka, zdjęcie i skład produktu. Zapasowo USDA FoodData Central (dokładne dopasowanie GTIN, domyślny DEMO_KEY z ograniczonym limitem; własny bezpłatny klucz można wpisać w aplikacji).
- Ręczna analiza pełnego składu z etykiety bez internetu.
- Regułowa analiza składników PL/EN oraz znormalizowanych tagów OFF; wyjaśnienia i cztery stany: niskie ryzyko, ostrożnie, wysokie ryzyko, brak pewności.
- Lokalna historia 50 ostatnich produktów, tryb jasny/ciemny według systemu.
- Testy jednostkowe i automatyczna kompilacja APK.

## Instalacja
W zakładce [Actions](https://github.com/Hub5on/fodmap-android-app/actions) wybierz ukończone wykonanie **Android APK**, pobierz artefakt **FODMAP-debug-APK**, rozpakuj ZIP i zainstaluj app-debug.apk. Jest to kompilacja debug, nie wydanie produkcyjne.

Lokalnie: Android Studio z JDK 17, SDK 35 i Gradle 8.9. Otwórz katalog projektu i uruchom synchronizację. Alternatywnie, z zainstalowanym Gradle 8.9: `gradle testDebugUnitTest assembleDebug`. Minimalny Android 7.0 (API 24). Projekt nie zawiera jeszcze binarnego Gradle Wrappera.

## Dane i ograniczenia
- Katalog: własna, orientacyjna lista edukacyjna na podstawie [publicznych informacji Monash University](https://www.monashfodmap.com/about-fodmap-and-ibs/high-and-low-fodmap-foods/) oraz [ACG](https://gi.org/guidelines/low-fodmap-diet/), [MedlinePlus](https://medlineplus.gov/ency/patientinstructions/000984.htm) i [wskazówek dotyczących etykiet](https://www.monashfodmap.com/blog/update-label-reading/). Nie jest to baza laboratoryjna ani kopia płatnej aplikacji. Brak zweryfikowanych limitów gramowych; ocena zależy od porcji, odmiany i przetworzenia.
- USDA: [FoodData Central API](https://fdc.nal.usda.gov/api-guide/), wyszukiwanie tylko dokładnego GTIN; nie jest to baza laboratoryjna FODMAP.
- Skaner: [Open Food Facts](https://world.openfoodfacts.org/), dane ODbL, zdjęcia CC BY-SA; karta produktu zawiera link do źródła. Niekompletne i błędne wpisy są możliwe. Porównaj skład z etykietą.
- Wynik skanera NIE jest certyfikacją ani pomiarem FODMAP. Czerwony oznacza wykryte ryzyko, nie bezwzględny zakaz. Brak wykrytej reguły oznacza brak pewności, nie automatyczną zgodność.
- Reguły: `FodmapRules.java`, katalog: `app/src/main/assets/foods.json`. Nie zastępują diety zaleconej przez specjalistę ani diagnostyki alergii. [Dlaczego lista składników nie wystarcza](https://www.monashfodmap.com/blog/update-faq-why-doesnt-monash-fodmap-app-have-barcode-scanner/). Dieta ograniczająca jest etapem czasowym, po którym następuje reintrodukcja.
- Aplikacja nie ma konta ani telemetrii. Kod produktu jest wysyłany do Open Food Facts; zdjęcia pobierane są z ich serwera. Historia jest lokalna. Jeżeli włączono USDA, kod jest wysyłany również do USDA, gdy OFF nie ma produktu lub składu. Klucz USDA jest przechowywany lokalnie. Dane USDA mogą mieć ograniczone pokrycie produktów polskich.
