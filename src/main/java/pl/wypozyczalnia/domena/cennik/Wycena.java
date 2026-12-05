package pl.wypozyczalnia.domena.cennik;

import pl.wypozyczalnia.domena.model.Kwota;

/**
 * Wynik wyceny: cena według taryfy, przyznany rabat i kwota do zapłaty.
 */
public record Wycena(Kwota cenaPodstawowa, int rabatProcent, Kwota doZaplaty) {
}
