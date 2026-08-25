import java.sql.*;

public class ProductDAO {

    public void addProduct(Product product) {

        String sql_querry =
                "INSERT INTO products(name,description,price,stock) VALUES(?,?,?,?)";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql_querry)
        ) {
            ps.setString(1, product.getName());
            ps.setString(2, product.getDescription());
            ps.setDouble(3, product.getPrice());
            ps.setInt(4, product.getStock());

            ps.executeUpdate();
            System.out.println("Product added successfully.");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void displayProducts() {

        String sql = "SELECT * FROM products ORDER BY product_id";

        try (
                Connection con = DBConnection.getConnection();
                Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(sql)
        ) {
            System.out.println("\n==============================================================");
            System.out.printf("%-5s %-20s %-12s %-10s%n",
                    "ID", "Product", "Price", "Stock");
            System.out.println("==============================================================");

            while (rs.next()) {
                System.out.printf("%-5d %-20s Rs.%-9.2f %-10d%n",
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("stock")
                );
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void searchProduct(String keyword) {

        String sql = "SELECT * FROM products WHERE name LIKE ?";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, "%" + keyword + "%");

            ResultSet rs = ps.executeQuery();
            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println(
                        rs.getInt("product_id") + " | " +
                        rs.getString("name") + " | Rs." +
                        rs.getDouble("price") + " | Stock: " +
                        rs.getInt("stock")
                );
            }

            if (!found) {
                System.out.println("No product found.");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void updateProduct(int productId, String name,
                              double price, int stock) {

        String sql =
                "UPDATE products SET name=?,price=?,stock=? WHERE product_id=?";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setInt(3, stock);
            ps.setInt(4, productId);

            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println("Product updated successfully.");
            else
                System.out.println("Product not found.");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void deleteProduct(int productId) {

        String sql = "DELETE FROM products WHERE product_id=?";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setInt(1, productId);

            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println("Product deleted successfully.");
            else
                System.out.println("Product not found.");

        } catch (SQLException e) {
            System.out.println("Unable to delete product: " + e.getMessage());
        }
    }
}
