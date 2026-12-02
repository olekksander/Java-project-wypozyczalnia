package pl.wypozyczalnia.domena.model;

import pl.wypozyczalnia.domena.wyjatki.NieprawidloweDaneException;

/**
 * Numer karty klienta, np. "K-001". Wielkość liter nie ma znaczenia.
 */
public record KlientId(String numer) {

    public KlientId {
        if (numer == null || numer.isBlank()) {
            throw new NieprawidloweDaneException("Numer klienta nie może być pusty");
        }
        numer = numer.strip().toUpperCase();
    }

    @Override
    public String toString() {
        return numer;
    }
}
