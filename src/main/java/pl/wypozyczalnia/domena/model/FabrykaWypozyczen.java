package pl.wypozyczalnia.domena.model;

import java.util.List;

/**
 * Tworzy nowe rezerwacje (wzorzec Fabryka): nadaje kolejne numery W-0001, W-0002...
 * i zamienia wybrany sprzęt na pozycje z utrwaloną stawką i kaucją.
 * Dzięki temu serwis aplikacji nie musi znać szczegółów budowy agregatu.
 */
public class FabrykaWypozyczen {

    private int ostatniNumer;

    public FabrykaWypozyczen() {
        this(0);
    }

    /**
     * @param ostatniNumer numer ostatniego istniejącego wypożyczenia, od którego fabryka kontynuuje numerację
     */
    public FabrykaWypozyczen(int ostatniNumer) {
        this.ostatniNumer = ostatniNumer;
    }

    public Wypozyczenie utworzRezerwacje(KlientId klientId, Okres okres, List<Sprzet> sprzet) {
        int numer = ostatniNumer + 1;
        List<PozycjaWypozyczenia> pozycje = sprzet.stream()
                .map(PozycjaWypozyczenia::z)
                .toList();
        Wypozyczenie rezerwacja = Wypozyczenie.zarezerwuj(
                new WypozyczenieId("W-%04d".formatted(numer)), klientId, okres, pozycje);
        ostatniNumer = numer;
        return rezerwacja;
    }
}
