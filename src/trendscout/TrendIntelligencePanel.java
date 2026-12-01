package trendscout;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.BasicStroke;
import java.awt.geom.Arc2D;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.border.EmptyBorder;

public class TrendIntelligencePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private JTable observationTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private RadialOverviewPanel radialOverviewPanel;

    // MIDNIGHT BLUE AND PURPLE THEME
    private final Color NAVY = new Color(11, 13, 22);
    private final Color BACKGROUND = new Color(15, 17, 27);
    private final Color CARD = new Color(27, 29, 43);
    private final Color CARD_LIGHT = new Color(34, 36, 52);

    private final Color PURPLE = new Color(169, 104, 255);
    private final Color PURPLE_DARK = new Color(121, 85, 217);
    private final Color RED = new Color(225, 91, 117);

    private final Color TEXT = new Color(245, 245, 255);
    private final Color MUTED = new Color(165, 168, 190);
    private final Color BORDER = new Color(52, 54, 74);

    public TrendIntelligencePanel() {

        setLayout(new BorderLayout(20, 20));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        // PAGE HEADER
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Trend Intelligence");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Monitor product trends, platform activity, and engagement."
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(7));
        headerPanel.add(subtitle);

        // NEW: CONCENTRIC RADIAL TREND OVERVIEW
        radialOverviewPanel = new RadialOverviewPanel();

        JPanel headerOverviewPanel = new JPanel(
            new BorderLayout(15, 0)
        );

        headerOverviewPanel.setOpaque(false);
        headerOverviewPanel.add(headerPanel, BorderLayout.WEST);
        headerOverviewPanel.add(radialOverviewPanel, BorderLayout.EAST);

        // TOOLBAR
        JPanel toolbar = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 10)
        );

        toolbar.setOpaque(false);

        JButton addButton = createButton("+ Add New", PURPLE);
        JButton updateButton = createButton("Update", PURPLE_DARK);
        JButton deleteButton = createButton("Delete", RED);
        JButton searchButton = createButton("Search", PURPLE);
        JButton refreshButton = createButton("Refresh", CARD_LIGHT);

        searchField = new JTextField(18);
        searchField.setPreferredSize(new Dimension(190, 36));
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setBackground(CARD_LIGHT);
        searchField.setForeground(TEXT);
        searchField.setCaretColor(TEXT);

        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            new EmptyBorder(5, 8, 5, 8)
        ));

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setForeground(TEXT);
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        toolbar.add(addButton);
        toolbar.add(updateButton);
        toolbar.add(deleteButton);
        toolbar.add(searchLabel);
        toolbar.add(searchField);
        toolbar.add(searchButton);
        toolbar.add(refreshButton);

        // TABLE COLUMNS
        String[] columns = {
            "Observation ID",
            "Product ID",
            "Product Name",
            "Observation Date",
            "Platform",
            "Trend Score",
            "Views",
            "Likes"
        };

        // TABLE MODEL
        tableModel = new DefaultTableModel(columns, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {

                if (columnIndex == 0 || columnIndex == 1) {
                    return Integer.class;
                }

                if (columnIndex == 5) {
                    return BigDecimal.class;
                }

                if (columnIndex == 6 || columnIndex == 7) {
                    return Long.class;
                }

                if (columnIndex == 3) {
                    return Date.class;
                }

                return String.class;
            }
        };

        // CREATE TABLE
        observationTable = new JTable(tableModel);

        // ENABLE NUMERICAL SORTING
        observationTable.setAutoCreateRowSorter(true);

        // LEFT ALIGN TABLE VALUES
        DefaultTableCellRenderer leftRenderer =
            new DefaultTableCellRenderer();

        leftRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        leftRenderer.setBackground(CARD);
        leftRenderer.setForeground(TEXT);

        observationTable.setDefaultRenderer(
            Object.class, leftRenderer
        );

        observationTable.setDefaultRenderer(
            Integer.class, leftRenderer
        );

        observationTable.setDefaultRenderer(
            BigDecimal.class, leftRenderer
        );

        observationTable.setDefaultRenderer(
            Long.class, leftRenderer
        );

        observationTable.setDefaultRenderer(
            Date.class, leftRenderer
        );

        // TABLE DESIGN
        observationTable.setRowHeight(38);

        observationTable.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        observationTable.setForeground(TEXT);
        observationTable.setBackground(CARD);
        observationTable.setFillsViewportHeight(true);

        observationTable.setSelectionBackground(
            new Color(65, 54, 91)
        );

        observationTable.setSelectionForeground(TEXT);
        observationTable.setGridColor(BORDER);
        observationTable.setShowGrid(true);

        observationTable.setAutoResizeMode(
            JTable.AUTO_RESIZE_ALL_COLUMNS
        );

        // TABLE HEADER DESIGN
        JTableHeader tableHeader = observationTable.getTableHeader();

        tableHeader.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        tableHeader.setBackground(CARD_LIGHT);
        tableHeader.setForeground(TEXT);
        tableHeader.setOpaque(true);
        tableHeader.setPreferredSize(new Dimension(0, 42));
        tableHeader.setReorderingAllowed(false);

        // SCROLL PANE
        JScrollPane scrollPane = new JScrollPane(observationTable);

        scrollPane.setBorder(
            BorderFactory.createLineBorder(BORDER)
        );

        scrollPane.getViewport().setBackground(CARD);

        // TABLE PANEL
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(CARD);

        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            new EmptyBorder(12, 12, 12, 12)
        ));

        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // PAGE LAYOUT
        JPanel topPanel = new JPanel(
            new BorderLayout(0, 15)
        );

        topPanel.setOpaque(false);
        topPanel.add(headerOverviewPanel, BorderLayout.NORTH);
        topPanel.add(toolbar, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addObservation());
        updateButton.addActionListener(e -> updateObservation());
        deleteButton.addActionListener(e -> deleteObservation());
        searchButton.addActionListener(e -> searchObservations());

        searchField.addActionListener(e -> searchObservations());

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadObservations();
        });

        // LOAD DATABASE RECORDS
        loadObservations();
    }

    // BUTTON DESIGN
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 18, 10, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);

        return button;
    }

    // STYLE INPUT FIELDS
    private void styleInputField(JTextField field) {

        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBackground(CARD_LIGHT);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);

        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            new EmptyBorder(6, 8, 6, 8)
        ));
    }

    // CREATE FORM PANEL
    private JPanel createFormPanel() {

        JPanel form = new JPanel(
            new GridLayout(0, 2, 10, 12)
        );

        form.setBackground(CARD);
        form.setBorder(new EmptyBorder(12, 12, 12, 12));

        return form;
    }

    // ADD LABEL TO FORM
    private void addFormField(
        JPanel form, String label, JTextField field
    ) {

        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setForeground(TEXT);
        fieldLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        styleInputField(field);

        form.add(fieldLabel);
        form.add(field);
    }

    // LOAD ALL OBSERVATIONS
    private void loadObservations() {

        tableModel.setRowCount(0);

        String sql =
            "SELECT t.observation_id, t.product_id, p.product_name, " +
            "t.observation_date, t.platform_name, t.trend_score, " +
            "t.views_count, t.likes_count " +
            "FROM TrendObservation t " +
            "INNER JOIN Product p ON t.product_id = p.product_id " +
            "ORDER BY t.observation_id ASC";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showDatabaseError("Could not connect to the database.");
                return;
            }

            try (
                PreparedStatement statement =
                    connection.prepareStatement(sql);

                ResultSet result = statement.executeQuery()
            ) {

                while (result.next()) {
                    addResultRow(result);
                }
            }

        } catch (SQLException e) {
            showDatabaseError(e.getMessage());
        }

        updateTrendOverview();
    }

    // ADD DATABASE RECORD TO TABLE
    private void addResultRow(ResultSet result) throws SQLException {

        Object[] row = {
            result.getInt("observation_id"),
            result.getInt("product_id"),
            result.getString("product_name"),
            result.getDate("observation_date"),
            result.getString("platform_name"),
            result.getBigDecimal("trend_score"),
            result.getLong("views_count"),
            result.getLong("likes_count")
        };

        tableModel.addRow(row);
    }

    // SEARCH OBSERVATIONS
    private void searchObservations() {

        tableModel.setRowCount(0);

        String keyword = searchField.getText().trim();

        String sql =
            "SELECT t.observation_id, t.product_id, p.product_name, " +
            "t.observation_date, t.platform_name, t.trend_score, " +
            "t.views_count, t.likes_count " +
            "FROM TrendObservation t " +
            "INNER JOIN Product p ON t.product_id = p.product_id " +
            "WHERE p.product_name LIKE ? " +
            "OR t.platform_name LIKE ? " +
            "OR CAST(t.observation_id AS CHAR) LIKE ? " +
            "OR CAST(t.product_id AS CHAR) LIKE ? " +
            "ORDER BY t.observation_id ASC";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showDatabaseError("Could not connect to the database.");
                return;
            }

            try (
                PreparedStatement statement =
                    connection.prepareStatement(sql)
            ) {

                String searchValue = "%" + keyword + "%";

                statement.setString(1, searchValue);
                statement.setString(2, searchValue);
                statement.setString(3, searchValue);
                statement.setString(4, searchValue);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {
                        addResultRow(result);
                    }
                }
            }

        } catch (SQLException e) {
            showDatabaseError(e.getMessage());
        }
    }

    // ADD OBSERVATION
    private void addObservation() {

        JTextField productIdField = new JTextField();
        JTextField dateField = new JTextField("2026-10-01");
        JTextField platformField = new JTextField("TikTok");
        JTextField scoreField = new JTextField();
        JTextField viewsField = new JTextField("0");
        JTextField likesField = new JTextField("0");

        JPanel form = createFormPanel();

        addFormField(form, "Product ID:", productIdField);
        addFormField(form, "Observation Date (YYYY-MM-DD):", dateField);
        addFormField(form, "Platform:", platformField);
        addFormField(form, "Trend Score:", scoreField);
        addFormField(form, "Views:", viewsField);
        addFormField(form, "Likes:", likesField);

        int choice = JOptionPane.showConfirmDialog(
            this,
            form,
            "Add Trend Observation",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            int productId = Integer.parseInt(
                productIdField.getText().trim()
            );

            Date observationDate = Date.valueOf(
                dateField.getText().trim()
            );

            String platform = platformField.getText().trim();

            BigDecimal score = new BigDecimal(
                scoreField.getText().trim()
            );

            long views = Long.parseLong(
                viewsField.getText().trim()
            );

            long likes = Long.parseLong(
                likesField.getText().trim()
            );

            if (productId <= 0 || platform.isEmpty()
                    || score.compareTo(BigDecimal.ZERO) < 0
                    || score.compareTo(new BigDecimal("100")) > 0
                    || views < 0 || likes < 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid values. Trend score must be between 0 and 100."
                );

                return;
            }

            String sql =
                "INSERT INTO TrendObservation " +
                "(product_id, observation_date, platform_name, " +
                "trend_score, views_count, likes_count) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

            try (Connection connection = DBConnection.getConnection()) {

                if (connection == null) {
                    showDatabaseError("Could not connect to the database.");
                    return;
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(sql)) {

                    statement.setInt(1, productId);
                    statement.setDate(2, observationDate);
                    statement.setString(3, platform);
                    statement.setBigDecimal(4, score);
                    statement.setLong(5, views);
                    statement.setLong(6, likes);

                    statement.executeUpdate();
                }
            }

            JOptionPane.showMessageDialog(
                this,
                "Trend observation added successfully!"
            );

            loadObservations();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter valid numeric values."
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid date in YYYY-MM-DD format."
            );

        } catch (SQLException e) {
            showDatabaseError(e.getMessage());
        }
    }

    // UPDATE OBSERVATION
    private void updateObservation() {

        int selectedRow = observationTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select an observation to update."
            );

            return;
        }

        int modelRow =
            observationTable.convertRowIndexToModel(selectedRow);

        int observationId =
            (Integer) tableModel.getValueAt(modelRow, 0);

        JTextField productIdField = new JTextField(
            String.valueOf(tableModel.getValueAt(modelRow, 1))
        );

        JTextField dateField = new JTextField(
            String.valueOf(tableModel.getValueAt(modelRow, 3))
        );

        JTextField platformField = new JTextField(
            String.valueOf(tableModel.getValueAt(modelRow, 4))
        );

        JTextField scoreField = new JTextField(
            String.valueOf(tableModel.getValueAt(modelRow, 5))
        );

        JTextField viewsField = new JTextField(
            String.valueOf(tableModel.getValueAt(modelRow, 6))
        );

        JTextField likesField = new JTextField(
            String.valueOf(tableModel.getValueAt(modelRow, 7))
        );

        JPanel form = createFormPanel();

        addFormField(form, "Product ID:", productIdField);
        addFormField(form, "Observation Date (YYYY-MM-DD):", dateField);
        addFormField(form, "Platform:", platformField);
        addFormField(form, "Trend Score:", scoreField);
        addFormField(form, "Views:", viewsField);
        addFormField(form, "Likes:", likesField);

        int choice = JOptionPane.showConfirmDialog(
            this,
            form,
            "Update Observation #" + observationId,
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            int productId = Integer.parseInt(
                productIdField.getText().trim()
            );

            Date observationDate = Date.valueOf(
                dateField.getText().trim()
            );

            String platform = platformField.getText().trim();

            BigDecimal score = new BigDecimal(
                scoreField.getText().trim()
            );

            long views = Long.parseLong(
                viewsField.getText().trim()
            );

            long likes = Long.parseLong(
                likesField.getText().trim()
            );

            if (productId <= 0 || platform.isEmpty()
                    || score.compareTo(BigDecimal.ZERO) < 0
                    || score.compareTo(new BigDecimal("100")) > 0
                    || views < 0 || likes < 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid values. Trend score must be between 0 and 100."
                );

                return;
            }

            String sql =
                "UPDATE TrendObservation SET " +
                "product_id = ?, observation_date = ?, " +
                "platform_name = ?, trend_score = ?, " +
                "views_count = ?, likes_count = ? " +
                "WHERE observation_id = ?";

            try (Connection connection = DBConnection.getConnection()) {

                if (connection == null) {
                    showDatabaseError("Could not connect to the database.");
                    return;
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(sql)) {

                    statement.setInt(1, productId);
                    statement.setDate(2, observationDate);
                    statement.setString(3, platform);
                    statement.setBigDecimal(4, score);
                    statement.setLong(5, views);
                    statement.setLong(6, likes);
                    statement.setInt(7, observationId);

                    statement.executeUpdate();
                }
            }

            JOptionPane.showMessageDialog(
                this,
                "Trend observation updated successfully!"
            );

            loadObservations();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter valid numeric values."
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid date in YYYY-MM-DD format."
            );

        } catch (SQLException e) {
            showDatabaseError(e.getMessage());
        }
    }

    // DELETE OBSERVATION
    private void deleteObservation() {

        int selectedRow = observationTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select an observation to delete."
            );

            return;
        }

        int modelRow =
            observationTable.convertRowIndexToModel(selectedRow);

        int observationId =
            (Integer) tableModel.getValueAt(modelRow, 0);

        int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete Observation #"
                + observationId + "?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
            "DELETE FROM TrendObservation WHERE observation_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showDatabaseError("Could not connect to the database.");
                return;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setInt(1, observationId);
                statement.executeUpdate();
            }

            JOptionPane.showMessageDialog(
                this,
                "Trend observation deleted successfully!"
            );

            loadObservations();

        } catch (SQLException e) {
            showDatabaseError(e.getMessage());
        }
    }

    // LOAD SUMMARY VALUES FOR THE RADIAL OVERVIEW
    private void updateTrendOverview() {

        String sql =
            "SELECT COUNT(*) AS total_observations, " +
            "AVG(trend_score) AS average_score, " +
            "AVG(views_count) AS average_views, " +
            "AVG(likes_count) AS average_likes, " +
            "SUM(views_count) AS total_views, " +
            "SUM(likes_count) AS total_likes " +
            "FROM TrendObservation";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                radialOverviewPanel.setOverview(0, 0, 0, 0, 0);
                return;
            }

            try (
                PreparedStatement statement =
                    connection.prepareStatement(sql);

                ResultSet result = statement.executeQuery()
            ) {

                if (result.next()) {

                    int observations =
                        result.getInt("total_observations");

                    double averageScore =
                        result.getDouble("average_score");

                    double averageViews =
                        result.getDouble("average_views");

                    double averageLikes =
                        result.getDouble("average_likes");

                    long totalViews =
                        result.getLong("total_views");

                    long totalLikes =
                        result.getLong("total_likes");

                    double engagementRate = totalViews == 0 ? 0 :
                        totalLikes * 100.0 / totalViews;

                    radialOverviewPanel.setOverview(
                        observations,
                        averageScore,
                        engagementRate,
                        averageViews,
                        averageLikes
                    );
                }
            }

        } catch (SQLException e) {
            showDatabaseError(
                "Could not load trend overview: " + e.getMessage()
            );
        }
    }

    private String formatCount(double value) {

        if (value >= 1000000) {
            return String.format("%.1fM", value / 1000000.0);
        }

        if (value >= 1000) {
            return String.format("%.1fK", value / 1000.0);
        }

        return String.format("%.0f", value);
    }

    // CUSTOM CONCENTRIC RADIAL CHART
    private class RadialOverviewPanel extends JPanel {

        private static final long serialVersionUID = 1L;

        private final Color[] ringColors = {
            new Color(38, 188, 229),
            new Color(168, 121, 245),
            new Color(196, 154, 124),
            new Color(165, 217, 75)
        };

        private final String[] ringLabels = {
            "Trend Score",
            "Engagement",
            "Avg. Views",
            "Avg. Likes"
        };

        private final String[] ringValues = {
            "0", "0", "0", "0"
        };

        private final double[] ringProgress = {
            0, 0, 0, 0
        };

        private String centerValue = "0%";
        private String observationValue = "0 observations";

        RadialOverviewPanel() {

            setOpaque(false);
            setPreferredSize(new Dimension(440, 205));
            setMinimumSize(new Dimension(360, 190));
        }

        void setOverview(
            int observations,
            double averageScore,
            double engagementRate,
            double averageViews,
            double averageLikes
        ) {

            ringProgress[0] = clamp(averageScore / 100.0);
            ringProgress[1] = clamp(engagementRate / 10.0);
            ringProgress[2] = clamp(averageViews / 100000.0);
            ringProgress[3] = clamp(averageLikes / 10000.0);

            ringValues[0] = String.format("%.1f", averageScore);
            ringValues[1] = String.format("%.2f%%", engagementRate);
            ringValues[2] = formatCount(averageViews);
            ringValues[3] = formatCount(averageLikes);

            centerValue = String.format("%.0f%%", averageScore);

            observationValue = observations +
                (observations == 1
                    ? " observation"
                    : " observations");

            repaint();
        }

        private double clamp(double value) {
            return Math.max(0, Math.min(1, value));
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            Graphics2D g2 = (Graphics2D) graphics.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int chartSize = Math.min(158, getHeight() - 24);
            int x = 8;
            int y = (getHeight() - chartSize) / 2;

            int stroke = 8;
            int gap = 5;

            // DRAW FOUR CONCENTRIC RINGS
            for (int i = 0; i < ringProgress.length; i++) {

                int inset = i * (stroke + gap);
                int diameter = chartSize - inset * 2;

                if (diameter <= 10) {
                    continue;
                }

                g2.setStroke(new BasicStroke(
                    stroke,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
                ));

                // BACKGROUND RING
                g2.setColor(new Color(57, 61, 78));

                g2.draw(new Arc2D.Double(
                    x + inset,
                    y + inset,
                    diameter,
                    diameter,
                    90,
                    -359.9,
                    Arc2D.OPEN
                ));

                // COLORED PROGRESS RING
                g2.setColor(ringColors[i]);

                g2.draw(new Arc2D.Double(
                    x + inset,
                    y + inset,
                    diameter,
                    diameter,
                    90,
                    -360 * ringProgress[i],
                    Arc2D.OPEN
                ));
            }

            // CENTER TEXT
            int centerX = x + chartSize / 2;
            int centerY = y + chartSize / 2;

            g2.setColor(TEXT);
            g2.setFont(new Font("SansSerif", Font.BOLD, 23));

            java.awt.FontMetrics fm = g2.getFontMetrics();

            g2.drawString(
                centerValue,
                centerX - fm.stringWidth(centerValue) / 2,
                centerY + 2
            );

            g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
            g2.setColor(MUTED);

            fm = g2.getFontMetrics();

            g2.drawString(
                "AVG. SCORE",
                centerX - fm.stringWidth("AVG. SCORE") / 2,
                centerY + 17
            );

            // LEGEND
            int legendX = x + chartSize + 24;
            int legendY = y + 28;

            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.setColor(TEXT);

            g2.drawString(
                "TREND OVERVIEW",
                legendX,
                legendY - 12
            );

            for (int i = 0; i < ringLabels.length; i++) {

                int rowY = legendY + i * 34;

                g2.setColor(ringColors[i]);
                g2.fillOval(legendX, rowY - 7, 8, 8);

                g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
                g2.setColor(MUTED);

                g2.drawString(
                    ringLabels[i],
                    legendX + 14,
                    rowY
                );

                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                g2.setColor(TEXT);

                g2.drawString(
                    ringValues[i],
                    legendX + 14,
                    rowY + 13
                );
            }

            g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
            g2.setColor(MUTED);

            g2.drawString(
                observationValue,
                legendX,
                getHeight() - 5
            );

            g2.dispose();
        }
    }

    // DATABASE ERROR MESSAGE
    private void showDatabaseError(String message) {

        JOptionPane.showMessageDialog(
            this,
            "Database Error:\n" + message,
            "TrendScout",
            JOptionPane.ERROR_MESSAGE
        );
    }
}