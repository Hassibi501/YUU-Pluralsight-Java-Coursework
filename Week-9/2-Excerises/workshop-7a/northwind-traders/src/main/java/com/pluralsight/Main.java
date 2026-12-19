package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Workbook-7a : Exercise – NorthwindTraders Pt. 1
 * EXERCISE 1 - pg 117
 */

public class Main {
    public static void main(String[] args) {
        String sqlQuery = "SELECT ProductName FROM Products;";


        try (BasicDataSource basicDataSource = new BasicDataSource()) {
            basicDataSource.setUrl("jdbc:mysql://localhost:3306/northwind");
            basicDataSource.setUsername("root");
            basicDataSource.setPassword("yearup2026");

            try (Connection connection = basicDataSource.getConnection();
                 PreparedStatement preparedStatement = connection.prepareStatement(sqlQuery);
                 ResultSet resultSet = preparedStatement.executeQuery()) {

                while (resultSet.next()) {
                    String productName = resultSet.getString("ProductName");
                    System.out.println(productName);
                }
            }//inner try block
        }//outer try block
        catch (SQLException e) {
            e.printStackTrace();
        }

        System.out.print("\nEnd Of Program.");
    }
}