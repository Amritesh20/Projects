import java.sql.*;

public class CartDAO {

    private int getOrCreateCart(Connection con, int userId)
            throws SQLException {

        String findSql =
                "SELECT cart_id FROM cart WHERE user_id=?";

        try (PreparedStatement ps = con.prepareStatement(findSql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("cart_id");
            }
        }

        String insertSql =
                "INSERT INTO cart(user_id) VALUES(?)";

        try (PreparedStatement ps = con.prepareStatement(
                insertSql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, userId);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();

            if (keys.next()) {
                return keys.getInt(1);
            }
        }

        throw new SQLException("Unable to create cart.");
    }

    public void addToCart(int userId, int productId, int quantity) {

        if (quantity <= 0) {
            System.out.println("Quantity must be greater than 0.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            String productSql =
                    "SELECT stock FROM products WHERE product_id=?";

            try (PreparedStatement ps = con.prepareStatement(productSql)) {

                ps.setInt(1, productId);
                ResultSet rs = ps.executeQuery();

                if (!rs.next()) {
                    System.out.println("Product not found.");
                    return;
                }

                int stock = rs.getInt("stock");

                if (quantity > stock) {
                    System.out.println("Only " + stock + " items available.");
                    return;
                }
            }

            int cartId = getOrCreateCart(con, userId);

            String existingSql =
                    "SELECT quantity FROM cart_items WHERE cart_id=? AND product_id=?";

            try (PreparedStatement ps = con.prepareStatement(existingSql)) {

                ps.setInt(1, cartId);
                ps.setInt(2, productId);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {

                    int newQuantity = rs.getInt("quantity") + quantity;

                    String stockSql =
                            "SELECT stock FROM products WHERE product_id=?";

                    try (PreparedStatement stockPs =
                                 con.prepareStatement(stockSql)) {

                        stockPs.setInt(1, productId);
                        ResultSet stockRs = stockPs.executeQuery();
                        stockRs.next();

                        if (newQuantity > stockRs.getInt("stock")) {
                            System.out.println("Requested quantity exceeds stock.");
                            return;
                        }
                    }

                    String updateSql =
                            "UPDATE cart_items SET quantity=? " +
                            "WHERE cart_id=? AND product_id=?";

                    try (PreparedStatement updatePs =
                                 con.prepareStatement(updateSql)) {

                        updatePs.setInt(1, newQuantity);
                        updatePs.setInt(2, cartId);
                        updatePs.setInt(3, productId);
                        updatePs.executeUpdate();
                    }

                } else {

                    String insertSql =
                            "INSERT INTO cart_items(cart_id,product_id,quantity) " +
                            "VALUES(?,?,?)";

                    try (PreparedStatement insertPs =
                                 con.prepareStatement(insertSql)) {

                        insertPs.setInt(1, cartId);
                        insertPs.setInt(2, productId);
                        insertPs.setInt(3, quantity);
                        insertPs.executeUpdate();
                    }
                }
            }

            System.out.println("Product added to cart.");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void viewCart(int userId) {

        String sql =
                "SELECT ci.product_id, p.name, p.price, ci.quantity, " +
                "(p.price * ci.quantity) AS subtotal " +
                "FROM cart c " +
                "JOIN cart_items ci ON c.cart_id = ci.cart_id " +
                "JOIN products p ON ci.product_id = p.product_id " +
                "WHERE c.user_id=?";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            double total = 0;
            boolean empty = true;

            System.out.println("\n================ YOUR CART =================");
            System.out.printf("%-5s %-20s %-10s %-8s %-12s%n",
                    "ID", "Product", "Price", "Qty", "Subtotal");

            while (rs.next()) {
                empty = false;

                double subtotal = rs.getDouble("subtotal");
                total += subtotal;

                System.out.printf("%-5d %-20s %-10.2f %-8d %-12.2f%n",
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("quantity"),
                        subtotal
                );
            }

            if (empty) {
                System.out.println("Cart is empty.");
            } else {
                System.out.println("--------------------------------------------");
                System.out.printf("Total: Rs. %.2f%n", total);
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void updateQuantity(int userId, int productId, int quantity) {

        if (quantity <= 0) {
            removeItem(userId, productId);
            return;
        }

        String sql =
                "UPDATE cart_items ci " +
                "JOIN cart c ON ci.cart_id = c.cart_id " +
                "SET ci.quantity=? " +
                "WHERE c.user_id=? AND ci.product_id=?";

        try (Connection con = DBConnection.getConnection()) {

            String stockSql =
                    "SELECT stock FROM products WHERE product_id=?";

            try (PreparedStatement stockPs =
                         con.prepareStatement(stockSql)) {

                stockPs.setInt(1, productId);
                ResultSet rs = stockPs.executeQuery();

                if (!rs.next()) {
                    System.out.println("Product not found.");
                    return;
                }

                if (quantity > rs.getInt("stock")) {
                    System.out.println("Quantity exceeds available stock.");
                    return;
                }
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, quantity);
                ps.setInt(2, userId);
                ps.setInt(3, productId);

                int rows = ps.executeUpdate();

                if (rows > 0)
                    System.out.println("Cart updated.");
                else
                    System.out.println("Product not present in cart.");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void removeItem(int userId, int productId) {

        String sql =
                "DELETE ci FROM cart_items ci " +
                "JOIN cart c ON ci.cart_id = c.cart_id " +
                "WHERE c.user_id=? AND ci.product_id=?";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);

            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println("Product removed from cart.");
            else
                System.out.println("Product not found in cart.");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
