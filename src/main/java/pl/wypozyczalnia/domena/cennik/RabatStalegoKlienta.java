package pl.wypozyczalnia.domena.cennik;

/**
 * Rabat 5% dla stałego klienta.
 */
public class RabatStalegoKlienta implements Rabat {

    @Override
    public int procent(ParametryWyceny parametry) {
        return 0;
    }
}
