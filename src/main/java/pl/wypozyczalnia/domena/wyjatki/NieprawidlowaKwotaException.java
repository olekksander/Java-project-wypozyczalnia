package pl.wypozyczalnia.domena.wyjatki;

public class NieprawidlowaKwotaException extends WyjatekDomenowy {

    public NieprawidlowaKwotaException(String komunikat) {
        super(komunikat);
    }
}
