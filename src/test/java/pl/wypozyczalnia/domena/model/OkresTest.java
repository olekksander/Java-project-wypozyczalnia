package pl.wypozyczalnia.domena.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.wyjatki.NieprawidlowyOkresException;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OkresTest {

    private static LocalDate grudnia(int dzien) {
        return LocalDate.of(2026, 12, dzien);
    }

    private static Okres okres(int od, int doDnia) {
        return new Okres(grudnia(od), grudnia(doDnia));
    }

    @Test
    @DisplayName("Liczba dni obejmuje dzień początku i końca")
    void liczyDniWlacznie() {
        assertThat(okres(10, 12).liczbaDni()).isEqualTo(3);
        assertThat(okres(10, 10).liczbaDni()).isEqualTo(1);
    }

    @Test
    @DisplayName("Okres może trwać maksymalnie 14 dni")
    void akceptujeMaksymalnaDlugosc() {
        assertThat(okres(1, 14).liczbaDni()).isEqualTo(Okres.MAKSYMALNA_LICZBA_DNI);
    }

    @Test
    @DisplayName("Okres dłuższy niż 14 dni jest odrzucany")
    void odrzucaZbytDlugiOkres() {
        assertThatThrownBy(() -> okres(1, 15))
                .isInstanceOf(NieprawidlowyOkresException.class)
                .hasMessageContaining("14");
    }

    @Test
    @DisplayName("Koniec okresu nie może być przed początkiem")
    void odrzucaOdwroconeDaty() {
        assertThatThrownBy(() -> okres(12, 10))
                .isInstanceOf(NieprawidlowyOkresException.class);
    }

    @Test
    @DisplayName("Okres wymaga obu dat")
    void odrzucaBrakDaty() {
        assertThatThrownBy(() -> new Okres(null, grudnia(10)))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Okres(grudnia(10), null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Okresy mające wspólne dni nakładają się")
    void wykrywaNakladanie() {
        Okres rezerwacja = okres(10, 12);

        assertThat(rezerwacja.nakladaSieNa(okres(11, 13))).isTrue();
        assertThat(rezerwacja.nakladaSieNa(okres(8, 10))).isTrue();
        assertThat(rezerwacja.nakladaSieNa(okres(12, 15))).isTrue();
        assertThat(rezerwacja.nakladaSieNa(okres(9, 14))).isTrue();
        assertThat(rezerwacja.nakladaSieNa(okres(11, 11))).isTrue();
    }

    @Test
    @DisplayName("Okresy bez wspólnych dni nie nakładają się")
    void rozlaczneOkresyNieNakladajaSie() {
        Okres rezerwacja = okres(10, 12);

        assertThat(rezerwacja.nakladaSieNa(okres(13, 15))).isFalse();
        assertThat(rezerwacja.nakladaSieNa(okres(5, 9))).isFalse();
    }

    @Test
    @DisplayName("Sprawdza, czy okres zaczyna się przed podaną datą")
    void sprawdzaPoczatekWzgledemDaty() {
        Okres rezerwacja = okres(10, 12);

        assertThat(rezerwacja.zaczynaSiePrzed(grudnia(11))).isTrue();
        assertThat(rezerwacja.zaczynaSiePrzed(grudnia(10))).isFalse();
        assertThat(rezerwacja.zaczynaSiePrzed(grudnia(9))).isFalse();
    }

    @Test
    @DisplayName("Opóźnienie liczy dni po ostatnim dniu okresu")
    void liczyDniOpoznienia() {
        Okres rezerwacja = okres(10, 12);

        assertThat(rezerwacja.dniOpoznienia(grudnia(11))).isZero();
        assertThat(rezerwacja.dniOpoznienia(grudnia(12))).isZero();
        assertThat(rezerwacja.dniOpoznienia(grudnia(15))).isEqualTo(3);
    }

    @Test
    @DisplayName("Okresy o tych samych datach są równe")
    void rownosc() {
        assertThat(okres(10, 12)).isEqualTo(okres(10, 12));
    }
}
