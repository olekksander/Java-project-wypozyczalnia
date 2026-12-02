package pl.wypozyczalnia.domena.model;

import pl.wypozyczalnia.domena.wyjatki.NieprawidloweDaneException;

/**
 * Klient wypożyczalni. Klient z nieuregulowaną zaległością jest zablokowany
 * i nie może dokonywać nowych rezerwacji.
 */
public final class Klient extends Encja<KlientId> {

    private final String imieINazwisko;
    private final boolean staly;
    private Kwota zaleglosc = Kwota.ZERO;

    public Klient(KlientId id, String imieINazwisko, boolean staly) {
        super(id);
        if (imieINazwisko == null || imieINazwisko.isBlank()) {
            throw new NieprawidloweDaneException("Imię i nazwisko klienta nie może być puste");
        }
        this.imieINazwisko = imieINazwisko.strip();
        this.staly = staly;
    }

    public String imieINazwisko() {
        return imieINazwisko;
    }

    public boolean jestStaly() {
        return staly;
    }

    public Kwota zaleglosc() {
        return zaleglosc;
    }

    public boolean jestZablokowany() {
        return !zaleglosc.jestZerem();
    }

    public void naliczZaleglosc(Kwota kwota) {
        zaleglosc = zaleglosc.dodaj(kwota);
    }

    /**
     * Klient wpłaca podaną kwotę na poczet zaległości.
     *
     * @throws NieprawidloweDaneException gdy wpłata przekracza zaległość
     */
    public void splacZaleglosc(Kwota wplata) {
        if (wplata.jestWiekszaNiz(zaleglosc)) {
            throw new NieprawidloweDaneException(
                    "Wpłata " + wplata + " przekracza zaległość " + zaleglosc);
        }
        zaleglosc = zaleglosc.odejmij(wplata);
    }

    @Override
    public String toString() {
        return id() + " " + imieINazwisko + (staly ? " (stały klient)" : "");
    }
}
