package pl.wypozyczalnia.domena.regula;

import pl.wypozyczalnia.domena.model.SprzetId;
import pl.wypozyczalnia.domena.repozytorium.RepozytoriumWypozyczen;
import pl.wypozyczalnia.domena.wyjatki.SprzetNiedostepnyException;

import java.util.Objects;

/**
 * R1: egzemplarz nie może być zarezerwowany ani wypożyczony w nakładającym się okresie.
 */
public class RegulaDostepnosciSprzetu extends RegulaRezerwacji {

    private final RepozytoriumWypozyczen wypozyczenia;

    public RegulaDostepnosciSprzetu(RepozytoriumWypozyczen wypozyczenia) {
        this.wypozyczenia = Objects.requireNonNull(wypozyczenia);
    }

    @Override
    protected void sprawdzWarunek(KontekstRezerwacji kontekst) {
        for (SprzetId sprzetId : kontekst.sprzet()) {
            if (wypozyczenia.czySprzetZajety(sprzetId, kontekst.okres())) {
                throw new SprzetNiedostepnyException(
                        "Sprzęt " + sprzetId + " jest niedostępny w okresie " + kontekst.okres());
            }
        }
    }
}
