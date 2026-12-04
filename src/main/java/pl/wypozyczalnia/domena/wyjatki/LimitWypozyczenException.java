package pl.wypozyczalnia.domena.wyjatki;

public class LimitWypozyczenException extends WyjatekDomenowy {

    public LimitWypozyczenException(String komunikat) {
        super(komunikat);
    }
}
