package pl.wypozyczalnia.infrastruktura;

import pl.wypozyczalnia.aplikacja.Zegar;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Zegar oparty na zegarze systemowym, używany w działającej aplikacji.
 */
public class ZegarSystemowy implements Zegar {

    private final Clock zegar;

    public ZegarSystemowy() {
        this(Clock.systemDefaultZone());
    }

    ZegarSystemowy(Clock zegar) {
        this.zegar = Objects.requireNonNull(zegar);
    }

    @Override
    public LocalDate dzis() {
        return LocalDate.now(zegar);
    }
}
