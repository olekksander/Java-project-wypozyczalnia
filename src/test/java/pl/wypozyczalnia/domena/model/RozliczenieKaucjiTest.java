package pl.wypozyczalnia.domena.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RozliczenieKaucjiTest {

    @Test
    @DisplayName("Bez opłat kaucja wraca w całości")
    void kaucjaWracaWCalosci() {
        RozliczenieKaucji r = RozliczenieKaucji.rozlicz(Kwota.zl(300), Kwota.ZERO);

        assertThat(r.doZwrotu()).isEqualTo(Kwota.zl(300));
        assertThat(r.jestNiedoplata()).isFalse();
    }

    @Test
    @DisplayName("Opłata za spóźnienie pomniejsza zwracaną kaucję")
    void oplataPomniejszaKaucje() {
        RozliczenieKaucji r = RozliczenieKaucji.rozlicz(Kwota.zl(300), Kwota.zl(150));

        assertThat(r.doZwrotu()).isEqualTo(Kwota.zl(150));
        assertThat(r.niedoplata()).isEqualTo(Kwota.ZERO);
    }

    @Test
    @DisplayName("Opłata wyższa niż kaucja tworzy niedopłatę")
    void oplataWyzszaNizKaucja() {
        RozliczenieKaucji r = RozliczenieKaucji.rozlicz(Kwota.zl(300), Kwota.zl(375));

        assertThat(r.doZwrotu()).isEqualTo(Kwota.ZERO);
        assertThat(r.niedoplata()).isEqualTo(Kwota.zl(75));
        assertThat(r.jestNiedoplata()).isTrue();
    }

    @Test
    @DisplayName("Zwrot spóźnionego sprzętu rozlicza kaucję z opłatą")
    void zwrotRozliczaKaucje() {
        Sprzet narty = new Sprzet(new SprzetId("NAR-01"), "Atomic Redster", KategoriaSprzetu.NARTY);
        Okres okres = new Okres(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12));
        Wypozyczenie w = Wypozyczenie.zarezerwuj(new WypozyczenieId("W-1"), new KlientId("K-1"), okres,
                List.of(PozycjaWypozyczenia.z(narty)));
        w.wydaj(Kwota.zl(300), okres.od());

        RozliczenieKaucji r = w.zwroc(okres.doDnia().plusDays(2));

        // 2 dni x 75 zł = 150 zł opłaty, z 300 zł kaucji wraca 150 zł
        assertThat(r.oplataZaSpoznienie()).isEqualTo(Kwota.zl(150));
        assertThat(r.doZwrotu()).isEqualTo(Kwota.zl(150));
    }
}
