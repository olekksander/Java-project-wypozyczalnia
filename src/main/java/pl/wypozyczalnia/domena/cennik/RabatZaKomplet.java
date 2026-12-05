package pl.wypozyczalnia.domena.cennik;

/**
 * Rabat 10% za wypożyczenie kompletu - co najmniej 3 egzemplarzy naraz.
 */
public class RabatZaKomplet implements Rabat {

    static final int MINIMALNA_LICZBA_EGZEMPLARZY = 3;
    static final int PROCENT = 10;

    @Override
    public int procent(ParametryWyceny parametry) {
        return parametry.pozycje().size() >= MINIMALNA_LICZBA_EGZEMPLARZY ? PROCENT : 0;
    }
}
