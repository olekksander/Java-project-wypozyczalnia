package pl.wypozyczalnia.aplikacja;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.model.KategoriaSprzetu;
import pl.wypozyczalnia.domena.model.Klient;
import pl.wypozyczalnia.domena.model.KlientId;
import pl.wypozyczalnia.domena.model.Kwota;
import pl.wypozyczalnia.domena.model.Okres;
import pl.wypozyczalnia.domena.model.PozycjaWypozyczenia;
import pl.wypozyczalnia.domena.model.RozliczenieKaucji;
import pl.wypozyczalnia.domena.model.Sprzet;
import pl.wypozyczalnia.domena.model.SprzetId;
import pl.wypozyczalnia.domena.model.StatusWypozyczenia;
import pl.wypozyczalnia.domena.model.Wypozyczenie;
import pl.wypozyczalnia.domena.model.WypozyczenieId;
import pl.wypozyczalnia.domena.wyjatki.NiewystarczajacaKaucjaException;
import pl.wypozyczalnia.domena.zdarzenia.PublikatorZdarzen;
import pl.wypozyczalnia.domena.zdarzenia.ZdarzenieDomenowe;
import pl.wypozyczalnia.domena.zdarzenia.ZdarzenieDomenowe.SprzetWydany;
import pl.wypozyczalnia.domena.zdarzenia.ZdarzenieDomenowe.SprzetZwrocony;
import pl.wypozyczalnia.infrastruktura.RepozytoriumWPamieci;
import pl.wypozyczalnia.infrastruktura.RepozytoriumWypozyczenWPamieci;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SerwisWydanIZwrotowTest {

    private static final KlientId KLIENT = new KlientId("K-001");
    private static final WypozyczenieId NUMER = new WypozyczenieId("W-0001");
    private static final Sprzet KASK = new Sprzet(new SprzetId("KAS-01"), "Kask Uvex", KategoriaSprzetu.KASK);

    private final RepozytoriumWypozyczenWPamieci wypozyczenia = new RepozytoriumWypozyczenWPamieci();
    private final RepozytoriumWPamieci<Klient, KlientId> klienci = new RepozytoriumWPamieci<>();
    private final List<ZdarzenieDomenowe> zdarzenia = new ArrayList<>();
    private LocalDate dzis = LocalDate.of(2026, 12, 10);
    private final SerwisWydanIZwrotow serwis;

    SerwisWydanIZwrotowTest() {
        klienci.zapisz(new Klient(KLIENT, "Jan Kowalski", false));
        wypozyczenia.zapisz(Wypozyczenie.zarezerwuj(NUMER, KLIENT,
                new Okres(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12)),
                List.of(PozycjaWypozyczenia.z(KASK))));
        PublikatorZdarzen publikator = new PublikatorZdarzen();
        publikator.zarejestruj(zdarzenia::add);
        serwis = new SerwisWydanIZwrotow(wypozyczenia, klienci, publikator, () -> dzis);
    }

    @Test
    @DisplayName("Wydanie z pełną kaucją aktywuje wypożyczenie i ogłasza zdarzenie")
    void wydanieAktywujeWypozyczenie() {
        serwis.wydaj(NUMER, Kwota.zl(50));

        assertThat(wypozyczenia.znajdz(NUMER).orElseThrow().status()).isEqualTo(StatusWypozyczenia.AKTYWNE);
        assertThat(zdarzenia).containsExactly(new SprzetWydany(NUMER, Kwota.zl(50)));
    }

    @Test
    @DisplayName("Wydanie z niepełną kaucją jest odrzucone bez zdarzenia")
    void wydanieZNiepelnaKaucja() {
        assertThatThrownBy(() -> serwis.wydaj(NUMER, Kwota.zl(20)))
                .isInstanceOf(NiewystarczajacaKaucjaException.class);
        assertThat(zdarzenia).isEmpty();
    }

    @Test
    @DisplayName("Zwrot w terminie oddaje całą kaucję i nie tworzy zaległości")
    void zwrotWTerminie() {
        serwis.wydaj(NUMER, Kwota.zl(50));
        dzis = LocalDate.of(2026, 12, 12);

        RozliczenieKaucji rozliczenie = serwis.przyjmijZwrot(NUMER);

        assertThat(rozliczenie.doZwrotu()).isEqualTo(Kwota.zl(50));
        assertThat(klienci.znajdz(KLIENT).orElseThrow().jestZablokowany()).isFalse();
        assertThat(zdarzenia).last().isInstanceOf(SprzetZwrocony.class);
    }

    @Test
    @DisplayName("Niedopłata ponad kaucję staje się zaległością klienta")
    void niedoplataStajeSieZalegloscia() {
        serwis.wydaj(NUMER, Kwota.zl(50));
        dzis = LocalDate.of(2026, 12, 16); // 4 dni spóźnienia x 15 zł = 60 zł, kaucja 50 zł

        RozliczenieKaucji rozliczenie = serwis.przyjmijZwrot(NUMER);

        assertThat(rozliczenie.niedoplata()).isEqualTo(Kwota.zl(10));
        Klient klient = klienci.znajdz(KLIENT).orElseThrow();
        assertThat(klient.zaleglosc()).isEqualTo(Kwota.zl(10));
        assertThat(klient.jestZablokowany()).isTrue();
    }

    @Test
    @DisplayName("Operacja na nieistniejącym wypożyczeniu kończy się czytelnym błędem")
    void nieznaneWypozyczenie() {
        assertThatThrownBy(() -> serwis.przyjmijZwrot(new WypozyczenieId("W-9999")))
                .isInstanceOf(NieZnalezionoException.class)
                .hasMessageContaining("W-9999");
    }
}
