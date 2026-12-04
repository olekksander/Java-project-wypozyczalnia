package pl.wypozyczalnia.domena.wyjatki;

public class SprzetNiedostepnyException extends WyjatekDomenowy {

    public SprzetNiedostepnyException(String komunikat) {
        super(komunikat);
    }
}
