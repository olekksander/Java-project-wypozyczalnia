package pl.wypozyczalnia.domena.model;

import pl.wypozyczalnia.domena.wyjatki.NieprawidlowyOkresException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Okres wypożyczenia liczony w pełnych dniach, obie daty włącznie.
 * Np. okres 10.12-12.12 trwa 3 dni.
 */
public record Okres(LocalDate od, LocalDate doDnia) {

    public static final int MAKSYMALNA_LICZBA_DNI = 14;

    public Okres {
        Objects.requireNonNull(od, "Data początku okresu nie może być pusta");
        Objects.requireNonNull(doDnia, "Data końca okresu nie może być pusta");
        if (doDnia.isBefore(od)) {
            throw new NieprawidlowyOkresException(
                    "Koniec okresu (" + doDnia + ") nie może być przed początkiem (" + od + ")");
        }
        long dni = ChronoUnit.DAYS.between(od, doDnia) + 1;
        if (dni > MAKSYMALNA_LICZBA_DNI) {
            throw new NieprawidlowyOkresException(
                    "Okres wypożyczenia może trwać najwyżej " + MAKSYMALNA_LICZBA_DNI + " dni, podano " + dni);
        }
    }

    public int liczbaDni() {
        return (int) ChronoUnit.DAYS.between(od, doDnia) + 1;
    }

    /**
     * Kolejne dni okresu, od pierwszego do ostatniego włącznie.
     */
    public Stream<LocalDate> dni() {
        return od.datesUntil(doDnia.plusDays(1));
    }

    /**
     * Liczba dni, o które podana data zwrotu przekracza koniec okresu (0, gdy zwrot w terminie).
     */
    public int dniOpoznienia(LocalDate dataZwrotu) {
        return (int) Math.max(0, ChronoUnit.DAYS.between(doDnia, dataZwrotu));
    }

    public boolean nakladaSieNa(Okres inny) {
        return !od.isAfter(inny.doDnia) && !inny.od.isAfter(doDnia);
    }

    public boolean zaczynaSiePrzed(LocalDate data) {
        return od.isBefore(data);
    }

    @Override
    public String toString() {
        return od + " - " + doDnia + " (" + liczbaDni() + " dni)";
    }
}
