package pl.wypozyczalnia.domena.zdarzenia;

/**
 * Obserwator reagujący na zdarzenia domenowe (wzorzec Obserwator),
 * np. zapis do dziennika czy powiadomienie klienta.
 */
@FunctionalInterface
public interface ObserwatorZdarzen {

    void obsluz(ZdarzenieDomenowe zdarzenie);
}
