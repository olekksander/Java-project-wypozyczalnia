package pl.wypozyczalnia.domena.model;

import java.util.Objects;

/**
 * R10: wynik rozliczenia kaucji przy zwrocie. Kaucja jest zwracana pomniejszona
 * o opłatę za spóźnienie; jeżeli opłata przewyższa kaucję, różnica staje się
 * niedopłatą, którą klient musi uregulować.
 */
public record RozliczenieKaucji(Kwota kaucja, Kwota oplataZaSpoznienie, Kwota doZwrotu, Kwota niedoplata) {

    public RozliczenieKaucji {
        Objects.requireNonNull(kaucja);
        Objects.requireNonNull(oplataZaSpoznienie);
        Objects.requireNonNull(doZwrotu);
        Objects.requireNonNull(niedoplata);
    }

    public static RozliczenieKaucji rozlicz(Kwota kaucja, Kwota oplataZaSpoznienie) {
        if (oplataZaSpoznienie.jestWiekszaNiz(kaucja)) {
            return new RozliczenieKaucji(kaucja, oplataZaSpoznienie, Kwota.ZERO, oplataZaSpoznienie.odejmij(kaucja));
        }
        return new RozliczenieKaucji(kaucja, oplataZaSpoznienie, kaucja.odejmij(oplataZaSpoznienie), Kwota.ZERO);
    }

    public boolean jestNiedoplata() {
        return !niedoplata.jestZerem();
    }
}
