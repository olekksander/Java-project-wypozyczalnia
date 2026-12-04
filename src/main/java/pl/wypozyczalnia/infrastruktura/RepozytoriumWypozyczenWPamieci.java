package pl.wypozyczalnia.infrastruktura;

import pl.wypozyczalnia.domena.model.Wypozyczenie;
import pl.wypozyczalnia.domena.model.WypozyczenieId;
import pl.wypozyczalnia.domena.repozytorium.RepozytoriumWypozyczen;

/**
 * Przechowuje wypożyczenia w pamięci - trzecie użycie generycznego
 * RepozytoriumWPamieci, tym razem dla agregatu Wypozyczenie.
 */
public class RepozytoriumWypozyczenWPamieci
        extends RepozytoriumWPamieci<Wypozyczenie, WypozyczenieId>
        implements RepozytoriumWypozyczen {
}
