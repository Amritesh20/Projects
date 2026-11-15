package model;

public class Customer {
    //field declaration
    private int customerId;
    private String name;
    private String email;
    private String phone;
    private String passwordHash;

    //Constructor
    public Customer(int customerId, String name, String email, String phone, String passwordHash) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
    }

    //getter
    public int getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
    //display
    public void displayCustomerDetails() {
        System.out.println("Customer ID: " + customerId);
        System.out.println("Name: " + name);
        System.out.println("Email: " + email);
        System.out.println("Phone: " + phone);
    }

}
