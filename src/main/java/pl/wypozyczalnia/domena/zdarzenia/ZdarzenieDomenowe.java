package pl.wypozyczalnia.domena.zdarzenia;

import pl.wypozyczalnia.domena.model.KlientId;
import pl.wypozyczalnia.domena.model.Kwota;
import pl.wypozyczalnia.domena.model.Okres;
import pl.wypozyczalnia.domena.model.RozliczenieKaucji;
import pl.wypozyczalnia.domena.model.WypozyczenieId;

/**
 * Istotny fakt, który wydarzył się w domenie. Zamknięta hierarchia pozwala
 * obserwatorom obsłużyć wszystkie rodzaje zdarzeń wyczerpującym switchem.
 */
public sealed interface ZdarzenieDomenowe {

    WypozyczenieId wypozyczenieId();

    record RezerwacjaUtworzona(WypozyczenieId wypozyczenieId, KlientId klientId, Okres okres)
            implements ZdarzenieDomenowe {
    }

    record SprzetWydany(WypozyczenieId wypozyczenieId, Kwota pobranaKaucja)
            implements ZdarzenieDomenowe {
    }

    record SprzetZwrocony(WypozyczenieId wypozyczenieId, KlientId klientId, RozliczenieKaucji rozliczenie)
            implements ZdarzenieDomenowe {
    }
}
