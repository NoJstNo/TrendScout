package trendscout;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DBConnectionTest {

    public static void main(String[] args) {

        String sql = "SELECT * FROM Product";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            System.out.println("\n===== TREND SCOUT PRODUCTS =====");

            while (result.next()) {

                int id = result.getInt("product_id");
                String name = result.getString("product_name");
                String category = result.getString("category");
                double price = result.getDouble("product_price");
                String status = result.getString("product_status");

                System.out.println(
                    id + " | " + name + " | " +
                    category + " | " + price + " | " + status
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}