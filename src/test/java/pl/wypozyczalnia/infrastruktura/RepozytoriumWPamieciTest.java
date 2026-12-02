package pl.wypozyczalnia.infrastruktura;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.model.KategoriaSprzetu;
import pl.wypozyczalnia.domena.model.Klient;
import pl.wypozyczalnia.domena.model.KlientId;
import pl.wypozyczalnia.domena.model.Sprzet;
import pl.wypozyczalnia.domena.model.SprzetId;
import pl.wypozyczalnia.domena.repozytorium.Repozytorium;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RepozytoriumWPamieciTest {

    private final Repozytorium<Sprzet, SprzetId> sprzet = new RepozytoriumWPamieci<>();
    private final Repozytorium<Klient, KlientId> klienci = new RepozytoriumWPamieci<>();

    private final Sprzet narty = new Sprzet(new SprzetId("NAR-01"), "Atomic Redster", KategoriaSprzetu.NARTY);
    private final Sprzet rower = new Sprzet(new SprzetId("ROW-01"), "Kross Level", KategoriaSprzetu.ROWER);

    @Test
    @DisplayName("Zapisany sprzęt można odnaleźć po kodzie")
    void znajdujeZapisanySprzet() {
        sprzet.zapisz(narty);

        assertThat(sprzet.znajdz(new SprzetId("nar-01"))).contains(narty);
    }

    @Test
    @DisplayName("Wyszukanie nieistniejącej encji zwraca pusty Optional zamiast null")
    void zwracaPustyOptional() {
        assertThat(sprzet.znajdz(new SprzetId("BRAK"))).isEmpty();
    }

    @Test
    @DisplayName("To samo repozytorium generyczne obsługuje klientów")
    void obslugujeKlientow() {
        Klient klient = new Klient(new KlientId("K-001"), "Jan Kowalski", true);

        klienci.zapisz(klient);

        assertThat(klienci.znajdz(new KlientId("K-001"))).contains(klient);
    }

    @Test
    @DisplayName("Ponowny zapis encji o tym samym identyfikatorze ją zastępuje")
    void zastepujeIstniejacaEncje() {
        sprzet.zapisz(narty);
        Sprzet nowaWersja = new Sprzet(new SprzetId("NAR-01"), "Atomic Redster X9", KategoriaSprzetu.NARTY);

        sprzet.zapisz(nowaWersja);

        assertThat(sprzet.wszystkie()).hasSize(1);
        assertThat(sprzet.znajdz(new SprzetId("NAR-01")).orElseThrow().nazwa()).isEqualTo("Atomic Redster X9");
    }

    @Test
    @DisplayName("Lista wszystkich encji zachowuje kolejność dodawania")
    void zachowujeKolejnosc() {
        sprzet.zapisz(rower);
        sprzet.zapisz(narty);

        assertThat(sprzet.wszystkie()).containsExactly(rower, narty);
    }

    @Test
    @DisplayName("Lista wszystkich encji jest kopią, której nie można zmodyfikować")
    void zwracaKopieObronna() {
        sprzet.zapisz(narty);
        List<Sprzet> lista = sprzet.wszystkie();

        assertThatThrownBy(() -> lista.add(rower))
                .isInstanceOf(UnsupportedOperationException.class);
        sprzet.zapisz(rower);
        assertThat(lista).containsExactly(narty);
    }

    @Test
    @DisplayName("Nie można zapisać pustej encji")
    void odrzucaNull() {
        assertThatThrownBy(() -> sprzet.zapisz(null))
                .isInstanceOf(NullPointerException.class);
    }
}
