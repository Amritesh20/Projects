import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);

    private static final UserDAO userDAO = new UserDAO();
    private static final ProductDAO productDAO = new ProductDAO();
    private static final CartDAO cartDAO = new CartDAO();
    private static final OrderDAO orderDAO = new OrderDAO();

    public static void main(String[] args) {

       int choice;

        do {
            System.out.println("\n====================================");
            System.out.println("       SHOPPING CART SYSTEM");
            System.out.println("====================================");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. View Products");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            choice = readInt();

            switch (choice) {

                case 1:
                    register();
                    break;

                case 2:
                    login();
                    break;

                case 3:
                    productDAO.displayProducts();
                    break;

                case 0:
                    System.out.println("Thank you.");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 0);
    }

    private static void register() {

        System.out.println("\n========== REGISTER ==========");

        System.out.print("Name: ");
        String name = sc.nextLine();

        System.out.print("Email: ");
        String email = sc.nextLine();

        System.out.print("Password: ");
        String password = sc.nextLine();

        User user = new User(name, email, password, "CUSTOMER");

        if (userDAO.register(user))
            System.out.println("Registration successful.");
        else
            System.out.println("Registration failed.");
    }

    private static void login() {

        System.out.println("\n========== LOGIN ==========");

        System.out.print("Email: ");
        String email = sc.nextLine();

        System.out.print("Password: ");
        String password = sc.nextLine();

        User user = userDAO.login(email, password);

        if (user == null) {
            System.out.println("Invalid email or password.");
            return;
        }

        System.out.println("\nWelcome, " + user.getName());

        if (user.getRole().equalsIgnoreCase("ADMIN"))
            adminMenu(user);
        else
            customerMenu(user);
    }

    private static void customerMenu(User user) {

        int choice;

        do {
            System.out.println("\n====================================");
            System.out.println("          CUSTOMER MENU");
            System.out.println("====================================");
            System.out.println("1. View Products");
            System.out.println("2. Search Product");
            System.out.println("3. Add Product To Cart");
            System.out.println("4. View Cart");
            System.out.println("5. Update Cart Quantity");
            System.out.println("6. Remove Product From Cart");
            System.out.println("7. Checkout");
            System.out.println("8. Order History");
            System.out.println("0. Logout");
            System.out.print("Enter choice: ");

            choice = readInt();

            switch (choice) {

                case 1:
                    productDAO.displayProducts();
                    break;

                case 2:
                    searchProduct();
                    break;

                case 3:
                    addToCart(user.getUserId());
                    break;

                case 4:
                    cartDAO.viewCart(user.getUserId());
                    break;

                case 5:
                    updateCart(user.getUserId());
                    break;

                case 6:
                    removeFromCart(user.getUserId());
                    break;

                case 7:
                    orderDAO.checkout(user.getUserId());
                    break;

                case 8:
                    orderDAO.viewOrders(user.getUserId());
                    break;

                case 0:
                    System.out.println("Logged out.");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 0);
    }

    private static void adminMenu(User user) {

        int choice;

        do {
            System.out.println("\n====================================");
            System.out.println("             ADMIN MENU");
            System.out.println("====================================");
            System.out.println("1. View Products");
            System.out.println("2. Add Product");
            System.out.println("3. Update Product");
            System.out.println("4. Delete Product");
            System.out.println("5. Search Product");
            System.out.println("6. View Users");
            System.out.println("7. View All Orders");
            System.out.println("8. Update Order Status");
            System.out.println("0. Logout");
            System.out.print("Enter choice: ");

            choice = readInt();

            switch (choice) {

                case 1:
                    productDAO.displayProducts();
                    break;

                case 2:
                    addProduct();
                    break;

                case 3:
                    updateProduct();
                    break;

                case 4:
                    deleteProduct();
                    break;

                case 5:
                    searchProduct();
                    break;

                case 6:
                    userDAO.displayUsers();
                    break;

                case 7:
                    orderDAO.viewAllOrders();
                    break;

                case 8:
                    updateOrderStatus();
                    break;

                case 0:
                    System.out.println("Admin logged out.");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 0);
    }

    private static void addProduct() {

        System.out.print("Product name: ");
        String name = sc.nextLine();

        System.out.print("Description: ");
        String description = sc.nextLine();

        System.out.print("Price: ");
        double price = readDouble();

        System.out.print("Stock: ");
        int stock = readInt();

        Product product =
                new Product(name, description, price, stock);

        productDAO.addProduct(product);
    }

    private static void updateProduct() {

        productDAO.displayProducts();

        System.out.print("Enter product ID: ");
        int id = readInt();

        System.out.print("New product name: ");
        String name = sc.nextLine();

        System.out.print("New price: ");
        double price = readDouble();

        System.out.print("New stock: ");
        int stock = readInt();

        productDAO.updateProduct(id, name, price, stock);
    }

    private static void deleteProduct() {

        productDAO.displayProducts();

        System.out.print("Enter product ID: ");
        int id = readInt();

        productDAO.deleteProduct(id);
    }

    private static void searchProduct() {

        System.out.print("Enter product name: ");
        String keyword = sc.nextLine();

        productDAO.searchProduct(keyword);
    }

    private static void addToCart(int userId) {

        productDAO.displayProducts();

        System.out.print("Enter product ID: ");
        int productId = readInt();

        System.out.print("Quantity: ");
        int quantity = readInt();

        cartDAO.addToCart(userId, productId, quantity);
    }

    private static void updateCart(int userId) {

        cartDAO.viewCart(userId);

        System.out.print("Enter product ID: ");
        int productId = readInt();

        System.out.print("Enter new quantity: ");
        int quantity = readInt();

        cartDAO.updateQuantity(userId, productId, quantity);
    }

    private static void removeFromCart(int userId) {

        cartDAO.viewCart(userId);

        System.out.print("Enter product ID: ");
        int productId = readInt();

        cartDAO.removeItem(userId, productId);
    }

    private static void updateOrderStatus() {

        orderDAO.viewAllOrders();

        System.out.print("Enter order ID: ");
        int orderId = readInt();

        System.out.println("Available status:");
        System.out.println("PLACED");
        System.out.println("PROCESSING");
        System.out.println("SHIPPED");
        System.out.println("DELIVERED");
        System.out.println("CANCELLED");

        System.out.print("Enter new status: ");
        String status = sc.nextLine().toUpperCase();

        orderDAO.updateOrderStatus(orderId, status);
    }

    private static int readInt() {

        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid integer: ");
            }
        }
    }

    private static double readDouble() {

        while (true) {
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid number: ");
            }
        }
    }
}
