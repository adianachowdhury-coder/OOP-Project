package fluxbank.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Every country (ISO list built into Java) with the currency it uses. */
public final class Country {
    private static final List<Country> ALL = load();

    private final String code;
    private final String name;
    private final String currencyCode;

    private Country(String code, String name, String currencyCode) {
        this.code = code;
        this.name = name;
        this.currencyCode = currencyCode;
    }

    public static List<Country> all() { return ALL; }

    public static Country byCode(String code) {
        for (Country c : ALL) if (c.code.equals(code)) return c;
        return null;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    /** May be null: a few territories have no currency of their own. */
    public String getCurrencyCode() { return currencyCode; }

    @Override
    public String toString() { return name; }

    private static List<Country> load() {
        List<Country> list = new ArrayList<>();
        for (String code : Locale.getISOCountries()) {
            Locale locale = new Locale("", code);
            java.util.Currency money = java.util.Currency.getInstance(locale);
            list.add(new Country(code, locale.getDisplayCountry(Locale.ENGLISH),
                    money == null ? null : money.getCurrencyCode()));
        }
        list.sort(Comparator.comparing(Country::getName));
        return Collections.unmodifiableList(list);
    }
}
