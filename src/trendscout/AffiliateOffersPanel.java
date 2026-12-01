package trendscout;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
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
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class AffiliateOffersPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private JTable offerTable;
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

    public AffiliateOffersPanel() {

        setLayout(new BorderLayout(20, 20));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        // PAGE HEADER
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(
            new BoxLayout(headerPanel, BoxLayout.Y_AXIS)
        );
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Affiliate Offers");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Manage affiliate offers, providers, and commission rates."
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(7));
        headerPanel.add(subtitle);

        // NEW: CONCENTRIC RADIAL AFFILIATE OVERVIEW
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

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setForeground(TEXT);
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        searchField = new JTextField(18);
        searchField.setPreferredSize(new Dimension(190, 36));
        styleInputField(searchField);

        toolbar.add(addButton);
        toolbar.add(updateButton);
        toolbar.add(deleteButton);
        toolbar.add(searchLabel);
        toolbar.add(searchField);
        toolbar.add(searchButton);
        toolbar.add(refreshButton);

        // TABLE COLUMNS
        String[] columns = {
            "Offer ID",
            "Product ID",
            "Product Name",
            "Offer Name",
            "Affiliate Provider",
            "Commission Rate (%)",
            "Start Date",
            "End Date",
            "Status"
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
                    return Date.class;
                }

                return String.class;
            }
        };

        // CREATE TABLE
        offerTable = new JTable(tableModel);

        offerTable.setAutoCreateRowSorter(true);
        offerTable.setRowHeight(38);
        offerTable.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        offerTable.setForeground(TEXT);
        offerTable.setBackground(CARD);
        offerTable.setFillsViewportHeight(true);

        offerTable.setSelectionBackground(
            new Color(65, 54, 91)
        );

        offerTable.setSelectionForeground(TEXT);
        offerTable.setGridColor(BORDER);
        offerTable.setShowGrid(true);

        offerTable.setAutoResizeMode(
            JTable.AUTO_RESIZE_ALL_COLUMNS
        );

        // LEFT ALIGN TABLE VALUES
        DefaultTableCellRenderer renderer =
            new DefaultTableCellRenderer();

        renderer.setHorizontalAlignment(SwingConstants.LEFT);
        renderer.setBackground(CARD);
        renderer.setForeground(TEXT);

        offerTable.setDefaultRenderer(Object.class, renderer);
        offerTable.setDefaultRenderer(Integer.class, renderer);
        offerTable.setDefaultRenderer(BigDecimal.class, renderer);
        offerTable.setDefaultRenderer(Date.class, renderer);

        // TABLE HEADER
        JTableHeader tableHeader = offerTable.getTableHeader();

        tableHeader.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        tableHeader.setBackground(CARD_LIGHT);
        tableHeader.setForeground(TEXT);
        tableHeader.setOpaque(true);
        tableHeader.setPreferredSize(new Dimension(0, 42));
        tableHeader.setReorderingAllowed(false);

        // SCROLL PANE
        JScrollPane scrollPane = new JScrollPane(offerTable);

        scrollPane.setBorder(
            BorderFactory.createLineBorder(BORDER)
        );

        scrollPane.getViewport().setBackground(CARD);

        // TABLE PANEL
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(CARD);

        tablePanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(12, 12, 12, 12)
            )
        );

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
        addButton.addActionListener(e -> addOffer());
        updateButton.addActionListener(e -> updateOffer());
        deleteButton.addActionListener(e -> deleteOffer());
        searchButton.addActionListener(e -> searchOffers());

        searchField.addActionListener(e -> searchOffers());

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadOffers();
        });

        // LOAD DATABASE RECORDS
        loadOffers();
    }

    // BUTTON DESIGN
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(
            new EmptyBorder(10, 18, 10, 18)
        );

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        button.setOpaque(true);

        return button;
    }

    // INPUT FIELD DESIGN
    private void styleInputField(JTextField field) {

        field.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        field.setBackground(CARD_LIGHT);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);

        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(6, 8, 6, 8)
            )
        );
    }

    // FORM PANEL
    private JPanel createFormPanel() {

        JPanel form = new JPanel(
            new GridLayout(0, 2, 10, 12)
        );

        form.setBackground(CARD);
        form.setBorder(
            new EmptyBorder(12, 12, 12, 12)
        );

        return form;
    }

    // ADD FORM FIELD
    private void addFormField(
        JPanel form,
        String label,
        JTextField field
    ) {

        JLabel fieldLabel = new JLabel(label);

        fieldLabel.setForeground(TEXT);
        fieldLabel.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        styleInputField(field);

        form.add(fieldLabel);
        form.add(field);
    }

    // ADD STATUS FIELD
    private void addStatusField(
        JPanel form,
        JComboBox<String> statusBox
    ) {

        JLabel fieldLabel = new JLabel("Offer Status:");

        fieldLabel.setForeground(TEXT);
        fieldLabel.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        statusBox.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        statusBox.setBackground(CARD_LIGHT);
        statusBox.setForeground(TEXT);

        form.add(fieldLabel);
        form.add(statusBox);
    }

    // LOAD ALL AFFILIATE OFFERS
    private void loadOffers() {

        tableModel.setRowCount(0);

        String sql =
            "SELECT a.offer_id, a.product_id, p.product_name, " +
            "a.offer_name, a.affiliate_provider, " +
            "a.commission_rate, a.offer_start_date, " +
            "a.offer_end_date, a.offer_status " +
            "FROM AffiliateOffer a " +
            "INNER JOIN Product p " +
            "ON a.product_id = p.product_id " +
            "ORDER BY a.offer_id ASC";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showDatabaseError(
                    "Could not connect to the database."
                );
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

        updateAffiliateOverview();
    }

    // ADD DATABASE RECORD TO TABLE
    private void addResultRow(ResultSet result)
        throws SQLException {

        Object[] row = {
            result.getInt("offer_id"),
            result.getInt("product_id"),
            result.getString("product_name"),
            result.getString("offer_name"),
            result.getString("affiliate_provider"),
            result.getBigDecimal("commission_rate"),
            result.getDate("offer_start_date"),
            result.getDate("offer_end_date"),
            result.getString("offer_status")
        };

        tableModel.addRow(row);
    }

    // SEARCH AFFILIATE OFFERS
    private void searchOffers() {

        tableModel.setRowCount(0);

        String keyword = searchField.getText().trim();

        String sql =
            "SELECT a.offer_id, a.product_id, p.product_name, " +
            "a.offer_name, a.affiliate_provider, " +
            "a.commission_rate, a.offer_start_date, " +
            "a.offer_end_date, a.offer_status " +
            "FROM AffiliateOffer a " +
            "INNER JOIN Product p " +
            "ON a.product_id = p.product_id " +
            "WHERE p.product_name LIKE ? " +
            "OR a.offer_name LIKE ? " +
            "OR a.affiliate_provider LIKE ? " +
            "OR a.offer_status LIKE ? " +
            "OR CAST(a.offer_id AS CHAR) LIKE ? " +
            "OR CAST(a.product_id AS CHAR) LIKE ? " +
            "ORDER BY a.offer_id ASC";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showDatabaseError(
                    "Could not connect to the database."
                );
                return;
            }

            try (
                PreparedStatement statement =
                    connection.prepareStatement(sql)
            ) {

                String searchValue = "%" + keyword + "%";

                for (int i = 1; i <= 6; i++) {
                    statement.setString(i, searchValue);
                }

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

    // VALIDATE OFFER INPUT
    private boolean validateOffer(
        int productId,
        String offerName,
        String provider,
        BigDecimal commission,
        Date startDate,
        Date endDate
    ) {

        if (productId <= 0) {
            showMessage("Product ID must be greater than zero.");
            return false;
        }

        if (offerName.isEmpty() || provider.isEmpty()) {
            showMessage("Offer name and affiliate provider are required.");
            return false;
        }

        if (commission.compareTo(BigDecimal.ZERO) < 0
                || commission.compareTo(
                    new BigDecimal("100")
                ) > 0) {

            showMessage(
                "Commission rate must be between 0 and 100."
            );

            return false;
        }

        if (startDate.after(endDate)) {
            showMessage(
                "Offer start date cannot be after its end date."
            );
            return false;
        }

        return true;
    }

    // ADD AFFILIATE OFFER
    private void addOffer() {

        JTextField productIdField = new JTextField();
        JTextField offerNameField = new JTextField();
        JTextField providerField = new JTextField("TikTok Shop");
        JTextField commissionField = new JTextField();
        JTextField startDateField = new JTextField("2026-10-01");
        JTextField endDateField = new JTextField("2026-12-31");

        String[] statuses = {
            "Active",
            "Inactive",
            "Expired"
        };

        JComboBox<String> statusBox =
            new JComboBox<>(statuses);

        statusBox.setSelectedItem("Active");

        JPanel form = createFormPanel();

        addFormField(form, "Product ID:", productIdField);
        addFormField(form, "Offer Name:", offerNameField);
        addFormField(form, "Affiliate Provider:", providerField);
        addFormField(form, "Commission Rate (%):", commissionField);
        addFormField(form, "Start Date (YYYY-MM-DD):", startDateField);
        addFormField(form, "End Date (YYYY-MM-DD):", endDateField);
        addStatusField(form, statusBox);

        int choice = JOptionPane.showConfirmDialog(
            this,
            form,
            "Add Affiliate Offer",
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

            String offerName =
                offerNameField.getText().trim();

            String provider =
                providerField.getText().trim();

            BigDecimal commission = new BigDecimal(
                commissionField.getText().trim()
            );

            Date startDate = Date.valueOf(
                startDateField.getText().trim()
            );

            Date endDate = Date.valueOf(
                endDateField.getText().trim()
            );

            String status =
                (String) statusBox.getSelectedItem();

            if (!validateOffer(
                productId,
                offerName,
                provider,
                commission,
                startDate,
                endDate
            )) {
                return;
            }

            String sql =
                "INSERT INTO AffiliateOffer " +
                "(product_id, offer_name, affiliate_provider, " +
                "commission_rate, offer_start_date, " +
                "offer_end_date, offer_status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

            try (Connection connection = DBConnection.getConnection()) {

                if (connection == null) {
                    showDatabaseError(
                        "Could not connect to the database."
                    );
                    return;
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(sql)) {

                    statement.setInt(1, productId);
                    statement.setString(2, offerName);
                    statement.setString(3, provider);
                    statement.setBigDecimal(4, commission);
                    statement.setDate(5, startDate);
                    statement.setDate(6, endDate);
                    statement.setString(7, status);

                    statement.executeUpdate();
                }
            }

            JOptionPane.showMessageDialog(
                this,
                "Affiliate offer added successfully!"
            );

            loadOffers();

        } catch (NumberFormatException e) {

            showMessage("Please enter valid numeric values.");

        } catch (IllegalArgumentException e) {

            showMessage(
                "Please enter valid dates using YYYY-MM-DD format."
            );

        } catch (SQLException e) {

            showDatabaseError(e.getMessage());
        }
    }

    // UPDATE AFFILIATE OFFER
    private void updateOffer() {

        int selectedRow = offerTable.getSelectedRow();

        if (selectedRow == -1) {
            showMessage("Please select an affiliate offer to update.");
            return;
        }

        int modelRow =
            offerTable.convertRowIndexToModel(selectedRow);

        int offerId =
            (Integer) tableModel.getValueAt(modelRow, 0);

        JTextField productIdField = new JTextField(
            String.valueOf(tableModel.getValueAt(modelRow, 1))
        );

        JTextField offerNameField = new JTextField(
            String.valueOf(tableModel.getValueAt(modelRow, 3))
        );

        JTextField providerField = new JTextField(
            String.valueOf(tableModel.getValueAt(modelRow, 4))
        );

        JTextField commissionField = new JTextField(
            String.valueOf(tableModel.getValueAt(modelRow, 5))
        );

        JTextField startDateField = new JTextField(
            String.valueOf(tableModel.getValueAt(modelRow, 6))
        );

        JTextField endDateField = new JTextField(
            String.valueOf(tableModel.getValueAt(modelRow, 7))
        );

        String[] statuses = {
            "Active",
            "Inactive",
            "Expired"
        };

        JComboBox<String> statusBox =
            new JComboBox<>(statuses);

        statusBox.setSelectedItem(
            String.valueOf(tableModel.getValueAt(modelRow, 8))
        );

        JPanel form = createFormPanel();

        addFormField(form, "Product ID:", productIdField);
        addFormField(form, "Offer Name:", offerNameField);
        addFormField(form, "Affiliate Provider:", providerField);
        addFormField(form, "Commission Rate (%):", commissionField);
        addFormField(form, "Start Date (YYYY-MM-DD):", startDateField);
        addFormField(form, "End Date (YYYY-MM-DD):", endDateField);
        addStatusField(form, statusBox);

        int choice = JOptionPane.showConfirmDialog(
            this,
            form,
            "Update Affiliate Offer #" + offerId,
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

            String offerName =
                offerNameField.getText().trim();

            String provider =
                providerField.getText().trim();

            BigDecimal commission = new BigDecimal(
                commissionField.getText().trim()
            );

            Date startDate = Date.valueOf(
                startDateField.getText().trim()
            );

            Date endDate = Date.valueOf(
                endDateField.getText().trim()
            );

            String status =
                (String) statusBox.getSelectedItem();

            if (!validateOffer(
                productId,
                offerName,
                provider,
                commission,
                startDate,
                endDate
            )) {
                return;
            }

            String sql =
                "UPDATE AffiliateOffer SET " +
                "product_id = ?, offer_name = ?, " +
                "affiliate_provider = ?, commission_rate = ?, " +
                "offer_start_date = ?, offer_end_date = ?, " +
                "offer_status = ? " +
                "WHERE offer_id = ?";

            try (Connection connection = DBConnection.getConnection()) {

                if (connection == null) {
                    showDatabaseError(
                        "Could not connect to the database."
                    );
                    return;
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(sql)) {

                    statement.setInt(1, productId);
                    statement.setString(2, offerName);
                    statement.setString(3, provider);
                    statement.setBigDecimal(4, commission);
                    statement.setDate(5, startDate);
                    statement.setDate(6, endDate);
                    statement.setString(7, status);
                    statement.setInt(8, offerId);

                    statement.executeUpdate();
                }
            }

            JOptionPane.showMessageDialog(
                this,
                "Affiliate offer updated successfully!"
            );

            loadOffers();

        } catch (NumberFormatException e) {

            showMessage("Please enter valid numeric values.");

        } catch (IllegalArgumentException e) {

            showMessage(
                "Please enter valid dates using YYYY-MM-DD format."
            );

        } catch (SQLException e) {

            showDatabaseError(e.getMessage());
        }
    }

    // DELETE AFFILIATE OFFER
    private void deleteOffer() {

        int selectedRow = offerTable.getSelectedRow();

        if (selectedRow == -1) {
            showMessage("Please select an affiliate offer to delete.");
            return;
        }

        int modelRow =
            offerTable.convertRowIndexToModel(selectedRow);

        int offerId =
            (Integer) tableModel.getValueAt(modelRow, 0);

        int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete Affiliate Offer #"
                + offerId + "?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
            "DELETE FROM AffiliateOffer WHERE offer_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showDatabaseError(
                    "Could not connect to the database."
                );
                return;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setInt(1, offerId);
                statement.executeUpdate();
            }

            JOptionPane.showMessageDialog(
                this,
                "Affiliate offer deleted successfully!"
            );

            loadOffers();

        } catch (SQLException e) {

            showDatabaseError(
                "The offer could not be deleted. It may be referenced " +
                "by an existing campaign or promotion.\n\n" +
                e.getMessage()
            );
        }
    }

    // LOAD SUMMARY VALUES FOR THE RADIAL AFFILIATE OVERVIEW
    private void updateAffiliateOverview() {

        String sql =
            "SELECT COUNT(*) AS total_offers, " +
            "AVG(commission_rate) AS average_commission, " +
            "SUM(CASE WHEN offer_status = 'Active' THEN 1 ELSE 0 END) AS active_offers, " +
            "SUM(CASE WHEN offer_status = 'Inactive' THEN 1 ELSE 0 END) AS inactive_offers, " +
            "SUM(CASE WHEN offer_status = 'Expired' THEN 1 ELSE 0 END) AS expired_offers " +
            "FROM AffiliateOffer";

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

                    int totalOffers =
                        result.getInt("total_offers");

                    double averageCommission =
                        result.getDouble("average_commission");

                    int activeOffers =
                        result.getInt("active_offers");

                    int inactiveOffers =
                        result.getInt("inactive_offers");

                    int expiredOffers =
                        result.getInt("expired_offers");

                    radialOverviewPanel.setOverview(
                        totalOffers,
                        averageCommission,
                        activeOffers,
                        inactiveOffers,
                        expiredOffers
                    );
                }
            }

        } catch (SQLException e) {
            showDatabaseError(
                "Could not load affiliate overview: " + e.getMessage()
            );
        }
    }

    // CUSTOM CONCENTRIC RADIAL AFFILIATE CHART
    private class RadialOverviewPanel extends JPanel {

        private static final long serialVersionUID = 1L;

        private final Color[] ringColors = {
            new Color(38, 188, 229),
            new Color(168, 121, 245),
            new Color(196, 154, 124),
            new Color(165, 217, 75)
        };

        private final String[] ringLabels = {
            "Average Commission",
            "Active Offers",
            "Inactive Offers",
            "Expired Offers"
        };

        private final String[] ringValues = {
            "0%", "0%", "0%", "0%"
        };

        private final double[] ringProgress = {
            0, 0, 0, 0
        };

        private String centerValue = "0";
        private String offerValue = "0 offers";

        RadialOverviewPanel() {

            setOpaque(false);
            setPreferredSize(new Dimension(440, 205));
            setMinimumSize(new Dimension(360, 190));
        }

        void setOverview(
            int totalOffers,
            double averageCommission,
            int activeOffers,
            int inactiveOffers,
            int expiredOffers
        ) {

            double activePercent = totalOffers == 0 ? 0 :
                activeOffers * 100.0 / totalOffers;

            double inactivePercent = totalOffers == 0 ? 0 :
                inactiveOffers * 100.0 / totalOffers;

            double expiredPercent = totalOffers == 0 ? 0 :
                expiredOffers * 100.0 / totalOffers;

            ringProgress[0] = clamp(averageCommission / 100.0);
            ringProgress[1] = clamp(activePercent / 100.0);
            ringProgress[2] = clamp(inactivePercent / 100.0);
            ringProgress[3] = clamp(expiredPercent / 100.0);

            ringValues[0] = String.format("%.2f%%", averageCommission);
            ringValues[1] = String.format("%.1f%%", activePercent);
            ringValues[2] = String.format("%.1f%%", inactivePercent);
            ringValues[3] = String.format("%.1f%%", expiredPercent);

            centerValue = String.valueOf(totalOffers);

            offerValue = totalOffers +
                (totalOffers == 1 ? " offer" : " offers");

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
                "TOTAL OFFERS",
                centerX - fm.stringWidth("TOTAL OFFERS") / 2,
                centerY + 17
            );

            // LEGEND
            int legendX = x + chartSize + 24;
            int legendY = y + 28;

            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.setColor(TEXT);

            g2.drawString(
                "AFFILIATE OVERVIEW",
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
                offerValue,
                legendX,
                getHeight() - 5
            );

            g2.dispose();
        }
    }

    // SHOW MESSAGE
    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "TrendScout",
            JOptionPane.INFORMATION_MESSAGE
        );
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