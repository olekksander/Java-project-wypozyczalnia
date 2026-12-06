package pl.wypozyczalnia.domena.zdarzenia;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.model.Kwota;
import pl.wypozyczalnia.domena.model.WypozyczenieId;
import pl.wypozyczalnia.domena.zdarzenia.ZdarzenieDomenowe.SprzetWydany;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PublikatorZdarzenTest {

    private final PublikatorZdarzen publikator = new PublikatorZdarzen();
    private final ZdarzenieDomenowe zdarzenie = new SprzetWydany(new WypozyczenieId("W-1"), Kwota.zl(300));

    @Test
    @DisplayName("Opublikowane zdarzenie trafia do wszystkich obserwatorów")
    void powiadamiaWszystkichObserwatorow() {
        List<ZdarzenieDomenowe> pierwszy = new ArrayList<>();
        List<ZdarzenieDomenowe> drugi = new ArrayList<>();
        publikator.zarejestruj(pierwszy::add);
        publikator.zarejestruj(drugi::add);

        publikator.opublikuj(zdarzenie);

        assertThat(pierwszy).containsExactly(zdarzenie);
        assertThat(drugi).containsExactly(zdarzenie);
    }

    @Test
    @DisplayName("Publikacja bez obserwatorów niczego nie psuje")
    void dzialaBezObserwatorow() {
        assertThatCode(() -> publikator.opublikuj(zdarzenie)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Nie można zarejestrować pustego obserwatora")
    void odrzucaPustegoObserwatora() {
        assertThatThrownBy(() -> publikator.zarejestruj(null))
                .isInstanceOf(NullPointerException.class);
    }
}
