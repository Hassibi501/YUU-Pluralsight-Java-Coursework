package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Workbook-7a : Exercise – NorthwindTraders Pt. 1
 * EXERCISE 1 - pg 117
 * <p>
 * Workbook-7a : Exercise – NorthwindTraders Pt. 2
 * EXERCISE 2 - pg 124
 */

public class Main {
    public static void main(String[] args) {
        final int ID_WIDTH = 3;
        final int NAME_WIDTH = 35;
        final int PRICE_WIDTH = 7;
        final int STOCK_WIDTH = 7;

        String headerFmt = "%%-%ds  %%-%ds  %%-%ds  %%-%ds\n"
                .formatted(ID_WIDTH, NAME_WIDTH, PRICE_WIDTH, STOCK_WIDTH);

        String dataFmt = "%%-%ds  %%-%ds  %%-%d.2f  %%-%dd\n"
                .formatted(ID_WIDTH, NAME_WIDTH, PRICE_WIDTH, STOCK_WIDTH);

        System.out.printf(headerFmt, "Id", "Name", "Price", "Stock");
        System.out.printf(headerFmt, "-".repeat(ID_WIDTH), "-".repeat(NAME_WIDTH), "-".repeat(PRICE_WIDTH), "-".repeat(STOCK_WIDTH));

        String sqlQuery = "SELECT ProductID, ProductName, UnitPrice, UnitsInStock FROM Products";

        try (BasicDataSource basicDataSource = new BasicDataSource()) {
            basicDataSource.setUrl("jdbc:mysql://localhost:3306/northwind");
            basicDataSource.setUsername("root");
            basicDataSource.setPassword("yearup2026");

            try (Connection connection = basicDataSource.getConnection();
                 PreparedStatement preparedStatement = connection.prepareStatement(sqlQuery);
                 ResultSet resultSet = preparedStatement.executeQuery()) {

                while (resultSet.next()) {
                    int productId = resultSet.getInt("ProductID");
                    String productName = resultSet.getString("ProductName");
                    BigDecimal unitPrice = resultSet.getBigDecimal("UnitPrice");
                    int unitsInStock = resultSet.getInt("UnitsInStock");

                    System.out.printf(dataFmt, productId, productName, unitPrice, unitsInStock);
                }
            }//inner try block
        }//outer try block
        catch (SQLException e) {
            e.printStackTrace();
        }

        System.out.print("\nEnd Of Program.");
    }
}