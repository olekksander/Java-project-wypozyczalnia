package pl.wypozyczalnia.domena.cennik;

import pl.wypozyczalnia.domena.model.Kwota;
import pl.wypozyczalnia.domena.model.Okres;
import pl.wypozyczalnia.domena.model.PozycjaWypozyczenia;

import java.time.LocalDate;
import java.util.List;

/**
 * Taryfa określająca cenę jednego dnia wypożyczenia egzemplarza (wzorzec Strategia).
 * Wypożyczalnia może zmieniać taryfę (np. na sezonową) bez zmiany reszty systemu.
 */
public interface StrategiaCenowa {

    Kwota cenaZaDzien(PozycjaWypozyczenia pozycja, LocalDate dzien);

    /**
     * R5: cena podstawowa to suma cen wszystkich pozycji za każdy dzień okresu.
     */
    default Kwota cena(Okres okres, List<PozycjaWypozyczenia> pozycje) {
        return pozycje.stream()
                .flatMap(pozycja -> okres.dni().map(dzien -> cenaZaDzien(pozycja, dzien)))
                .reduce(Kwota.ZERO, Kwota::dodaj);
    }
}
