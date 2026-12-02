package pl.wypozyczalnia.domena.model;

/**
 * Kategoria sprzętu wraz z podstawową stawką dzienną i wymaganą kaucją.
 */
public enum KategoriaSprzetu {

    NARTY("Narty", Kwota.zl(50), Kwota.zl(300)),
    SNOWBOARD("Snowboard", Kwota.zl(55), Kwota.zl(300)),
    ROWER("Rower", Kwota.zl(40), Kwota.zl(400)),
    KASK("Kask", Kwota.zl(10), Kwota.zl(50));

    private final String nazwa;
    private final Kwota stawkaDzienna;
    private final Kwota kaucja;

    KategoriaSprzetu(String nazwa, Kwota stawkaDzienna, Kwota kaucja) {
        this.nazwa = nazwa;
        this.stawkaDzienna = stawkaDzienna;
        this.kaucja = kaucja;
    }

    public String nazwa() {
        return nazwa;
    }

    public Kwota stawkaDzienna() {
        return stawkaDzienna;
    }

    public Kwota kaucja() {
        return kaucja;
    }
}
