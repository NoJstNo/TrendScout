-- ============================================================
-- TREND SCOUT
-- VIRAL PRODUCT DISCOVERY AND MARKET TREND INTELLIGENCE SYSTEM
-- DATABASE SQL SCRIPT
-- ============================================================


-- DATABASE CREATION

CREATE DATABASE IF NOT EXISTS trendscout_db;

USE trendscout_db;


-- TABLE CREATION


-- PRODUCT TABLE

CREATE TABLE Product (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(150) NOT NULL,
    category VARCHAR(100),
    product_description TEXT,
    product_price DECIMAL(10,2),
    product_status VARCHAR(30) DEFAULT 'Active'
);


-- TREND OBSERVATION TABLE

CREATE TABLE TrendObservation (
    observation_id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    observation_date DATE NOT NULL,
    platform_name VARCHAR(100),
    trend_score DECIMAL(5,2),
    views_count BIGINT DEFAULT 0,
    likes_count BIGINT DEFAULT 0,

    FOREIGN KEY (product_id)
        REFERENCES Product(product_id)
);


-- AFFILIATE OFFER TABLE

CREATE TABLE AffiliateOffer (
    offer_id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    offer_name VARCHAR(150),
    affiliate_provider VARCHAR(100),
    commission_rate DECIMAL(5,2),
    offer_start_date DATE,
    offer_end_date DATE,
    offer_status VARCHAR(30) DEFAULT 'Active',

    FOREIGN KEY (product_id)
        REFERENCES Product(product_id)
);


-- CAMPAIGN TABLE

CREATE TABLE Campaign (
    campaign_id INT AUTO_INCREMENT PRIMARY KEY,
    offer_id INT NOT NULL,
    campaign_name VARCHAR(150),
    campaign_start_date DATE,
    campaign_end_date DATE,
    campaign_objective VARCHAR(255),
    campaign_status VARCHAR(30) DEFAULT 'Planned',

    FOREIGN KEY (offer_id)
        REFERENCES AffiliateOffer(offer_id)
);


-- PROMOTION TABLE

CREATE TABLE Promotion (
    promotion_id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    offer_id INT NOT NULL,
    campaign_id INT NOT NULL,
    promotion_date DATE NOT NULL,
    content_type VARCHAR(50),
    clicks_count INT DEFAULT 0,
    orders_count INT DEFAULT 0,
    units_sold INT DEFAULT 0,
    sales_value DECIMAL(12,2) DEFAULT 0,
    commission_earned DECIMAL(12,2) DEFAULT 0,

    FOREIGN KEY (product_id)
        REFERENCES Product(product_id),

    FOREIGN KEY (offer_id)
        REFERENCES AffiliateOffer(offer_id),

    FOREIGN KEY (campaign_id)
        REFERENCES Campaign(campaign_id)
);


-- PRODUCT ASSESSMENT TABLE

CREATE TABLE ProductAssessment (
    assessment_id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    assessment_date DATE NOT NULL,
    trend_score DECIMAL(5,2),
    commission_potential_score DECIMAL(5,2),
    opportunity_score DECIMAL(5,2),
    assessment_notes TEXT,

    FOREIGN KEY (product_id)
        REFERENCES Product(product_id)
);


-- SAMPLE DATA
-- 10 RECORDS PER TABLE
-- RUN ONLY ONCE WHEN SETTING UP A NEW DATABASE


-- PRODUCT SAMPLE DATA

INSERT INTO Product
(product_name, category, product_description,
 product_price, product_status)
VALUES
('Wireless Earbuds', 'Electronics',
 'Compact wireless earbuds for everyday use',
 899.00, 'Active'),

('Portable Blender', 'Home and Kitchen',
 'Rechargeable blender for smoothies',
 1299.00, 'Active'),

('Insulated Tumbler', 'Lifestyle',
 'Reusable tumbler for hot and cold drinks',
 599.00, 'Active'),

('Mini Projector', 'Electronics',
 'Portable projector for home entertainment',
 2499.00, 'Active'),

('LED Desk Lamp', 'Home and Office',
 'Adjustable LED lamp for studying',
 499.00, 'Active'),

('Phone Stand', 'Accessories',
 'Adjustable stand for smartphones',
 199.00, 'Active'),

('Resistance Bands', 'Fitness',
 'Exercise bands for home workouts',
 299.00, 'Active'),

('Crossbody Bag', 'Fashion',
 'Compact everyday shoulder bag',
 449.00, 'Active'),

('Electric Milk Frother', 'Home and Kitchen',
 'Handheld frother for coffee and milk',
 349.00, 'Active'),

('Portable Power Bank', 'Electronics',
 'Portable battery charger for mobile devices',
 799.00, 'Active');


-- TREND OBSERVATION SAMPLE DATA

INSERT INTO TrendObservation
(product_id, observation_date, platform_name,
 trend_score, views_count, likes_count)
VALUES
(1, '2026-10-01', 'TikTok', 78.50, 15000, 1200),
(2, '2026-10-02', 'TikTok', 85.00, 22000, 2100),
(3, '2026-10-03', 'TikTok', 72.00, 12000, 900),
(4, '2026-10-04', 'TikTok', 91.50, 35000, 4200),
(5, '2026-10-05', 'TikTok', 65.00, 8000, 500),
(6, '2026-10-06', 'TikTok', 70.50, 10000, 750),
(7, '2026-10-07', 'TikTok', 68.00, 9000, 600),
(8, '2026-10-08', 'TikTok', 76.00, 14000, 1100),
(9, '2026-10-09', 'TikTok', 82.50, 18000, 1600),
(10, '2026-10-10', 'TikTok', 88.00, 28000, 3000);


-- AFFILIATE OFFER SAMPLE DATA

INSERT INTO AffiliateOffer
(product_id, offer_name, affiliate_provider,
 commission_rate, offer_start_date,
 offer_end_date, offer_status)
VALUES
(1, 'Wireless Earbuds Affiliate Offer',
 'TikTok Shop', 10.00, '2026-10-01', '2026-12-31', 'Active'),

(2, 'Portable Blender Affiliate Offer',
 'TikTok Shop', 12.00, '2026-10-01', '2026-12-31', 'Active'),

(3, 'Insulated Tumbler Affiliate Offer',
 'TikTok Shop', 8.00, '2026-10-01', '2026-12-31', 'Active'),

(4, 'Mini Projector Affiliate Offer',
 'TikTok Shop', 15.00, '2026-10-01', '2026-12-31', 'Active'),

(5, 'LED Desk Lamp Affiliate Offer',
 'TikTok Shop', 10.00, '2026-10-01', '2026-12-31', 'Active'),

(6, 'Phone Stand Affiliate Offer',
 'TikTok Shop', 8.00, '2026-10-01', '2026-12-31', 'Active'),

(7, 'Resistance Bands Affiliate Offer',
 'TikTok Shop', 12.00, '2026-10-01', '2026-12-31', 'Active'),

(8, 'Crossbody Bag Affiliate Offer',
 'TikTok Shop', 10.00, '2026-10-01', '2026-12-31', 'Active'),

(9, 'Electric Milk Frother Affiliate Offer',
 'TikTok Shop', 12.00, '2026-10-01', '2026-12-31', 'Active'),

(10, 'Portable Power Bank Affiliate Offer',
 'TikTok Shop', 10.00, '2026-10-01', '2026-12-31', 'Active');


-- CAMPAIGN SAMPLE DATA

INSERT INTO Campaign
(offer_id, campaign_name, campaign_start_date,
 campaign_end_date, campaign_objective, campaign_status)
VALUES
(1, 'Wireless Earbuds Video Campaign',
 '2026-10-01', '2026-12-31',
 'Increase product awareness and affiliate sales', 'Active'),

(2, 'Portable Blender Campaign',
 '2026-10-01', '2026-12-31',
 'Promote portable blenders through product videos', 'Active'),

(3, 'Insulated Tumbler Campaign',
 '2026-10-01', '2026-12-31',
 'Increase product engagement and sales', 'Active'),

(4, 'Mini Projector Campaign',
 '2026-10-01', '2026-12-31',
 'Showcase product features through demonstrations', 'Active'),

(5, 'LED Desk Lamp Campaign',
 '2026-10-01', '2026-12-31',
 'Reach students and home office users', 'Active'),

(6, 'Phone Stand Campaign',
 '2026-10-01', '2026-12-31',
 'Promote practical phone accessories', 'Active'),

(7, 'Resistance Bands Campaign',
 '2026-10-01', '2026-12-31',
 'Reach home workout audiences', 'Active'),

(8, 'Crossbody Bag Campaign',
 '2026-10-01', '2026-12-31',
 'Showcase everyday fashion accessories', 'Active'),

(9, 'Milk Frother Campaign',
 '2026-10-01', '2026-12-31',
 'Promote home coffee accessories', 'Active'),

(10, 'Power Bank Campaign',
 '2026-10-01', '2026-12-31',
 'Highlight portable charging convenience', 'Active');


-- PROMOTION SAMPLE DATA

INSERT INTO Promotion
(product_id, offer_id, campaign_id, promotion_date,
 content_type, clicks_count, orders_count,
 units_sold, sales_value, commission_earned)
VALUES
(1, 1, 1, '2026-10-05', 'Product Review',
 1200, 60, 65, 58435.00, 5843.50),

(2, 2, 2, '2026-10-06', 'Product Demo',
 1500, 75, 80, 103920.00, 12470.40),

(3, 3, 3, '2026-10-07', 'Unboxing',
 900, 36, 40, 23960.00, 1916.80),

(4, 4, 4, '2026-10-08', 'Product Demo',
 2000, 100, 110, 274890.00, 41233.50),

(5, 5, 5, '2026-10-09', 'Study Setup',
 800, 32, 35, 17465.00, 1746.50),

(6, 6, 6, '2026-10-10', 'Problem Solution',
 1000, 50, 55, 10945.00, 875.60),

(7, 7, 7, '2026-10-11', 'Workout Demo',
 1100, 44, 48, 14352.00, 1722.24),

(8, 8, 8, '2026-10-12', 'Outfit Showcase',
 1300, 52, 57, 25593.00, 2559.30),

(9, 9, 9, '2026-10-13', 'Coffee Tutorial',
 950, 38, 42, 14658.00, 1758.96),

(10, 10, 10, '2026-10-14', 'Product Review',
 1600, 80, 88, 70312.00, 7031.20);


-- PRODUCT ASSESSMENT SAMPLE DATA

INSERT INTO ProductAssessment
(product_id, assessment_date, trend_score,
 commission_potential_score, opportunity_score,
 assessment_notes)
VALUES
(1, '2026-10-15', 78.50, 80.00, 79.10,
 'Good trend and commission potential'),

(2, '2026-10-15', 85.00, 90.00, 87.00,
 'Strong trend and commission potential'),

(3, '2026-10-15', 72.00, 70.00, 71.20,
 'Moderate opportunity'),

(4, '2026-10-15', 91.50, 95.00, 92.90,
 'High trend and commission potential'),

(5, '2026-10-15', 65.00, 75.00, 69.00,
 'Moderate trend with potential'),

(6, '2026-10-15', 70.50, 65.00, 68.30,
 'Moderate opportunity'),

(7, '2026-10-15', 68.00, 80.00, 72.80,
 'Good commission potential'),

(8, '2026-10-15', 76.00, 75.00, 75.60,
 'Balanced opportunity'),

(9, '2026-10-15', 82.50, 85.00, 83.50,
 'Strong potential'),

(10, '2026-10-15', 88.00, 90.00, 88.80,
 'High opportunity');


-- DATABASE VERIFICATION

SHOW TABLES;

DESCRIBE Product;
DESCRIBE TrendObservation;
DESCRIBE AffiliateOffer;
DESCRIBE Campaign;
DESCRIBE Promotion;
DESCRIBE ProductAssessment;


-- DISPLAY ALL RECORDS

SELECT * FROM Product;
SELECT * FROM TrendObservation;
SELECT * FROM AffiliateOffer;
SELECT * FROM Campaign;
SELECT * FROM Promotion;
SELECT * FROM ProductAssessment;


-- COUNT RECORDS IN ALL TABLES

SELECT 'Product' AS table_name, COUNT(*) AS total_records
FROM Product

UNION ALL

SELECT 'TrendObservation', COUNT(*)
FROM TrendObservation

UNION ALL

SELECT 'AffiliateOffer', COUNT(*)
FROM AffiliateOffer

UNION ALL

SELECT 'Campaign', COUNT(*)
FROM Campaign

UNION ALL

SELECT 'Promotion', COUNT(*)
FROM Promotion

UNION ALL

SELECT 'ProductAssessment', COUNT(*)
FROM ProductAssessment;


-- CHECK FOREIGN KEY RELATIONSHIPS

SELECT
    TABLE_NAME,
    COLUMN_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'trendscout_db'
AND REFERENCED_TABLE_NAME IS NOT NULL;


-- MONTHLY TRENDING PRODUCT DISCOVERY REPORT

SET @report_month = 10;
SET @report_year = 2026;


SELECT
    p.product_id,
    p.product_name,
    p.category,

    COUNT(t.observation_id) AS total_observations,

    ROUND(AVG(t.trend_score), 2)
        AS average_trend_score,

    (
        SELECT t2.trend_score
        FROM TrendObservation t2
        WHERE t2.product_id = p.product_id
        AND MONTH(t2.observation_date) = @report_month
        AND YEAR(t2.observation_date) = @report_year
        ORDER BY t2.observation_date DESC,
                 t2.observation_id DESC
        LIMIT 1
    ) AS latest_trend_score,

    (
        (
            SELECT t3.trend_score
            FROM TrendObservation t3
            WHERE t3.product_id = p.product_id
            AND MONTH(t3.observation_date) = @report_month
            AND YEAR(t3.observation_date) = @report_year
            ORDER BY t3.observation_date DESC,
                     t3.observation_id DESC
            LIMIT 1
        )
        -
        (
            SELECT t4.trend_score
            FROM TrendObservation t4
            WHERE t4.product_id = p.product_id
            AND MONTH(t4.observation_date) = @report_month
            AND YEAR(t4.observation_date) = @report_year
            ORDER BY t4.observation_date ASC,
                     t4.observation_id ASC
            LIMIT 1
        )
    ) AS trend_score_change,

    (
        SELECT pa.opportunity_score
        FROM ProductAssessment pa
        WHERE pa.product_id = p.product_id
        AND pa.assessment_date <= LAST_DAY(
            STR_TO_DATE(
                CONCAT(@report_year, '-', @report_month, '-01'),
                '%Y-%m-%d'
            )
        )
        ORDER BY pa.assessment_date DESC,
                 pa.assessment_id DESC
        LIMIT 1
    ) AS latest_opportunity_score

FROM Product p

JOIN TrendObservation t
    ON p.product_id = t.product_id

WHERE MONTH(t.observation_date) = @report_month
AND YEAR(t.observation_date) = @report_year

GROUP BY
    p.product_id,
    p.product_name,
    p.category

ORDER BY average_trend_score DESC;


-- MONTHLY AFFILIATE PROMOTION PERFORMANCE REPORT

SET @report_month = 10;
SET @report_year = 2026;


SELECT
    p.product_name,
    ao.offer_name,
    ao.affiliate_provider,
    c.campaign_name,

    COUNT(pr.promotion_id) AS total_promotions,

    SUM(pr.clicks_count) AS total_clicks,

    SUM(pr.orders_count) AS total_orders,

    SUM(pr.units_sold) AS total_units_sold,

    SUM(pr.sales_value) AS total_sales_value,

    SUM(pr.commission_earned)
        AS total_commission_earned,

    ROUND(
        SUM(pr.orders_count) /
        NULLIF(SUM(pr.clicks_count), 0) * 100,
        2
    ) AS conversion_rate

FROM Promotion pr

JOIN Product p
    ON pr.product_id = p.product_id

JOIN AffiliateOffer ao
    ON pr.offer_id = ao.offer_id

JOIN Campaign c
    ON pr.campaign_id = c.campaign_id

WHERE MONTH(pr.promotion_date) = @report_month
AND YEAR(pr.promotion_date) = @report_year

GROUP BY
    p.product_id,
    p.product_name,
    ao.offer_id,
    ao.offer_name,
    ao.affiliate_provider,
    c.campaign_id,
    c.campaign_name

ORDER BY total_sales_value DESC;


-- PRODUCT CRUD OPERATIONS

-- CREATE

INSERT INTO Product
(product_name, category, product_description,
 product_price, product_status)
VALUES
('Bluetooth Speaker', 'Electronics',
 'Portable wireless speaker',
 899.00, 'Active');


-- READ

SELECT * FROM Product;

SELECT *
FROM Product
WHERE product_id = 1;


-- UPDATE

UPDATE Product
SET product_price = 999.00,
    product_status = 'Active'
WHERE product_id = 1;


-- SEARCH PRODUCT BY NAME

SELECT *
FROM Product
WHERE product_name LIKE '%Blender%';


-- FILTER PRODUCTS BY CATEGORY

SELECT *
FROM Product
WHERE category = 'Electronics';


-- FILTER PRODUCTS BY STATUS

SELECT *
FROM Product
WHERE product_status = 'Active';


-- DELETE

DELETE FROM Product
WHERE product_id = 999999;


-- TREND OBSERVATION CRUD OPERATIONS

-- CREATE

INSERT INTO TrendObservation
(product_id, observation_date, platform_name,
 trend_score, views_count, likes_count)
VALUES
(1, '2026-11-01', 'TikTok',
 85.00, 20000, 1800);


-- READ

SELECT * FROM TrendObservation;

SELECT *
FROM TrendObservation
WHERE observation_id = 1;


-- VIEW OBSERVATIONS FOR A PRODUCT

SELECT *
FROM TrendObservation
WHERE product_id = 1;


-- UPDATE

UPDATE TrendObservation
SET trend_score = 90.00,
    views_count = 25000,
    likes_count = 2200
WHERE observation_id = 1;


-- SEARCH BY PLATFORM

SELECT *
FROM TrendObservation
WHERE platform_name LIKE '%TikTok%';


-- FILTER BY OBSERVATION DATE

SELECT *
FROM TrendObservation
WHERE observation_date
BETWEEN '2026-10-01' AND '2026-10-31';


-- FILTER BY TREND SCORE

SELECT *
FROM TrendObservation
WHERE trend_score >= 80;


-- DELETE

DELETE FROM TrendObservation
WHERE observation_id = 999999;


-- AFFILIATE OFFER CRUD OPERATIONS

-- CREATE

INSERT INTO AffiliateOffer
(product_id, offer_name, affiliate_provider,
 commission_rate, offer_start_date,
 offer_end_date, offer_status)
VALUES
(1, 'Bluetooth Speaker Affiliate Offer',
 'TikTok Shop', 10.00,
 '2026-11-01', '2026-12-31', 'Active');


-- READ

SELECT * FROM AffiliateOffer;

SELECT *
FROM AffiliateOffer
WHERE offer_id = 1;


-- VIEW OFFERS FOR A PRODUCT

SELECT *
FROM AffiliateOffer
WHERE product_id = 1;


-- UPDATE

UPDATE AffiliateOffer
SET commission_rate = 12.00,
    offer_status = 'Active'
WHERE offer_id = 1;


-- SEARCH BY AFFILIATE PROVIDER

SELECT *
FROM AffiliateOffer
WHERE affiliate_provider LIKE '%TikTok%';


-- FILTER BY COMMISSION RATE

SELECT *
FROM AffiliateOffer
WHERE commission_rate >= 10;


-- FILTER BY OFFER STATUS

SELECT *
FROM AffiliateOffer
WHERE offer_status = 'Active';


-- DELETE

DELETE FROM AffiliateOffer
WHERE offer_id = 999999;


-- CAMPAIGN CRUD OPERATIONS

-- CREATE

INSERT INTO Campaign
(offer_id, campaign_name, campaign_start_date,
 campaign_end_date, campaign_objective, campaign_status)
VALUES
(1, 'Bluetooth Speaker Promotion Campaign',
 '2026-11-01', '2026-12-31',
 'Increase product awareness and sales',
 'Active');


-- READ

SELECT * FROM Campaign;

SELECT *
FROM Campaign
WHERE campaign_id = 1;


-- VIEW CAMPAIGNS FOR AN OFFER

SELECT *
FROM Campaign
WHERE offer_id = 1;


-- UPDATE

UPDATE Campaign
SET campaign_objective =
    'Increase product engagement and sales',
    campaign_status = 'Active'
WHERE campaign_id = 1;


-- SEARCH CAMPAIGN BY NAME

SELECT *
FROM Campaign
WHERE campaign_name LIKE '%Blender%';


-- FILTER BY CAMPAIGN STATUS

SELECT *
FROM Campaign
WHERE campaign_status = 'Active';


-- FILTER BY CAMPAIGN DATE

SELECT *
FROM Campaign
WHERE campaign_start_date >= '2026-10-01'
AND campaign_end_date <= '2026-12-31';


-- DELETE

DELETE FROM Campaign
WHERE campaign_id = 999999;


-- PROMOTION CRUD OPERATIONS

-- CREATE

INSERT INTO Promotion
(product_id, offer_id, campaign_id, promotion_date,
 content_type, clicks_count, orders_count,
 units_sold, sales_value, commission_earned)
VALUES
(1, 1, 1, '2026-11-01',
 'Product Review', 1000, 50,
 55, 49445.00, 4944.50);


-- READ

SELECT * FROM Promotion;

SELECT *
FROM Promotion
WHERE promotion_id = 1;


-- VIEW PROMOTIONS FOR A PRODUCT

SELECT *
FROM Promotion
WHERE product_id = 1;


-- UPDATE

UPDATE Promotion
SET clicks_count = 1500,
    orders_count = 75,
    units_sold = 80,
    sales_value = 71920.00,
    commission_earned = 7192.00
WHERE promotion_id = 1;


-- SEARCH BY CONTENT TYPE

SELECT *
FROM Promotion
WHERE content_type LIKE '%Review%';


-- FILTER BY PROMOTION DATE

SELECT *
FROM Promotion
WHERE promotion_date
BETWEEN '2026-10-01' AND '2026-10-31';


-- FILTER PROMOTIONS WITH SALES

SELECT *
FROM Promotion
WHERE sales_value > 0;


-- CALCULATE CONVERSION RATE

SELECT
    promotion_id,
    clicks_count,
    orders_count,

    ROUND(
        orders_count /
        NULLIF(clicks_count, 0) * 100,
        2
    ) AS conversion_rate

FROM Promotion;


-- DELETE

DELETE FROM Promotion
WHERE promotion_id = 999999;


-- PRODUCT ASSESSMENT CRUD OPERATIONS

-- CREATE

INSERT INTO ProductAssessment
(product_id, assessment_date, trend_score,
 commission_potential_score, opportunity_score,
 assessment_notes)
VALUES
(1, '2026-11-01', 85.00, 90.00, 87.00,
 'Strong trend and commission potential');


-- READ

SELECT * FROM ProductAssessment;

SELECT *
FROM ProductAssessment
WHERE assessment_id = 1;


-- VIEW ASSESSMENTS FOR A PRODUCT

SELECT *
FROM ProductAssessment
WHERE product_id = 1;


-- UPDATE

UPDATE ProductAssessment
SET trend_score = 90.00,
    commission_potential_score = 95.00,
    opportunity_score = 92.00,
    assessment_notes = 'High product opportunity'
WHERE assessment_id = 1;


-- FILTER BY TREND SCORE

SELECT *
FROM ProductAssessment
WHERE trend_score >= 80;


-- FILTER BY COMMISSION POTENTIAL

SELECT *
FROM ProductAssessment
WHERE commission_potential_score >= 80;


-- FILTER BY OPPORTUNITY SCORE

SELECT *
FROM ProductAssessment
WHERE opportunity_score >= 80;


-- SEARCH ASSESSMENT NOTES

SELECT *
FROM ProductAssessment
WHERE assessment_notes LIKE '%potential%';


-- DELETE

DELETE FROM ProductAssessment
WHERE assessment_id = 999999;


-- ADDITIONAL REPORT QUERIES


-- PRODUCTS AND THEIR NUMBER OF TREND OBSERVATIONS

SELECT
    p.product_id,
    p.product_name,
    COUNT(t.observation_id) AS total_observations

FROM Product p

LEFT JOIN TrendObservation t
    ON p.product_id = t.product_id

GROUP BY
    p.product_id,
    p.product_name

ORDER BY p.product_name;


-- PRODUCTS AND THEIR AVERAGE TREND SCORES

SELECT
    p.product_id,
    p.product_name,
    AVG(t.trend_score) AS average_trend_score

FROM Product p

JOIN TrendObservation t
    ON p.product_id = t.product_id

GROUP BY
    p.product_id,
    p.product_name

ORDER BY average_trend_score DESC;


-- PRODUCTS AND THEIR TOTAL PROMOTION SALES

SELECT
    p.product_id,
    p.product_name,
    SUM(pr.sales_value) AS total_sales

FROM Product p

JOIN Promotion pr
    ON p.product_id = pr.product_id

GROUP BY
    p.product_id,
    p.product_name

ORDER BY total_sales DESC;


-- PRODUCTS WITH MORE THAN ONE PROMOTION

SELECT
    p.product_id,
    p.product_name,
    COUNT(pr.promotion_id) AS total_promotions

FROM Product p

JOIN Promotion pr
    ON p.product_id = pr.product_id

GROUP BY
    p.product_id,
    p.product_name

HAVING COUNT(pr.promotion_id) > 1

ORDER BY total_promotions DESC;


-- FINAL DATABASE VERIFICATION

SELECT 'Product' AS table_name, COUNT(*) AS total_records
FROM Product

UNION ALL

SELECT 'TrendObservation', COUNT(*)
FROM TrendObservation

UNION ALL

SELECT 'AffiliateOffer', COUNT(*)
FROM AffiliateOffer

UNION ALL

SELECT 'Campaign', COUNT(*)
FROM Campaign

UNION ALL

SELECT 'Promotion', COUNT(*)
FROM Promotion

UNION ALL

SELECT 'ProductAssessment', COUNT(*)
FROM ProductAssessment;


SHOW TABLES;

USE trendscout_db;

ALTER TABLE Product
ADD COLUMN product_image VARCHAR(500) NULL;

USE trendscout_db;

SELECT
    t.observation_id,
    p.product_name,
    t.observation_date,
    t.platform_name,
    t.trend_score,
    t.views_count,
    t.likes_count
FROM TrendObservation t
INNER JOIN Product p
    ON t.product_id = p.product_id
WHERE t.observation_date >= '2026-11-01'
AND t.observation_date < '2026-12-01';


SELECT DATABASE();
USE trendscout_db;

SELECT COUNT(*) AS total_observations
FROM TrendObservation;

SELECT *
FROM TrendObservation;

SELECT *
FROM Product;

-- END OF TREND SCOUT SQL SCRIPT