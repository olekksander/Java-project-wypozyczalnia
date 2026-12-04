package pl.wypozyczalnia.domena.regula;

import pl.wypozyczalnia.domena.wyjatki.NieprawidlowyOkresException;

/**
 * R2: nie można rezerwować sprzętu wstecz - okres nie może zaczynać się przed dniem dzisiejszym.
 */
public class RegulaTerminu extends RegulaRezerwacji {

    @Override
    protected void sprawdzWarunek(KontekstRezerwacji kontekst) {
        if (kontekst.okres().zaczynaSiePrzed(kontekst.dzis())) {
            throw new NieprawidlowyOkresException(
                    "Nie można rezerwować wstecz: okres zaczyna się " + kontekst.okres().od()
                            + ", a dziś jest " + kontekst.dzis());
        }
    }
}
