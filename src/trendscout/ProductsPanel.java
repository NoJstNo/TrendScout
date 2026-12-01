
package trendscout;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class ProductsPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    // TREND SCOUT COLORS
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

    public ProductsPanel() {

        setLayout(new BorderLayout(20, 20));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        // PAGE HEADER
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Products");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Manage your discovered products and product information."
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(7));
        headerPanel.add(subtitle);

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
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setBackground(CARD_LIGHT);
        searchField.setForeground(TEXT);
        searchField.setCaretColor(TEXT);

        searchField.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(5, 8, 5, 8)
            )
        );

        toolbar.add(addButton);
        toolbar.add(updateButton);
        toolbar.add(deleteButton);
        toolbar.add(searchLabel);
        toolbar.add(searchField);
        toolbar.add(searchButton);
        toolbar.add(refreshButton);

        // TABLE COLUMNS
        String[] columns = {
            "Product ID",
            "Product Name",
            "Category",
            "Description",
            "Price",
            "Status",
            "Image"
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

                if (columnIndex == 0) {
                    return Integer.class;
                }

                if (columnIndex == 4) {
                    return BigDecimal.class;
                }

                return String.class;
            }
        };

        // CREATE TABLE
        productTable = new JTable(tableModel);

        productTable.setAutoCreateRowSorter(true);
        productTable.setRowHeight(38);
        productTable.setFont(new Font("SansSerif", Font.PLAIN, 13));

        productTable.setForeground(TEXT);
        productTable.setBackground(CARD);

        productTable.setSelectionBackground(
            new Color(75, 55, 110)
        );

        productTable.setSelectionForeground(Color.WHITE);
        productTable.setGridColor(BORDER);
        productTable.setShowGrid(true);
        productTable.setIntercellSpacing(new Dimension(0, 1));

        productTable.setAutoResizeMode(
            JTable.AUTO_RESIZE_ALL_COLUMNS
        );

        DefaultTableCellRenderer renderer =
            new DefaultTableCellRenderer();

        renderer.setHorizontalAlignment(SwingConstants.LEFT);

        productTable.setDefaultRenderer(Object.class, renderer);
        productTable.setDefaultRenderer(Integer.class, renderer);
        productTable.setDefaultRenderer(BigDecimal.class, renderer);

        // TABLE HEADER
        JTableHeader tableHeader = productTable.getTableHeader();

        tableHeader.setFont(new Font("SansSerif", Font.BOLD, 13));
        tableHeader.setBackground(CARD_LIGHT);
        tableHeader.setForeground(TEXT);
        tableHeader.setPreferredSize(new Dimension(0, 42));

        tableHeader.setBorder(
            BorderFactory.createMatteBorder(
                0, 0, 1, 0, BORDER
            )
        );

        // SCROLL PANE
        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        scrollPane.getViewport().setBackground(CARD);
        scrollPane.getVerticalScrollBar().setBackground(CARD);
        scrollPane.getHorizontalScrollBar().setBackground(CARD);

        // TABLE CONTAINER
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(CARD);
        tablePanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // PAGE LAYOUT
        JPanel topPanel = new JPanel(
            new BorderLayout(0, 15)
        );

        topPanel.setOpaque(false);
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(toolbar, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        searchButton.addActionListener(e -> searchProducts());

        searchField.addActionListener(e -> searchProducts());

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadProducts();
        });

        // LOAD DATABASE RECORDS
        loadProducts();
    }

    // BUTTON DESIGN
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);

        button.setBorder(
            new EmptyBorder(10, 18, 10, 18)
        );

        button.setCursor(
            new java.awt.Cursor(
                java.awt.Cursor.HAND_CURSOR
            )
        );

        return button;
    }

    // LOAD ALL PRODUCTS
    private void loadProducts() {

        tableModel.setRowCount(0);

        String sql =
            "SELECT product_id, product_name, category, " +
            "product_description, product_price, product_status, " +
            "product_image FROM Product ORDER BY product_id";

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
    }

    // ADD DATABASE RECORD TO TABLE
    private void addResultRow(ResultSet result) throws SQLException {

        String imagePath = result.getString("product_image");

        String imageStatus =
            (imagePath == null || imagePath.trim().isEmpty())
            ? "No image"
            : "Uploaded";

        Object[] row = {

            result.getInt("product_id"),
            result.getString("product_name"),
            result.getString("category"),
            result.getString("product_description"),
            result.getBigDecimal("product_price"),
            result.getString("product_status"),
            imageStatus
        };

        tableModel.addRow(row);
    }

    // SEARCH PRODUCTS
    private void searchProducts() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadProducts();
            return;
        }

        tableModel.setRowCount(0);

        String sql =
            "SELECT product_id, product_name, category, " +
            "product_description, product_price, product_status, " +
            "product_image FROM Product WHERE " +

            "CAST(product_id AS CHAR) LIKE ? OR " +
            "LOWER(product_name) LIKE LOWER(?) OR " +
            "LOWER(COALESCE(category, '')) LIKE LOWER(?) OR " +
            "LOWER(COALESCE(product_description, '')) LIKE LOWER(?) OR " +
            "CAST(product_price AS CHAR) LIKE ? OR " +
            "LOWER(COALESCE(product_status, '')) LIKE LOWER(?) " +

            "ORDER BY product_id";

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

                for (int i = 1; i <= 6; i++) {
                    statement.setString(i, searchValue);
                }

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {
                        addResultRow(result);
                    }
                }
            }

            if (tableModel.getRowCount() == 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "No matching products were found.",
                    "Search Results",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (SQLException e) {
            showDatabaseError(e.getMessage());
        }
    }

    // COMPACT PRODUCT FORM
    private JPanel createProductForm(
        JTextField nameField,
        JTextField categoryField,
        JTextArea descriptionArea,
        JTextField priceField,
        JComboBox<String> statusBox,
        JLabel imagePreview,
        JButton chooseImageButton,
        JButton removeImageButton
    ) {

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(10, 10, 10, 10));

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        Font labelFont = new Font("SansSerif", Font.BOLD, 12);

        nameField.setPreferredSize(new Dimension(260, 30));
        categoryField.setPreferredSize(new Dimension(260, 30));
        priceField.setPreferredSize(new Dimension(260, 30));
        statusBox.setPreferredSize(new Dimension(260, 30));

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        descriptionScroll.setPreferredSize(new Dimension(260, 65));

        // PRODUCT NAME
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;

        JLabel nameLabel = new JLabel("Product Name:");
        nameLabel.setFont(labelFont);
        form.add(nameLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(nameField, gbc);

        // CATEGORY
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;

        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setFont(labelFont);
        form.add(categoryLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(categoryField, gbc);

        // DESCRIPTION
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;

        JLabel descriptionLabel = new JLabel("Description:");
        descriptionLabel.setFont(labelFont);
        form.add(descriptionLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(descriptionScroll, gbc);

        // PRICE
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;

        JLabel priceLabel = new JLabel("Price:");
        priceLabel.setFont(labelFont);
        form.add(priceLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(priceField, gbc);

        // STATUS
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0;

        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setFont(labelFont);
        form.add(statusLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(statusBox, gbc);

        // IMAGE PREVIEW AND BUTTONS
        JPanel imagePanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        imagePanel.setBackground(Color.WHITE);

        imagePreview.setPreferredSize(new Dimension(85, 85));
        imagePreview.setHorizontalAlignment(SwingConstants.CENTER);
        imagePreview.setBorder(
            BorderFactory.createLineBorder(BORDER)
        );

        imagePanel.add(imagePreview);
        imagePanel.add(chooseImageButton);
        imagePanel.add(removeImageButton);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 0;

        JLabel imageLabel = new JLabel("Product Image:");
        imageLabel.setFont(labelFont);
        form.add(imageLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(imagePanel, gbc);

        return form;
    }

    // IMAGE PREVIEW
    private void showImagePreview(JLabel preview, File imageFile) {

        if (imageFile == null || !imageFile.exists()) {
            preview.setIcon(null);
            preview.setText("No image");
            return;
        }

        ImageIcon original = new ImageIcon(imageFile.getAbsolutePath());

        Image scaled = original.getImage().getScaledInstance(
            80,
            80,
            Image.SCALE_SMOOTH
        );

        preview.setText("");
        preview.setIcon(new ImageIcon(scaled));
    }

    // CHOOSE IMAGE
    private File chooseImage() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Choose Product Image");

        chooser.setFileFilter(
            new FileNameExtensionFilter(
                "Image Files (JPG, JPEG, PNG, GIF)",
                "jpg", "jpeg", "png", "gif"
            )
        );

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            return chooser.getSelectedFile();
        }

        return null;
    }

    // SAVE IMAGE TO PROJECT FOLDER
    private String saveProductImage(File source) throws Exception {

        if (source == null || !source.exists()) {
            return null;
        }

        String fileName = source.getName();

        String extension = "";

        int dotIndex = fileName.lastIndexOf('.');

        if (dotIndex >= 0) {
            extension = fileName.substring(dotIndex).toLowerCase();
        }

        if (!extension.matches("\\.(jpg|jpeg|png|gif)")) {
            throw new IllegalArgumentException(
                "Please select a JPG, JPEG, PNG, or GIF image."
            );
        }

        Path imageFolder = Paths.get("images");

        Files.createDirectories(imageFolder);

        String newFileName =
            "product_" + UUID.randomUUID().toString() + extension;

        Path destination = imageFolder.resolve(newFileName);

        Files.copy(
            source.toPath(),
            destination,
            StandardCopyOption.REPLACE_EXISTING
        );

        return "images/" + newFileName;
    }

    // ADD PRODUCT
    private void addProduct() {

        JTextField nameField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextArea descriptionArea = new JTextArea(3, 20);
        JTextField priceField = new JTextField();

        JComboBox<String> statusBox = new JComboBox<>(
            new String[]{"Active", "Inactive"}
        );

        JLabel imagePreview = new JLabel("No image");
        JButton chooseImageButton = createButton("Choose Image", PURPLE);
        JButton removeImageButton = createButton("Remove", CARD_LIGHT);

        final File[] selectedImage = {null};

        chooseImageButton.addActionListener(e -> {

            File chosen = chooseImage();

            if (chosen != null) {
                selectedImage[0] = chosen;
                showImagePreview(imagePreview, chosen);
            }
        });

        removeImageButton.addActionListener(e -> {
            selectedImage[0] = null;
            showImagePreview(imagePreview, null);
        });

        JPanel form = createProductForm(
            nameField,
            categoryField,
            descriptionArea,
            priceField,
            statusBox,
            imagePreview,
            chooseImageButton,
            removeImageButton
        );

        int choice = JOptionPane.showConfirmDialog(
            this,
            form,
            "Add New Product",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String category = categoryField.getText().trim();
        String description = descriptionArea.getText().trim();
        String priceText = priceField.getText().trim();
        String status = (String) statusBox.getSelectedItem();

        if (name.isEmpty() || priceText.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Product name and price are required."
            );

            return;
        }

        try {

            BigDecimal price = new BigDecimal(priceText);

            if (price.compareTo(BigDecimal.ZERO) < 0) {
                throw new NumberFormatException();
            }

            String imagePath = selectedImage[0] == null
                ? null
                : saveProductImage(selectedImage[0]);

            String sql =
                "INSERT INTO Product " +
                "(product_name, category, product_description, " +
                "product_price, product_status, product_image) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

            try (Connection connection = DBConnection.getConnection()) {

                if (connection == null) {
                    showDatabaseError("Could not connect to the database.");
                    return;
                }

                try (
                    PreparedStatement statement =
                        connection.prepareStatement(sql)
                ) {

                    statement.setString(1, name);
                    statement.setString(2, category);
                    statement.setString(3, description);
                    statement.setBigDecimal(4, price);
                    statement.setString(5, status);
                    statement.setString(6, imagePath);

                    statement.executeUpdate();
                }
            }

            JOptionPane.showMessageDialog(
                this,
                "Product added successfully!"
            );

            loadProducts();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid non-negative price."
            );

        } catch (Exception e) {
            showDatabaseError(e.getMessage());
        }
    }

    // GET EXISTING IMAGE PATH
    private String getProductImagePath(int productId) throws SQLException {

        String sql =
            "SELECT product_image FROM Product WHERE product_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                throw new SQLException("Could not connect to the database.");
            }

            try (
                PreparedStatement statement =
                    connection.prepareStatement(sql)
            ) {

                statement.setInt(1, productId);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        return result.getString("product_image");
                    }
                }
            }
        }

        return null;
    }

    // UPDATE PRODUCT
    private void updateProduct() {

        int selectedRow = productTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a product to update."
            );

            return;
        }

        int modelRow =
            productTable.convertRowIndexToModel(selectedRow);

        int productId =
            (int) tableModel.getValueAt(modelRow, 0);

        String existingImagePath;

        try {
            existingImagePath = getProductImagePath(productId);
        } catch (SQLException e) {
            showDatabaseError(e.getMessage());
            return;
        }

        JTextField nameField = new JTextField(
            String.valueOf(tableModel.getValueAt(modelRow, 1))
        );

        JTextField categoryField = new JTextField(
            String.valueOf(tableModel.getValueAt(modelRow, 2))
        );

        JTextArea descriptionArea = new JTextArea(
            String.valueOf(tableModel.getValueAt(modelRow, 3)), 3, 20
        );

        JTextField priceField = new JTextField(
            String.valueOf(tableModel.getValueAt(modelRow, 4))
        );

        JComboBox<String> statusBox = new JComboBox<>(
            new String[]{"Active", "Inactive"}
        );

        statusBox.setSelectedItem(
            String.valueOf(tableModel.getValueAt(modelRow, 5))
        );

        JLabel imagePreview = new JLabel("No image");

        JButton chooseImageButton = createButton("Choose Image", PURPLE);
        JButton removeImageButton = createButton("Remove", CARD_LIGHT);

        final File[] selectedImage = {null};
        final boolean[] removeExistingImage = {false};

        if (existingImagePath != null && !existingImagePath.trim().isEmpty()) {

            File existingFile = new File(existingImagePath);

            if (existingFile.exists()) {
                showImagePreview(imagePreview, existingFile);
            } else {
                imagePreview.setText("Image unavailable");
            }
        }

        chooseImageButton.addActionListener(e -> {

            File chosen = chooseImage();

            if (chosen != null) {
                selectedImage[0] = chosen;
                removeExistingImage[0] = false;
                showImagePreview(imagePreview, chosen);
            }
        });

        removeImageButton.addActionListener(e -> {

            selectedImage[0] = null;
            removeExistingImage[0] = true;

            showImagePreview(imagePreview, null);
        });

        JPanel form = createProductForm(
            nameField,
            categoryField,
            descriptionArea,
            priceField,
            statusBox,
            imagePreview,
            chooseImageButton,
            removeImageButton
        );

        int choice = JOptionPane.showConfirmDialog(
            this,
            form,
            "Update Product #" + productId,
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String category = categoryField.getText().trim();
        String description = descriptionArea.getText().trim();
        String priceText = priceField.getText().trim();
        String status = (String) statusBox.getSelectedItem();

        if (name.isEmpty() || priceText.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Product name and price are required."
            );

            return;
        }

        try {

            BigDecimal price = new BigDecimal(priceText);

            if (price.compareTo(BigDecimal.ZERO) < 0) {
                throw new NumberFormatException();
            }

            String imagePath = existingImagePath;

            if (removeExistingImage[0]) {
                imagePath = null;
            }

            if (selectedImage[0] != null) {
                imagePath = saveProductImage(selectedImage[0]);
            }

            String sql =
                "UPDATE Product SET " +
                "product_name = ?, " +
                "category = ?, " +
                "product_description = ?, " +
                "product_price = ?, " +
                "product_status = ?, " +
                "product_image = ? " +
                "WHERE product_id = ?";

            try (Connection connection = DBConnection.getConnection()) {

                if (connection == null) {
                    showDatabaseError("Could not connect to the database.");
                    return;
                }

                try (
                    PreparedStatement statement =
                        connection.prepareStatement(sql)
                ) {

                    statement.setString(1, name);
                    statement.setString(2, category);
                    statement.setString(3, description);
                    statement.setBigDecimal(4, price);
                    statement.setString(5, status);
                    statement.setString(6, imagePath);
                    statement.setInt(7, productId);

                    statement.executeUpdate();
                }
            }

            JOptionPane.showMessageDialog(
                this,
                "Product updated successfully!"
            );

            loadProducts();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid non-negative price."
            );

        } catch (Exception e) {
            showDatabaseError(e.getMessage());
        }
    }

    // DELETE PRODUCT
    private void deleteProduct() {

        int selectedRow = productTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a product to delete."
            );

            return;
        }

        int modelRow =
            productTable.convertRowIndexToModel(selectedRow);

        int productId =
            (int) tableModel.getValueAt(modelRow, 0);

        String productName =
            String.valueOf(tableModel.getValueAt(modelRow, 1));

        int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete " + productName + "?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
            "DELETE FROM Product WHERE product_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                showDatabaseError("Could not connect to the database.");
                return;
            }

            try (
                PreparedStatement statement =
                    connection.prepareStatement(sql)
            ) {

                statement.setInt(1, productId);

                int affectedRows = statement.executeUpdate();

                if (affectedRows == 0) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Product was not found."
                    );
                    return;
                }
            }

            JOptionPane.showMessageDialog(
                this,
                "Product deleted successfully!"
            );

            loadProducts();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to delete this product.\n\n" +
                "It may be connected to other records, such as " +
                "Trend Observations, Affiliate Offers, or Promotions.\n\n" +
                "Database message: " + e.getMessage(),
                "Delete Error",
                JOptionPane.ERROR_MESSAGE
            );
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
