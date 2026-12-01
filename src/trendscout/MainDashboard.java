
package trendscout;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.BasicStroke;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class MainDashboard extends JFrame {

    private static final long serialVersionUID = 1L;

    // MIDNIGHT BLUE AND PURPLE THEME
    private static final Color BACKGROUND = new Color(15, 17, 27);
    private static final Color SIDEBAR = new Color(12, 14, 23);
    private static final Color CARD = new Color(27, 29, 43);
    private static final Color CARD_LIGHT = new Color(37, 39, 56);
    private static final Color PURPLE = new Color(169, 104, 255);
    private static final Color PINK = new Color(238, 104, 190);
    private static final Color WHITE = new Color(245, 245, 255);
    private static final Color MUTED = new Color(165, 168, 190);
    private static final Color GREEN = new Color(75, 210, 160);

    private CardLayout cardLayout;
    private JPanel pagePanel;
    private JLabel pageTitle;

    private JLabel totalProductsValue;
    private JLabel trendingProductsValue;
    private JLabel activeOffersValue;
    private JLabel totalCommissionValue;

    private JPanel topProductsPanel;
    private DefaultTableModel performanceModel;
    private DefaultTableModel activityModel;
    private TrendChart trendChart;

    public MainDashboard() {

        setTitle("TrendScout - Product Intelligence");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1450, 900);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        root.add(createSidebar(), BorderLayout.WEST);

        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(BACKGROUND);
        mainContainer.add(createTopBar(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        pagePanel = new JPanel(cardLayout);
        pagePanel.setBackground(BACKGROUND);

        pagePanel.add(createDashboardPage(), "Dashboard");
        pagePanel.add(new ProductsPanel(), "Products");
        pagePanel.add(new TrendIntelligencePanel(), "Trend Intelligence");
        pagePanel.add(new AffiliateOffersPanel(), "Affiliate Offers");
        pagePanel.add(new CampaignsPanel(), "Campaigns");
        pagePanel.add(new PromotionsPanel(), "Promotions");
        pagePanel.add(new ProductAssessmentsPanel(), "Product Assessments");
        pagePanel.add(new ReportsPanel(), "Reports");

        mainContainer.add(pagePanel, BorderLayout.CENTER);
        root.add(mainContainer, BorderLayout.CENTER);

        setContentPane(root);

        refreshDashboard();
        showPage("Dashboard");
    }

    // SIDEBAR

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(255, 0));
        sidebar.setBackground(SIDEBAR);
        sidebar.setBorder(new EmptyBorder(25, 18, 20, 18));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("◢ TrendScout");
        logo.setFont(new Font("SansSerif", Font.BOLD, 25));
        logo.setForeground(WHITE);

        JLabel subtitle = new JLabel("PRODUCT INTELLIGENCE");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 10));
        subtitle.setForeground(MUTED);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(35));

        addSectionLabel(sidebar, "WORKSPACE");
        addNavigationButton(sidebar, "Dashboard");
        addNavigationButton(sidebar, "Products");
        addNavigationButton(sidebar, "Trend Intelligence");

        sidebar.add(Box.createVerticalStrut(22));

        addSectionLabel(sidebar, "MARKETING");
        addNavigationButton(sidebar, "Affiliate Offers");
        addNavigationButton(sidebar, "Campaigns");
        addNavigationButton(sidebar, "Promotions");

        sidebar.add(Box.createVerticalStrut(22));

        addSectionLabel(sidebar, "ANALYTICS");
        addNavigationButton(sidebar, "Product Assessments");
        addNavigationButton(sidebar, "Reports");

        sidebar.add(Box.createVerticalGlue());

        JLabel version = new JLabel("TrendScout v1.0");
        version.setFont(new Font("SansSerif", Font.PLAIN, 11));
        version.setForeground(MUTED);

        sidebar.add(new JSeparator());
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(version);

        return sidebar;
    }

    private void addSectionLabel(JPanel sidebar, String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        label.setForeground(MUTED);
        label.setAlignmentX(LEFT_ALIGNMENT);

        sidebar.add(label);
        sidebar.add(Box.createVerticalStrut(10));
    }

    private void addNavigationButton(JPanel sidebar, String text) {

        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.PLAIN, 13));
        button.setForeground(WHITE);
        button.setBackground(SIDEBAR);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 12, 12, 8));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> showPage(text));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(CARD_LIGHT);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(SIDEBAR);
            }
        });

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(4));
    }

    // TOP BAR

    private JPanel createTopBar() {

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(CARD);
        topBar.setBorder(new EmptyBorder(18, 25, 18, 25));
        topBar.setPreferredSize(new Dimension(0, 65));

        pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        pageTitle.setForeground(WHITE);

        JLabel admin = new JLabel("●  TrendScout Admin");
        admin.setFont(new Font("SansSerif", Font.PLAIN, 12));
        admin.setForeground(MUTED);

        topBar.add(pageTitle, BorderLayout.WEST);
        topBar.add(admin, BorderLayout.EAST);

        return topBar;
    }

    // MAIN DASHBOARD

    private JPanel createDashboardPage() {

        JPanel dashboard = new JPanel(new BorderLayout(0, 20));
        dashboard.setBackground(BACKGROUND);
        dashboard.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel content = new JPanel();
        content.setBackground(BACKGROUND);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        // HEADING

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);

        JPanel headingText = new JPanel();
        headingText.setOpaque(false);
        headingText.setLayout(new BoxLayout(headingText, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("▥  Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(WHITE);

        JLabel description = new JLabel(
                "Overview of TikTok product trends, affiliate performance, and opportunities."
        );
        description.setFont(new Font("SansSerif", Font.PLAIN, 12));
        description.setForeground(MUTED);

        headingText.add(title);
        headingText.add(Box.createVerticalStrut(7));
        headingText.add(description);

        JButton refreshButton = new JButton("↻ Refresh");
        styleButton(refreshButton, PURPLE);
        refreshButton.addActionListener(e -> refreshDashboard());

        heading.add(headingText, BorderLayout.WEST);
        heading.add(refreshButton, BorderLayout.EAST);

        content.add(heading);
        content.add(Box.createVerticalStrut(25));

        // SUMMARY CARDS

        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 15));
        cards.setOpaque(false);

        totalProductsValue = new JLabel("0");
        trendingProductsValue = new JLabel("0");
        activeOffersValue = new JLabel("0");
        totalCommissionValue = new JLabel("₱0.00");

        cards.add(createSummaryCard(
                "Total Products", totalProductsValue,
                "Products in database", PURPLE));

        cards.add(createSummaryCard(
                "Trending Products", trendingProductsValue,
                "Latest trend score ≥ 80", PINK));

        cards.add(createSummaryCard(
                "Active Offers", activeOffersValue,
                "Currently active offers", new Color(105, 135, 255)));

        cards.add(createSummaryCard(
                "Total Commission", totalCommissionValue,
                "Recorded promotion commissions", GREEN));

        content.add(cards);
        content.add(Box.createVerticalStrut(22));

        // CHART AND TOP PRODUCTS

        JPanel middle = new JPanel(new GridLayout(1, 2, 18, 18));
        middle.setOpaque(false);
        middle.setPreferredSize(new Dimension(0, 310));
        middle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 310));

        JPanel chartCard = createDarkCard();
        chartCard.setLayout(new BorderLayout(0, 15));

        chartCard.add(
                createSectionTitle("TikTok Trend Performance"),
                BorderLayout.NORTH
        );

        trendChart = new TrendChart();
        chartCard.add(trendChart, BorderLayout.CENTER);

        JPanel topCard = createDarkCard();
        topCard.setLayout(new BorderLayout(0, 12));

        topCard.add(
                createSectionTitle("Top Trending Products (TikTok)"),
                BorderLayout.NORTH
        );

        topProductsPanel = new JPanel();
        topProductsPanel.setOpaque(false);
        topProductsPanel.setLayout(new BoxLayout(topProductsPanel, BoxLayout.Y_AXIS));

        JScrollPane topScroll = new JScrollPane(topProductsPanel);
        topScroll.setBorder(null);
        topScroll.getViewport().setBackground(CARD);
        topScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        topCard.add(topScroll, BorderLayout.CENTER);

        middle.add(chartCard);
        middle.add(topCard);

        content.add(middle);
        content.add(Box.createVerticalStrut(22));

        // LOWER DASHBOARD

        JPanel lower = new JPanel(new GridLayout(1, 2, 18, 18));
        lower.setOpaque(false);
        lower.setPreferredSize(new Dimension(0, 310));
        lower.setMaximumSize(new Dimension(Integer.MAX_VALUE, 310));

        JPanel performanceCard = createDarkCard();
        performanceCard.setLayout(new BorderLayout(0, 12));

        performanceCard.add(
                createSectionTitle("Product Performance (TikTok)"),
                BorderLayout.NORTH
        );

        String[] performanceColumns = {
                "No.", "Product Name", "Trend Score", "Views", "Likes", "Status"
        };

        performanceModel = new DefaultTableModel(performanceColumns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable performanceTable = createDarkTable(performanceModel);
        performanceCard.add(
                new JScrollPane(performanceTable),
                BorderLayout.CENTER
        );

        JPanel activityCard = createDarkCard();
        activityCard.setLayout(new BorderLayout(0, 12));

        activityCard.add(
                createSectionTitle("Recent Activity"),
                BorderLayout.NORTH
        );

        String[] activityColumns = {
                "Date", "Product", "Platform", "Trend Score"
        };

        activityModel = new DefaultTableModel(activityColumns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable activityTable = createDarkTable(activityModel);
        activityCard.add(
                new JScrollPane(activityTable),
                BorderLayout.CENTER
        );

        lower.add(performanceCard);
        lower.add(activityCard);

        content.add(lower);

        JScrollPane pageScroll = new JScrollPane(content);
        pageScroll.setBorder(null);
        pageScroll.getViewport().setBackground(BACKGROUND);
        pageScroll.getVerticalScrollBar().setUnitIncrement(18);

        dashboard.add(pageScroll, BorderLayout.CENTER);

        return dashboard;
    }

    // SUMMARY CARD

    private JPanel createSummaryCard(
            String title,
            JLabel value,
            String subtitle,
            Color accent) {

        JPanel card = createDarkCard();
        card.setLayout(new BorderLayout(0, 10));
        card.setPreferredSize(new Dimension(200, 125));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 13));
        heading.setForeground(WHITE);

        value.setFont(new Font("SansSerif", Font.BOLD, 29));
        value.setForeground(accent);

        JLabel detail = new JLabel(subtitle);
        detail.setFont(new Font("SansSerif", Font.PLAIN, 10));
        detail.setForeground(MUTED);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        center.add(heading);
        center.add(Box.createVerticalStrut(13));
        center.add(value);
        center.add(Box.createVerticalStrut(5));
        center.add(detail);

        card.add(center, BorderLayout.CENTER);

        return card;
    }

    // DARK CARD

    private JPanel createDarkCard() {

        JPanel panel = new JPanel();
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(54, 56, 75)),
                new EmptyBorder(17, 17, 17, 17)
        ));

        return panel;
    }

    private JLabel createSectionTitle(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setForeground(WHITE);

        return label;
    }

    // TABLE STYLING

    private JTable createDarkTable(DefaultTableModel model) {

        JTable table = new JTable(model);

        table.setRowHeight(34);
        table.setFont(new Font("SansSerif", Font.PLAIN, 11));
        table.setForeground(WHITE);
        table.setBackground(CARD);
        table.setGridColor(new Color(55, 57, 76));
        table.setSelectionBackground(new Color(75, 55, 110));
        table.setSelectionForeground(WHITE);
        table.setAutoCreateRowSorter(true);

        table.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );
        table.getTableHeader().setBackground(CARD_LIGHT);
        table.getTableHeader().setForeground(WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));

        return table;
    }

    // BUTTON STYLING

    private void styleButton(JButton button, Color color) {

        button.setFont(new Font("SansSerif", Font.BOLD, 11));
        button.setForeground(WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 16, 10, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // LOAD DASHBOARD DATA

    private void refreshDashboard() {

        loadSummaryCards();
        loadTopProducts();
        loadPerformanceTable();
        loadRecentActivity();
        loadTrendChart();
    }

    // SUMMARY DATABASE QUERIES

    private void loadSummaryCards() {

        totalProductsValue.setText(
                String.valueOf(getCount("SELECT COUNT(*) FROM Product"))
        );

        trendingProductsValue.setText(
                String.valueOf(getCount(
                        "SELECT COUNT(*) FROM (" +
                        "SELECT t.product_id, t.trend_score " +
                        "FROM TrendObservation t " +
                        "WHERE t.observation_id = (" +
                        "SELECT t2.observation_id FROM TrendObservation t2 " +
                        "WHERE t2.product_id = t.product_id " +
                        "ORDER BY t2.observation_date DESC, t2.observation_id DESC LIMIT 1" +
                        ") AND t.trend_score >= 80" +
                        ") AS trending"
                ))
        );

        activeOffersValue.setText(
                String.valueOf(getCount(
                        "SELECT COUNT(*) FROM AffiliateOffer WHERE offer_status = 'Active'"
                ))
        );

        String sql = "SELECT COALESCE(SUM(commission_earned), 0) FROM Promotion";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            if (result.next()) {
                BigDecimal amount = result.getBigDecimal(1);
                totalCommissionValue.setText("₱" + amount.toPlainString());
            }

        } catch (Exception e) {
            totalCommissionValue.setText("Unavailable");
            e.printStackTrace();
        }
    }

    private int getCount(String sql) {

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            if (result.next()) {
                return result.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    // TOP TRENDING PRODUCTS
    // UPDATED: Retrieves the saved image path from the Product table.

    private void loadTopProducts() {

        topProductsPanel.removeAll();

        String sql =
                "SELECT p.product_name, p.product_image, t.trend_score " +
                "FROM Product p " +
                "JOIN TrendObservation t ON t.observation_id = (" +
                "SELECT t2.observation_id FROM TrendObservation t2 " +
                "WHERE t2.product_id = p.product_id " +
                "ORDER BY t2.observation_date DESC, t2.observation_id DESC LIMIT 1" +
                ") " +
                "ORDER BY t.trend_score DESC LIMIT 5";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            int count = 0;

            while (result.next()) {

                String name = result.getString("product_name");
                String imagePath = result.getString("product_image");
                double score = result.getDouble("trend_score");

                topProductsPanel.add(
                        createTopProductRow(name, score, imagePath)
                );

                topProductsPanel.add(Box.createVerticalStrut(9));
                count++;
            }

            if (count == 0) {
                topProductsPanel.add(
                        createEmptyLabel("No trend observations found.")
                );
            }

        } catch (Exception e) {
            topProductsPanel.add(
                    createEmptyLabel("Unable to load trending products.")
            );
            e.printStackTrace();
        }

        topProductsPanel.revalidate();
        topProductsPanel.repaint();
    }

    private JPanel createTopProductRow(
            String name,
            double score,
            String imagePath) {

        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));
        row.setPreferredSize(new Dimension(300, 75));

        JLabel imageLabel = createProductImage(imagePath, 55, 55);

        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));

        JLabel productName = new JLabel(name);
        productName.setFont(new Font("SansSerif", Font.BOLD, 12));
        productName.setForeground(WHITE);

        JLabel trendScore = new JLabel(
                String.format("Trend Score: %.2f", score)
        );
        trendScore.setFont(new Font("SansSerif", Font.PLAIN, 10));
        trendScore.setForeground(MUTED);

        details.add(Box.createVerticalGlue());
        details.add(productName);
        details.add(Box.createVerticalStrut(5));
        details.add(trendScore);
        details.add(Box.createVerticalGlue());

        JLabel scoreBadge = new JLabel(String.format("%.1f", score));
        scoreBadge.setForeground(GREEN);
        scoreBadge.setFont(new Font("SansSerif", Font.BOLD, 12));

        row.add(imageLabel, BorderLayout.WEST);
        row.add(details, BorderLayout.CENTER);
        row.add(scoreBadge, BorderLayout.EAST);

        return row;
    }

    // PRODUCT IMAGE LOADER
    // UPDATED: Loads the actual image file using the path stored in MySQL.

    private JLabel createProductImage(
            String imagePath,
            int width,
            int height) {

        JLabel label = new JLabel();

        label.setPreferredSize(new Dimension(width, height));
        label.setMinimumSize(new Dimension(width, height));
        label.setMaximumSize(new Dimension(width, height));

        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setVerticalAlignment(SwingConstants.CENTER);

        label.setOpaque(true);
        label.setBackground(CARD_LIGHT);

        if (imagePath != null && !imagePath.trim().isEmpty()) {

            File imageFile = new File(imagePath);

            if (imageFile.exists() && imageFile.isFile()) {

                ImageIcon original =
                        new ImageIcon(imageFile.getAbsolutePath());

                if (original.getIconWidth() > 0
                        && original.getIconHeight() > 0) {

                    Image scaled = original.getImage().getScaledInstance(
                            width,
                            height,
                            Image.SCALE_SMOOTH
                    );

                    label.setIcon(new ImageIcon(scaled));

                } else {

                    label.setText("Invalid image");
                    label.setForeground(MUTED);
                    label.setFont(new Font("SansSerif", Font.PLAIN, 9));
                }

            } else {

                label.setText("No image");
                label.setForeground(MUTED);
                label.setFont(new Font("SansSerif", Font.PLAIN, 9));
            }

        } else {

            label.setText("No image");
            label.setForeground(MUTED);
            label.setFont(new Font("SansSerif", Font.PLAIN, 9));
        }

        return label;
    }

    // PERFORMANCE TABLE

    private void loadPerformanceTable() {

        performanceModel.setRowCount(0);

        String sql =
                "SELECT p.product_name, t.trend_score, " +
                "t.views_count, t.likes_count " +
                "FROM Product p " +
                "JOIN TrendObservation t ON t.observation_id = (" +
                "SELECT t2.observation_id FROM TrendObservation t2 " +
                "WHERE t2.product_id = p.product_id " +
                "ORDER BY t2.observation_date DESC, t2.observation_id DESC LIMIT 1" +
                ") " +
                "ORDER BY t.trend_score DESC LIMIT 5";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            int number = 1;

            while (result.next()) {

                double score = result.getDouble("trend_score");

                String status;

                if (score >= 80) {
                    status = "Trending";
                } else if (score >= 60) {
                    status = "Stable";
                } else {
                    status = "Emerging";
                }

                Object[] row = {
                        number++,
                        result.getString("product_name"),
                        score,
                        result.getLong("views_count"),
                        result.getLong("likes_count"),
                        status
                };

                performanceModel.addRow(row);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // RECENT ACTIVITY

    private void loadRecentActivity() {

        activityModel.setRowCount(0);

        String sql =
                "SELECT t.observation_date, p.product_name, " +
                "t.platform_name, t.trend_score " +
                "FROM TrendObservation t " +
                "JOIN Product p ON t.product_id = p.product_id " +
                "ORDER BY t.observation_date DESC, t.observation_id DESC LIMIT 8";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                Object[] row = {
                        result.getDate("observation_date"),
                        result.getString("product_name"),
                        result.getString("platform_name"),
                        result.getDouble("trend_score")
                };

                activityModel.addRow(row);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // TREND CHART DATA

    private void loadTrendChart() {

        if (trendChart == null) {
            return;
        }

        List<String> dates = new ArrayList<>();
        List<Double> scores = new ArrayList<>();
        List<Double> views = new ArrayList<>();

        String sql =
                "SELECT DATE_FORMAT(observation_date, '%b %d') AS date_label, " +
                "AVG(trend_score) AS average_score, " +
                "SUM(views_count) AS total_views " +
                "FROM TrendObservation " +
                "WHERE platform_name = 'TikTok' " +
                "GROUP BY observation_date " +
                "ORDER BY observation_date";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {
                dates.add(result.getString("date_label"));
                scores.add(result.getDouble("average_score"));
                views.add(result.getDouble("total_views"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        trendChart.setChartData(dates, scores, views);
    }

    private JLabel createEmptyLabel(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        label.setFont(new Font("SansSerif", Font.PLAIN, 11));

        return label;
    }

    // CUSTOM TREND CHART

    private class TrendChart extends JPanel {

        private static final long serialVersionUID = 1L;

        private List<String> dates = new ArrayList<>();
        private List<Double> scores = new ArrayList<>();
        private List<Double> views = new ArrayList<>();

        TrendChart() {
            setOpaque(false);
        }

        void setChartData(
                List<String> dates,
                List<Double> scores,
                List<Double> views) {

            this.dates = new ArrayList<>(dates);
            this.scores = new ArrayList<>(scores);
            this.views = new ArrayList<>(views);

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int left = 42;
            int right = getWidth() - 18;
            int top = 38;
            int bottom = getHeight() - 42;

            int chartWidth = Math.max(1, right - left);
            int chartHeight = Math.max(1, bottom - top);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 9));

            for (int i = 0; i <= 4; i++) {

                int y = top + i * chartHeight / 4;

                g2.setColor(new Color(60, 62, 80));
                g2.drawLine(left, y, right, y);

                g2.setColor(MUTED);
                g2.drawString(String.valueOf(100 - i * 25), 8, y + 4);
            }

            // LEGEND

            g2.setFont(new Font("SansSerif", Font.BOLD, 9));

            g2.setColor(PURPLE);
            g2.fillOval(left, 10, 8, 8);
            g2.drawString("Trend Score", left + 13, 18);

            g2.setColor(PINK);
            g2.fillOval(left + 105, 10, 8, 8);
            g2.drawString("Views (scaled)", left + 118, 18);

            if (dates.isEmpty()) {

                g2.setColor(MUTED);
                g2.drawString(
                        "No TikTok trend observations available yet.",
                        left + 12,
                        top + chartHeight / 2
                );

                g2.dispose();
                return;
            }

            int count = dates.size();

            int[] x = new int[count];
            int[] scoreY = new int[count];
            int[] viewY = new int[count];

            double maxViews = 1.0;

            for (double value : views) {
                maxViews = Math.max(maxViews, value);
            }

            for (int i = 0; i < count; i++) {

                x[i] = count == 1
                        ? left + chartWidth / 2
                        : left + i * chartWidth / (count - 1);

                double score = Math.max(
                        0, Math.min(100, scores.get(i))
                );

                double scaledViews = Math.max(
                        0,
                        Math.min(100, views.get(i) / maxViews * 100.0)
                );

                scoreY[i] = bottom -
                        (int) (score / 100.0 * chartHeight);

                viewY[i] = bottom -
                        (int) (scaledViews / 100.0 * chartHeight);
            }

            // VIEWS LINE

            g2.setColor(PINK);
            g2.setStroke(new BasicStroke(2.5f));

            for (int i = 0; i < count - 1; i++) {
                g2.drawLine(
                        x[i], viewY[i],
                        x[i + 1], viewY[i + 1]
                );
            }

            for (int i = 0; i < count; i++) {
                g2.fillOval(x[i] - 4, viewY[i] - 4, 8, 8);
            }

            // TREND SCORE LINE

            g2.setColor(PURPLE);
            g2.setStroke(new BasicStroke(3f));

            for (int i = 0; i < count - 1; i++) {
                g2.drawLine(
                        x[i], scoreY[i],
                        x[i + 1], scoreY[i + 1]
                );
            }

            for (int i = 0; i < count; i++) {
                g2.fillOval(x[i] - 5, scoreY[i] - 5, 10, 10);
            }

            // DATE LABELS

            g2.setColor(WHITE);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 9));

            int labelEvery = count <= 8
                    ? 1
                    : Math.max(1, count / 6);

            for (int i = 0; i < count; i++) {

                if (i % labelEvery == 0 || i == count - 1) {

                    String label = dates.get(i);

                    g2.drawString(
                            label,
                            x[i] - 12,
                            bottom + 18
                    );
                }
            }

            g2.dispose();
        }
    }

    // PLACEHOLDER PAGES

    private JPanel createPlaceholder(
            String title,
            String description,
            String tableName) {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(35, 30, 30, 30));

        JPanel card = createDarkCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(WHITE);

        JLabel message = new JLabel(
                "<html><div style='width:650px;'>" +
                description +
                "</div></html>"
        );

        message.setFont(new Font("SansSerif", Font.PLAIN, 13));
        message.setForeground(MUTED);

        JLabel table = new JLabel("DATABASE TABLE: " + tableName);
        table.setFont(new Font("SansSerif", Font.BOLD, 11));
        table.setForeground(PURPLE);

        JLabel status = new JLabel("MODULE UNDER DEVELOPMENT");
        status.setFont(new Font("SansSerif", Font.BOLD, 10));
        status.setForeground(PINK);

        card.add(heading);
        card.add(Box.createVerticalStrut(15));
        card.add(message);
        card.add(Box.createVerticalStrut(25));
        card.add(table);
        card.add(Box.createVerticalStrut(15));
        card.add(status);

        panel.add(card, BorderLayout.NORTH);

        return panel;
    }

    // PAGE NAVIGATION

    private void showPage(String page) {

        pageTitle.setText(page);

        if (page.equals("Dashboard")) {
            refreshDashboard();
        }

        cardLayout.show(pagePanel, page);

        pagePanel.revalidate();
        pagePanel.repaint();
    }

    // MAIN METHOD

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                MainDashboard frame = new MainDashboard();
                frame.setVisible(true);

            } catch (Exception e) {

                e.printStackTrace();

                JOptionPane.showMessageDialog(
                        null,
                        "Unable to open TrendScout.\n" + e.getMessage(),
                        "Application Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
