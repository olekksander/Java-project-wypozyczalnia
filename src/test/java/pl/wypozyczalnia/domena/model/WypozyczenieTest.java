package pl.wypozyczalnia.domena.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.wyjatki.NieprawidloweDaneException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WypozyczenieTest {

    private static final Sprzet NARTY = new Sprzet(new SprzetId("NAR-01"), "Atomic Redster", KategoriaSprzetu.NARTY);
    private static final Sprzet KASK = new Sprzet(new SprzetId("KAS-01"), "Uvex", KategoriaSprzetu.KASK);
    private static final Okres OKRES = new Okres(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12));

    private static Wypozyczenie zarezerwuj(List<PozycjaWypozyczenia> pozycje) {
        return Wypozyczenie.zarezerwuj(new WypozyczenieId("W-0001"), new KlientId("K-001"), OKRES, pozycje);
    }

    @Test
    @DisplayName("Nowa rezerwacja ma status ZAREZERWOWANE")
    void nowaRezerwacjaJestZarezerwowana() {
        Wypozyczenie wypozyczenie = zarezerwuj(List.of(PozycjaWypozyczenia.z(NARTY)));

        assertThat(wypozyczenie.status()).isEqualTo(StatusWypozyczenia.ZAREZERWOWANE);
        assertThat(wypozyczenie.okres()).isEqualTo(OKRES);
    }

    @Test
    @DisplayName("Wymagana kaucja jest sumą kaucji wszystkich pozycji")
    void sumujeKaucje() {
        Wypozyczenie wypozyczenie = zarezerwuj(List.of(PozycjaWypozyczenia.z(NARTY), PozycjaWypozyczenia.z(KASK)));

        assertThat(wypozyczenie.wymaganaKaucja()).isEqualTo(Kwota.zl(350));
    }

    @Test
    @DisplayName("Rezerwacja bez sprzętu jest odrzucana")
    void odrzucaPustaRezerwacje() {
        assertThatThrownBy(() -> zarezerwuj(List.of()))
                .isInstanceOf(NieprawidloweDaneException.class);
    }

    @Test
    @DisplayName("Ten sam egzemplarz nie może wystąpić w rezerwacji dwa razy")
    void odrzucaDuplikatSprzetu() {
        assertThatThrownBy(() -> zarezerwuj(List.of(PozycjaWypozyczenia.z(NARTY), PozycjaWypozyczenia.z(NARTY))))
                .isInstanceOf(NieprawidloweDaneException.class)
                .hasMessageContaining("NAR-01");
    }

    @Test
    @DisplayName("Zmiana listy przekazanej z zewnątrz nie wpływa na agregat")
    void kopiaObronnaPozycji() {
        List<PozycjaWypozyczenia> pozycje = new ArrayList<>(List.of(PozycjaWypozyczenia.z(NARTY)));
        Wypozyczenie wypozyczenie = zarezerwuj(pozycje);

        pozycje.add(PozycjaWypozyczenia.z(KASK));

        assertThat(wypozyczenie.pozycje()).hasSize(1);
        assertThatThrownBy(() -> wypozyczenie.pozycje().clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
