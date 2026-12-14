package ru.ArAdSn.app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.ArAdSn.domain.SimSale;
import ru.ArAdSn.infrastructure.InMemorySimSaleRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimShopModelTest {

    private InMemorySimSaleRepository repository;
    private SimShopModel model;

    // Валидные тестовые данные для переиспользования
    private final String VALID_NAME = "Иванов Иван";
    private final String VALID_SERIES = "1234";
    private final String VALID_NUMBER = "567890";
    private final String VALID_CODE = "770-001";
    private final String VALID_PHONE = "+79991234567";
    private final String VALID_DATE = "01.01.2024";
    private final String VALID_TARIFF = "Смарт";

    @BeforeEach
    void setUp() {
        repository = new InMemorySimSaleRepository();
        model = new SimShopModel(repository);
    }

    // ==========================================
    // Тесты для метода tryAdd
    // ==========================================

    @Test
    @DisplayName("Успешное добавление записи с валидным тарифом")
    void tryAdd_Success() {
        String result = model.tryAdd(VALID_NAME, VALID_SERIES, VALID_NUMBER, VALID_CODE, VALID_PHONE, VALID_DATE, VALID_TARIFF);

        assertEquals("= запись добавлена", result);
        assertEquals(1, repository.findAll().size());

        SimSale savedSale = repository.findAll().getFirst();
        assertEquals(VALID_NAME, savedSale.fullName());
        assertEquals(500, savedSale.price()); // Смарт стоит 500
    }

    @Test
    @DisplayName("Ошибка при добавлении: тариф равен null")
    void tryAdd_NullTariff() {
        String result = model.tryAdd(VALID_NAME, VALID_SERIES, VALID_NUMBER, VALID_CODE, VALID_PHONE, VALID_DATE, null);

        assertEquals("Тариф: не может быть пустым", result);
        assertEquals(0, repository.findAll().size());
    }

    @Test
    @DisplayName("Ошибка при добавлении: неизвестный тариф")
    void tryAdd_UnknownTariff() {
        String result = model.tryAdd(VALID_NAME, VALID_SERIES, VALID_NUMBER, VALID_CODE, VALID_PHONE, VALID_DATE, "Супер-Тариф");

        assertEquals("Тариф: неизвестный тариф: Супер-Тариф", result);
        assertEquals(0, repository.findAll().size());
    }

    @Test
    @DisplayName("Тариф должен распознаваться без учета регистра и пробелов")
    void tryAdd_CaseInsensitiveAndTrimmedTariff() {
        // ИСПРАВЛЕНО: Используем VALID_NAME (два слова), чтобы пройти валидацию ФИО
        String result = model.tryAdd(VALID_NAME, VALID_SERIES, VALID_NUMBER, VALID_CODE, VALID_PHONE, VALID_DATE, "  сМаРт  ");

        assertEquals("= запись добавлена", result);
        assertEquals(1, repository.findAll().size());
    }

    @Test
    @DisplayName("Ошибка домена внутри SimSale должна возвращаться как текст ошибки")
    void tryAdd_DomainExceptionFromSimSale() {
        // Специально передаем пустое ФИО
        String result = model.tryAdd("", VALID_SERIES, VALID_NUMBER, VALID_CODE, VALID_PHONE, VALID_DATE, VALID_TARIFF);

        assertNotEquals("= запись добавлена", result);
        assertTrue(result.contains("ФИО"), "Ошибка должна касаться поля ФИО"); // Проверяем текст ошибки
        assertEquals(0, repository.findAll().size());
    }

    // ==========================================
    // Тесты для метода filtered
    // ==========================================

    @Test
    @DisplayName("Метод filtered должен корректно фильтровать данные")
    void filtered_WorksCorrectly() {
        // Arrange: ВАЖНО проверять, что данные реально добавились!
        String res1 = model.tryAdd("Петров Петр", VALID_SERIES, VALID_NUMBER, VALID_CODE, VALID_PHONE, VALID_DATE, "Безлим");
        String res2 = model.tryAdd("Иванов Иван", VALID_SERIES, VALID_NUMBER, VALID_CODE, VALID_PHONE, VALID_DATE, "Смарт");
        String res3 = model.tryAdd("Сидоров Сидор", VALID_SERIES, VALID_NUMBER, VALID_CODE, VALID_PHONE, VALID_DATE, "Безлим");

        // Проверяем, что подготовка данных прошла успешно
        assertEquals("= запись добавлена", res1);
        assertEquals("= запись добавлена", res2);
        assertEquals("= запись добавлена", res3);
        assertEquals(3, repository.findAll().size(), "В базе должно быть 3 записи");

        // Act & Assert
        // 1. Фильтр только по тарифу
        List<SimSale> byTariff = model.filtered("Безлим", null);
        assertEquals(2, byTariff.size(), "Должно найтись 2 записи с тарифом Безлим");

        // 2. Фильтр только по имени
        List<SimSale> byName = model.filtered(null, "Иванов");
        assertEquals(1, byName.size(), "Должна найтись 1 запись с фамилией Иванов");
        assertEquals("Иванов Иван", byName.getFirst().fullName());

        // 3. Фильтр по имени и тарифу одновременно
        List<SimSale> byBoth = model.filtered("Смарт", "Иванов");
        assertEquals(1, byBoth.size());

        // 4. Фильтр, который ничего не находит
        List<SimSale> byNone = model.filtered("Макси", "Петров");
        assertEquals(0, byNone.size());
    }
}