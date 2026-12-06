package pl.wypozyczalnia.aplikacja;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.cennik.KalkulatorCeny;
import pl.wypozyczalnia.domena.cennik.RabatStalegoKlienta;
import pl.wypozyczalnia.domena.cennik.TaryfaStandardowa;
import pl.wypozyczalnia.domena.model.FabrykaWypozyczen;
import pl.wypozyczalnia.domena.model.KategoriaSprzetu;
import pl.wypozyczalnia.domena.model.Klient;
import pl.wypozyczalnia.domena.model.KlientId;
import pl.wypozyczalnia.domena.model.Kwota;
import pl.wypozyczalnia.domena.model.Okres;
import pl.wypozyczalnia.domena.model.Sprzet;
import pl.wypozyczalnia.domena.model.SprzetId;
import pl.wypozyczalnia.domena.model.WypozyczenieId;
import pl.wypozyczalnia.domena.regula.RegulaDostepnosciSprzetu;
import pl.wypozyczalnia.domena.regula.RegulaRezerwacji;
import pl.wypozyczalnia.domena.regula.RegulaTerminu;
import pl.wypozyczalnia.domena.wyjatki.SprzetNiedostepnyException;
import pl.wypozyczalnia.domena.zdarzenia.PublikatorZdarzen;
import pl.wypozyczalnia.domena.zdarzenia.ZdarzenieDomenowe;
import pl.wypozyczalnia.domena.zdarzenia.ZdarzenieDomenowe.RezerwacjaUtworzona;
import pl.wypozyczalnia.infrastruktura.RepozytoriumWPamieci;
import pl.wypozyczalnia.infrastruktura.RepozytoriumWypozyczenWPamieci;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SerwisRezerwacjiTest {

    private static final KlientId STALY = new KlientId("K-001");
    private static final SprzetId NARTY = new SprzetId("NAR-01");
    private static final Okres OKRES = new Okres(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12));

    private final RepozytoriumWypozyczenWPamieci wypozyczenia = new RepozytoriumWypozyczenWPamieci();
    private final List<ZdarzenieDomenowe> zdarzenia = new ArrayList<>();
    private final SerwisRezerwacji serwis = utworzSerwis();

    private SerwisRezerwacji utworzSerwis() {
        RepozytoriumWPamieci<Klient, KlientId> klienci = new RepozytoriumWPamieci<>();
        klienci.zapisz(new Klient(STALY, "Anna Nowak", true));
        RepozytoriumWPamieci<Sprzet, SprzetId> sprzet = new RepozytoriumWPamieci<>();
        sprzet.zapisz(new Sprzet(NARTY, "Atomic Redster", KategoriaSprzetu.NARTY));
        PublikatorZdarzen publikator = new PublikatorZdarzen();
        publikator.zarejestruj(zdarzenia::add);
        return new SerwisRezerwacji(klienci, sprzet, wypozyczenia,
                RegulaRezerwacji.lancuch(new RegulaTerminu(), new RegulaDostepnosciSprzetu(wypozyczenia)),
                new FabrykaWypozyczen(),
                new KalkulatorCeny(new TaryfaStandardowa(), List.of(new RabatStalegoKlienta())),
                publikator, () -> LocalDate.of(2026, 12, 1));
    }

    @Test
    @DisplayName("Udana rezerwacja jest zapisana, wyceniona i ogłoszona")
    void zapisujeWycenaIOglaszaRezerwacje() {
        PotwierdzenieRezerwacji potwierdzenie = serwis.zarezerwuj(STALY, OKRES, List.of(NARTY));

        assertThat(potwierdzenie.numer()).isEqualTo(new WypozyczenieId("W-0001"));
        assertThat(potwierdzenie.wycena().cenaPodstawowa()).isEqualTo(Kwota.zl(150));
        assertThat(potwierdzenie.wycena().doZaplaty()).isEqualTo(Kwota.zl("142.50"));
        assertThat(potwierdzenie.wymaganaKaucja()).isEqualTo(Kwota.zl(300));
        assertThat(wypozyczenia.znajdz(potwierdzenie.numer())).isPresent();
        assertThat(zdarzenia).containsExactly(new RezerwacjaUtworzona(potwierdzenie.numer(), STALY, OKRES));
    }

    @Test
    @DisplayName("Rezerwacja naruszająca regułę nie jest zapisana ani ogłoszona")
    void odrzuconaRezerwacjaNicNieZmienia() {
        serwis.zarezerwuj(STALY, OKRES, List.of(NARTY));
        zdarzenia.clear();

        assertThatThrownBy(() -> serwis.zarezerwuj(STALY, OKRES, List.of(NARTY)))
                .isInstanceOf(SprzetNiedostepnyException.class);
        assertThat(wypozyczenia.wszystkie()).hasSize(1);
        assertThat(zdarzenia).isEmpty();
    }

    @Test
    @DisplayName("Nieznany klient lub sprzęt kończy się czytelnym błędem")
    void nieznanyKlientLubSprzet() {
        assertThatThrownBy(() -> serwis.zarezerwuj(new KlientId("K-999"), OKRES, List.of(NARTY)))
                .isInstanceOf(NieZnalezionoException.class)
                .hasMessageContaining("K-999");
        assertThatThrownBy(() -> serwis.zarezerwuj(STALY, OKRES, List.of(new SprzetId("XXX"))))
                .isInstanceOf(NieZnalezionoException.class)
                .hasMessageContaining("XXX");
    }
}
