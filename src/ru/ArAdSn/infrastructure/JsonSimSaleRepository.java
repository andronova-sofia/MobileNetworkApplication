package ru.ArAdSn.infrastructure;

import ru.ArAdSn.domain.SimSale;
import ru.ArAdSn.domain.SimSaleRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class JsonSimSaleRepository implements SimSaleRepository {

    private final Path file;

    public JsonSimSaleRepository(Path file) {
        this.file = Objects.requireNonNull(file);
    }

    @Override
    public synchronized void save(SimSale sale) {
        Objects.requireNonNull(sale, "sale");
        List<SimSale> all = readAll();
        all.add(sale);
        writeAll(all);
    }

    @Override
    public synchronized List<SimSale> findAll() {
        return readAll();
    }

    @Override
    public synchronized List<SimSale> findBy(String tariff, String nameQuery) {
        String t = tariff == null ? "" : tariff.trim();
        String n = nameQuery == null ? "" : nameQuery.trim().toLowerCase(Locale.ROOT);

        return readAll().stream()
                .filter(s -> t.isEmpty() || t.equalsIgnoreCase(s.tariff()))      // точное совпадение
                .filter(s -> n.isEmpty()
                        || (s.fullName() != null
                        && s.fullName().toLowerCase(Locale.ROOT).contains(n)))
                .collect(Collectors.toList());
    }

    // ---------- mapping SimSale <-> Map ----------

    private static Map<String, Object> toMap(SimSale s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("date",           s.date() == null ? null : s.date().toString()); // ISO-8601
        m.put("fullName",       s.fullName());
        m.put("passportSeries", s.passportSeries());
        m.put("passportNumber", s.passportNumber());
        m.put("departmentCode", s.departmentCode());
        m.put("phone",          s.phone());
        m.put("tariff",         s.tariff());
        m.put("price",          s.price());
        return m;
    }

    private static SimSale fromMap(Map<String, Object> m) {
        Object dateRaw = m.get("date");
        LocalDate date = dateRaw == null ? null : LocalDate.parse(dateRaw.toString());
        Object priceRaw = m.get("price");
        int price = priceRaw == null ? 0 : ((Number) priceRaw).intValue();

        return new SimSale(
                date,
                (String) m.get("fullName"),
                (String) m.get("passportSeries"),
                (String) m.get("passportNumber"),
                (String) m.get("departmentCode"),
                (String) m.get("phone"),
                (String) m.get("tariff"),
                price
        );
    }

    // ---------- IO ----------

    private List<SimSale> readAll() {
        try {
            if (!Files.exists(file) || Files.size(file) == 0) return new ArrayList<>();
            String json = Files.readString(file, StandardCharsets.UTF_8);
            return SimpleJson.parseArrayOfObjects(json).stream()
                    .map(JsonSimSaleRepository::fromMap)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new IllegalStateException("read failed: " + file, e);
        }
    }

    private void writeAll(List<SimSale> sales) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) Files.createDirectories(parent);

            List<Map<String, Object>> raw = sales.stream()
                    .map(JsonSimSaleRepository::toMap)
                    .collect(Collectors.toList());

            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(tmp, SimpleJson.stringify(raw), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new IllegalStateException("write failed: " + file, e);
        }
    }
}