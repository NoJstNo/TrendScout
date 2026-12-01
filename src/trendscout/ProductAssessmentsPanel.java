
package trendscout;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class ProductAssessmentsPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // THEME COLORS
    private static final Color BACKGROUND = new Color(15, 17, 27);
    private static final Color CARD = new Color(27, 29, 43);
    private static final Color CARD_LIGHT = new Color(37, 39, 56);
    private static final Color PURPLE = new Color(169, 104, 255);
    private static final Color RED = new Color(225, 91, 117);
    private static final Color WHITE = new Color(245, 245, 255);
    private static final Color MUTED = new Color(165, 168, 190);
    private static final Color BORDER = new Color(54, 56, 75);

    // FORM COMPONENTS
    private JComboBox<ProductItem> productCombo;
    private JTextField assessmentDateField;
    private JTextField trendScoreField;
    private JTextField commissionPotentialField;
    private JTextField opportunityScoreField;
    private JTextArea assessmentNotesArea;
    private JTextField searchField;

    // TABLE COMPONENTS
    private JTable assessmentTable;
    private DefaultTableModel tableModel;

    private int selectedAssessmentId = -1;

    public ProductAssessmentsPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        loadProducts();
        loadAssessments();
    }

    // HEADER
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Product Assessments");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(WHITE);

        JLabel subtitle = new JLabel(
            "Evaluate product trends, commission potential, and opportunities."
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);

        heading.add(title);
        heading.add(Box.createVerticalStrut(7));
        heading.add(subtitle);

        JButton refreshButton = new JButton("Refresh");
        styleButton(refreshButton, PURPLE);
        refreshButton.addActionListener(e -> refreshData());

        header.add(heading, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);

        return header;
    }

    // MAIN CONTENT
    private JPanel createMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);

        content.add(createFormPanel(), BorderLayout.NORTH);
        content.add(createTablePanel(), BorderLayout.CENTER);

        return content;
    }

    // ASSESSMENT FORM
    private JPanel createFormPanel() {
        JPanel panel = createCard();
        panel.setLayout(new BorderLayout(0, 12));

        JLabel title = new JLabel("Assessment Information");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(WHITE);

        panel.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);

        productCombo = new JComboBox<>();
        assessmentDateField = new JTextField(16);
        trendScoreField = new JTextField(16);
        commissionPotentialField = new JTextField(16);
        opportunityScoreField = new JTextField(16);

        styleCombo(productCombo);
        styleField(assessmentDateField);
        styleField(trendScoreField);
        styleField(commissionPotentialField);
        styleField(opportunityScoreField);

        addFormField(fields, "Product", productCombo, 0, 0);
        addFormField(fields, "Assessment Date (YYYY-MM-DD)",
                assessmentDateField, 2, 0);

        addFormField(fields, "Trend Score (0-100)",
                trendScoreField, 0, 1);
        addFormField(fields, "Commission Potential (0-100)",
                commissionPotentialField, 2, 1);

        addFormField(fields, "Opportunity Score (0-100)",
                opportunityScoreField, 0, 2);

        // ASSESSMENT NOTES
        JPanel notesPanel = new JPanel(new BorderLayout(0, 6));
        notesPanel.setOpaque(false);

        JLabel notesLabel = new JLabel("Assessment Notes");
        notesLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        notesLabel.setForeground(MUTED);

        assessmentNotesArea = new JTextArea(3, 30);
        assessmentNotesArea.setFont(
                new Font("SansSerif", Font.PLAIN, 12));
        assessmentNotesArea.setForeground(WHITE);
        assessmentNotesArea.setBackground(CARD_LIGHT);
        assessmentNotesArea.setCaretColor(WHITE);
        assessmentNotesArea.setLineWrap(true);
        assessmentNotesArea.setWrapStyleWord(true);

        assessmentNotesArea.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(7, 9, 7, 9)
                )
        );

        JScrollPane notesScroll = new JScrollPane(assessmentNotesArea);
        notesScroll.setBorder(BorderFactory.createLineBorder(BORDER));
        notesScroll.setPreferredSize(new Dimension(0, 75));

        notesPanel.add(notesLabel, BorderLayout.NORTH);
        notesPanel.add(notesScroll, BorderLayout.CENTER);

        JPanel inputArea = new JPanel();
        inputArea.setOpaque(false);
        inputArea.setLayout(
                new BoxLayout(inputArea, BoxLayout.Y_AXIS));

        inputArea.add(fields);
        inputArea.add(Box.createVerticalStrut(12));
        inputArea.add(notesPanel);

        panel.add(inputArea, BorderLayout.CENTER);

        // BUTTONS
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(
                new BoxLayout(buttons, BoxLayout.X_AXIS));

        JButton addButton = new JButton("Add Assessment");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        styleButton(addButton, PURPLE);
        styleButton(updateButton, new Color(105, 135, 255));
        styleButton(deleteButton, RED);
        styleButton(clearButton, CARD_LIGHT);

        addButton.addActionListener(e -> addAssessment());
        updateButton.addActionListener(e -> updateAssessment());
        deleteButton.addActionListener(e -> deleteAssessment());
        clearButton.addActionListener(e -> clearForm());

        buttons.add(addButton);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(updateButton);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(deleteButton);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(clearButton);

        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    // FORM FIELD LAYOUT
    private void addFormField(
            JPanel panel,
            String labelText,
            JComponent component,
            int column,
            int row) {

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 7, 5, 7);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel label = new JLabel(labelText);
        label.setForeground(MUTED);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));

        gbc.gridx = column;
        gbc.gridy = row;
        gbc.weightx = 0.1;
        panel.add(label, gbc);

        gbc.gridx = column + 1;
        gbc.weightx = 1.0;

        component.setPreferredSize(new Dimension(210, 31));
        panel.add(component, gbc);
    }

    // TABLE PANEL
    private JPanel createTablePanel() {
        JPanel panel = createCard();
        panel.setLayout(new BorderLayout(0, 15));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel title = new JLabel("Assessment Records");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(WHITE);

        JPanel searchPanel = new JPanel();
        searchPanel.setOpaque(false);

        searchField = new JTextField(18);
        styleField(searchField);
        searchField.setPreferredSize(new Dimension(210, 32));

        JButton searchButton = new JButton("Search");
        JButton resetButton = new JButton("Reset");

        styleButton(searchButton, PURPLE);
        styleButton(resetButton, CARD_LIGHT);

        searchButton.addActionListener(e -> searchAssessments());

        resetButton.addActionListener(e -> {
            searchField.setText("");
            loadAssessments();
            clearForm();
        });

        searchField.addActionListener(e -> searchAssessments());

        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(resetButton);

        top.add(title, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        String[] columns = {
            "Assessment ID",
            "Product ID",
            "Product Name",
            "Assessment Date",
            "Trend Score",
            "Commission Potential",
            "Opportunity Score",
            "Assessment Notes"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {

                if (column == 0 || column == 1) {
                    return Integer.class;
                }

                if (column >= 4 && column <= 6) {
                    return BigDecimal.class;
                }

                return String.class;
            }
        };

        assessmentTable = new JTable(tableModel);
        assessmentTable.setRowHeight(34);
        assessmentTable.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        assessmentTable.setForeground(WHITE);
        assessmentTable.setBackground(CARD);
        assessmentTable.setGridColor(BORDER);
        assessmentTable.setSelectionBackground(
                new Color(75, 55, 110));
        assessmentTable.setSelectionForeground(WHITE);
        assessmentTable.setAutoCreateRowSorter(true);

        assessmentTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 11));
        assessmentTable.getTableHeader().setBackground(CARD_LIGHT);
        assessmentTable.getTableHeader().setForeground(WHITE);
        assessmentTable.getTableHeader().setPreferredSize(
                new Dimension(0, 36));

        assessmentTable.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        loadSelectedAssessment();
                    }
                });

        JScrollPane scrollPane = new JScrollPane(assessmentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollPane.getViewport().setBackground(CARD);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // LOAD PRODUCTS INTO DROPDOWN
    private void loadProducts() {
        productCombo.removeAllItems();

        String sql =
            "SELECT product_id, product_name " +
            "FROM Product ORDER BY product_id ASC";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {
                productCombo.addItem(
                    new ProductItem(
                        result.getInt("product_id"),
                        result.getString("product_name")
                    )
                );
            }

        } catch (Exception e) {
            showError("Unable to load products.\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // LOAD ALL ASSESSMENTS
    private void loadAssessments() {
        tableModel.setRowCount(0);

        String sql =
            "SELECT a.assessment_id, a.product_id, " +
            "p.product_name, a.assessment_date, " +
            "a.trend_score, a.commission_potential_score, " +
            "a.opportunity_score, a.assessment_notes " +
            "FROM ProductAssessment a " +
            "INNER JOIN Product p ON a.product_id = p.product_id " +
            "ORDER BY a.assessment_id ASC";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {
                addResultToTable(result);
            }

        } catch (Exception e) {
            showError(
                "Unable to load product assessments.\n" +
                e.getMessage()
            );
            e.printStackTrace();
        }
    }

    // ADD RESULT TO TABLE
    private void addResultToTable(ResultSet result) throws Exception {

        Object[] row = {
            result.getInt("assessment_id"),
            result.getInt("product_id"),
            result.getString("product_name"),
            result.getString("assessment_date"),
            result.getBigDecimal("trend_score"),
            result.getBigDecimal("commission_potential_score"),
            result.getBigDecimal("opportunity_score"),
            result.getString("assessment_notes") == null
                    ? ""
                    : result.getString("assessment_notes")
        };

        tableModel.addRow(row);
    }


    // SEARCH ASSESSMENTS

private void searchAssessments() {

    String keyword = searchField.getText().trim();

    if (keyword.isEmpty()) {
        loadAssessments();
        return;
    }

    tableModel.setRowCount(0);

    boolean isNumeric = keyword.matches("\\d+(\\.\\d+)?");

    String sql;

    if (isNumeric) {

        sql =
                "SELECT a.assessment_id, a.product_id, " +
                "p.product_name, a.assessment_date, " +
                "a.trend_score, a.commission_potential_score, " +
                "a.opportunity_score, a.assessment_notes " +
                "FROM ProductAssessment a " +
                "INNER JOIN Product p " +
                "ON a.product_id = p.product_id " +
                "WHERE CAST(a.assessment_id AS CHAR) = ? " +
                "OR CAST(a.product_id AS CHAR) = ? " +
                "OR a.trend_score = ? " +
                "OR a.commission_potential_score = ? " +
                "OR a.opportunity_score = ? " +
                "ORDER BY a.assessment_id ASC";

    } else {

        sql =
                "SELECT a.assessment_id, a.product_id, " +
                "p.product_name, a.assessment_date, " +
                "a.trend_score, a.commission_potential_score, " +
                "a.opportunity_score, a.assessment_notes " +
                "FROM ProductAssessment a " +
                "INNER JOIN Product p " +
                "ON a.product_id = p.product_id " +
                "WHERE LOWER(p.product_name) LIKE LOWER(?) " +
                "OR CAST(a.assessment_date AS CHAR) LIKE ? " +
                "OR LOWER(COALESCE(a.assessment_notes, '')) LIKE LOWER(?) " +
                "ORDER BY a.assessment_id ASC";
    }

    try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql)
    ) {

        if (isNumeric) {

            BigDecimal number = new BigDecimal(keyword);

            // Exact Assessment ID
            statement.setString(1, keyword);

            // Exact Product ID
            statement.setString(2, keyword);

            // Exact Trend Score
            statement.setBigDecimal(3, number);

            // Exact Commission Potential
            statement.setBigDecimal(4, number);

            // Exact Opportunity Score
            statement.setBigDecimal(5, number);

        } else {

            String search = "%" + keyword + "%";

            statement.setString(1, search);
            statement.setString(2, search);
            statement.setString(3, search);
        }

        try (ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                addResultToTable(result);
            }
        }

        if (tableModel.getRowCount() == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "No matching product assessment was found.",
                    "Search Results",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }

    } catch (Exception e) {

        JOptionPane.showMessageDialog(
                this,
                "Search failed:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );

        e.printStackTrace();
    }
}


 
    // ADD ASSESSMENT
    private void addAssessment() {

        if (!validateInputs()) {
            return;
        }

        ProductItem product =
                (ProductItem) productCombo.getSelectedItem();

        String sql =
            "INSERT INTO ProductAssessment " +
            "(product_id, assessment_date, trend_score, " +
            "commission_potential_score, opportunity_score, " +
            "assessment_notes) VALUES (?, ?, ?, ?, ?, ?)";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, product.getProductId());
            statement.setDate(2, Date.valueOf(
                    assessmentDateField.getText().trim()));
            statement.setBigDecimal(3, new BigDecimal(
                    trendScoreField.getText().trim()));
            statement.setBigDecimal(4, new BigDecimal(
                    commissionPotentialField.getText().trim()));
            statement.setBigDecimal(5, new BigDecimal(
                    opportunityScoreField.getText().trim()));
            statement.setString(6,
                    assessmentNotesArea.getText().trim());

            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Product assessment added successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            loadAssessments();

        } catch (Exception e) {
            showError(
                "Unable to add product assessment.\n" +
                e.getMessage()
            );
            e.printStackTrace();
        }
    }

    // UPDATE ASSESSMENT
    private void updateAssessment() {

        if (selectedAssessmentId == -1) {
            showWarning(
                "Please select an assessment from the table first."
            );
            return;
        }

        if (!validateInputs()) {
            return;
        }

        ProductItem product =
                (ProductItem) productCombo.getSelectedItem();

        String sql =
            "UPDATE ProductAssessment SET " +
            "product_id = ?, assessment_date = ?, trend_score = ?, " +
            "commission_potential_score = ?, opportunity_score = ?, " +
            "assessment_notes = ? WHERE assessment_id = ?";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, product.getProductId());
            statement.setDate(2, Date.valueOf(
                    assessmentDateField.getText().trim()));
            statement.setBigDecimal(3, new BigDecimal(
                    trendScoreField.getText().trim()));
            statement.setBigDecimal(4, new BigDecimal(
                    commissionPotentialField.getText().trim()));
            statement.setBigDecimal(5, new BigDecimal(
                    opportunityScoreField.getText().trim()));
            statement.setString(6,
                    assessmentNotesArea.getText().trim());
            statement.setInt(7, selectedAssessmentId);

            int updated = statement.executeUpdate();

            if (updated > 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Product assessment updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
                );

                clearForm();
                loadAssessments();
            } else {
                showWarning("No assessment was updated.");
            }

        } catch (Exception e) {
            showError(
                "Unable to update assessment.\n" +
                e.getMessage()
            );
            e.printStackTrace();
        }
    }

    // DELETE ASSESSMENT
    private void deleteAssessment() {

        if (selectedAssessmentId == -1) {
            showWarning(
                "Please select an assessment from the table first."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this assessment?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
            "DELETE FROM ProductAssessment WHERE assessment_id = ?";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, selectedAssessmentId);

            int deleted = statement.executeUpdate();

            if (deleted > 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Product assessment deleted successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
                );

                clearForm();
                loadAssessments();
            } else {
                showWarning("No assessment was deleted.");
            }

        } catch (Exception e) {
            showError(
                "Unable to delete assessment.\n" +
                e.getMessage()
            );
            e.printStackTrace();
        }
    }

    // LOAD SELECTED ASSESSMENT INTO FORM
    private void loadSelectedAssessment() {

        int selectedRow = assessmentTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        // Important when the table has been sorted or searched.
        int modelRow =
                assessmentTable.convertRowIndexToModel(selectedRow);

        selectedAssessmentId =
                (Integer) tableModel.getValueAt(modelRow, 0);

        int productId =
                (Integer) tableModel.getValueAt(modelRow, 1);

        String date =
                String.valueOf(tableModel.getValueAt(modelRow, 3));

        String trendScore =
                String.valueOf(tableModel.getValueAt(modelRow, 4));

        String commissionPotential =
                String.valueOf(tableModel.getValueAt(modelRow, 5));

        String opportunityScore =
                String.valueOf(tableModel.getValueAt(modelRow, 6));

        Object notes =
                tableModel.getValueAt(modelRow, 7);

        selectProduct(productId);

        assessmentDateField.setText(date);
        trendScoreField.setText(trendScore);
        commissionPotentialField.setText(commissionPotential);
        opportunityScoreField.setText(opportunityScore);

        assessmentNotesArea.setText(
                notes == null ? "" : notes.toString()
        );
    }

    // SELECT PRODUCT IN DROPDOWN
    private void selectProduct(int productId) {

        for (int i = 0; i < productCombo.getItemCount(); i++) {

            ProductItem item = productCombo.getItemAt(i);

            if (item.getProductId() == productId) {
                productCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    // VALIDATE INPUTS
    private boolean validateInputs() {

        if (productCombo.getSelectedItem() == null) {
            showWarning("Please add or select a Product first.");
            return false;
        }

        if (assessmentDateField.getText().trim().isEmpty()) {
            showWarning("Please enter the assessment date.");
            assessmentDateField.requestFocus();
            return false;
        }

        if (trendScoreField.getText().trim().isEmpty()
                || commissionPotentialField.getText().trim().isEmpty()
                || opportunityScoreField.getText().trim().isEmpty()) {

            showWarning("Please complete all three assessment scores.");
            return false;
        }

        try {
            Date.valueOf(assessmentDateField.getText().trim());
        } catch (IllegalArgumentException e) {
            showWarning(
                "Invalid date format.\n" +
                "Please use YYYY-MM-DD.\n" +
                "Example: 2026-11-29"
            );
            return false;
        }

        try {

            BigDecimal trend = new BigDecimal(
                    trendScoreField.getText().trim());

            BigDecimal commission = new BigDecimal(
                    commissionPotentialField.getText().trim());

            BigDecimal opportunity = new BigDecimal(
                    opportunityScoreField.getText().trim());

            BigDecimal minimum = BigDecimal.ZERO;
            BigDecimal maximum = new BigDecimal("100");

            if (trend.compareTo(minimum) < 0
                    || trend.compareTo(maximum) > 0) {
                showWarning("Trend score must be between 0 and 100.");
                return false;
            }

            if (commission.compareTo(minimum) < 0
                    || commission.compareTo(maximum) > 0) {
                showWarning(
                    "Commission potential score must be between 0 and 100."
                );
                return false;
            }

            if (opportunity.compareTo(minimum) < 0
                    || opportunity.compareTo(maximum) > 0) {
                showWarning(
                    "Opportunity score must be between 0 and 100."
                );
                return false;
            }

        } catch (NumberFormatException e) {
            showWarning("All assessment scores must be valid numbers.");
            return false;
        }

        // Notes are optional.
        return true;
    }

    // CLEAR FORM
    private void clearForm() {

        selectedAssessmentId = -1;

        assessmentDateField.setText("");
        trendScoreField.setText("");
        commissionPotentialField.setText("");
        opportunityScoreField.setText("");
        assessmentNotesArea.setText("");

        if (productCombo.getItemCount() > 0) {
            productCombo.setSelectedIndex(0);
        }

        assessmentTable.clearSelection();
    }

    // REFRESH DATA
    private void refreshData() {

        loadProducts();
        loadAssessments();
        clearForm();

        JOptionPane.showMessageDialog(
            this,
            "Product assessment records refreshed.",
            "Refresh",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // PRODUCT ITEM FOR DROPDOWN
    private static class ProductItem {

        private final int productId;
        private final String productName;

        public ProductItem(int productId, String productName) {
            this.productId = productId;
            this.productName = productName;
        }

        public int getProductId() {
            return productId;
        }

        @Override
        public String toString() {
            return productId + " - " + productName;
        }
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

    // TEXT FIELD DESIGN
    private void styleField(JTextField field) {

        field.setFont(new Font("SansSerif", Font.PLAIN, 12));
        field.setForeground(WHITE);
        field.setBackground(CARD_LIGHT);
        field.setCaretColor(WHITE);

        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(6, 9, 6, 9)
            )
        );
    }

    // COMBOBOX DESIGN
    private void styleCombo(JComboBox<?> combo) {

        combo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        combo.setForeground(WHITE);
        combo.setBackground(CARD_LIGHT);
    }

    // BUTTON DESIGN
    private void styleButton(JButton button, Color color) {

        button.setFont(new Font("SansSerif", Font.BOLD, 11));
        button.setForeground(WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(9, 15, 9, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // MESSAGE HELPERS
    private void showWarning(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Validation",
            JOptionPane.WARNING_MESSAGE
        );
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
