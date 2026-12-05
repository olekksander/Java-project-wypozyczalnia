package pl.wypozyczalnia.domena.cennik;

/**
 * Pojedynczy rodzaj rabatu. Zwraca procent rabatu przysługujący dla danej wyceny
 * albo 0, gdy warunek rabatu nie jest spełniony.
 */
public interface Rabat {

    int procent(ParametryWyceny parametry);
}
