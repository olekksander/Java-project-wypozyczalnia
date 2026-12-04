package pl.wypozyczalnia.domena.cennik;

import pl.wypozyczalnia.domena.model.Kwota;
import pl.wypozyczalnia.domena.model.PozycjaWypozyczenia;

import java.time.LocalDate;

/**
 * Każdy dzień kosztuje tyle, ile stawka dzienna utrwalona w pozycji wypożyczenia.
 */
public class TaryfaStandardowa implements StrategiaCenowa {

    @Override
    public Kwota cenaZaDzien(PozycjaWypozyczenia pozycja, LocalDate dzien) {
        return pozycja.stawkaDzienna();
    }
}
