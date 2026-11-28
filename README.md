# Wypożyczalnia sprzętu sportowego

Projekt zaliczeniowy z przedmiotu *Zaawansowane techniki obiektowe*.
Konsolowa aplikacja w Javie obsługująca rezerwację, wydanie i zwrot sprzętu
sportowego wraz z regułami biznesowymi (dostępność, limity, cennik z rabatami,
opłaty za spóźnienie, rozliczenie kaucji).

## Wymagania

- JDK 21 (zmienna `JAVA_HOME` lub `java` w `PATH`)
- Maven nie jest wymagany - projekt zawiera Maven Wrapper (`mvnw` / `mvnw.cmd`),
  który przy pierwszym uruchomieniu sam pobierze odpowiednią wersję Mavena.

## Budowanie

Windows:

```
mvnw.cmd clean package
```

Linux / macOS:

```
./mvnw clean package
```

## Uruchamianie testów

```
mvnw.cmd test
```

## Uruchomienie aplikacji

Po zbudowaniu:

```
java -jar target/wypozyczalnia-1.0-SNAPSHOT.jar
```

## Struktura projektu

```
src/main/java/pl/wypozyczalnia
├── domena          model domeny, reguły biznesowe, interfejsy repozytoriów
├── aplikacja       serwisy realizujące przypadki użycia
├── infrastruktura  implementacje repozytoriów
└── ui              interfejs konsolowy
```
