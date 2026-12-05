package pl.wypozyczalnia.domena.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.wyjatki.NiedozwolonaZmianaStanuException;
import pl.wypozyczalnia.domena.wyjatki.NieprawidloweDaneException;
import pl.wypozyczalnia.domena.wyjatki.NiewystarczajacaKaucjaException;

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
    @DisplayName("Wydanie sprzętu po pobraniu pełnej kaucji aktywuje wypożyczenie")
    void wydanieAktywujeWypozyczenie() {
        Wypozyczenie wypozyczenie = zarezerwuj(List.of(PozycjaWypozyczenia.z(NARTY)));

        wypozyczenie.wydaj(Kwota.zl(300), OKRES.od());

        assertThat(wypozyczenie.status()).isEqualTo(StatusWypozyczenia.AKTYWNE);
        assertThat(wypozyczenie.pobranaKaucja()).contains(Kwota.zl(300));
    }

    @Test
    @DisplayName("Wydanie bez pełnej kaucji jest zablokowane")
    void blokujeWydanieBezPelnejKaucji() {
        Wypozyczenie wypozyczenie = zarezerwuj(List.of(PozycjaWypozyczenia.z(NARTY)));

        assertThatThrownBy(() -> wypozyczenie.wydaj(Kwota.zl("299.99"), OKRES.od()))
                .isInstanceOf(NiewystarczajacaKaucjaException.class);
        assertThat(wypozyczenie.status()).isEqualTo(StatusWypozyczenia.ZAREZERWOWANE);
    }

    @Test
    @DisplayName("Wydanie przed początkiem okresu jest zablokowane")
    void blokujeWydaniePrzedOkresem() {
        Wypozyczenie wypozyczenie = zarezerwuj(List.of(PozycjaWypozyczenia.z(NARTY)));

        assertThatThrownBy(() -> wypozyczenie.wydaj(Kwota.zl(300), OKRES.od().minusDays(1)))
                .isInstanceOf(NiedozwolonaZmianaStanuException.class);
    }

    @Test
    @DisplayName("Ponowne wydanie aktywnego wypożyczenia jest zablokowane")
    void blokujePonowneWydanie() {
        Wypozyczenie wypozyczenie = zarezerwuj(List.of(PozycjaWypozyczenia.z(NARTY)));
        wypozyczenie.wydaj(Kwota.zl(300), OKRES.od());

        assertThatThrownBy(() -> wypozyczenie.wydaj(Kwota.zl(300), OKRES.od()))
                .isInstanceOf(NiedozwolonaZmianaStanuException.class);
    }

    @Test
    @DisplayName("Zwrot aktywnego wypożyczenia kończy je")
    void zwrotKonczyWypozyczenie() {
        Wypozyczenie wypozyczenie = zarezerwuj(List.of(PozycjaWypozyczenia.z(NARTY)));
        wypozyczenie.wydaj(Kwota.zl(300), OKRES.od());

        wypozyczenie.zwroc(OKRES.doDnia());

        assertThat(wypozyczenie.status()).isEqualTo(StatusWypozyczenia.ZWROCONE);
        assertThat(wypozyczenie.dataZwrotu()).contains(OKRES.doDnia());
    }

    @Test
    @DisplayName("Zwrot niewydanego sprzętu jest zablokowany")
    void blokujeZwrotNiewydanego() {
        Wypozyczenie wypozyczenie = zarezerwuj(List.of(PozycjaWypozyczenia.z(NARTY)));

        assertThatThrownBy(() -> wypozyczenie.zwroc(OKRES.doDnia()))
                .isInstanceOf(NiedozwolonaZmianaStanuException.class)
                .hasMessageContaining("ZAREZERWOWANE");
        assertThat(wypozyczenie.dataZwrotu()).isEmpty();
    }

    @Test
    @DisplayName("Rezerwacja zajmuje swój sprzęt w nakładającym się okresie")
    void zajmujeSprzetWNakladajacymSieOkresie() {
        Wypozyczenie wypozyczenie = zarezerwuj(List.of(PozycjaWypozyczenia.z(NARTY)));
        Okres nakladajacy = new Okres(LocalDate.of(2026, 12, 11), LocalDate.of(2026, 12, 13));

        assertThat(wypozyczenie.zajmuje(NARTY.id(), nakladajacy)).isTrue();
    }

    @Test
    @DisplayName("Rezerwacja nie zajmuje innego sprzętu ani rozłącznego okresu")
    void niezajmujeInnegoSprzetuAniOkresu() {
        Wypozyczenie wypozyczenie = zarezerwuj(List.of(PozycjaWypozyczenia.z(NARTY)));
        Okres pozniejszy = new Okres(LocalDate.of(2026, 12, 13), LocalDate.of(2026, 12, 14));

        assertThat(wypozyczenie.zajmuje(KASK.id(), OKRES)).isFalse();
        assertThat(wypozyczenie.zajmuje(NARTY.id(), pozniejszy)).isFalse();
    }

    @Test
    @DisplayName("Zwrócone wypożyczenie zwalnia sprzęt")
    void zwroconeNieZajmujeSprzetu() {
        Wypozyczenie wypozyczenie = zarezerwuj(List.of(PozycjaWypozyczenia.z(NARTY)));
        wypozyczenie.wydaj(Kwota.zl(300), OKRES.od());
        wypozyczenie.zwroc(OKRES.od());

        assertThat(wypozyczenie.zajmuje(NARTY.id(), OKRES)).isFalse();
    }

    @Test
    @DisplayName("Zwrot w terminie nie generuje opłaty za spóźnienie")
    void zwrotWTerminieBezOplaty() {
        Wypozyczenie wypozyczenie = zarezerwuj(List.of(PozycjaWypozyczenia.z(NARTY)));

        assertThat(wypozyczenie.oplataZaSpoznienie(OKRES.doDnia())).isEqualTo(Kwota.ZERO);
        assertThat(wypozyczenie.oplataZaSpoznienie(OKRES.od())).isEqualTo(Kwota.ZERO);
    }

    @Test
    @DisplayName("Każdy dzień spóźnienia kosztuje 150% stawki dziennej każdego egzemplarza")
    void oplataZaKazdyDzienSpoznienia() {
        Wypozyczenie wypozyczenie = zarezerwuj(List.of(PozycjaWypozyczenia.z(NARTY), PozycjaWypozyczenia.z(KASK)));

        // 2 dni spóźnienia x (75 zł za narty + 15 zł za kask)
        assertThat(wypozyczenie.oplataZaSpoznienie(OKRES.doDnia().plusDays(2))).isEqualTo(Kwota.zl(180));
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
