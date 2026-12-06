package pl.wypozyczalnia.infrastruktura;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

class ZegarSystemowyTest {

    @Test
    @DisplayName("Zegar systemowy zwraca datę z podanego zegara w jego strefie czasowej")
    void zwracaDateZZegara() {
        Clock staly = Clock.fixed(Instant.parse("2026-12-10T23:30:00Z"), ZoneId.of("Europe/Warsaw"));

        assertThat(new ZegarSystemowy(staly).dzis()).isEqualTo(LocalDate.of(2026, 12, 11));
    }
}
