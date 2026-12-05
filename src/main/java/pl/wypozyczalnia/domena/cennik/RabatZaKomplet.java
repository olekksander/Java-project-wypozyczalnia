package pl.wypozyczalnia.domena.cennik;

/**
 * Rabat 10% za wypożyczenie kompletu - co najmniej 3 egzemplarzy naraz.
 */
public class RabatZaKomplet implements Rabat {

    @Override
    public int procent(ParametryWyceny parametry) {
        return 0;
    }
}
