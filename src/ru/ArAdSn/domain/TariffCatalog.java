package ru.ArAdSn.domain;

import java.util.List;

public final class TariffCatalog {
    private static final List<String> TARIFFS =
            List.of("Безлим", "Мини", "Макси", "Смарт", "Премиум");

    private TariffCatalog() {}

    public static boolean contains(String t) {
        return t != null && TARIFFS.stream().anyMatch(x -> x.equalsIgnoreCase(t));
    }

    /** Все тарифы в порядке отображения. */
    public static List<String> all() {
        return TARIFFS;                       // immutable — можно отдавать напрямую
    }
}