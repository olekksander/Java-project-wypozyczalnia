package pl.wypozyczalnia.domena.wyjatki;

public class NieprawidloweDaneException extends WyjatekDomenowy {

    public NieprawidloweDaneException(String komunikat) {
        super(komunikat);
    }
}
