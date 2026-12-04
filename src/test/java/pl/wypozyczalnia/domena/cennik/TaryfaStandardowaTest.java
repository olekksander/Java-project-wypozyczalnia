package pl.wypozyczalnia.domena.cennik;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.model.Kwota;
import pl.wypozyczalnia.domena.model.Okres;
import pl.wypozyczalnia.domena.model.PozycjaWypozyczenia;
import pl.wypozyczalnia.domena.model.SprzetId;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TaryfaStandardowaTest {

    private static final PozycjaWypozyczenia NARTY =
            new PozycjaWypozyczenia(new SprzetId("NAR-01"), Kwota.zl(50), Kwota.zl(300));
    private static final PozycjaWypozyczenia KASK =
            new PozycjaWypozyczenia(new SprzetId("KAS-01"), Kwota.zl(10), Kwota.zl(50));

    private final StrategiaCenowa taryfa = new TaryfaStandardowa();

    private static Okres grudnia(int od, int doDnia) {
        return new Okres(LocalDate.of(2026, 12, od), LocalDate.of(2026, 12, doDnia));
    }

    @Test
    @DisplayName("Cena to stawka dzienna razy liczba dni")
    void cenaToStawkaRazyDni() {
        assertThat(taryfa.cena(grudnia(10, 12), List.of(NARTY))).isEqualTo(Kwota.zl(150));
    }

    @Test
    @DisplayName("Wypożyczenie na jeden dzień kosztuje jedną stawkę")
    void jedenDzien() {
        assertThat(taryfa.cena(grudnia(10, 10), List.of(NARTY))).isEqualTo(Kwota.zl(50));
    }

    @Test
    @DisplayName("Cena kilku egzemplarzy to suma ich cen")
    void sumujePozycje() {
        assertThat(taryfa.cena(grudnia(10, 12), List.of(NARTY, KASK))).isEqualTo(Kwota.zl(180));
    }

    @Test
    @DisplayName("Kolejne dni okresu obejmują pierwszy i ostatni dzień")
    void dniOkresu() {
        assertThat(grudnia(30, 31).dni())
                .containsExactly(LocalDate.of(2026, 12, 30), LocalDate.of(2026, 12, 31));
    }
}
