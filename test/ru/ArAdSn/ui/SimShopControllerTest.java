package ru.ArAdSn.ui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.ArAdSn.app.SimShopModel;
import ru.ArAdSn.domain.SimSale;
import ru.ArAdSn.infrastructure.InMemorySimSaleRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimShopControllerTest {

    private InMemorySimSaleRepository repository;
    private FakeView fakeView;
    private SimShopController controller;

    @BeforeEach
    void setUp() {
        repository = new InMemorySimSaleRepository();
        SimShopModel model = new SimShopModel(repository);
        fakeView = new FakeView();
        controller = new SimShopController(model, fakeView);
    }

    // ==========================================
    // Тесты для метода onAdd()
    // ==========================================

    @Test
    @DisplayName("onAdd: Успешное добавление вызывает clearError и обновляет таблицу")
    void onAdd_Success() {
        // Arrange
        fakeView.formData = new String[]{"Иванов Иван", "1234", "567890", "770-001", "+79991234567", "01.01.2024", "Смарт"};

        // Act
        controller.onAdd();

        // Assert
        assertNull(fakeView.lastError, "Ошибки быть не должно");
        assertEquals(1, repository.findAll().size(), "Запись должна добавиться в базу");
        assertNotNull(fakeView.lastShownTable, "Таблица должна быть обновлена");
        assertEquals(1, fakeView.lastShownTable.size(), "В таблице должна быть 1 запись");
    }

    @Test
    @DisplayName("onAdd: Тариф берется из формы (индекс 6), а не из фильтра")
    void onAdd_TakesTariffFromForm_NotFromFilter() {
        // Arrange
        // В фильтре ставим null (как будто выбрано "Все")
        fakeView.filterTariffValue = null;
        // В форме ставим "Смарт"
        fakeView.formData = new String[]{"Иванов Иван", "1234", "567890", "770-001", "+79991234567", "01.01.2024", "Смарт"};

        // Act
        controller.onAdd();

        // Assert
        assertNull(fakeView.lastError, "Контроллер должен взять тариф из формы, а не из фильтра");
        assertEquals(1, repository.findAll().size());
        assertEquals("Смарт", repository.findAll().getFirst().tariff(), "Тариф должен быть Смарт");
    }

    @Test
    @DisplayName("onAdd: При ошибке валидации вызывается showError, база не меняется")
    void onAdd_Error() {
        // Arrange: Передаем пустое ФИО (невалидные данные)
        fakeView.formData = new String[]{"", "1234", "567890", "770-001", "+79991234567", "01.01.2024", "Смарт"};

        // Act
        controller.onAdd();

        // Assert
        assertNotNull(fakeView.lastError, "Должна быть вызвана ошибка");
        assertTrue(fakeView.lastError.contains("ФИО"), "Текст ошибки должен касаться ФИО");
        assertEquals(0, repository.findAll().size(), "В базу ничего не должно попасть");
    }

    // ==========================================
    // Тесты для событий изменения фильтров
    // ==========================================

    @Test
    @DisplayName("onFilterChanged: Вызывает обновление таблицы и статистики")
    void onFilterChanged_CallsRefresh() {
        // Act
        controller.onFilterChanged();

        // Assert
        assertNotNull(fakeView.lastShownTable, "Метод showTable должен быть вызван");
        assertNotNull(fakeView.lastStatus, "Метод showStatus должен быть вызван");
    }

    @Test
    @DisplayName("onPeriodChanged: Вызывает обновление статистики за период")
    void onPeriodChanged_CallsRefresh() {
        // Act
        controller.onPeriodChanged();

        // Assert
        assertNotNull(fakeView.lastStatus, "Статистика должна обновиться");
        assertEquals(fakeView.periodCount, fakeView.lastPeriodCount, "Количество за период должно быть запрошено у модели");
    }

    // ==========================================
    // Вспомогательный класс FakeView
    // ==========================================

    /**
     * Фейковая реализация View для тестов.
     * Она ничего не рисует на экране, а просто запоминает входные и выходные данные.
     */
    private static class FakeView implements SimShopView {
        // Входные данные (то, что "пользователь" ввел в форму и фильтры)
        String[] formData = new String[7];
        String filterTariffValue = null;
        String filterNameValue = null;
        String statPeriodValue = "День";
        String statTariffValue = "Смарт";

        // Выходные данные (то, что контроллер передал во View)
        String lastError = null;
        List<SimSale> lastShownTable = null;
        String lastStatus = null;
        int lastPeriodCount = -1;
        int lastTariffRevenue = -1;
        List<String> lastTop3 = null;
        int lastUnique = -1;

        // Заглушки для внутренних переменных статистики
        int periodCount = 0;

        @Override
        public String[] formValues() {
            return formData;
        }

        @Override
        public String filterTariff() {
            return filterTariffValue;
        }

        @Override
        public String filterName() {
            return filterNameValue;
        }

        @Override
        public String statPeriod() {
            return statPeriodValue;
        }

        @Override
        public String statTariff() {
            return statTariffValue;
        }

        @Override
        public void showTable(List<SimSale> list) {
            this.lastShownTable = list;
        }

        @Override
        public void showStatus(int shown, int total, int revenue, String average) {
            this.lastStatus = String.format("Показано: %d из %d | Выручка: %d | Средний чек: %s", shown, total, revenue, average);
        }

        @Override
        public void showPeriodCount(int n) {
            this.lastPeriodCount = n;
        }

        @Override
        public void showTariffRevenue(int sum) {
            this.lastTariffRevenue = sum;
        }

        @Override
        public void showTop3(List<String> lines) {
            this.lastTop3 = lines;
        }

        @Override
        public void showUnique(int n) {
            this.lastUnique = n;
        }

        @Override
        public void showError(String message) {
            this.lastError = message;
        }

        @Override
        public void clearError() {
            this.lastError = null;
        }
    }
}