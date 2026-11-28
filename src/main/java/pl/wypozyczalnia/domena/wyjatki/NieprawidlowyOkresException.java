package pl.wypozyczalnia.domena.wyjatki;

public class NieprawidlowyOkresException extends WyjatekDomenowy {

    public NieprawidlowyOkresException(String komunikat) {
        super(komunikat);
    }
}
