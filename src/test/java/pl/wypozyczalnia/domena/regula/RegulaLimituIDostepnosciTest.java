package pl.wypozyczalnia.domena.regula;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.model.KategoriaSprzetu;
import pl.wypozyczalnia.domena.model.Klient;
import pl.wypozyczalnia.domena.model.KlientId;
import pl.wypozyczalnia.domena.model.Okres;
import pl.wypozyczalnia.domena.model.PozycjaWypozyczenia;
import pl.wypozyczalnia.domena.model.Sprzet;
import pl.wypozyczalnia.domena.model.SprzetId;
import pl.wypozyczalnia.domena.model.Wypozyczenie;
import pl.wypozyczalnia.domena.model.WypozyczenieId;
import pl.wypozyczalnia.domena.repozytorium.RepozytoriumWypozyczen;
import pl.wypozyczalnia.domena.wyjatki.LimitWypozyczenException;
import pl.wypozyczalnia.domena.wyjatki.SprzetNiedostepnyException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegulaLimituIDostepnosciTest {

    private static final LocalDate DZIS = LocalDate.of(2026, 12, 1);
    private static final Klient KLIENT = new Klient(new KlientId("K-001"), "Jan Kowalski", false);
    private static final Sprzet NARTY = new Sprzet(new SprzetId("NAR-01"), "Atomic Redster", KategoriaSprzetu.NARTY);

    /** Prosta atrapa repozytorium - testy domeny nie zależą od warstwy infrastruktury. */
    private final List<Wypozyczenie> zapisane = new ArrayList<>();
    private final RepozytoriumWypozyczen repozytorium = new RepozytoriumWypozyczen() {
        public void zapisz(Wypozyczenie w) { zapisane.add(w); }
        public Optional<Wypozyczenie> znajdz(WypozyczenieId id) { return Optional.empty(); }
        public List<Wypozyczenie> wszystkie() { return List.copyOf(zapisane); }
    };

    private static Okres grudnia(int od, int doDnia) {
        return new Okres(LocalDate.of(2026, 12, od), LocalDate.of(2026, 12, doDnia));
    }

    private void istniejacaRezerwacja(int numer, Sprzet sprzet, Okres okres) {
        repozytorium.zapisz(Wypozyczenie.zarezerwuj(new WypozyczenieId("W-" + numer), KLIENT.id(), okres,
                List.of(PozycjaWypozyczenia.z(sprzet))));
    }

    private static KontekstRezerwacji wniosek(Okres okres, SprzetId... sprzet) {
        return new KontekstRezerwacji(KLIENT, okres, List.of(sprzet), DZIS);
    }

    @Test
    @DisplayName("Klient z dwoma trwającymi wypożyczeniami może zarezerwować trzecie")
    void dozwalaPonizejLimitu() {
        istniejacaRezerwacja(1, NARTY, grudnia(2, 3));
        istniejacaRezerwacja(2, NARTY, grudnia(5, 6));

        assertThatCode(() -> new RegulaLimituWypozyczen(repozytorium).sprawdz(wniosek(grudnia(8, 9), NARTY.id())))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Klient z trzema trwającymi wypożyczeniami nie może zarezerwować czwartego")
    void blokujePrzekroczenieLimitu() {
        istniejacaRezerwacja(1, NARTY, grudnia(2, 3));
        istniejacaRezerwacja(2, NARTY, grudnia(5, 6));
        istniejacaRezerwacja(3, NARTY, grudnia(8, 9));

        assertThatThrownBy(() -> new RegulaLimituWypozyczen(repozytorium).sprawdz(wniosek(grudnia(11, 12), NARTY.id())))
                .isInstanceOf(LimitWypozyczenException.class);
    }

    @Test
    @DisplayName("Wolny sprzęt można zarezerwować")
    void dozwalaWolnySprzet() {
        istniejacaRezerwacja(1, NARTY, grudnia(10, 12));

        assertThatCode(() -> new RegulaDostepnosciSprzetu(repozytorium).sprawdz(wniosek(grudnia(13, 15), NARTY.id())))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Sprzętu zajętego w nakładającym się okresie nie można zarezerwować")
    void blokujeZajetySprzet() {
        istniejacaRezerwacja(1, NARTY, grudnia(10, 12));

        assertThatThrownBy(() -> new RegulaDostepnosciSprzetu(repozytorium)
                .sprawdz(wniosek(grudnia(11, 13), new SprzetId("KAS-01"), NARTY.id())))
                .isInstanceOf(SprzetNiedostepnyException.class)
                .hasMessageContaining("NAR-01");
    }
}
