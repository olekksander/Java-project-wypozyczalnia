package pl.wypozyczalnia.infrastruktura;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.model.KlientId;
import pl.wypozyczalnia.domena.model.Kwota;
import pl.wypozyczalnia.domena.model.Okres;
import pl.wypozyczalnia.domena.model.RozliczenieKaucji;
import pl.wypozyczalnia.domena.model.WypozyczenieId;
import pl.wypozyczalnia.domena.zdarzenia.PublikatorZdarzen;
import pl.wypozyczalnia.domena.zdarzenia.ZdarzenieDomenowe.RezerwacjaUtworzona;
import pl.wypozyczalnia.domena.zdarzenia.ZdarzenieDomenowe.SprzetWydany;
import pl.wypozyczalnia.domena.zdarzenia.ZdarzenieDomenowe.SprzetZwrocony;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DziennikZdarzenTest {

    private static final WypozyczenieId ID = new WypozyczenieId("W-0001");
    private static final KlientId KLIENT = new KlientId("K-001");

    @Test
    @DisplayName("Dziennik zapisuje opublikowane zdarzenia w kolejności")
    void zapisujeZdarzeniaWKolejnosci() {
        DziennikZdarzen dziennik = new DziennikZdarzen();
        PublikatorZdarzen publikator = new PublikatorZdarzen();
        publikator.zarejestruj(dziennik);

        publikator.opublikuj(new RezerwacjaUtworzona(ID, KLIENT,
                new Okres(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12))));
        publikator.opublikuj(new SprzetWydany(ID, Kwota.zl(300)));
        publikator.opublikuj(new SprzetZwrocony(ID, KLIENT,
                RozliczenieKaucji.rozlicz(Kwota.zl(300), Kwota.zl(75))));

        assertThat(dziennik.wpisy()).hasSize(3);
        assertThat(dziennik.wpisy().get(0)).contains("Rezerwacja W-0001", "K-001");
        assertThat(dziennik.wpisy().get(1)).contains("Wydano", "300.00 zł");
        assertThat(dziennik.wpisy().get(2)).contains("Zwrócono", "75.00 zł", "225.00 zł");
    }

    @Test
    @DisplayName("Lista wpisów jest kopią tylko do odczytu")
    void wpisyTylkoDoOdczytu() {
        DziennikZdarzen dziennik = new DziennikZdarzen();

        assertThatThrownBy(() -> dziennik.wpisy().add("wpis"))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
