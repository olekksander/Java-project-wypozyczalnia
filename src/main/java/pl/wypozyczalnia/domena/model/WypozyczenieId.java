package pl.wypozyczalnia.domena.model;

import pl.wypozyczalnia.domena.wyjatki.NieprawidloweDaneException;

/**
 * Numer wypożyczenia, np. "W-0001".
 */
public record WypozyczenieId(String numer) {

    public WypozyczenieId {
        if (numer == null || numer.isBlank()) {
            throw new NieprawidloweDaneException("Numer wypożyczenia nie może być pusty");
        }
        numer = numer.strip().toUpperCase();
    }

    @Override
    public String toString() {
        return numer;
    }
}
