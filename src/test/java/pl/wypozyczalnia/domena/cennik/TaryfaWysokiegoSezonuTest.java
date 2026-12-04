package pl.wypozyczalnia.domena.cennik;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.model.Kwota;
import pl.wypozyczalnia.domena.model.Okres;
import pl.wypozyczalnia.domena.model.PozycjaWypozyczenia;
import pl.wypozyczalnia.domena.model.SprzetId;
import pl.wypozyczalnia.domena.wyjatki.NieprawidloweDaneException;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TaryfaWysokiegoSezonuTest {

    private static final PozycjaWypozyczenia NARTY =
            new PozycjaWypozyczenia(new SprzetId("NAR-01"), Kwota.zl(50), Kwota.zl(300));

    private final StrategiaCenowa taryfa = new TaryfaWysokiegoSezonu(Set.of(Month.JANUARY, Month.FEBRUARY), 20);

    @Test
    @DisplayName("Dzień w wysokim sezonie jest droższy o dopłatę")
    void doplataWSezonie() {
        assertThat(taryfa.cenaZaDzien(NARTY, LocalDate.of(2027, 1, 15))).isEqualTo(Kwota.zl(60));
    }

    @Test
    @DisplayName("Dzień poza sezonem kosztuje stawkę standardową")
    void bezDoplatyPozaSezonem() {
        assertThat(taryfa.cenaZaDzien(NARTY, LocalDate.of(2026, 12, 15))).isEqualTo(Kwota.zl(50));
    }

    @Test
    @DisplayName("Okres na przełomie sezonu łączy obie stawki")
    void okresNaPrzelomieSezonu() {
        Okres przelom = new Okres(LocalDate.of(2026, 12, 30), LocalDate.of(2027, 1, 2));

        // 2 dni grudnia po 50 zł + 2 dni stycznia po 60 zł
        assertThat(taryfa.cena(przelom, List.of(NARTY))).isEqualTo(Kwota.zl(220));
    }

    @Test
    @DisplayName("Taryfa sezonowa wymaga dodatniej dopłaty i co najmniej jednego miesiąca")
    void odrzucaNiepoprawnaKonfiguracje() {
        assertThatThrownBy(() -> new TaryfaWysokiegoSezonu(Set.of(Month.JANUARY), 0))
                .isInstanceOf(NieprawidloweDaneException.class);
        assertThatThrownBy(() -> new TaryfaWysokiegoSezonu(Set.of(), 20))
                .isInstanceOf(NieprawidloweDaneException.class);
    }
}
