package pl.wypozyczalnia.domena.zdarzenia;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Rozsyła zdarzenia domenowe do zarejestrowanych obserwatorów. Kod publikujący
 * zdarzenie nie wie, kto i jak na nie zareaguje - dodanie nowej reakcji
 * to rejestracja kolejnego obserwatora, bez zmiany logiki biznesowej.
 */
public class PublikatorZdarzen {

    private final List<ObserwatorZdarzen> obserwatorzy = new ArrayList<>();

    public void zarejestruj(ObserwatorZdarzen obserwator) {
        obserwatorzy.add(Objects.requireNonNull(obserwator, "Obserwator nie może być pusty"));
    }

    public void opublikuj(ZdarzenieDomenowe zdarzenie) {
        Objects.requireNonNull(zdarzenie, "Zdarzenie nie może być puste");
        for (ObserwatorZdarzen obserwator : obserwatorzy) {
            obserwator.obsluz(zdarzenie);
        }
    }
}
