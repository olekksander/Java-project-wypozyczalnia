package pl.wypozyczalnia.infrastruktura;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.model.KategoriaSprzetu;
import pl.wypozyczalnia.domena.model.KlientId;
import pl.wypozyczalnia.domena.model.Kwota;
import pl.wypozyczalnia.domena.model.Okres;
import pl.wypozyczalnia.domena.model.PozycjaWypozyczenia;
import pl.wypozyczalnia.domena.model.Sprzet;
import pl.wypozyczalnia.domena.model.SprzetId;
import pl.wypozyczalnia.domena.model.Wypozyczenie;
import pl.wypozyczalnia.domena.model.WypozyczenieId;
import pl.wypozyczalnia.domena.repozytorium.RepozytoriumWypozyczen;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RepozytoriumWypozyczenWPamieciTest {

    private static final Sprzet NARTY = new Sprzet(new SprzetId("NAR-01"), "Atomic Redster", KategoriaSprzetu.NARTY);
    private static final KlientId KLIENT = new KlientId("K-001");
    private static final Okres OKRES = new Okres(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12));

    private final RepozytoriumWypozyczen repozytorium = new RepozytoriumWypozyczenWPamieci();

    private Wypozyczenie zapiszRezerwacje(String numer, KlientId klient) {
        Wypozyczenie w = Wypozyczenie.zarezerwuj(new WypozyczenieId(numer), klient, OKRES,
                List.of(PozycjaWypozyczenia.z(NARTY)));
        repozytorium.zapisz(w);
        return w;
    }

    @Test
    @DisplayName("Sprzęt z zapisanej rezerwacji jest zajęty w nakładającym się okresie")
    void wykrywaZajetySprzet() {
        zapiszRezerwacje("W-1", KLIENT);

        assertThat(repozytorium.czySprzetZajety(NARTY.id(), OKRES)).isTrue();
        assertThat(repozytorium.czySprzetZajety(new SprzetId("ROW-01"), OKRES)).isFalse();
    }

    @Test
    @DisplayName("Liczone są tylko niezakończone wypożyczenia danego klienta")
    void liczyTrwajaceWypozyczeniaKlienta() {
        zapiszRezerwacje("W-1", KLIENT);
        Wypozyczenie zakonczone = zapiszRezerwacje("W-2", KLIENT);
        zakonczone.wydaj(Kwota.zl(300), OKRES.od());
        zakonczone.zwroc(OKRES.od());
        zapiszRezerwacje("W-3", new KlientId("K-002"));

        assertThat(repozytorium.liczbaTrwajacychWypozyczen(KLIENT)).isEqualTo(1);
    }
}
