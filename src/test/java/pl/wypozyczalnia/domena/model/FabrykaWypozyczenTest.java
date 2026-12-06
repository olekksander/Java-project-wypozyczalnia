package pl.wypozyczalnia.domena.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.wyjatki.NieprawidloweDaneException;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FabrykaWypozyczenTest {

    private static final KlientId KLIENT = new KlientId("K-001");
    private static final Okres OKRES = new Okres(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12));
    private static final Sprzet NARTY = new Sprzet(new SprzetId("NAR-01"), "Atomic Redster", KategoriaSprzetu.NARTY);

    @Test
    @DisplayName("Fabryka nadaje kolejne numery wypożyczeń")
    void nadajeKolejneNumery() {
        FabrykaWypozyczen fabryka = new FabrykaWypozyczen();

        assertThat(fabryka.utworzRezerwacje(KLIENT, OKRES, List.of(NARTY)).id()).isEqualTo(new WypozyczenieId("W-0001"));
        assertThat(fabryka.utworzRezerwacje(KLIENT, OKRES, List.of(NARTY)).id()).isEqualTo(new WypozyczenieId("W-0002"));
    }

    @Test
    @DisplayName("Fabryka kontynuuje numerację od podanego numeru")
    void kontynuujeNumeracje() {
        FabrykaWypozyczen fabryka = new FabrykaWypozyczen(41);

        assertThat(fabryka.utworzRezerwacje(KLIENT, OKRES, List.of(NARTY)).id()).isEqualTo(new WypozyczenieId("W-0042"));
    }

    @Test
    @DisplayName("Pozycje utrwalają stawkę i kaucję wybranego sprzętu")
    void tworzyPozycjeZeSprzetu() {
        Wypozyczenie rezerwacja = new FabrykaWypozyczen().utworzRezerwacje(KLIENT, OKRES, List.of(NARTY));

        assertThat(rezerwacja.status()).isEqualTo(StatusWypozyczenia.ZAREZERWOWANE);
        assertThat(rezerwacja.pozycje())
                .containsExactly(new PozycjaWypozyczenia(NARTY.id(), Kwota.zl(50), Kwota.zl(300)));
    }

    @Test
    @DisplayName("Odrzucona rezerwacja nie zużywa numeru")
    void odrzuconaRezerwacjaNieZuzywaNumeru() {
        FabrykaWypozyczen fabryka = new FabrykaWypozyczen();

        assertThatThrownBy(() -> fabryka.utworzRezerwacje(KLIENT, OKRES, List.of()))
                .isInstanceOf(NieprawidloweDaneException.class);
        assertThat(fabryka.utworzRezerwacje(KLIENT, OKRES, List.of(NARTY)).id()).isEqualTo(new WypozyczenieId("W-0001"));
    }
}
