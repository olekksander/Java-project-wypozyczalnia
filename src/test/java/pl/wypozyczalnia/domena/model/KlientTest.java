package pl.wypozyczalnia.domena.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.wyjatki.NieprawidloweDaneException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KlientTest {

    private static Klient nowyKlient() {
        return new Klient(new KlientId("K-001"), "Jan Kowalski", false);
    }

    @Test
    @DisplayName("Nowy klient nie ma zaległości i nie jest zablokowany")
    void nowyKlientNieJestZablokowany() {
        Klient klient = nowyKlient();

        assertThat(klient.zaleglosc()).isEqualTo(Kwota.ZERO);
        assertThat(klient.jestZablokowany()).isFalse();
    }

    @Test
    @DisplayName("Naliczenie zaległości blokuje klienta")
    void zalegloscBlokujeKlienta() {
        Klient klient = nowyKlient();

        klient.naliczZaleglosc(Kwota.zl(30));

        assertThat(klient.zaleglosc()).isEqualTo(Kwota.zl(30));
        assertThat(klient.jestZablokowany()).isTrue();
    }

    @Test
    @DisplayName("Spłata całej zaległości odblokowuje klienta")
    void splataOdblokowujeKlienta() {
        Klient klient = nowyKlient();
        klient.naliczZaleglosc(Kwota.zl(30));

        klient.splacZaleglosc(Kwota.zl(20));
        assertThat(klient.jestZablokowany()).isTrue();

        klient.splacZaleglosc(Kwota.zl(10));
        assertThat(klient.jestZablokowany()).isFalse();
    }

    @Test
    @DisplayName("Wpłata większa niż zaległość jest odrzucana")
    void odrzucaNadplate() {
        Klient klient = nowyKlient();
        klient.naliczZaleglosc(Kwota.zl(30));

        assertThatThrownBy(() -> klient.splacZaleglosc(Kwota.zl(31)))
                .isInstanceOf(NieprawidloweDaneException.class);
        assertThat(klient.zaleglosc()).isEqualTo(Kwota.zl(30));
    }

    @Test
    @DisplayName("Klient bez imienia i nazwiska jest odrzucany")
    void odrzucaPusteDane() {
        assertThatThrownBy(() -> new Klient(new KlientId("K-002"), " ", true))
                .isInstanceOf(NieprawidloweDaneException.class);
    }

    @Test
    @DisplayName("Pusty numer klienta jest odrzucany")
    void odrzucaPustyNumer() {
        assertThatThrownBy(() -> new KlientId(""))
                .isInstanceOf(NieprawidloweDaneException.class);
    }
}
