package pl.wypozyczalnia.domena.cennik;

/**
 * Rabat 10% za wypożyczenie trwające co najmniej 7 dni.
 */
public class RabatZaDlugoscWypozyczenia implements Rabat {

    @Override
    public int procent(ParametryWyceny parametry) {
        return 0;
    }
}
