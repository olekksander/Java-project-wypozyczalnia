package pl.wypozyczalnia.infrastruktura;

import pl.wypozyczalnia.domena.zdarzenia.ObserwatorZdarzen;
import pl.wypozyczalnia.domena.zdarzenia.ZdarzenieDomenowe;
import pl.wypozyczalnia.domena.zdarzenia.ZdarzenieDomenowe.RezerwacjaUtworzona;
import pl.wypozyczalnia.domena.zdarzenia.ZdarzenieDomenowe.SprzetWydany;
import pl.wypozyczalnia.domena.zdarzenia.ZdarzenieDomenowe.SprzetZwrocony;

import java.util.ArrayList;
import java.util.List;

/**
 * Obserwator zapisujący historię operacji wypożyczalni w pamięci.
 */
public class DziennikZdarzen implements ObserwatorZdarzen {

    private final List<String> wpisy = new ArrayList<>();

    @Override
    public void obsluz(ZdarzenieDomenowe zdarzenie) {
        wpisy.add(opisz(zdarzenie));
    }

    public List<String> wpisy() {
        return List.copyOf(wpisy);
    }

    private static String opisz(ZdarzenieDomenowe zdarzenie) {
        return switch (zdarzenie) {
            case RezerwacjaUtworzona r ->
                    "Rezerwacja " + r.wypozyczenieId() + " dla klienta " + r.klientId() + " na " + r.okres();
            case SprzetWydany w ->
                    "Wydano sprzęt z wypożyczenia " + w.wypozyczenieId() + ", pobrana kaucja " + w.pobranaKaucja();
            case SprzetZwrocony z ->
                    "Zwrócono sprzęt z wypożyczenia " + z.wypozyczenieId()
                            + ", opłata za spóźnienie " + z.rozliczenie().oplataZaSpoznienie()
                            + ", do zwrotu " + z.rozliczenie().doZwrotu();
        };
    }
}
