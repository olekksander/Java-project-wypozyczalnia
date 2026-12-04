package pl.wypozyczalnia.domena.regula;

import java.util.Objects;

/**
 * Ogniwo łańcucha zobowiązań sprawdzającego wniosek o rezerwację.
 * Każda reguła sprawdza jeden warunek i - jeśli jest spełniony - przekazuje
 * wniosek dalej. Naruszenie reguły przerywa łańcuch wyjątkiem domenowym.
 * Nową regułę dodaje się jako nową klasę, bez zmiany istniejących.
 */
public abstract class RegulaRezerwacji {

    private RegulaRezerwacji nastepna;

    /**
     * Łączy podane reguły w łańcuch w kolejności argumentów i zwraca pierwszą z nich.
     */
    public static RegulaRezerwacji lancuch(RegulaRezerwacji pierwsza, RegulaRezerwacji... kolejne) {
        RegulaRezerwacji ostatnia = Objects.requireNonNull(pierwsza);
        for (RegulaRezerwacji regula : kolejne) {
            ostatnia.nastepna = Objects.requireNonNull(regula);
            ostatnia = regula;
        }
        return pierwsza;
    }

    public final void sprawdz(KontekstRezerwacji kontekst) {
        sprawdzWarunek(kontekst);
        if (nastepna != null) {
            nastepna.sprawdz(kontekst);
        }
    }

    protected abstract void sprawdzWarunek(KontekstRezerwacji kontekst);
}
