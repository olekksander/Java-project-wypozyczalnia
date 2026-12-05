package pl.wypozyczalnia.domena.cennik;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.model.Klient;
import pl.wypozyczalnia.domena.model.KlientId;
import pl.wypozyczalnia.domena.model.Kwota;
import pl.wypozyczalnia.domena.model.Okres;
import pl.wypozyczalnia.domena.model.PozycjaWypozyczenia;
import pl.wypozyczalnia.domena.model.SprzetId;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class KalkulatorCenyTest {

    private static final Klient NOWY_KLIENT = new Klient(new KlientId("K-001"), "Jan Kowalski", false);
    private static final Klient STALY_KLIENT = new Klient(new KlientId("K-002"), "Anna Nowak", true);

    private static final PozycjaWypozyczenia NARTY = pozycja("NAR-01", 50);
    private static final PozycjaWypozyczenia KIJKI = pozycja("KIJ-01", 10);
    private static final PozycjaWypozyczenia KASK = pozycja("KAS-01", 10);

    private final KalkulatorCeny kalkulator = new KalkulatorCeny(new TaryfaStandardowa(), List.of(
            new RabatZaDlugoscWypozyczenia(), new RabatStalegoKlienta(), new RabatZaKomplet()));

    private static PozycjaWypozyczenia pozycja(String kod, long stawka) {
        return new PozycjaWypozyczenia(new SprzetId(kod), Kwota.zl(stawka), Kwota.zl(100));
    }

    private static Okres dni(int liczbaDni) {
        LocalDate od = LocalDate.of(2026, 12, 1);
        return new Okres(od, od.plusDays(liczbaDni - 1));
    }

    private Wycena wycen(Klient klient, int liczbaDni, PozycjaWypozyczenia... pozycje) {
        return kalkulator.wycen(new ParametryWyceny(klient, dni(liczbaDni), List.of(pozycje)));
    }

    @Test
    @DisplayName("Bez spełnionych warunków rabatu klient płaci cenę podstawową")
    void bezRabatu() {
        Wycena wycena = wycen(NOWY_KLIENT, 3, NARTY);

        assertThat(wycena.cenaPodstawowa()).isEqualTo(Kwota.zl(150));
        assertThat(wycena.rabatProcent()).isZero();
        assertThat(wycena.doZaplaty()).isEqualTo(Kwota.zl(150));
    }

    @Test
    @DisplayName("Wypożyczenie na 6 dni nie daje rabatu za długość")
    void szescDniBezRabatu() {
        assertThat(wycen(NOWY_KLIENT, 6, NARTY).rabatProcent()).isZero();
    }

    @Test
    @DisplayName("Wypożyczenie na 7 dni daje rabat 10%")
    void siedemDniRabat10() {
        Wycena wycena = wycen(NOWY_KLIENT, 7, NARTY);

        assertThat(wycena.rabatProcent()).isEqualTo(10);
        assertThat(wycena.doZaplaty()).isEqualTo(Kwota.zl(315));
    }

    @Test
    @DisplayName("Stały klient dostaje rabat 5%")
    void stalyKlientRabat5() {
        Wycena wycena = wycen(STALY_KLIENT, 3, NARTY);

        assertThat(wycena.rabatProcent()).isEqualTo(5);
        assertThat(wycena.doZaplaty()).isEqualTo(Kwota.zl("142.50"));
    }

    @Test
    @DisplayName("Komplet trzech egzemplarzy daje rabat 10%")
    void kompletRabat10() {
        Wycena wycena = wycen(NOWY_KLIENT, 2, NARTY, KIJKI, KASK);

        assertThat(wycena.rabatProcent()).isEqualTo(10);
        assertThat(wycena.doZaplaty()).isEqualTo(Kwota.zl(126));
    }

    @Test
    @DisplayName("Rabaty się sumują: stały klient na 8 dni płaci o 15% mniej")
    void rabatySieSumuja() {
        Wycena wycena = wycen(STALY_KLIENT, 8, NARTY);

        assertThat(wycena.rabatProcent()).isEqualTo(15);
        assertThat(wycena.doZaplaty()).isEqualTo(Kwota.zl(340));
    }

    @Test
    @DisplayName("Łączny rabat nie może przekroczyć 20%")
    void rabatOgraniczonyDo20() {
        // 10% za długość + 5% stały klient + 10% komplet = 25%, ograniczone do 20%
        Wycena wycena = wycen(STALY_KLIENT, 7, NARTY, KIJKI, KASK);

        assertThat(wycena.cenaPodstawowa()).isEqualTo(Kwota.zl(490));
        assertThat(wycena.rabatProcent()).isEqualTo(KalkulatorCeny.MAKSYMALNY_RABAT_PROCENT);
        assertThat(wycena.doZaplaty()).isEqualTo(Kwota.zl(392));
    }
}
