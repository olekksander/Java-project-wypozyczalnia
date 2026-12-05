package pl.wypozyczalnia.domena.cennik;

/**
 * Rabat 5% dla stałego klienta.
 */
public class RabatStalegoKlienta implements Rabat {

    static final int PROCENT = 5;

    @Override
    public int procent(ParametryWyceny parametry) {
        return parametry.klient().jestStaly() ? PROCENT : 0;
    }
}
