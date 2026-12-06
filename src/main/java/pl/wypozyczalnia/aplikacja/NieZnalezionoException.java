package pl.wypozyczalnia.aplikacja;

/**
 * Zgłaszany, gdy serwis nie znajdzie w repozytorium obiektu o podanym identyfikatorze.
 */
public class NieZnalezionoException extends RuntimeException {

    public NieZnalezionoException(String komunikat) {
        super(komunikat);
    }
}
