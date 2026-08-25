import java.sql.*;

public class OrderDAO {

    public void checkout(int userId) {

        Connection con = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            String cartSql =
                    "SELECT c.cart_id, ci.product_id, ci.quantity, " +
                    "p.name, p.price, p.stock " +
                    "FROM cart c " +
                    "JOIN cart_items ci ON c.cart_id = ci.cart_id " +
                    "JOIN products p ON ci.product_id = p.product_id " +
                    "WHERE c.user_id=? FOR UPDATE";

            PreparedStatement cartPs = con.prepareStatement(cartSql);
            cartPs.setInt(1, userId);

            ResultSet rs = cartPs.executeQuery();

            double total = 0;
            boolean hasItems = false;

            while (rs.next()) {

                hasItems = true;

                int quantity = rs.getInt("quantity");
                int stock = rs.getInt("stock");

                if (quantity > stock) {
                    throw new SQLException(
                            "Insufficient stock for " + rs.getString("name"));
                }

                total += rs.getDouble("price") * quantity;
            }

            if (!hasItems) {
                System.out.println("Cart is empty.");
                con.rollback();
                return;
            }

            String orderSql =
                    "INSERT INTO orders(user_id,total_amount,status) " +
                    "VALUES(?,?,'PLACED')";

            PreparedStatement orderPs = con.prepareStatement(
                    orderSql, Statement.RETURN_GENERATED_KEYS);

            orderPs.setInt(1, userId);
            orderPs.setDouble(2, total);
            orderPs.executeUpdate();

            ResultSet generatedKeys = orderPs.getGeneratedKeys();

            if (!generatedKeys.next()) {
                throw new SQLException("Unable to create order.");
            }

            int orderId = generatedKeys.getInt(1);

            rs = cartPs.executeQuery();

            String itemSql =
                    "INSERT INTO order_items" +
                    "(order_id,product_id,quantity,price) VALUES(?,?,?,?)";

            String stockUpdateSql =
                    "UPDATE products SET stock = stock - ? " +
                    "WHERE product_id=? AND stock >= ?";

            PreparedStatement itemPs = con.prepareStatement(itemSql);
            PreparedStatement stockPs = con.prepareStatement(stockUpdateSql);

            while (rs.next()) {

                int productId = rs.getInt("product_id");
                int quantity = rs.getInt("quantity");
                double price = rs.getDouble("price");

                itemPs.setInt(1, orderId);
                itemPs.setInt(2, productId);
                itemPs.setInt(3, quantity);
                itemPs.setDouble(4, price);
                itemPs.executeUpdate();

                stockPs.setInt(1, quantity);
                stockPs.setInt(2, productId);
                stockPs.setInt(3, quantity);

                int updated = stockPs.executeUpdate();

                if (updated == 0) {
                    throw new SQLException("Stock changed during checkout.");
                }
            }

            String clearSql =
                    "DELETE ci FROM cart_items ci " +
                    "JOIN cart c ON ci.cart_id = c.cart_id " +
                    "WHERE c.user_id=?";

            PreparedStatement clearPs = con.prepareStatement(clearSql);
            clearPs.setInt(1, userId);
            clearPs.executeUpdate();

            con.commit();

            System.out.println("\nOrder placed successfully!");

            // Print receipt at end of checkout
            printReceipt(con, orderId);

        } catch (SQLException e) {

            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

            System.out.println("Checkout failed: " + e.getMessage());

        } finally {

            try {
                if (con != null) {
                    con.setAutoCommit(true);
                    con.close();
                }
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void printReceipt(Connection con, int orderId)
            throws SQLException {

        String orderSql =
                "SELECT o.order_id, o.order_date, o.total_amount, " +
                "o.status, u.name, u.email " +
                "FROM orders o " +
                "JOIN users u ON o.user_id = u.user_id " +
                "WHERE o.order_id=?";

        PreparedStatement orderPs = con.prepareStatement(orderSql);
        orderPs.setInt(1, orderId);

        ResultSet orderRs = orderPs.executeQuery();

        if (!orderRs.next()) {
            return;
        }

        System.out.println();
        System.out.println("============================================================");
        System.out.println("                    SHOPPING CART");
        System.out.println("                       RECEIPT");
        System.out.println("============================================================");

        System.out.println("Order ID   : " + orderRs.getInt("order_id"));
        System.out.println("Customer   : " + orderRs.getString("name"));
        System.out.println("Email      : " + orderRs.getString("email"));
        System.out.println("Order Date : " + orderRs.getTimestamp("order_date"));
        System.out.println("Status     : " + orderRs.getString("status"));

        System.out.println("------------------------------------------------------------");

        System.out.printf("%-5s %-18s %-10s %-8s %-12s%n",
                "ID", "Product", "Price", "Qty", "Subtotal");

        System.out.println("------------------------------------------------------------");

        String itemSql =
                "SELECT p.product_id, p.name, oi.price, oi.quantity, " +
                "(oi.price * oi.quantity) AS subtotal " +
                "FROM order_items oi " +
                "JOIN products p ON oi.product_id = p.product_id " +
                "WHERE oi.order_id=?";

        PreparedStatement itemPs = con.prepareStatement(itemSql);
        itemPs.setInt(1, orderId);

        ResultSet itemRs = itemPs.executeQuery();

        while (itemRs.next()) {
            System.out.printf("%-5d %-18s %-10.2f %-8d %-12.2f%n",
                    itemRs.getInt("product_id"),
                    itemRs.getString("name"),
                    itemRs.getDouble("price"),
                    itemRs.getInt("quantity"),
                    itemRs.getDouble("subtotal")
            );
        }

        System.out.println("------------------------------------------------------------");

        System.out.printf("TOTAL AMOUNT : Rs. %.2f%n",
                orderRs.getDouble("total_amount"));

        System.out.println("============================================================");
        System.out.println("          Thank you for shopping with us!");
        System.out.println("============================================================");

        itemRs.close();
        itemPs.close();
        orderRs.close();
        orderPs.close();
    }

    public void viewOrders(int userId) {

        String sql =
                "SELECT order_id, order_date, total_amount, status " +
                "FROM orders WHERE user_id=? ORDER BY order_id DESC";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();
            boolean found = false;

            System.out.println("\n=============== ORDER HISTORY ===============");

            while (rs.next()) {
                found = true;

                System.out.println("Order ID : " + rs.getInt("order_id"));
                System.out.println("Date     : " + rs.getTimestamp("order_date"));
                System.out.println("Total    : Rs." + rs.getDouble("total_amount"));
                System.out.println("Status   : " + rs.getString("status"));
                System.out.println("---------------------------------------------");
            }

            if (!found) {
                System.out.println("No orders found.");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void viewAllOrders() {

        String sql =
                "SELECT o.order_id, u.name, u.email, " +
                "o.total_amount, o.status, o.order_date " +
                "FROM orders o " +
                "JOIN users u ON o.user_id = u.user_id " +
                "ORDER BY o.order_id DESC";

        try (
                Connection con = DBConnection.getConnection();
                Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(sql)
        ) {
            System.out.println("\n================ ALL ORDERS =================");

            while (rs.next()) {
                System.out.println("Order ID : " + rs.getInt("order_id"));
                System.out.println("Customer : " + rs.getString("name"));
                System.out.println("Email    : " + rs.getString("email"));
                System.out.println("Total    : Rs." + rs.getDouble("total_amount"));
                System.out.println("Status   : " + rs.getString("status"));
                System.out.println("Date     : " + rs.getTimestamp("order_date"));
                System.out.println("---------------------------------------------");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void updateOrderStatus(int orderId, String status) {

        String sql =
                "UPDATE orders SET status=? WHERE order_id=?";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, status);
            ps.setInt(2, orderId);

            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println("Order status updated.");
            else
                System.out.println("Order not found.");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
