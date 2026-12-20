package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Workbook-7a : Exercise – NorthwindTraders Pt. 1
 * EXERCISE 1 - pg 117
 * <p>
 * Workbook-7a : Exercise – NorthwindTraders Pt. 2
 * EXERCISE 2 - pg 124
 * <p>
 * Workbook-7a : Exercise – NorthwindTraders Pt. 3
 * EXERCISE 3 - pg 125
 * <p>
 * Workbook-7a : Exercise – NorthwindTraders Pt. 4
 * EXERCISE 4 - pg 130
 */

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try (BasicDataSource basicDataSource = new BasicDataSource()) {
            basicDataSource.setUrl("jdbc:mysql://localhost:3306/northwind");
            basicDataSource.setUsername("root");
            basicDataSource.setPassword("yearup2026");

            while (true) {
                System.out.println("""
                        What do you want to do?
                          1) Display all products
                          2) Display all customers
                          3) Display all categories
                          0) Exit
                        """);

                int menuSelection = getValidMenuInput(scanner, "Select an option: ", "[1230]", "Error: Select Valid menu option (1, 2, 3, 0 to exit).");
                switch (menuSelection) {
                    case 1 -> displayAllProducts(basicDataSource);
                    case 2 -> displayAllCustomers(basicDataSource);
                    case 3 -> displayAllProductCategories(basicDataSource, scanner);
                    case 0 -> {
                        System.out.println("\nExiting Program...");
                        return;
                    }//case 0
                }//switch
            }//while
        }//try
        catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void displayAllProducts(BasicDataSource basicDataSource) throws SQLException {
        final int ID_WIDTH = 3;
        final int NAME_WIDTH = 40;
        final int PRICE_WIDTH = 7;
        final int STOCK_WIDTH = 7;

        String caseOneSqlQuery = "SELECT ProductID, ProductName, UnitPrice, UnitsInStock FROM Products";

        String headerFmt = "%%-%ds  %%-%ds  %%-%ds  %%-%ds\n"
                .formatted(ID_WIDTH, NAME_WIDTH, PRICE_WIDTH, STOCK_WIDTH);

        String dataFmt = "%%-%dd  %%-%ds  %%-%d.2f  %%-%dd\n"
                .formatted(ID_WIDTH, NAME_WIDTH, PRICE_WIDTH, STOCK_WIDTH);

        System.out.printf(headerFmt, "Id", "Name", "Price", "Stock");
        System.out.printf(headerFmt, "-".repeat(ID_WIDTH), "-".repeat(NAME_WIDTH), "-".repeat(PRICE_WIDTH), "-".repeat(STOCK_WIDTH));

        try (Connection connection = basicDataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(caseOneSqlQuery);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                int productId = resultSet.getInt("ProductID");
                String productName = resultSet.getString("ProductName");
                BigDecimal unitPrice = resultSet.getBigDecimal("UnitPrice");
                int unitsInStock = resultSet.getInt("UnitsInStock");

                System.out.printf(dataFmt, productId, productName, unitPrice, unitsInStock);
            }
        }

        System.out.println();
    }

    public static void displayAllCustomers(BasicDataSource basicDataSource) throws SQLException {
        final int CONTACT_NAME_WIDTH = 25;
        final int COMPANY_NAME_WIDTH = 40;
        final int CITY_WIDTH = 17;
        final int COUNTRY_WIDTH = 13;
        final int PHONE_NUMBER_WIDTH = 15;

        String caseTwoSqlQuery = """
                SELECT ContactName, CompanyName, City, Country, Phone
                FROM Customers
                ORDER BY Country ASC;""";

        String dataFmt = "%%-%ds  %%-%ds  %%-%ds  %%-%ds  %%-%ds\n"
                .formatted(CONTACT_NAME_WIDTH, COMPANY_NAME_WIDTH, CITY_WIDTH, COUNTRY_WIDTH, PHONE_NUMBER_WIDTH);


        System.out.printf(dataFmt, "Contact Name", "Company Name", "City", "Country", "Phone");
        System.out.printf(dataFmt, "-".repeat(CONTACT_NAME_WIDTH), "-".repeat(COMPANY_NAME_WIDTH), "-".repeat(CITY_WIDTH), "-".repeat(COUNTRY_WIDTH), "-".repeat(PHONE_NUMBER_WIDTH));

        try (Connection connection = basicDataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(caseTwoSqlQuery);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                String contactName = resultSet.getString("ContactName");
                String companyName = resultSet.getString("CompanyName");
                String city = resultSet.getString("City");
                String country = resultSet.getString("Country");
                String phone = resultSet.getString("Phone");


                System.out.printf(dataFmt, contactName, companyName, city, country, phone);
            }
        }
        System.out.println();
    }


    public static void displayAllProductCategories(BasicDataSource basicDataSource, Scanner scanner) throws SQLException {
        displayAllCategories(basicDataSource);

        int categorySelection = getValidMenuInput(scanner, "Enter the Category Id of Products to be displayed: ", "[12345678]", "Error: Invalid Category Id. Please Enter Valid Category Id (1, 2, 3, 4, 5, 6, 7, 8).");
        System.out.println();

        final int PRODUCT_ID_WIDTH = 3;
        final int PRODUCT_NAME_WIDTH = 40;
        final int PRODUCT_PRICE_WIDTH = 7;
        final int PRODUCT_STOCK_WIDTH = 7;

        String caseThreeSqlQuery = """
                SELECT ProductID, ProductName, UnitPrice,  UnitsInStock
                FROM Products
                WHERE Products.CategoryID = ?
                ORDER BY ProductName ASC;""";

        String headerFmt = "%%-%ds  %%-%ds  %%-%ds  %%-%ds\n"
                .formatted(PRODUCT_ID_WIDTH, PRODUCT_NAME_WIDTH, PRODUCT_PRICE_WIDTH, PRODUCT_STOCK_WIDTH);

        String dataFmt = "%%-%dd  %%-%ds  %%-%d.2f  %%-%dd\n"
                .formatted(PRODUCT_ID_WIDTH, PRODUCT_NAME_WIDTH, PRODUCT_PRICE_WIDTH, PRODUCT_STOCK_WIDTH);

        System.out.printf(headerFmt, "Id", "Name", "Price", "Stock");
        System.out.printf(headerFmt, "-".repeat(PRODUCT_ID_WIDTH), "-".repeat(PRODUCT_NAME_WIDTH), "-".repeat(PRODUCT_PRICE_WIDTH), "-".repeat(PRODUCT_STOCK_WIDTH));

        try (Connection connection = basicDataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(caseThreeSqlQuery)) {

            preparedStatement.setInt(1, categorySelection);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    int productId = resultSet.getInt("ProductID");
                    String productName = resultSet.getString("ProductName");
                    BigDecimal unitPrice = resultSet.getBigDecimal("UnitPrice");
                    int unitsInStock = resultSet.getInt("UnitsInStock");

                    System.out.printf(dataFmt, productId, productName, unitPrice, unitsInStock);
                }
            }

        }
        System.out.println();
    }

    private static void displayAllCategories(BasicDataSource basicDataSource) throws SQLException {
        final int CATEGORY_ID_WIDTH = 3;
        final int CATEGORY_NAME_WIDTH = 15;

        String categorySqlQuery = """
                SELECT CategoryID, CategoryName
                FROM Categories
                ORDER BY CategoryID ASC;""";

        String headerFmt = "%%-%ds  %%-%ds\n"
                .formatted(CATEGORY_ID_WIDTH, CATEGORY_NAME_WIDTH);

        String dataFmt = "%%-%dd  %%-%ds\n"
                .formatted(CATEGORY_ID_WIDTH, CATEGORY_NAME_WIDTH);

        System.out.printf(headerFmt, "Id", "Category Name");
        System.out.printf(headerFmt, "-".repeat(CATEGORY_ID_WIDTH), "-".repeat(CATEGORY_NAME_WIDTH));

        try (Connection connection = basicDataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(categorySqlQuery);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                int categoryId = resultSet.getInt("CategoryID");
                String categoryName = resultSet.getString("CategoryName");

                System.out.printf(dataFmt, categoryId, categoryName);
            }
        }
        System.out.println();
    }

    public static String getValidUserInput(Scanner scanner, String promptMessage, String regex, String errorMessage) {
        while (true) {
            System.out.print(promptMessage);

            String userInput = scanner.nextLine();
            if (userInput.isEmpty()) {
                System.out.println("Error: Input can not be empty.");
                continue;
            }

            if (!userInput.matches(regex)) {
                System.out.println(errorMessage);
                continue;
            }

            return userInput;
        }
    }

    public static int getValidMenuInput(Scanner scanner, String promptMessage, String regex, String errorMessage) {
        return Integer.parseInt(getValidUserInput(scanner, promptMessage, regex, errorMessage));
    }


}