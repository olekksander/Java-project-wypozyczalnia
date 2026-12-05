package pl.wypozyczalnia.domena.cennik;

/**
 * Rabat 10% za wypożyczenie trwające co najmniej 7 dni.
 */
public class RabatZaDlugoscWypozyczenia implements Rabat {

    static final int MINIMALNA_LICZBA_DNI = 7;
    static final int PROCENT = 10;

    @Override
    public int procent(ParametryWyceny parametry) {
        return parametry.okres().liczbaDni() >= MINIMALNA_LICZBA_DNI ? PROCENT : 0;
    }
}
