package pl.wypozyczalnia.domena.cennik;

import pl.wypozyczalnia.domena.model.Klient;
import pl.wypozyczalnia.domena.model.Okres;
import pl.wypozyczalnia.domena.model.PozycjaWypozyczenia;

import java.util.List;
import java.util.Objects;

/**
 * Dane potrzebne do wyceny wypożyczenia: kto, na jak długo i jaki sprzęt.
 */
public record ParametryWyceny(Klient klient, Okres okres, List<PozycjaWypozyczenia> pozycje) {

    public ParametryWyceny {
        Objects.requireNonNull(klient, "Wycena wymaga klienta");
        Objects.requireNonNull(okres, "Wycena wymaga okresu");
        pozycje = List.copyOf(pozycje);
    }
}
