package pl.wypozyczalnia.domena.wyjatki;

/**
 * Bazowy wyjątek dla naruszeń reguł biznesowych domeny.
 */
public abstract class WyjatekDomenowy extends RuntimeException {

    protected WyjatekDomenowy(String komunikat) {
        super(komunikat);
    }
}
