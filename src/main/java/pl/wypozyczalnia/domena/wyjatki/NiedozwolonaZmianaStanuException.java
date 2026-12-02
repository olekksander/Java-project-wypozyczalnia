package pl.wypozyczalnia.domena.wyjatki;

public class NiedozwolonaZmianaStanuException extends WyjatekDomenowy {

    public NiedozwolonaZmianaStanuException(String komunikat) {
        super(komunikat);
    }
}
