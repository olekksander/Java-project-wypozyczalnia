package pl.wypozyczalnia.domena.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.wyjatki.NieprawidloweDaneException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SprzetTest {

    @Test
    @DisplayName("Sprzęt przejmuje stawkę dzienną i kaucję ze swojej kategorii")
    void stawkaIKaucjaZKategorii() {
        Sprzet narty = new Sprzet(new SprzetId("NAR-01"), "Atomic Redster", KategoriaSprzetu.NARTY);

        assertThat(narty.stawkaDzienna()).isEqualTo(Kwota.zl(50));
        assertThat(narty.kaucja()).isEqualTo(Kwota.zl(300));
    }

    @Test
    @DisplayName("Egzemplarze o tym samym kodzie są tą samą encją")
    void rownoscPoIdentyfikatorze() {
        Sprzet a = new Sprzet(new SprzetId("ROW-01"), "Kross Level", KategoriaSprzetu.ROWER);
        Sprzet b = new Sprzet(new SprzetId("row-01"), "Inna nazwa", KategoriaSprzetu.ROWER);
        Sprzet c = new Sprzet(new SprzetId("ROW-02"), "Kross Level", KategoriaSprzetu.ROWER);

        assertThat(a).isEqualTo(b).hasSameHashCodeAs(b);
        assertThat(a).isNotEqualTo(c);
    }

    @Test
    @DisplayName("Kod sprzętu jest normalizowany do wielkich liter bez spacji")
    void normalizujeKod() {
        assertThat(new SprzetId("  nar-01 ").kod()).isEqualTo("NAR-01");
    }

    @Test
    @DisplayName("Pusty kod sprzętu jest odrzucany")
    void odrzucaPustyKod() {
        assertThatThrownBy(() -> new SprzetId("  "))
                .isInstanceOf(NieprawidloweDaneException.class);
    }

    @Test
    @DisplayName("Sprzęt bez nazwy jest odrzucany")
    void odrzucaPustaNazwe() {
        assertThatThrownBy(() -> new Sprzet(new SprzetId("KAS-01"), "", KategoriaSprzetu.KASK))
                .isInstanceOf(NieprawidloweDaneException.class);
    }

    @Test
    @DisplayName("Sprzęt bez kategorii jest odrzucany")
    void odrzucaBrakKategorii() {
        assertThatThrownBy(() -> new Sprzet(new SprzetId("KAS-01"), "Kask Uvex", null))
                .isInstanceOf(NullPointerException.class);
    }
}
