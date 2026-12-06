package pl.wypozyczalnia.aplikacja;

import pl.wypozyczalnia.domena.model.Klient;
import pl.wypozyczalnia.domena.model.KlientId;
import pl.wypozyczalnia.domena.model.Kwota;
import pl.wypozyczalnia.domena.model.RozliczenieKaucji;
import pl.wypozyczalnia.domena.model.Wypozyczenie;
import pl.wypozyczalnia.domena.model.WypozyczenieId;
import pl.wypozyczalnia.domena.repozytorium.Repozytorium;
import pl.wypozyczalnia.domena.repozytorium.RepozytoriumWypozyczen;
import pl.wypozyczalnia.domena.zdarzenia.PublikatorZdarzen;
import pl.wypozyczalnia.domena.zdarzenia.ZdarzenieDomenowe.SprzetWydany;
import pl.wypozyczalnia.domena.zdarzenia.ZdarzenieDomenowe.SprzetZwrocony;

import java.util.Objects;

/**
 * Przypadki użycia "wydaj sprzęt" i "przyjmij zwrot". Przy zwrocie niedopłata,
 * której nie pokryła kaucja, staje się zaległością klienta (R10), co blokuje
 * jego kolejne rezerwacje (R4).
 */
public class SerwisWydanIZwrotow {

    private final RepozytoriumWypozyczen wypozyczenia;
    private final Repozytorium<Klient, KlientId> klienci;
    private final PublikatorZdarzen publikator;
    private final Zegar zegar;

    public SerwisWydanIZwrotow(RepozytoriumWypozyczen wypozyczenia, Repozytorium<Klient, KlientId> klienci,
                               PublikatorZdarzen publikator, Zegar zegar) {
        this.wypozyczenia = Objects.requireNonNull(wypozyczenia);
        this.klienci = Objects.requireNonNull(klienci);
        this.publikator = Objects.requireNonNull(publikator);
        this.zegar = Objects.requireNonNull(zegar);
    }

    public void wydaj(WypozyczenieId numer, Kwota pobranaKaucja) {
        Wypozyczenie wypozyczenie = znajdzWypozyczenie(numer);
        wypozyczenie.wydaj(pobranaKaucja, zegar.dzis());
        wypozyczenia.zapisz(wypozyczenie);
        publikator.opublikuj(new SprzetWydany(numer, pobranaKaucja));
    }

    public RozliczenieKaucji przyjmijZwrot(WypozyczenieId numer) {
        Wypozyczenie wypozyczenie = znajdzWypozyczenie(numer);
        RozliczenieKaucji rozliczenie = wypozyczenie.zwroc(zegar.dzis());
        if (rozliczenie.jestNiedoplata()) {
            Klient klient = klienci.znajdz(wypozyczenie.klientId())
                    .orElseThrow(() -> new NieZnalezionoException("Nie ma klienta " + wypozyczenie.klientId()));
            klient.naliczZaleglosc(rozliczenie.niedoplata());
            klienci.zapisz(klient);
        }
        wypozyczenia.zapisz(wypozyczenie);
        publikator.opublikuj(new SprzetZwrocony(numer, wypozyczenie.klientId(), rozliczenie));
        return rozliczenie;
    }

    private Wypozyczenie znajdzWypozyczenie(WypozyczenieId numer) {
        return wypozyczenia.znajdz(numer)
                .orElseThrow(() -> new NieZnalezionoException("Nie ma wypożyczenia " + numer));
    }
}
