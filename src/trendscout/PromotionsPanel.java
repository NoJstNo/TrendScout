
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
import java.sql.SQLException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PromotionsPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // COLORS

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
    private JComboBox<OfferItem> offerCombo;
    private JComboBox<CampaignItem> campaignCombo;
    private JComboBox<String> contentTypeCombo;

    private JTextField promotionDateField;
    private JTextField clicksField;
    private JTextField ordersField;
    private JTextField unitsSoldField;
    private JTextField salesValueField;
    private JTextField commissionField;
    private JTextField searchField;

    // TABLE COMPONENTS

    private JTable promotionTable;
    private DefaultTableModel tableModel;

    private int selectedPromotionId = -1;

    // CONSTRUCTOR

    public PromotionsPanel() {

        setLayout(new BorderLayout(0, 20));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        loadProducts();
        loadOffers();
        loadCampaigns();
        loadPromotions();
    }

    // HEADER

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Promotion Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(WHITE);

        JLabel subtitle = new JLabel(
            "Track promotional activities, clicks, orders, sales, and commissions."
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

    // PROMOTION FORM

    private JPanel createFormPanel() {

        JPanel panel = createCard();
        panel.setLayout(new BorderLayout(0, 12));

        JLabel title = new JLabel("Promotion Information");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(WHITE);

        panel.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);

        productCombo = new JComboBox<>();
        offerCombo = new JComboBox<>();
        campaignCombo = new JComboBox<>();

        contentTypeCombo = new JComboBox<>(
            new String[] {
                "Video",
                "Image",
                "Live",
                "Other"
            }
        );

        promotionDateField = new JTextField(15);
        clicksField = new JTextField(15);
        ordersField = new JTextField(15);
        unitsSoldField = new JTextField(15);
        salesValueField = new JTextField(15);
        commissionField = new JTextField(15);

        styleCombo(productCombo);
        styleCombo(offerCombo);
        styleCombo(campaignCombo);
        styleCombo(contentTypeCombo);

        styleField(promotionDateField);
        styleField(clicksField);
        styleField(ordersField);
        styleField(unitsSoldField);
        styleField(salesValueField);
        styleField(commissionField);

        int row = 0;

        addFormField(fields, "Product", productCombo, 0, row);
        addFormField(fields, "Affiliate Offer", offerCombo, 2, row);

        row++;

        addFormField(fields, "Campaign", campaignCombo, 0, row);
        addFormField(
            fields,
            "Promotion Date (YYYY-MM-DD)",
            promotionDateField,
            2,
            row
        );

        row++;

        addFormField(fields, "Content Type", contentTypeCombo, 0, row);
        addFormField(fields, "Clicks", clicksField, 2, row);

        row++;

        addFormField(fields, "Orders", ordersField, 0, row);
        addFormField(fields, "Units Sold", unitsSoldField, 2, row);

        row++;

        addFormField(fields, "Sales Value (PHP)", salesValueField, 0, row);
        addFormField(
            fields,
            "Commission Earned (PHP)",
            commissionField,
            2,
            row
        );

        panel.add(fields, BorderLayout.CENTER);

        /*
         * IMPORTANT:
         * Campaign dropdown is NOT filtered by Affiliate Offer.
         * Selecting a campaign automatically selects its matching offer.
         */

        campaignCombo.addActionListener(e -> syncOfferWithCampaign());

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));

        JButton addButton = new JButton("Add Promotion");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        styleButton(addButton, PURPLE);
        styleButton(updateButton, new Color(105, 135, 255));
        styleButton(deleteButton, RED);
        styleButton(clearButton, CARD_LIGHT);

        addButton.addActionListener(e -> addPromotion());
        updateButton.addActionListener(e -> updatePromotion());
        deleteButton.addActionListener(e -> deletePromotion());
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
        int row
    ) {

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(4, 7, 4, 7);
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

        JLabel title = new JLabel("Promotion Records");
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

        searchButton.addActionListener(e -> searchPromotions());

        resetButton.addActionListener(e -> {
            searchField.setText("");
            loadPromotions();
        });

        searchField.addActionListener(e -> searchPromotions());

        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(resetButton);

        top.add(title, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        String[] columns = {
            "Promotion ID",
            "Product ID",
            "Product",
            "Offer ID",
            "Affiliate Offer",
            "Campaign ID",
            "Campaign",
            "Date",
            "Content Type",
            "Clicks",
            "Orders",
            "Units Sold",
            "Sales Value",
            "Commission"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {

                if (column == 0 || column == 1
                    || column == 3 || column == 5
                    || column == 9 || column == 10
                    || column == 11) {

                    return Integer.class;
                }

                if (column == 12 || column == 13) {
                    return BigDecimal.class;
                }

                return String.class;
            }
        };

        promotionTable = new JTable(tableModel);

        promotionTable.setRowHeight(32);
        promotionTable.setFont(new Font("SansSerif", Font.PLAIN, 11));
        promotionTable.setForeground(WHITE);
        promotionTable.setBackground(CARD);
        promotionTable.setGridColor(BORDER);

        promotionTable.setSelectionBackground(
            new Color(75, 55, 110)
        );

        promotionTable.setSelectionForeground(WHITE);
        promotionTable.setAutoCreateRowSorter(true);

        promotionTable.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 11)
        );

        promotionTable.getTableHeader().setBackground(CARD_LIGHT);
        promotionTable.getTableHeader().setForeground(WHITE);
        promotionTable.getTableHeader().setPreferredSize(
            new Dimension(0, 36)
        );

        promotionTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                loadSelectedPromotion();
            }
        });

        JScrollPane scrollPane = new JScrollPane(promotionTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollPane.getViewport().setBackground(CARD);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // LOAD PRODUCTS

    private void loadProducts() {

        productCombo.removeAllItems();

        String sql =
            "SELECT product_id, product_name " +
            "FROM Product ORDER BY product_id ASC";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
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

    // LOAD AFFILIATE OFFERS

    private void loadOffers() {

        offerCombo.removeAllItems();

        String sql =
            "SELECT offer_id, offer_name, affiliate_provider " +
            "FROM AffiliateOffer ORDER BY offer_id ASC";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                offerCombo.addItem(
                    new OfferItem(
                        result.getInt("offer_id"),
                        result.getString("offer_name"),
                        result.getString("affiliate_provider")
                    )
                );
            }

        } catch (Exception e) {

            showError(
                "Unable to load affiliate offers.\n" + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // LOAD ALL CAMPAIGNS - NO OFFER FILTER

    private void loadCampaigns() {

        campaignCombo.removeAllItems();

        String sql =
            "SELECT campaign_id, offer_id, campaign_name " +
            "FROM Campaign ORDER BY campaign_id ASC";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                campaignCombo.addItem(
                    new CampaignItem(
                        result.getInt("campaign_id"),
                        result.getInt("offer_id"),
                        result.getString("campaign_name")
                    )
                );
            }

        } catch (Exception e) {

            showError("Unable to load campaigns.\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // WHEN CAMPAIGN IS SELECTED, MATCH ITS AFFILIATE OFFER

    private void syncOfferWithCampaign() {

        if (campaignCombo == null || offerCombo == null) {
            return;
        }

        CampaignItem selectedCampaign =
            (CampaignItem) campaignCombo.getSelectedItem();

        if (selectedCampaign == null) {
            return;
        }

        for (int i = 0; i < offerCombo.getItemCount(); i++) {

            OfferItem offer = offerCombo.getItemAt(i);

            if (offer.getOfferId() == selectedCampaign.getOfferId()) {

                if (offerCombo.getSelectedIndex() != i) {
                    offerCombo.setSelectedIndex(i);
                }

                return;
            }
        }
    }

    // LOAD PROMOTIONS

    private void loadPromotions() {

        tableModel.setRowCount(0);

        String sql =
            "SELECT p.promotion_id, p.product_id, " +
            "pr.product_name, p.offer_id, " +
            "a.offer_name, p.campaign_id, " +
            "c.campaign_name, p.promotion_date, " +
            "p.content_type, p.clicks_count, " +
            "p.orders_count, p.units_sold, " +
            "p.sales_value, p.commission_earned " +
            "FROM Promotion p " +
            "INNER JOIN Product pr " +
            "ON p.product_id = pr.product_id " +
            "INNER JOIN AffiliateOffer a " +
            "ON p.offer_id = a.offer_id " +
            "INNER JOIN Campaign c " +
            "ON p.campaign_id = c.campaign_id " +
            "ORDER BY p.promotion_id ASC";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {
                addResultToTable(result);
            }

        } catch (Exception e) {

            showError("Unable to load promotions.\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // ADD RESULT TO TABLE

    private void addResultToTable(ResultSet result) throws SQLException {

        Object[] row = {
            result.getInt("promotion_id"),
            result.getInt("product_id"),
            result.getString("product_name"),
            result.getInt("offer_id"),
            result.getString("offer_name"),
            result.getInt("campaign_id"),
            result.getString("campaign_name"),
            result.getDate("promotion_date"),
            result.getString("content_type"),
            result.getInt("clicks_count"),
            result.getInt("orders_count"),
            result.getInt("units_sold"),
            result.getBigDecimal("sales_value"),
            result.getBigDecimal("commission_earned")
        };

        tableModel.addRow(row);
    }

    // SEARCH PROMOTIONS

    private void searchPromotions() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadPromotions();
            return;
        }

        tableModel.setRowCount(0);

        String sql =
            "SELECT p.promotion_id, p.product_id, " +
            "pr.product_name, p.offer_id, " +
            "a.offer_name, p.campaign_id, " +
            "c.campaign_name, p.promotion_date, " +
            "p.content_type, p.clicks_count, " +
            "p.orders_count, p.units_sold, " +
            "p.sales_value, p.commission_earned " +
            "FROM Promotion p " +
            "INNER JOIN Product pr ON p.product_id = pr.product_id " +
            "INNER JOIN AffiliateOffer a ON p.offer_id = a.offer_id " +
            "INNER JOIN Campaign c ON p.campaign_id = c.campaign_id " +
            "WHERE CAST(p.promotion_id AS CHAR) LIKE ? " +
            "OR pr.product_name LIKE ? " +
            "OR a.offer_name LIKE ? " +
            "OR c.campaign_name LIKE ? " +
            "OR p.content_type LIKE ? " +
            "OR CAST(p.promotion_date AS CHAR) LIKE ? " +
            "ORDER BY p.promotion_id ASC";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            String search = "%" + keyword + "%";

            for (int i = 1; i <= 6; i++) {
                statement.setString(i, search);
            }

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    addResultToTable(result);
                }
            }

        } catch (Exception e) {

            showError("Search failed.\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // ADD PROMOTION

    private void addPromotion() {

        if (!validateInputs()) {
            return;
        }

        ProductItem product =
            (ProductItem) productCombo.getSelectedItem();

        OfferItem offer =
            (OfferItem) offerCombo.getSelectedItem();

        CampaignItem campaign =
            (CampaignItem) campaignCombo.getSelectedItem();

        String sql =
            "INSERT INTO Promotion " +
            "(product_id, offer_id, campaign_id, " +
            "promotion_date, content_type, clicks_count, " +
            "orders_count, units_sold, sales_value, " +
            "commission_earned) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, product.getProductId());
            statement.setInt(2, offer.getOfferId());
            statement.setInt(3, campaign.getCampaignId());

            statement.setDate(4, Date.valueOf(
                promotionDateField.getText().trim()
            ));

            statement.setString(
                5,
                (String) contentTypeCombo.getSelectedItem()
            );

            statement.setInt(6, Integer.parseInt(
                clicksField.getText().trim()
            ));

            statement.setInt(7, Integer.parseInt(
                ordersField.getText().trim()
            ));

            statement.setInt(8, Integer.parseInt(
                unitsSoldField.getText().trim()
            ));

            statement.setBigDecimal(9, new BigDecimal(
                salesValueField.getText().trim()
            ));

            statement.setBigDecimal(10, new BigDecimal(
                commissionField.getText().trim()
            ));

            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Promotion added successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            loadPromotions();

        } catch (Exception e) {

            showError("Unable to add promotion.\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // UPDATE PROMOTION

    private void updatePromotion() {

        if (selectedPromotionId == -1) {

            showWarning("Please select a promotion from the table first.");
            return;
        }

        if (!validateInputs()) {
            return;
        }

        ProductItem product =
            (ProductItem) productCombo.getSelectedItem();

        OfferItem offer =
            (OfferItem) offerCombo.getSelectedItem();

        CampaignItem campaign =
            (CampaignItem) campaignCombo.getSelectedItem();

        String sql =
            "UPDATE Promotion SET " +
            "product_id = ?, offer_id = ?, campaign_id = ?, " +
            "promotion_date = ?, content_type = ?, clicks_count = ?, " +
            "orders_count = ?, units_sold = ?, sales_value = ?, " +
            "commission_earned = ? " +
            "WHERE promotion_id = ?";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, product.getProductId());
            statement.setInt(2, offer.getOfferId());
            statement.setInt(3, campaign.getCampaignId());

            statement.setDate(4, Date.valueOf(
                promotionDateField.getText().trim()
            ));

            statement.setString(
                5,
                (String) contentTypeCombo.getSelectedItem()
            );

            statement.setInt(6, Integer.parseInt(
                clicksField.getText().trim()
            ));

            statement.setInt(7, Integer.parseInt(
                ordersField.getText().trim()
            ));

            statement.setInt(8, Integer.parseInt(
                unitsSoldField.getText().trim()
            ));

            statement.setBigDecimal(9, new BigDecimal(
                salesValueField.getText().trim()
            ));

            statement.setBigDecimal(10, new BigDecimal(
                commissionField.getText().trim()
            ));

            statement.setInt(11, selectedPromotionId);

            int updated = statement.executeUpdate();

            if (updated > 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Promotion updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
                );

                clearForm();
                loadPromotions();

            } else {
                showWarning("No promotion was updated.");
            }

        } catch (Exception e) {

            showError("Unable to update promotion.\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // DELETE PROMOTION

    private void deletePromotion() {

        if (selectedPromotionId == -1) {

            showWarning("Please select a promotion from the table first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this promotion?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
            "DELETE FROM Promotion WHERE promotion_id = ?";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, selectedPromotionId);
            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Promotion deleted successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            loadPromotions();

        } catch (Exception e) {

            showError("Unable to delete promotion.\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // LOAD SELECTED PROMOTION

    private void loadSelectedPromotion() {

        int selectedRow = promotionTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        int modelRow =
            promotionTable.convertRowIndexToModel(selectedRow);

        selectedPromotionId =
            (Integer) tableModel.getValueAt(modelRow, 0);

        int productId =
            (Integer) tableModel.getValueAt(modelRow, 1);

        int offerId =
            (Integer) tableModel.getValueAt(modelRow, 3);

        int campaignId =
            (Integer) tableModel.getValueAt(modelRow, 5);

        String date =
            String.valueOf(tableModel.getValueAt(modelRow, 7));

        String contentType =
            String.valueOf(tableModel.getValueAt(modelRow, 8));

        String clicks =
            String.valueOf(tableModel.getValueAt(modelRow, 9));

        String orders =
            String.valueOf(tableModel.getValueAt(modelRow, 10));

        String units =
            String.valueOf(tableModel.getValueAt(modelRow, 11));

        String sales =
            String.valueOf(tableModel.getValueAt(modelRow, 12));

        String commission =
            String.valueOf(tableModel.getValueAt(modelRow, 13));

        selectProduct(productId);
        selectOffer(offerId);
        selectCampaign(campaignId);

        promotionDateField.setText(date);
        contentTypeCombo.setSelectedItem(contentType);

        clicksField.setText(clicks);
        ordersField.setText(orders);
        unitsSoldField.setText(units);
        salesValueField.setText(sales);
        commissionField.setText(commission);
    }

    // SELECT PRODUCT

    private void selectProduct(int productId) {

        for (int i = 0; i < productCombo.getItemCount(); i++) {

            ProductItem item = productCombo.getItemAt(i);

            if (item.getProductId() == productId) {
                productCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    // SELECT OFFER

    private void selectOffer(int offerId) {

        for (int i = 0; i < offerCombo.getItemCount(); i++) {

            OfferItem item = offerCombo.getItemAt(i);

            if (item.getOfferId() == offerId) {
                offerCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    // SELECT CAMPAIGN

    private void selectCampaign(int campaignId) {

        for (int i = 0; i < campaignCombo.getItemCount(); i++) {

            CampaignItem item = campaignCombo.getItemAt(i);

            if (item.getCampaignId() == campaignId) {
                campaignCombo.setSelectedIndex(i);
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

        if (offerCombo.getSelectedItem() == null) {
            showWarning("Please add or select an Affiliate Offer first.");
            return false;
        }

        if (campaignCombo.getSelectedItem() == null) {
            showWarning("Please add or select a Campaign first.");
            return false;
        }

        CampaignItem campaign =
            (CampaignItem) campaignCombo.getSelectedItem();

        OfferItem offer =
            (OfferItem) offerCombo.getSelectedItem();

        if (campaign.getOfferId() != offer.getOfferId()) {
            showWarning(
                "The selected Campaign does not belong to the selected Affiliate Offer."
            );
            return false;
        }

        if (promotionDateField.getText().trim().isEmpty()) {
            showWarning("Please enter the promotion date.");
            return false;
        }

        if (clicksField.getText().trim().isEmpty()
            || ordersField.getText().trim().isEmpty()
            || unitsSoldField.getText().trim().isEmpty()) {

            showWarning("Please complete clicks, orders, and units sold.");
            return false;
        }

        if (salesValueField.getText().trim().isEmpty()
            || commissionField.getText().trim().isEmpty()) {

            showWarning("Please enter sales value and commission earned.");
            return false;
        }

        try {

            Date.valueOf(promotionDateField.getText().trim());

        } catch (IllegalArgumentException e) {

            showWarning(
                "Invalid date format.\n" +
                "Please use YYYY-MM-DD.\n" +
                "Example: 2026-11-29"
            );

            return false;
        }

        try {

            int clicks = Integer.parseInt(clicksField.getText().trim());
            int orders = Integer.parseInt(ordersField.getText().trim());
            int units = Integer.parseInt(unitsSoldField.getText().trim());

            if (clicks < 0 || orders < 0 || units < 0) {
                showWarning("Clicks, orders, and units sold cannot be negative.");
                return false;
            }

            if (orders > clicks) {
                showWarning("Orders should not exceed clicks.");
                return false;
            }

            if (units < orders) {
                showWarning("Units sold should not be less than orders.");
                return false;
            }

        } catch (NumberFormatException e) {

            showWarning(
                "Clicks, orders, and units sold must be whole numbers."
            );

            return false;
        }

        try {

            BigDecimal sales =
                new BigDecimal(salesValueField.getText().trim());

            BigDecimal commission =
                new BigDecimal(commissionField.getText().trim());

            if (sales.compareTo(BigDecimal.ZERO) < 0
                || commission.compareTo(BigDecimal.ZERO) < 0) {

                showWarning("Sales value and commission cannot be negative.");
                return false;
            }

        } catch (NumberFormatException e) {

            showWarning(
                "Sales value and commission must be valid numbers."
            );

            return false;
        }

        if (contentTypeCombo.getSelectedItem() == null) {
            showWarning("Please select a content type.");
            return false;
        }

        return true;
    }

    // CLEAR FORM

    private void clearForm() {

        selectedPromotionId = -1;

        promotionDateField.setText("");
        clicksField.setText("");
        ordersField.setText("");
        unitsSoldField.setText("");
        salesValueField.setText("");
        commissionField.setText("");

        if (productCombo.getItemCount() > 0) {
            productCombo.setSelectedIndex(0);
        }

        if (offerCombo.getItemCount() > 0) {
            offerCombo.setSelectedIndex(0);
        }

        if (campaignCombo.getItemCount() > 0) {
            campaignCombo.setSelectedIndex(0);
        }

        contentTypeCombo.setSelectedIndex(0);

        promotionTable.clearSelection();
    }

    // REFRESH DATA

    private void refreshData() {

        loadProducts();
        loadOffers();
        loadCampaigns();
        loadPromotions();

        clearForm();

        JOptionPane.showMessageDialog(
            this,
            "Promotion records refreshed.",
            "Refresh",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // PRODUCT ITEM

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

    // OFFER ITEM

    private static class OfferItem {

        private final int offerId;
        private final String offerName;
        private final String provider;

        public OfferItem(
            int offerId,
            String offerName,
            String provider
        ) {

            this.offerId = offerId;
            this.offerName = offerName;
            this.provider = provider;
        }

        public int getOfferId() {
            return offerId;
        }

        @Override
        public String toString() {
            return offerId + " - " + offerName + " (" + provider + ")";
        }
    }

    // CAMPAIGN ITEM

    private static class CampaignItem {

        private final int campaignId;
        private final int offerId;
        private final String campaignName;

        public CampaignItem(
            int campaignId,
            int offerId,
            String campaignName
        ) {

            this.campaignId = campaignId;
            this.offerId = offerId;
            this.campaignName = campaignName;
        }

        public int getCampaignId() {
            return campaignId;
        }

        public int getOfferId() {
            return offerId;
        }

        @Override
        public String toString() {
            return campaignId + " - " + campaignName;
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

        button.setBorder(
            new EmptyBorder(9, 15, 9, 15)
        );

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );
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
