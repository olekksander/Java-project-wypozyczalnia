package pl.wypozyczalnia.aplikacja;

import java.time.LocalDate;

/**
 * Źródło bieżącej daty dla serwisów aplikacji. Dzięki tej abstrakcji serwisy
 * nie wołają LocalDate.now() bezpośrednio, a testy mogą ustawić dowolny dzień.
 */
@FunctionalInterface
public interface Zegar {

    LocalDate dzis();
}
