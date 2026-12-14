package ru.ArAdSn.ui;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import ru.ArAdSn.domain.SimSale;
import ru.ArAdSn.domain.TariffCatalog;

public class SwingSimShopView extends JFrame implements SimShopView {

    // ---------- форма ----------
    private final JTextField fullNameField = new JTextField(20);
    private final JTextField seriesField   = new JTextField(6);
    private final JTextField numberField   = new JTextField(8);
    private final JTextField codeField     = new JTextField(6);
    private final JTextField phoneField    = new JTextField(14);
    private final JTextField dateField     = new JTextField(10);

    // тарифы из каталога
    private final JComboBox<String> formTariffCombo =
            new JComboBox<>(formTariffs());
    private final JButton addButton   = new JButton("Оформить");
    private final JLabel  errorLabel  = new JLabel(" ");

    // ---------- фильтры ----------
    private final JComboBox<String> filterTariffCombo =
            new JComboBox<>(filterTariffs());          // "Все" + каталог
    private final JTextField filterNameField = new JTextField(15);

    // ---------- таблица ----------
    private final SalesTableModel tableModel = new SalesTableModel();
    private final JTable table = new JTable(tableModel);

    // ---------- статистика ----------
    private final JComboBox<String> statPeriodCombo =
            new JComboBox<>(new String[]{"День", "Неделя", "Месяц", "Год"});
    private final JLabel periodCountLabel = new JLabel("0");

    private final JComboBox<String> statTariffCombo =
            new JComboBox<>(formTariffs());            // тарифы из каталога
    private final JLabel tariffRevenueLabel = new JLabel("0");
    private final JLabel top3Label          = new JLabel("—");
    private final JLabel uniqueLabel        = new JLabel("0");

    // ---------- статус ----------
    private final JLabel statusLabel = new JLabel(" ");

    private SimShopListener listener;

    public SwingSimShopView() {
        super("Салон связи. Оформление SIM-карт");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        buildUi();
        wireListeners();
        pack();
    }

    public void setListener(SimShopListener listener) {
        this.listener = listener;
    }

    // =====================================================================
    //  Тарифы: единый источник — TariffCatalog (никакого хардкода в UI)
    // =====================================================================

    private static String[] formTariffs() {
        return TariffCatalog.all().toArray(String[]::new);
    }

    private static String[] filterTariffs() {
        List<String> items = new ArrayList<>();
        items.add("Все");
        items.addAll(TariffCatalog.all());
        return items.toArray(String[]::new);
    }

    // =====================================================================
    //  Разметка
    // =====================================================================

    private void buildUi() {
        setLayout(new BorderLayout(6, 6));
        add(buildFormPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Оформление"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 4, 2, 4);
        gbc.anchor = GridBagConstraints.WEST;

        // колонки 0–5: поля ввода
        addLabeled(form, gbc, 0, 0, "ФИО:", fullNameField);
        addLabeled(form, gbc, 0, 2, "Серия:", seriesField);
        addLabeled(form, gbc, 0, 4, "Номер:", numberField);

        addLabeled(form, gbc, 1, 0, "Код подразделения:", codeField);
        addLabeled(form, gbc, 1, 2, "Телефон:", phoneField);
        addLabeled(form, gbc, 1, 4, "Дата (dd.MM.yyyy):", dateField);

        // колонки 6–7: тариф и кнопка
        gbc.gridx = 6; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.NONE;
        form.add(new JLabel("Тариф:"), gbc);

        gbc.gridx = 7;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(formTariffCombo, gbc);

        gbc.gridx = 7; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        form.add(addButton, gbc);

        // строка ошибок на всю ширину
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 8;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        errorLabel.setForeground(Color.RED);
        form.add(errorLabel, gbc);

        return form;
    }

    private void addLabeled(JPanel panel, GridBagConstraints gbc,
                            int row, int col, String text, JComponent field) {
        gbc.gridx = col; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(text), gbc);
        gbc.gridx = col + 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);
    }

    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(6, 6));
        center.add(buildFilterPanel(), BorderLayout.NORTH);
        center.add(buildTablePanel(), BorderLayout.CENTER);
        center.add(buildStatsPanel(), BorderLayout.EAST);
        return center;
    }

    private JPanel buildFilterPanel() {
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filters.setBorder(BorderFactory.createTitledBorder("Фильтры"));

        filters.add(new JLabel("Тариф:"));
        filters.add(filterTariffCombo);
        filters.add(new JLabel("ФИО содержит:"));
        filters.add(filterNameField);

        return filters;
    }

    private JPanel buildTablePanel() {
        table.setAutoCreateRowSorter(false);
        table.setFillsViewportHeight(true);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Продажи"));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildStatsPanel() {
        JPanel stats = new JPanel(new GridBagLayout());
        stats.setBorder(BorderFactory.createTitledBorder("Статистика"));
        stats.setPreferredSize(new Dimension(260, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- За период ---
        JPanel periodCard = new JPanel(new BorderLayout(4, 4));
        periodCard.setBorder(BorderFactory.createTitledBorder("За период"));
        periodCard.add(statPeriodCombo, BorderLayout.NORTH);
        periodCountLabel.setFont(periodCountLabel.getFont().deriveFont(Font.BOLD, 18f));
        periodCountLabel.setHorizontalAlignment(SwingConstants.CENTER);
        periodCard.add(periodCountLabel, BorderLayout.CENTER);

        // --- Выручка по тарифу ---
        JPanel tariffCard = new JPanel(new BorderLayout(4, 4));
        tariffCard.setBorder(BorderFactory.createTitledBorder("Выручка по тарифу"));
        tariffCard.add(statTariffCombo, BorderLayout.NORTH);
        tariffRevenueLabel.setFont(tariffRevenueLabel.getFont().deriveFont(Font.BOLD, 18f));
        tariffRevenueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        tariffCard.add(tariffRevenueLabel, BorderLayout.CENTER);

        // --- Топ-3 + уникальные клиенты ---
        JPanel topCard = new JPanel(new BorderLayout(4, 4));
        topCard.setBorder(BorderFactory.createTitledBorder("Топ-3 тарифа"));
        JPanel topInner = new JPanel(new BorderLayout());
        top3Label.setVerticalAlignment(SwingConstants.TOP);
        top3Label.setHorizontalAlignment(SwingConstants.LEFT);
        topInner.add(top3Label, BorderLayout.NORTH);

        JPanel uniqueRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        uniqueRow.add(new JLabel("Уникальных клиентов:"));
        uniqueLabel.setFont(uniqueLabel.getFont().deriveFont(Font.BOLD));
        uniqueRow.add(uniqueLabel);
        topInner.add(uniqueRow, BorderLayout.SOUTH);
        topCard.add(topInner, BorderLayout.CENTER);

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 1; gbc.weighty = 0;
        stats.add(periodCard, gbc);

        gbc.gridy = 1;
        stats.add(tariffCard, gbc);

        gbc.gridy = 2;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        stats.add(topCard, gbc);

        return stats;
    }

    private JPanel buildStatusBar() {
        JPanel status = new JPanel(new BorderLayout());
        status.setBorder(BorderFactory.createEtchedBorder());
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        status.add(statusLabel, BorderLayout.CENTER);
        return status;
    }

    // =====================================================================
    //  Слушатели
    // =====================================================================

    private void wireListeners() {
        addButton.addActionListener(_ -> fire(SimShopListener::onAdd));
        filterTariffCombo.addActionListener(_ -> fire(SimShopListener::onFilterChanged));
        filterNameField.addActionListener(_ -> fire(SimShopListener::onFilterChanged));
        statPeriodCombo.addActionListener(_ -> fire(SimShopListener::onPeriodChanged));
        statTariffCombo.addActionListener(_ -> fire(SimShopListener::onStatTariffChanged));
    }

    private void fire(java.util.function.Consumer<SimShopListener> action) {
        if (listener != null) {
            action.accept(listener);
        }
    }

    // =====================================================================
    //  SimShopView — контракт
    // =====================================================================

    @Override
    public String[] formValues() {
        return new String[]{
                fullNameField.getText(),
                seriesField.getText(),
                numberField.getText(),
                codeField.getText(),
                phoneField.getText(),
                dateField.getText(),
                String.valueOf(formTariffCombo.getSelectedItem())
        };
    }

    @Override
    public String filterTariff() {
        Object sel = filterTariffCombo.getSelectedItem();
        return sel == null || "Все".equals(sel) ? null : String.valueOf(sel);
    }

    @Override
    public String filterName() {
        String text = filterNameField.getText();
        return text == null || text.isBlank() ? null : text.trim();
    }

    @Override
    public String statPeriod() {
        return String.valueOf(statPeriodCombo.getSelectedItem());
    }

    @Override
    public String statTariff() {
        return String.valueOf(statTariffCombo.getSelectedItem());
    }

    @Override
    public void showTable(List<SimSale> list) {
        tableModel.setRows(list);
    }

    @Override
    public void showStatus(int shown, int total, int revenue, String average) {
        statusLabel.setText(String.format(
                "Показано: %d из %d | Выручка: %d | Средний чек: %s",
                shown, total, revenue, average));
    }

    @Override
    public void showPeriodCount(int n) {
        periodCountLabel.setText(String.valueOf(n));
    }

    @Override
    public void showTariffRevenue(int sum) {
        tariffRevenueLabel.setText(String.valueOf(sum));
    }

    @Override
    public void showTop3(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            top3Label.setText("—");
        } else {
            top3Label.setText("<html>" + String.join("<br>", lines) + "</html>");
        }
    }

    @Override
    public void showUnique(int n) {
        uniqueLabel.setText(String.valueOf(n));
    }

    @Override
    public void showError(String message) {
        errorLabel.setText(message == null ? " " : message);
    }

    @Override
    public void clearError() {
        errorLabel.setText(" ");
    }

    // =====================================================================
    //  Модель таблицы
    // =====================================================================

    private static class SalesTableModel extends AbstractTableModel {

        private final String[] columns = {
                "Дата", "ФИО", "Серия", "Номер", "Код", "Телефон", "Тариф", "Цена"
        };

        private List<SimSale> rows = new ArrayList<>();

        void setRows(List<SimSale> newRows) {
            this.rows = newRows == null ? new ArrayList<>() : new ArrayList<>(newRows);
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            SimSale s = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> s.date();
                case 1 -> s.fullName();
                case 2 -> s.passportSeries();
                case 3 -> s.passportNumber();
                case 4 -> s.departmentCode();
                case 5 -> s.phone();
                case 6 -> s.tariff();
                case 7 -> s.price();
                default -> "";
            };
        }
    }
}