package pl.wypozyczalnia.domena.model;

import pl.wypozyczalnia.domena.wyjatki.NieprawidlowaKwotaException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Nieujemna kwota pieniężna w złotych, zaokrąglona do groszy.
 */
public record Kwota(BigDecimal wartosc) implements Comparable<Kwota> {

    private static final int SKALA = 2;
    private static final BigDecimal STO = BigDecimal.valueOf(100);

    public static final Kwota ZERO = new Kwota(BigDecimal.ZERO);

    public Kwota {
        Objects.requireNonNull(wartosc, "Wartość kwoty nie może być pusta");
        if (wartosc.signum() < 0) {
            throw new NieprawidlowaKwotaException("Kwota nie może być ujemna: " + wartosc);
        }
        wartosc = wartosc.setScale(SKALA, RoundingMode.HALF_UP);
    }

    public static Kwota zl(String wartosc) {
        try {
            return new Kwota(new BigDecimal(wartosc));
        } catch (NumberFormatException e) {
            throw new NieprawidlowaKwotaException("Niepoprawny format kwoty: " + wartosc);
        }
    }

    public static Kwota zl(long wartosc) {
        return new Kwota(BigDecimal.valueOf(wartosc));
    }

    public Kwota dodaj(Kwota inna) {
        return new Kwota(wartosc.add(inna.wartosc));
    }

    /**
     * @throws NieprawidlowaKwotaException gdy wynik byłby ujemny
     */
    public Kwota odejmij(Kwota inna) {
        return new Kwota(wartosc.subtract(inna.wartosc));
    }

    public Kwota pomnoz(int mnoznik) {
        if (mnoznik < 0) {
            throw new NieprawidlowaKwotaException("Mnożnik nie może być ujemny: " + mnoznik);
        }
        return new Kwota(wartosc.multiply(BigDecimal.valueOf(mnoznik)));
    }

    /**
     * Zwraca podany procent kwoty, np. {@code zl(200).procent(15)} = 30,00 zł.
     */
    public Kwota procent(int procent) {
        if (procent < 0) {
            throw new NieprawidlowaKwotaException("Procent nie może być ujemny: " + procent);
        }
        return new Kwota(wartosc.multiply(BigDecimal.valueOf(procent)).divide(STO, SKALA, RoundingMode.HALF_UP));
    }

    public boolean jestWiekszaNiz(Kwota inna) {
        return compareTo(inna) > 0;
    }

    public boolean jestZerem() {
        return wartosc.signum() == 0;
    }

    @Override
    public int compareTo(Kwota inna) {
        return wartosc.compareTo(inna.wartosc);
    }

    @Override
    public String toString() {
        return wartosc.toPlainString() + " zł";
    }
}
