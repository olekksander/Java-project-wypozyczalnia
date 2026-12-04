package pl.wypozyczalnia.domena.regula;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.model.Klient;
import pl.wypozyczalnia.domena.model.KlientId;
import pl.wypozyczalnia.domena.model.Kwota;
import pl.wypozyczalnia.domena.model.Okres;
import pl.wypozyczalnia.domena.model.SprzetId;
import pl.wypozyczalnia.domena.wyjatki.KlientZablokowanyException;
import pl.wypozyczalnia.domena.wyjatki.NieprawidlowyOkresException;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegulaTerminuIBlokadyTest {

    private static final LocalDate DZIS = LocalDate.of(2026, 12, 10);

    private static KontekstRezerwacji wniosek(Klient klient, LocalDate od) {
        return new KontekstRezerwacji(klient, new Okres(od, od.plusDays(2)), List.of(new SprzetId("NAR-01")), DZIS);
    }

    private static Klient klient() {
        return new Klient(new KlientId("K-001"), "Jan Kowalski", false);
    }

    @Test
    @DisplayName("Rezerwacja od dzisiaj jest dozwolona")
    void dozwalaRezerwacjeOdDzisiaj() {
        assertThatCode(() -> new RegulaTerminu().sprawdz(wniosek(klient(), DZIS)))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Rezerwacja wstecz jest zablokowana")
    void blokujeRezerwacjeWstecz() {
        assertThatThrownBy(() -> new RegulaTerminu().sprawdz(wniosek(klient(), DZIS.minusDays(1))))
                .isInstanceOf(NieprawidlowyOkresException.class)
                .hasMessageContaining("wstecz");
    }

    @Test
    @DisplayName("Klient bez zaległości może rezerwować")
    void dozwalaKlientowiBezZaleglosci() {
        assertThatCode(() -> new RegulaBlokadyKlienta().sprawdz(wniosek(klient(), DZIS)))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Klient z zaległością nie może rezerwować")
    void blokujeKlientaZZaleglascia() {
        Klient dluznik = klient();
        dluznik.naliczZaleglosc(Kwota.zl(25));

        assertThatThrownBy(() -> new RegulaBlokadyKlienta().sprawdz(wniosek(dluznik, DZIS)))
                .isInstanceOf(KlientZablokowanyException.class)
                .hasMessageContaining("25.00 zł");
    }

    @Test
    @DisplayName("Łańcuch zatrzymuje się na pierwszej naruszonej regule")
    void lancuchPrzerywaNaPierwszymNaruszeniu() {
        Klient dluznik = klient();
        dluznik.naliczZaleglosc(Kwota.zl(25));
        RegulaRezerwacji lancuch = RegulaRezerwacji.lancuch(new RegulaTerminu(), new RegulaBlokadyKlienta());

        assertThatThrownBy(() -> lancuch.sprawdz(wniosek(dluznik, DZIS.minusDays(1))))
                .isInstanceOf(NieprawidlowyOkresException.class);
        assertThatThrownBy(() -> lancuch.sprawdz(wniosek(dluznik, DZIS)))
                .isInstanceOf(KlientZablokowanyException.class);
    }
}
