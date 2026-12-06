package pl.wypozyczalnia.aplikacja;

import pl.wypozyczalnia.domena.cennik.Wycena;
import pl.wypozyczalnia.domena.model.Kwota;
import pl.wypozyczalnia.domena.model.WypozyczenieId;

/**
 * Wynik udanej rezerwacji przekazywany do interfejsu użytkownika.
 */
public record PotwierdzenieRezerwacji(WypozyczenieId numer, Wycena wycena, Kwota wymaganaKaucja) {
}
