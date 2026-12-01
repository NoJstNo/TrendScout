
package trendscout;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;
import java.sql.SQLException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class CampaignsPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // MIDNIGHT BLUE AND PURPLE THEME

    private static final Color BACKGROUND = new Color(15, 17, 27);
    private static final Color CARD = new Color(27, 29, 43);
    private static final Color CARD_LIGHT = new Color(37, 39, 56);
    private static final Color PURPLE = new Color(169, 104, 255);
    private static final Color RED = new Color(225, 91, 117);
    private static final Color WHITE = new Color(245, 245, 255);
    private static final Color MUTED = new Color(165, 168, 190);
    private static final Color BORDER = new Color(54, 56, 75);

    // COMPONENTS

    private JTable campaignTable;
    private DefaultTableModel tableModel;

    private JTextField campaignNameField;
    private JTextField startDateField;
    private JTextField endDateField;
    private JTextField objectiveField;
    private JTextField searchField;

    private JComboBox<OfferItem> offerCombo;
    private JComboBox<String> statusCombo;

    private int selectedCampaignId = -1;

    public CampaignsPanel() {

        setLayout(new BorderLayout(0, 20));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        loadOffers();
        loadCampaigns();
    }

    // HEADER

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Campaign Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(WHITE);

        JLabel subtitle = new JLabel(
                "Manage campaigns connected to your affiliate offers."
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

    // CAMPAIGN FORM

    private JPanel createFormPanel() {

        JPanel panel = createCard();
        panel.setLayout(new BorderLayout(0, 15));

        JLabel title = new JLabel("Campaign Information");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(WHITE);

        panel.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);

        campaignNameField = new JTextField(18);
        startDateField = new JTextField(18);
        endDateField = new JTextField(18);
        objectiveField = new JTextField(18);

        offerCombo = new JComboBox<>();
        statusCombo = new JComboBox<>(
                new String[] {
                        "Active",
                        "Inactive",
                        "Completed"
                }
        );

        styleCombo(offerCombo);
        styleCombo(statusCombo);

        styleField(campaignNameField);
        styleField(startDateField);
        styleField(endDateField);
        styleField(objectiveField);

        int row = 0;

        addFormField(fields, "Campaign Name", campaignNameField, 0, row);
        addFormField(fields, "Affiliate Offer", offerCombo, 2, row);

        row++;

        addFormField(fields, "Start Date (YYYY-MM-DD)",
                startDateField, 0, row);
        addFormField(fields, "End Date (YYYY-MM-DD)",
                endDateField, 2, row);

        row++;

        addFormField(fields, "Campaign Objective",
                objectiveField, 0, row);
        addFormField(fields, "Campaign Status",
                statusCombo, 2, row);

        panel.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));

        JButton addButton = new JButton("Add Campaign");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        styleButton(addButton, PURPLE);
        styleButton(updateButton, new Color(105, 135, 255));
        styleButton(deleteButton, RED);
        styleButton(clearButton, CARD_LIGHT);

        addButton.addActionListener(e -> addCampaign());
        updateButton.addActionListener(e -> updateCampaign());
        deleteButton.addActionListener(e -> deleteCampaign());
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

        component.setPreferredSize(new Dimension(210, 32));

        panel.add(component, gbc);
    }

    // TABLE PANEL

    private JPanel createTablePanel() {

        JPanel panel = createCard();
        panel.setLayout(new BorderLayout(0, 15));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel title = new JLabel("Campaign Records");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(WHITE);

        JPanel searchPanel = new JPanel();
        searchPanel.setOpaque(false);

        searchField = new JTextField(20);
        styleField(searchField);
        searchField.setPreferredSize(new Dimension(220, 32));

        JButton searchButton = new JButton("Search");
        JButton resetButton = new JButton("Reset");

        styleButton(searchButton, PURPLE);
        styleButton(resetButton, CARD_LIGHT);

        searchButton.addActionListener(e -> searchCampaigns());
        resetButton.addActionListener(e -> {
            searchField.setText("");
            loadCampaigns();
        });

        searchField.addActionListener(e -> searchCampaigns());

        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(resetButton);

        top.add(title, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        String[] columns = {
                "Campaign ID",
                "Offer ID",
                "Affiliate Offer",
                "Campaign Name",
                "Start Date",
                "End Date",
                "Objective",
                "Status"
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

                return String.class;
            }
        };

        campaignTable = new JTable(tableModel);

        campaignTable.setRowHeight(34);
        campaignTable.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        campaignTable.setForeground(WHITE);
        campaignTable.setBackground(CARD);
        campaignTable.setGridColor(BORDER);
        campaignTable.setSelectionBackground(
                new Color(75, 55, 110)
        );
        campaignTable.setSelectionForeground(WHITE);
        campaignTable.setAutoCreateRowSorter(true);

        campaignTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );

        campaignTable.getTableHeader().setBackground(CARD_LIGHT);
        campaignTable.getTableHeader().setForeground(WHITE);
        campaignTable.getTableHeader().setPreferredSize(
                new Dimension(0, 36)
        );

        campaignTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                loadSelectedCampaign();
            }
        });

        JScrollPane scrollPane = new JScrollPane(campaignTable);
        scrollPane.setBorder(
                BorderFactory.createLineBorder(BORDER)
        );
        scrollPane.getViewport().setBackground(CARD);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // LOAD AFFILIATE OFFERS INTO DROPDOWN

    private void loadOffers() {

        offerCombo.removeAllItems();

        String sql =
                "SELECT offer_id, offer_name, affiliate_provider " +
                "FROM AffiliateOffer " +
                "ORDER BY offer_id ASC";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                int offerId = result.getInt("offer_id");

                String offerName = result.getString("offer_name");
                String provider = result.getString("affiliate_provider");

                offerCombo.addItem(
                        new OfferItem(offerId, offerName, provider)
                );
            }

        } catch (Exception e) {

            showError("Unable to load affiliate offers.\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // LOAD ALL CAMPAIGNS

    private void loadCampaigns() {

        tableModel.setRowCount(0);

        String sql =
                "SELECT c.campaign_id, c.offer_id, " +
                "a.offer_name, c.campaign_name, " +
                "c.campaign_start_date, c.campaign_end_date, " +
                "c.campaign_objective, c.campaign_status " +
                "FROM Campaign c " +
                "INNER JOIN AffiliateOffer a " +
                "ON c.offer_id = a.offer_id " +
                "ORDER BY c.campaign_id ASC";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                Object[] row = {
                        result.getInt("campaign_id"),
                        result.getInt("offer_id"),
                        result.getString("offer_name"),
                        result.getString("campaign_name"),
                        result.getDate("campaign_start_date"),
                        result.getDate("campaign_end_date"),
                        result.getString("campaign_objective"),
                        result.getString("campaign_status")
                };

                tableModel.addRow(row);
            }

        } catch (Exception e) {

            showError("Unable to load campaigns.\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // SEARCH CAMPAIGNS

    private void searchCampaigns() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadCampaigns();
            return;
        }

        tableModel.setRowCount(0);

        String sql =
                "SELECT c.campaign_id, c.offer_id, " +
                "a.offer_name, c.campaign_name, " +
                "c.campaign_start_date, c.campaign_end_date, " +
                "c.campaign_objective, c.campaign_status " +
                "FROM Campaign c " +
                "INNER JOIN AffiliateOffer a " +
                "ON c.offer_id = a.offer_id " +
                "WHERE CAST(c.campaign_id AS CHAR) LIKE ? " +
                "OR CAST(c.offer_id AS CHAR) LIKE ? " +
                "OR a.offer_name LIKE ? " +
                "OR c.campaign_name LIKE ? " +
                "OR c.campaign_objective LIKE ? " +
                "OR c.campaign_status LIKE ? " +
                "ORDER BY c.campaign_id ASC";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            String search = "%" + keyword + "%";

            for (int i = 1; i <= 6; i++) {
                statement.setString(i, search);
            }

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Object[] row = {
                            result.getInt("campaign_id"),
                            result.getInt("offer_id"),
                            result.getString("offer_name"),
                            result.getString("campaign_name"),
                            result.getDate("campaign_start_date"),
                            result.getDate("campaign_end_date"),
                            result.getString("campaign_objective"),
                            result.getString("campaign_status")
                    };

                    tableModel.addRow(row);
                }
            }

        } catch (Exception e) {

            showError("Search failed.\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // ADD CAMPAIGN

    private void addCampaign() {

        if (!validateInputs()) {
            return;
        }

        OfferItem selectedOffer =
                (OfferItem) offerCombo.getSelectedItem();

        String sql =
                "INSERT INTO Campaign " +
                "(offer_id, campaign_name, campaign_start_date, " +
                "campaign_end_date, campaign_objective, campaign_status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, selectedOffer.getOfferId());
            statement.setString(2, campaignNameField.getText().trim());
            statement.setDate(3, Date.valueOf(
                    startDateField.getText().trim()
            ));
            statement.setDate(4, Date.valueOf(
                    endDateField.getText().trim()
            ));
            statement.setString(5, objectiveField.getText().trim());
            statement.setString(
                    6,
                    (String) statusCombo.getSelectedItem()
            );

            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Campaign added successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            loadCampaigns();

        } catch (Exception e) {

            showError("Unable to add campaign.\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // UPDATE CAMPAIGN

    private void updateCampaign() {

        if (selectedCampaignId == -1) {

            showWarning("Please select a campaign from the table first.");
            return;
        }

        if (!validateInputs()) {
            return;
        }

        OfferItem selectedOffer =
                (OfferItem) offerCombo.getSelectedItem();

        String sql =
                "UPDATE Campaign SET " +
                "offer_id = ?, " +
                "campaign_name = ?, " +
                "campaign_start_date = ?, " +
                "campaign_end_date = ?, " +
                "campaign_objective = ?, " +
                "campaign_status = ? " +
                "WHERE campaign_id = ?";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, selectedOffer.getOfferId());
            statement.setString(2, campaignNameField.getText().trim());
            statement.setDate(3, Date.valueOf(
                    startDateField.getText().trim()
            ));
            statement.setDate(4, Date.valueOf(
                    endDateField.getText().trim()
            ));
            statement.setString(5, objectiveField.getText().trim());
            statement.setString(
                    6,
                    (String) statusCombo.getSelectedItem()
            );
            statement.setInt(7, selectedCampaignId);

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated > 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Campaign updated successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                clearForm();
                loadCampaigns();

            } else {
                showWarning("No campaign was updated.");
            }

        } catch (Exception e) {

            showError("Unable to update campaign.\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // DELETE CAMPAIGN

    private void deleteCampaign() {

        if (selectedCampaignId == -1) {

            showWarning("Please select a campaign from the table first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this campaign?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
                "DELETE FROM Campaign WHERE campaign_id = ?";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, selectedCampaignId);

            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Campaign deleted successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            loadCampaigns();

        } catch (SQLException e) {

            showError(
                    "Unable to delete campaign.\n" +
                    "It may already be referenced by a Promotion.\n\n" +
                    e.getMessage()
            );

            e.printStackTrace();

        } catch (Exception e) {

            showError("Unable to delete campaign.\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // LOAD SELECTED CAMPAIGN INTO FORM

    private void loadSelectedCampaign() {

        int selectedRow = campaignTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        // Important when the table is sorted.

        int modelRow =
                campaignTable.convertRowIndexToModel(selectedRow);

        selectedCampaignId =
                (Integer) tableModel.getValueAt(modelRow, 0);

        int offerId =
                (Integer) tableModel.getValueAt(modelRow, 1);

        String campaignName =
                String.valueOf(tableModel.getValueAt(modelRow, 3));

        String startDate =
                String.valueOf(tableModel.getValueAt(modelRow, 4));

        String endDate =
                String.valueOf(tableModel.getValueAt(modelRow, 5));

        String objective =
                String.valueOf(tableModel.getValueAt(modelRow, 6));

        String status =
                String.valueOf(tableModel.getValueAt(modelRow, 7));

        campaignNameField.setText(campaignName);
        startDateField.setText(startDate);
        endDateField.setText(endDate);
        objectiveField.setText(objective);

        // Select the corresponding affiliate offer.

        for (int i = 0; i < offerCombo.getItemCount(); i++) {

            OfferItem item = offerCombo.getItemAt(i);

            if (item.getOfferId() == offerId) {
                offerCombo.setSelectedIndex(i);
                break;
            }
        }

        statusCombo.setSelectedItem(status);
    }

    // INPUT VALIDATION

    private boolean validateInputs() {

        if (campaignNameField.getText().trim().isEmpty()) {
            showWarning("Please enter a campaign name.");
            campaignNameField.requestFocus();
            return false;
        }

        if (offerCombo.getSelectedItem() == null) {

            showWarning(
                    "No affiliate offers available. " +
                    "Please add an Affiliate Offer first."
            );

            return false;
        }

        if (startDateField.getText().trim().isEmpty()
                || endDateField.getText().trim().isEmpty()) {

            showWarning("Please enter both campaign dates.");
            return false;
        }

        if (objectiveField.getText().trim().isEmpty()) {
            showWarning("Please enter the campaign objective.");
            objectiveField.requestFocus();
            return false;
        }

        try {

            Date startDate =
                    Date.valueOf(startDateField.getText().trim());

            Date endDate =
                    Date.valueOf(endDateField.getText().trim());

            if (endDate.before(startDate)) {

                showWarning(
                        "The end date cannot be earlier than the start date."
                );

                return false;
            }

        } catch (IllegalArgumentException e) {

            showWarning(
                    "Invalid date format.\n" +
                    "Please use YYYY-MM-DD.\n\n" +
                    "Example: 2026-11-29"
            );

            return false;
        }

        if (statusCombo.getSelectedItem() == null) {
            showWarning("Please select a campaign status.");
            return false;
        }

        return true;
    }

    // CLEAR FORM

    private void clearForm() {

        selectedCampaignId = -1;

        campaignNameField.setText("");
        startDateField.setText("");
        endDateField.setText("");
        objectiveField.setText("");

        if (offerCombo.getItemCount() > 0) {
            offerCombo.setSelectedIndex(0);
        }

        statusCombo.setSelectedIndex(0);

        campaignTable.clearSelection();
    }

    // REFRESH

    private void refreshData() {

        loadOffers();
        loadCampaigns();
        clearForm();

        JOptionPane.showMessageDialog(
                this,
                "Campaign records refreshed.",
                "Refresh",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // OFFER ITEM CLASS FOR DROPDOWN

    private static class OfferItem {

        private final int offerId;
        private final String offerName;
        private final String provider;

        public OfferItem(
                int offerId,
                String offerName,
                String provider) {

            this.offerId = offerId;
            this.offerName = offerName;
            this.provider = provider;
        }

        public int getOfferId() {
            return offerId;
        }

        @Override
        public String toString() {

            return offerId + " - " + offerName +
                    " (" + provider + ")";
        }
    }

    // CARD DESIGN

    private JPanel createCard() {

        JPanel panel = new JPanel();

        panel.setBackground(CARD);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(17, 17, 17, 17)
                )
        );

        return panel;
    }

    // FIELD DESIGN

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
