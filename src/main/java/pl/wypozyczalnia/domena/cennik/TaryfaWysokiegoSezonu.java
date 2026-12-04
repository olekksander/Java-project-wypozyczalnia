package pl.wypozyczalnia.domena.cennik;

import pl.wypozyczalnia.domena.model.Kwota;
import pl.wypozyczalnia.domena.model.PozycjaWypozyczenia;
import pl.wypozyczalnia.domena.wyjatki.NieprawidloweDaneException;

import java.time.LocalDate;
import java.time.Month;
import java.util.EnumSet;
import java.util.Set;

/**
 * Dni przypadające w miesiącach wysokiego sezonu (np. ferie zimowe) są droższe
 * o podany procent. Pozostałe dni kosztują tyle, co w taryfie standardowej.
 */
public class TaryfaWysokiegoSezonu implements StrategiaCenowa {

    private final Set<Month> miesiaceSezonu;
    private final int doplataProcent;

    public TaryfaWysokiegoSezonu(Set<Month> miesiaceSezonu, int doplataProcent) {
        if (miesiaceSezonu.isEmpty()) {
            throw new NieprawidloweDaneException("Sezon musi obejmować co najmniej jeden miesiąc");
        }
        if (doplataProcent <= 0) {
            throw new NieprawidloweDaneException("Dopłata sezonowa musi być dodatnia, podano " + doplataProcent);
        }
        this.miesiaceSezonu = EnumSet.copyOf(miesiaceSezonu);
        this.doplataProcent = doplataProcent;
    }

    @Override
    public Kwota cenaZaDzien(PozycjaWypozyczenia pozycja, LocalDate dzien) {
        Kwota stawka = pozycja.stawkaDzienna();
        if (miesiaceSezonu.contains(dzien.getMonth())) {
            return stawka.dodaj(stawka.procent(doplataProcent));
        }
        return stawka;
    }
}
