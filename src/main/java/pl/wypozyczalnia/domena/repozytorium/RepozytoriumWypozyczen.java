package pl.wypozyczalnia.domena.repozytorium;

import pl.wypozyczalnia.domena.model.KlientId;
import pl.wypozyczalnia.domena.model.Okres;
import pl.wypozyczalnia.domena.model.SprzetId;
import pl.wypozyczalnia.domena.model.StatusWypozyczenia;
import pl.wypozyczalnia.domena.model.Wypozyczenie;
import pl.wypozyczalnia.domena.model.WypozyczenieId;

/**
 * Repozytorium wypożyczeń z zapytaniami potrzebnymi regułom rezerwacji.
 */
public interface RepozytoriumWypozyczen extends Repozytorium<Wypozyczenie, WypozyczenieId> {

    default boolean czySprzetZajety(SprzetId sprzetId, Okres okres) {
        return wszystkie().stream().anyMatch(w -> w.zajmuje(sprzetId, okres));
    }

    /**
     * Liczba wypożyczeń klienta, które nie zostały jeszcze zakończone
     * (zarezerwowane lub aktywne).
     */
    default long liczbaTrwajacychWypozyczen(KlientId klientId) {
        return wszystkie().stream()
                .filter(w -> w.klientId().equals(klientId))
                .filter(w -> w.status() != StatusWypozyczenia.ZWROCONE)
                .count();
    }
}
