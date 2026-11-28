package pl.wypozyczalnia.domena.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.wyjatki.NieprawidlowaKwotaException;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KwotaTest {

    @Test
    @DisplayName("Kwota jest zaokrąglana do groszy")
    void zaokraglaDoGroszy() {
        assertThat(Kwota.zl("10.005").wartosc()).isEqualByComparingTo("10.01");
        assertThat(Kwota.zl("10.004").wartosc()).isEqualByComparingTo("10.00");
    }

    @Test
    @DisplayName("Kwoty o tej samej wartości są równe niezależnie od zapisu")
    void rownoscNiezaleznaOdSkali() {
        assertThat(Kwota.zl("50")).isEqualTo(Kwota.zl("50.00"));
        assertThat(Kwota.zl(50)).isEqualTo(Kwota.zl("50.0"));
    }

    @Test
    @DisplayName("Nie można utworzyć ujemnej kwoty")
    void odrzucaUjemnaKwote() {
        assertThatThrownBy(() -> Kwota.zl("-0.01"))
                .isInstanceOf(NieprawidlowaKwotaException.class);
    }

    @Test
    @DisplayName("Niepoprawny tekst kwoty kończy się wyjątkiem domenowym")
    void odrzucaNiepoprawnyFormat() {
        assertThatThrownBy(() -> Kwota.zl("abc"))
                .isInstanceOf(NieprawidlowaKwotaException.class);
    }

    @Test
    @DisplayName("Nie można utworzyć kwoty bez wartości")
    void odrzucaNull() {
        assertThatThrownBy(() -> new Kwota((BigDecimal) null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Dodawanie i odejmowanie kwot")
    void dodajeIOdejmuje() {
        Kwota sto = Kwota.zl(100);

        assertThat(sto.dodaj(Kwota.zl("25.50"))).isEqualTo(Kwota.zl("125.50"));
        assertThat(sto.odejmij(Kwota.zl("25.50"))).isEqualTo(Kwota.zl("74.50"));
        assertThat(sto.odejmij(sto).jestZerem()).isTrue();
    }

    @Test
    @DisplayName("Odejmowanie dające wynik ujemny jest zablokowane")
    void blokujeUjemnyWynikOdejmowania() {
        assertThatThrownBy(() -> Kwota.zl(10).odejmij(Kwota.zl(11)))
                .isInstanceOf(NieprawidlowaKwotaException.class);
    }

    @Test
    @DisplayName("Mnożenie przez liczbę dni")
    void mnozy() {
        assertThat(Kwota.zl("49.99").pomnoz(3)).isEqualTo(Kwota.zl("149.97"));
        assertThat(Kwota.zl(50).pomnoz(0)).isEqualTo(Kwota.ZERO);
    }

    @Test
    @DisplayName("Mnożenie przez ujemną liczbę jest zablokowane")
    void blokujeUjemnyMnoznik() {
        assertThatThrownBy(() -> Kwota.zl(50).pomnoz(-1))
                .isInstanceOf(NieprawidlowaKwotaException.class);
    }

    @Test
    @DisplayName("Procent kwoty jest zaokrąglany do groszy")
    void liczyProcent() {
        assertThat(Kwota.zl(200).procent(15)).isEqualTo(Kwota.zl(30));
        assertThat(Kwota.zl("33.33").procent(10)).isEqualTo(Kwota.zl("3.33"));
        assertThat(Kwota.zl(50).procent(150)).isEqualTo(Kwota.zl(75));
    }

    @Test
    @DisplayName("Ujemny procent jest zablokowany")
    void blokujeUjemnyProcent() {
        assertThatThrownBy(() -> Kwota.zl(50).procent(-5))
                .isInstanceOf(NieprawidlowaKwotaException.class);
    }

    @Test
    @DisplayName("Porównywanie kwot")
    void porownuje() {
        assertThat(Kwota.zl(51).jestWiekszaNiz(Kwota.zl(50))).isTrue();
        assertThat(Kwota.zl(50).jestWiekszaNiz(Kwota.zl(50))).isFalse();
    }

    @Test
    @DisplayName("Kwota wyświetla się w złotych")
    void wyswietlaSieWZlotych() {
        assertThat(Kwota.zl(50)).hasToString("50.00 zł");
    }
}
