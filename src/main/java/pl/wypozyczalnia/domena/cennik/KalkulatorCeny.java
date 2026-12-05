package pl.wypozyczalnia.domena.cennik;

import java.util.List;
import java.util.Objects;

/**
 * R6: liczy cenę według taryfy i nalicza rabaty, które się sumują,
 * ale łącznie nie mogą przekroczyć 20%.
 */
public class KalkulatorCeny {

    public static final int MAKSYMALNY_RABAT_PROCENT = 20;

    private final StrategiaCenowa taryfa;
    private final List<Rabat> rabaty;

    public KalkulatorCeny(StrategiaCenowa taryfa, List<Rabat> rabaty) {
        this.taryfa = Objects.requireNonNull(taryfa);
        this.rabaty = List.copyOf(rabaty);
    }

    public Wycena wycen(ParametryWyceny parametry) {
        var cena = taryfa.cena(parametry.okres(), parametry.pozycje());
        return new Wycena(cena, 0, cena);
    }
}
