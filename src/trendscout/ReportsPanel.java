
package trendscout;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;

import java.math.BigDecimal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;

import java.time.LocalDate;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class ReportsPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // MIDNIGHT BLUE AND PURPLE THEME

    private static final Color BACKGROUND = new Color(15, 17, 27);
    private static final Color CARD = new Color(27, 29, 43);
    private static final Color CARD_LIGHT = new Color(37, 39, 56);
    private static final Color PURPLE = new Color(169, 104, 255);
    private static final Color PINK = new Color(238, 104, 190);
    private static final Color GREEN = new Color(75, 210, 160);
    private static final Color RED = new Color(225, 91, 117);
    private static final Color WHITE = new Color(245, 245, 255);
    private static final Color MUTED = new Color(165, 168, 190);
    private static final Color BORDER = new Color(54, 56, 75);

    // SEPARATE MONTH AND YEAR SELECTORS FOR EACH REPORT

    private JComboBox<String> trendingMonthCombo;
    private JComboBox<Integer> trendingYearCombo;

    private JComboBox<String> promotionMonthCombo;
    private JComboBox<Integer> promotionYearCombo;

    // REPORT TABLES

    private JTable trendingTable;
    private JTable promotionTable;

    private DefaultTableModel trendingModel;
    private DefaultTableModel promotionModel;

    private JLabel trendingStatusLabel;
    private JLabel promotionStatusLabel;

    public ReportsPanel() {

        setLayout(new BorderLayout(0, 18));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);
        add(createReportsContent(), BorderLayout.CENTER);
    }

    // HEADER

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("TrendScout Reports");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(WHITE);

        JLabel subtitle = new JLabel(
                "Analyze product trends and affiliate promotion performance."
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);

        heading.add(title);
        heading.add(Box.createVerticalStrut(7));
        heading.add(subtitle);

        header.add(heading, BorderLayout.WEST);

        return header;
    }

    // REPORT CONTENT

    private JPanel createReportsContent() {

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);

        JTabbedPane tabs = new JTabbedPane();

        tabs.setFont(new Font("SansSerif", Font.BOLD, 12));
        tabs.setBackground(CARD);
        tabs.setForeground(WHITE);

        tabs.addTab(
                "Trending Product Discovery",
                createTrendingReport()
        );

        tabs.addTab(
                "Affiliate Promotion Performance",
                createPromotionReport()
        );

        content.add(tabs, BorderLayout.CENTER);

        return content;
    }

    // MONTH AND YEAR FILTER

    private JPanel createFilterPanel(
            JComboBox<String> monthCombo,
            JComboBox<Integer> yearCombo,
            Runnable generateAction) {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setOpaque(false);

        JLabel monthLabel = new JLabel("Month:");
        monthLabel.setForeground(MUTED);
        monthLabel.setFont(new Font("SansSerif", Font.BOLD, 11));

        String[] months = {
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        };

        monthCombo.setModel(new DefaultComboBoxModel<>(months));
        styleCombo(monthCombo);

        JLabel yearLabel = new JLabel("Year:");
        yearLabel.setForeground(MUTED);
        yearLabel.setFont(new Font("SansSerif", Font.BOLD, 11));

        Integer[] years = new Integer[12];

        for (int i = 0; i < years.length; i++) {
            years[i] = 2024 + i;
        }

        yearCombo.setModel(new DefaultComboBoxModel<>(years));
        styleCombo(yearCombo);

        LocalDate today = LocalDate.now();

        monthCombo.setSelectedIndex(today.getMonthValue() - 1);
        yearCombo.setSelectedItem(today.getYear());

        JButton generateButton = new JButton("Generate Report");
        styleButton(generateButton, PURPLE);

        generateButton.addActionListener(e -> generateAction.run());

        panel.add(monthLabel);
        panel.add(monthCombo);
        panel.add(yearLabel);
        panel.add(yearCombo);
        panel.add(generateButton);

        return panel;
    }

    // TRENDING PRODUCT DISCOVERY REPORT

    private JPanel createTrendingReport() {

        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(15, 5, 5, 5));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel description = new JLabel(
                "Monthly analysis of product trend observations and opportunities."
        );

        description.setFont(new Font("SansSerif", Font.PLAIN, 11));
        description.setForeground(MUTED);

        trendingMonthCombo = new JComboBox<>();
        trendingYearCombo = new JComboBox<>();

        JPanel filter = createFilterPanel(
                trendingMonthCombo,
                trendingYearCombo,
                this::generateTrendingReport
        );

        top.add(description, BorderLayout.NORTH);
        top.add(filter, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);

        String[] columns = {
                "Product ID",
                "Product Name",
                "Category",
                "Observation Count",
                "Average Trend Score",
                "Latest Trend Score",
                "Trend Score Change",
                "Opportunity Score"
        };

        trendingModel = createReadOnlyModel(columns);

        trendingTable = createReportTable(trendingModel);

        JScrollPane scrollPane = new JScrollPane(trendingTable);
        styleScrollPane(scrollPane);

        trendingStatusLabel = createStatusLabel(
                "Select a month and year, then generate the report."
        );

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(trendingStatusLabel, BorderLayout.SOUTH);

        return panel;
    }

    // GENERATE TRENDING REPORT

    private void generateTrendingReport() {

        trendingModel.setRowCount(0);

        int month = trendingMonthCombo.getSelectedIndex() + 1;
        int year = (Integer) trendingYearCombo.getSelectedItem();

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.plusMonths(1);

        String sql =
                "SELECT " +
                "p.product_id, " +
                "p.product_name, " +
                "p.category, " +

                "COUNT(t.observation_id) AS observation_count, " +

                "AVG(t.trend_score) AS average_trend_score, " +

                "(SELECT t2.trend_score " +
                " FROM TrendObservation t2 " +
                " WHERE t2.product_id = p.product_id " +
                " AND t2.observation_date >= ? " +
                " AND t2.observation_date < ? " +
                " ORDER BY t2.observation_date DESC, " +
                " t2.observation_id DESC LIMIT 1) AS latest_trend_score, " +

                "((SELECT t3.trend_score " +
                "  FROM TrendObservation t3 " +
                "  WHERE t3.product_id = p.product_id " +
                "  AND t3.observation_date >= ? " +
                "  AND t3.observation_date < ? " +
                "  ORDER BY t3.observation_date DESC, " +
                "  t3.observation_id DESC LIMIT 1) " +

                " - " +

                " (SELECT t4.trend_score " +
                "  FROM TrendObservation t4 " +
                "  WHERE t4.product_id = p.product_id " +
                "  AND t4.observation_date >= ? " +
                "  AND t4.observation_date < ? " +
                "  ORDER BY t4.observation_date ASC, " +
                "  t4.observation_id ASC LIMIT 1)) AS trend_change, " +

                "(SELECT pa.opportunity_score " +
                " FROM ProductAssessment pa " +
                " WHERE pa.product_id = p.product_id " +
                " AND pa.assessment_date < ? " +
                " ORDER BY pa.assessment_date DESC, " +
                " pa.assessment_id DESC LIMIT 1) AS opportunity_score " +

                "FROM Product p " +

                "LEFT JOIN TrendObservation t " +
                "ON p.product_id = t.product_id " +
                "AND t.observation_date >= ? " +
                "AND t.observation_date < ? " +

                "GROUP BY p.product_id, p.product_name, p.category " +

                "ORDER BY average_trend_score DESC, p.product_name ASC";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            Date startDate = Date.valueOf(start);
            Date endDate = Date.valueOf(end);

            // Latest trend score subquery.

            statement.setDate(1, startDate);
            statement.setDate(2, endDate);

            // Latest score in trend change calculation.

            statement.setDate(3, startDate);
            statement.setDate(4, endDate);

            // First score in trend change calculation.

            statement.setDate(5, startDate);
            statement.setDate(6, endDate);

            // Latest assessment available before next month.

            statement.setDate(7, endDate);

            // Monthly observation count and average.

            statement.setDate(8, startDate);
            statement.setDate(9, endDate);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    int observationCount =
                            result.getInt("observation_count");

                    BigDecimal average =
                            result.getBigDecimal("average_trend_score");

                    BigDecimal latest =
                            result.getBigDecimal("latest_trend_score");

                    BigDecimal change =
                            result.getBigDecimal("trend_change");

                    BigDecimal opportunity =
                            result.getBigDecimal("opportunity_score");

                    Object[] row = {
                            result.getInt("product_id"),
                            result.getString("product_name"),
                            result.getString("category"),
                            observationCount,
                            formatDecimal(average),
                            formatDecimal(latest),
                            formatDecimal(change),
                            formatDecimal(opportunity)
                    };

                    trendingModel.addRow(row);
                }
            }

            trendingStatusLabel.setText(
                    "Report generated for " +
                    trendingMonthCombo.getSelectedItem() + " " + year +
                    " | " + trendingModel.getRowCount() +
                    " products displayed."
            );

        } catch (Exception e) {

            showError(
                    "Unable to generate trending product report.\n" +
                    e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // AFFILIATE PROMOTION PERFORMANCE REPORT

    private JPanel createPromotionReport() {

        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(15, 5, 5, 5));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel description = new JLabel(
                "Monthly summary of affiliate campaigns and promotional results."
        );

        description.setFont(new Font("SansSerif", Font.PLAIN, 11));
        description.setForeground(MUTED);

        promotionMonthCombo = new JComboBox<>();
        promotionYearCombo = new JComboBox<>();

        JPanel filter = createFilterPanel(
                promotionMonthCombo,
                promotionYearCombo,
                this::generatePromotionReport
        );

        top.add(description, BorderLayout.NORTH);
        top.add(filter, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);

        String[] columns = {
                "Product",
                "Affiliate Offer",
                "Provider",
                "Campaign",
                "Promotions",
                "Clicks",
                "Orders",
                "Units Sold",
                "Sales Value (PHP)",
                "Commission (PHP)",
                "Conversion Rate (%)"
        };

        promotionModel = createReadOnlyModel(columns);

        promotionTable = createReportTable(promotionModel);

        JScrollPane scrollPane = new JScrollPane(promotionTable);
        styleScrollPane(scrollPane);

        promotionStatusLabel = createStatusLabel(
                "Select a month and year, then generate the report."
        );

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(promotionStatusLabel, BorderLayout.SOUTH);

        return panel;
    }

    // GENERATE PROMOTION REPORT

    private void generatePromotionReport() {

        promotionModel.setRowCount(0);

        int month = promotionMonthCombo.getSelectedIndex() + 1;
        int year = (Integer) promotionYearCombo.getSelectedItem();

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.plusMonths(1);

        String sql =
                "SELECT " +

                "p.product_id, " +
                "pr.product_name, " +

                "p.offer_id, " +
                "a.offer_name, " +
                "a.affiliate_provider, " +

                "p.campaign_id, " +
                "c.campaign_name, " +

                "COUNT(p.promotion_id) AS promotion_count, " +

                "SUM(p.clicks_count) AS total_clicks, " +
                "SUM(p.orders_count) AS total_orders, " +
                "SUM(p.units_sold) AS total_units_sold, " +

                "SUM(p.sales_value) AS total_sales_value, " +

                "SUM(p.commission_earned) AS total_commission, " +

                "ROUND(" +
                "CASE " +
                "WHEN SUM(p.clicks_count) = 0 THEN 0 " +
                "ELSE SUM(p.orders_count) * 100.0 / " +
                "SUM(p.clicks_count) " +
                "END, 2) AS conversion_rate " +

                "FROM Promotion p " +

                "INNER JOIN Product pr " +
                "ON p.product_id = pr.product_id " +

                "INNER JOIN AffiliateOffer a " +
                "ON p.offer_id = a.offer_id " +

                "INNER JOIN Campaign c " +
                "ON p.campaign_id = c.campaign_id " +

                "WHERE p.promotion_date >= ? " +
                "AND p.promotion_date < ? " +

                "GROUP BY " +
                "p.product_id, pr.product_name, " +
                "p.offer_id, a.offer_name, a.affiliate_provider, " +
                "p.campaign_id, c.campaign_name " +

                "ORDER BY total_sales_value DESC";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setDate(1, Date.valueOf(start));
            statement.setDate(2, Date.valueOf(end));

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Object[] row = {
                            result.getString("product_name"),
                            result.getString("offer_name"),
                            result.getString("affiliate_provider"),
                            result.getString("campaign_name"),
                            result.getInt("promotion_count"),
                            result.getLong("total_clicks"),
                            result.getLong("total_orders"),
                            result.getLong("total_units_sold"),
                            formatDecimal(
                                    result.getBigDecimal("total_sales_value")
                            ),
                            formatDecimal(
                                    result.getBigDecimal("total_commission")
                            ),
                            formatDecimal(
                                    result.getBigDecimal("conversion_rate")
                            )
                    };

                    promotionModel.addRow(row);
                }
            }

            promotionStatusLabel.setText(
                    "Report generated for " +
                    promotionMonthCombo.getSelectedItem() + " " + year +
                    " | " + promotionModel.getRowCount() +
                    " product/offer/campaign combinations displayed."
            );

        } catch (Exception e) {

            showError(
                    "Unable to generate affiliate promotion report.\n" +
                    e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // READ-ONLY TABLE MODEL

    private DefaultTableModel createReadOnlyModel(String[] columns) {

        return new DefaultTableModel(columns, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // TABLE DESIGN WITH NUMERIC SORTING

    private JTable createReportTable(DefaultTableModel model) {

        JTable table = new JTable(model);

        table.setRowHeight(35);
        table.setFont(new Font("SansSerif", Font.PLAIN, 11));

        table.setForeground(WHITE);
        table.setBackground(CARD);
        table.setGridColor(BORDER);

        table.setSelectionBackground(new Color(75, 55, 110));
        table.setSelectionForeground(WHITE);

        // Enable sorting when clicking table headers.
        TableRowSorter<DefaultTableModel> sorter =
                new TableRowSorter<>(model);

        // These columns contain numerical values and must be
        // compared numerically instead of alphabetically.
        String[] numericColumns = {
                "Product ID",
                "Observation Count",
                "Average Trend Score",
                "Latest Trend Score",
                "Trend Score Change",
                "Opportunity Score",
                "Promotions",
                "Clicks",
                "Orders",
                "Units Sold",
                "Sales Value (PHP)",
                "Commission (PHP)",
                "Conversion Rate (%)"
        };

        for (int column = 0; column < model.getColumnCount(); column++) {

            String columnName = model.getColumnName(column);

            for (String numericColumn : numericColumns) {

                if (columnName.equals(numericColumn)) {

                    sorter.setComparator(
                            column,
                            this::compareNumericValues
                    );

                    break;
                }
            }
        }

        table.setRowSorter(sorter);

        table.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );

        table.getTableHeader().setBackground(CARD_LIGHT);
        table.getTableHeader().setForeground(WHITE);

        table.getTableHeader().setPreferredSize(
                new Dimension(0, 38)
        );

        return table;
    }

    // NUMERIC VALUE COMPARISON FOR TABLE SORTING

    private int compareNumericValues(Object first, Object second) {

        boolean firstMissing = first == null ||
                first.toString().trim().equalsIgnoreCase("N/A");

        boolean secondMissing = second == null ||
                second.toString().trim().equalsIgnoreCase("N/A");

        if (firstMissing && secondMissing) {
            return 0;
        }

        if (firstMissing) {
            return -1;
        }

        if (secondMissing) {
            return 1;
        }

        try {

            BigDecimal firstNumber =
                    new BigDecimal(first.toString().replace(",", "").trim());

            BigDecimal secondNumber =
                    new BigDecimal(second.toString().replace(",", "").trim());

            return firstNumber.compareTo(secondNumber);

        } catch (NumberFormatException e) {

            return first.toString().compareToIgnoreCase(second.toString());
        }
    }

    // SCROLL PANE DESIGN

    private void styleScrollPane(JScrollPane scrollPane) {

        scrollPane.setBorder(
                BorderFactory.createLineBorder(BORDER)
        );

        scrollPane.getViewport().setBackground(CARD);

        scrollPane.getHorizontalScrollBar().setUnitIncrement(15);
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);
    }

    // STATUS LABEL

    private JLabel createStatusLabel(String message) {

        JLabel label = new JLabel(message);

        label.setFont(new Font("SansSerif", Font.PLAIN, 11));
        label.setForeground(MUTED);

        return label;
    }

    // FORMAT DECIMAL VALUES

    private String formatDecimal(BigDecimal value) {

        if (value == null) {
            return "N/A";
        }

        return value.setScale(
                2,
                java.math.RoundingMode.HALF_UP
        ).toPlainString();
    }

    // COMBOBOX DESIGN

    private void styleCombo(JComboBox<?> combo) {

        combo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        combo.setForeground(WHITE);
        combo.setBackground(CARD_LIGHT);

        combo.setPreferredSize(new Dimension(125, 32));
    }

    // BUTTON DESIGN

    private void styleButton(JButton button, Color color) {

        button.setFont(new Font("SansSerif", Font.BOLD, 11));
        button.setForeground(WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);

        button.setBorder(
                new EmptyBorder(9, 15, 9, 15)
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }

    // CARD DESIGN

    private JPanel createCard() {

        JPanel panel = new JPanel();

        panel.setBackground(CARD);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(15, 17, 15, 17)
                )
        );

        return panel;
    }

    // ERROR MESSAGE

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Report Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
