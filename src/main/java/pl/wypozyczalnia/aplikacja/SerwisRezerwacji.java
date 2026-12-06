package pl.wypozyczalnia.aplikacja;

import pl.wypozyczalnia.domena.cennik.KalkulatorCeny;
import pl.wypozyczalnia.domena.cennik.ParametryWyceny;
import pl.wypozyczalnia.domena.cennik.Wycena;
import pl.wypozyczalnia.domena.model.FabrykaWypozyczen;
import pl.wypozyczalnia.domena.model.Klient;
import pl.wypozyczalnia.domena.model.KlientId;
import pl.wypozyczalnia.domena.model.Okres;
import pl.wypozyczalnia.domena.model.Sprzet;
import pl.wypozyczalnia.domena.model.SprzetId;
import pl.wypozyczalnia.domena.model.Wypozyczenie;
import pl.wypozyczalnia.domena.regula.KontekstRezerwacji;
import pl.wypozyczalnia.domena.regula.RegulaRezerwacji;
import pl.wypozyczalnia.domena.repozytorium.Repozytorium;
import pl.wypozyczalnia.domena.repozytorium.RepozytoriumWypozyczen;
import pl.wypozyczalnia.domena.zdarzenia.PublikatorZdarzen;
import pl.wypozyczalnia.domena.zdarzenia.ZdarzenieDomenowe.RezerwacjaUtworzona;

import java.util.List;
import java.util.Objects;

/**
 * Przypadek użycia "zarezerwuj sprzęt": sprawdza reguły, tworzy rezerwację,
 * wycenia ją, zapisuje i ogłasza zdarzenie. Sam nie zawiera reguł biznesowych -
 * tylko koordynuje obiekty domeny.
 */
public class SerwisRezerwacji {

    private final Repozytorium<Klient, KlientId> klienci;
    private final Repozytorium<Sprzet, SprzetId> sprzet;
    private final RepozytoriumWypozyczen wypozyczenia;
    private final RegulaRezerwacji reguly;
    private final FabrykaWypozyczen fabryka;
    private final KalkulatorCeny kalkulator;
    private final PublikatorZdarzen publikator;
    private final Zegar zegar;

    public SerwisRezerwacji(Repozytorium<Klient, KlientId> klienci, Repozytorium<Sprzet, SprzetId> sprzet,
                            RepozytoriumWypozyczen wypozyczenia, RegulaRezerwacji reguly,
                            FabrykaWypozyczen fabryka, KalkulatorCeny kalkulator,
                            PublikatorZdarzen publikator, Zegar zegar) {
        this.klienci = Objects.requireNonNull(klienci);
        this.sprzet = Objects.requireNonNull(sprzet);
        this.wypozyczenia = Objects.requireNonNull(wypozyczenia);
        this.reguly = Objects.requireNonNull(reguly);
        this.fabryka = Objects.requireNonNull(fabryka);
        this.kalkulator = Objects.requireNonNull(kalkulator);
        this.publikator = Objects.requireNonNull(publikator);
        this.zegar = Objects.requireNonNull(zegar);
    }

    public PotwierdzenieRezerwacji zarezerwuj(KlientId klientId, Okres okres, List<SprzetId> sprzetIds) {
        Klient klient = klienci.znajdz(klientId)
                .orElseThrow(() -> new NieZnalezionoException("Nie ma klienta " + klientId));
        List<Sprzet> wybranySprzet = sprzetIds.stream()
                .map(id -> sprzet.znajdz(id)
                        .orElseThrow(() -> new NieZnalezionoException("Nie ma sprzętu " + id)))
                .toList();

        reguly.sprawdz(new KontekstRezerwacji(klient, okres, sprzetIds, zegar.dzis()));
        Wypozyczenie rezerwacja = fabryka.utworzRezerwacje(klientId, okres, wybranySprzet);
        Wycena wycena = kalkulator.wycen(new ParametryWyceny(klient, okres, rezerwacja.pozycje()));

        wypozyczenia.zapisz(rezerwacja);
        publikator.opublikuj(new RezerwacjaUtworzona(rezerwacja.id(), klientId, okres));
        return new PotwierdzenieRezerwacji(rezerwacja.id(), wycena, rezerwacja.wymaganaKaucja());
    }
}
