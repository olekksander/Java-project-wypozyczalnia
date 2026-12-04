package pl.wypozyczalnia.domena.regula;

import pl.wypozyczalnia.domena.model.Klient;
import pl.wypozyczalnia.domena.model.Okres;
import pl.wypozyczalnia.domena.model.SprzetId;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Dane wniosku o rezerwację sprawdzane przez łańcuch reguł.
 *
 * @param dzis bieżąca data - przekazywana z zewnątrz, aby reguły dało się testować
 */
public record KontekstRezerwacji(Klient klient, Okres okres, List<SprzetId> sprzet, LocalDate dzis) {

    public KontekstRezerwacji {
        Objects.requireNonNull(klient, "Kontekst wymaga klienta");
        Objects.requireNonNull(okres, "Kontekst wymaga okresu");
        Objects.requireNonNull(dzis, "Kontekst wymaga bieżącej daty");
        sprzet = List.copyOf(sprzet);
    }
}
