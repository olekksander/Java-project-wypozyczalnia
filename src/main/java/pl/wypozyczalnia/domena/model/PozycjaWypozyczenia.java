package pl.wypozyczalnia.domena.model;

import java.util.Objects;

/**
 * Egzemplarz sprzętu w wypożyczeniu wraz ze stawką i kaucją utrwalonymi
 * w chwili rezerwacji - późniejsza zmiana cennika nie wpływa na zawarte rezerwacje.
 */
public record PozycjaWypozyczenia(SprzetId sprzetId, Kwota stawkaDzienna, Kwota kaucja) {

    public PozycjaWypozyczenia {
        Objects.requireNonNull(sprzetId, "Pozycja musi wskazywać sprzęt");
        Objects.requireNonNull(stawkaDzienna, "Pozycja musi mieć stawkę dzienną");
        Objects.requireNonNull(kaucja, "Pozycja musi mieć kaucję");
    }

    public static PozycjaWypozyczenia z(Sprzet sprzet) {
        return new PozycjaWypozyczenia(sprzet.id(), sprzet.stawkaDzienna(), sprzet.kaucja());
    }
}
