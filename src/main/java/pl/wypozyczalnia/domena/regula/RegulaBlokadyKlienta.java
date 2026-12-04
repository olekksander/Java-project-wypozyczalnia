package pl.wypozyczalnia.domena.regula;

import pl.wypozyczalnia.domena.model.Klient;
import pl.wypozyczalnia.domena.wyjatki.KlientZablokowanyException;

/**
 * R4: klient z nieuregulowaną zaległością nie może rezerwować.
 */
public class RegulaBlokadyKlienta extends RegulaRezerwacji {

    @Override
    protected void sprawdzWarunek(KontekstRezerwacji kontekst) {
        Klient klient = kontekst.klient();
        if (klient.jestZablokowany()) {
            throw new KlientZablokowanyException(
                    "Klient " + klient.id() + " ma nieuregulowaną zaległość " + klient.zaleglosc());
        }
    }
}
