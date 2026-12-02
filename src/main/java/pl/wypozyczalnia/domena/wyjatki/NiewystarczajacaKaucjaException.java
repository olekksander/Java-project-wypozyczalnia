package pl.wypozyczalnia.domena.wyjatki;

public class NiewystarczajacaKaucjaException extends WyjatekDomenowy {

    public NiewystarczajacaKaucjaException(String komunikat) {
        super(komunikat);
    }
}
