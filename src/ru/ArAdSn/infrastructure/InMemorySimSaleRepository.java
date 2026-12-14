package ru.ArAdSn.infrastructure;

import ru.ArAdSn.domain.SimSale;
import ru.ArAdSn.domain.SimSaleRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class InMemorySimSaleRepository implements SimSaleRepository {
    private final List<SimSale> store = new ArrayList<>();

    @Override
    public synchronized void save(SimSale sale) { store.add(sale); }

    @Override
    public synchronized List<SimSale> findAll() { return new ArrayList<>(store); }

    @Override
    public synchronized List<SimSale> findBy(String tariff, String nameQuery) {
        String t = tariff == null ? "" : tariff.trim();
        String n = nameQuery == null ? "" : nameQuery.trim().toLowerCase();
        return store.stream()
                .filter(s -> t.isEmpty() || s.tariff().equalsIgnoreCase(t))
                .filter(s -> n.isEmpty() || s.fullName().toLowerCase().contains(n))
                .collect(Collectors.toList());
    }
}