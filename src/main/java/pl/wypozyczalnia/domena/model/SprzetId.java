package pl.wypozyczalnia.domena.model;

import pl.wypozyczalnia.domena.wyjatki.NieprawidloweDaneException;

/**
 * Kod egzemplarza sprzętu, np. "NAR-01". Wielkość liter nie ma znaczenia.
 */
public record SprzetId(String kod) {

    public SprzetId {
        if (kod == null || kod.isBlank()) {
            throw new NieprawidloweDaneException("Kod sprzętu nie może być pusty");
        }
        kod = kod.strip().toUpperCase();
    }

    @Override
    public String toString() {
        return kod;
    }
}
