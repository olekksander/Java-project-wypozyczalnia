package pl.wypozyczalnia.domena.wyjatki;

public class KlientZablokowanyException extends WyjatekDomenowy {

    public KlientZablokowanyException(String komunikat) {
        super(komunikat);
    }
}
