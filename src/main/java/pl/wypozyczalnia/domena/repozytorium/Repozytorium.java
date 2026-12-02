package pl.wypozyczalnia.domena.repozytorium;

import pl.wypozyczalnia.domena.model.Encja;

import java.util.List;
import java.util.Optional;

/**
 * Generyczne repozytorium encji domenowych. Domena definiuje tylko kontrakt,
 * a sposób przechowywania danych zapewnia warstwa infrastruktury.
 *
 * @param <T>  typ encji
 * @param <ID> typ identyfikatora encji
 */
public interface Repozytorium<T extends Encja<ID>, ID> {

    /**
     * Zapisuje nową encję lub zastępuje istniejącą o tym samym identyfikatorze.
     */
    void zapisz(T encja);

    Optional<T> znajdz(ID id);

    List<T> wszystkie();
}
