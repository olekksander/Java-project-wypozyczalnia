package pl.wypozyczalnia.domena.regula;

import pl.wypozyczalnia.domena.repozytorium.RepozytoriumWypozyczen;
import pl.wypozyczalnia.domena.wyjatki.LimitWypozyczenException;

import java.util.Objects;

/**
 * R3: klient może mieć jednocześnie najwyżej 3 niezakończone wypożyczenia.
 */
public class RegulaLimituWypozyczen extends RegulaRezerwacji {

    public static final int LIMIT = 3;

    private final RepozytoriumWypozyczen wypozyczenia;

    public RegulaLimituWypozyczen(RepozytoriumWypozyczen wypozyczenia) {
        this.wypozyczenia = Objects.requireNonNull(wypozyczenia);
    }

    @Override
    protected void sprawdzWarunek(KontekstRezerwacji kontekst) {
        long trwajace = wypozyczenia.liczbaTrwajacychWypozyczen(kontekst.klient().id());
        if (trwajace >= LIMIT) {
            throw new LimitWypozyczenException(
                    "Klient " + kontekst.klient().id() + " ma już " + trwajace
                            + " trwające wypożyczenia - limit to " + LIMIT);
        }
    }
}
