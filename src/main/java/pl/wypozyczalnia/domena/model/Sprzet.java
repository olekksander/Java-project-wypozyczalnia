package pl.wypozyczalnia.domena.model;

import pl.wypozyczalnia.domena.wyjatki.NieprawidloweDaneException;

import java.util.Objects;

/**
 * Konkretny egzemplarz sprzętu dostępny w wypożyczalni.
 */
public final class Sprzet extends Encja<SprzetId> {

    private final String nazwa;
    private final KategoriaSprzetu kategoria;

    public Sprzet(SprzetId id, String nazwa, KategoriaSprzetu kategoria) {
        super(id);
        if (nazwa == null || nazwa.isBlank()) {
            throw new NieprawidloweDaneException("Nazwa sprzętu nie może być pusta");
        }
        this.nazwa = nazwa.strip();
        this.kategoria = Objects.requireNonNull(kategoria, "Kategoria sprzętu nie może być pusta");
    }

    public String nazwa() {
        return nazwa;
    }

    public KategoriaSprzetu kategoria() {
        return kategoria;
    }

    public Kwota stawkaDzienna() {
        return kategoria.stawkaDzienna();
    }

    public Kwota kaucja() {
        return kategoria.kaucja();
    }

    @Override
    public String toString() {
        return id() + " " + nazwa + " (" + kategoria.nazwa() + ")";
    }
}
