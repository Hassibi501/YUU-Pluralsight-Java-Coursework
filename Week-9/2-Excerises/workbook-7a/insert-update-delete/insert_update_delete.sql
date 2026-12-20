# 1. Add a new supplier.
INSERT INTO Suppliers (SupplierID, CompanyName, Address, City, Region, PostalCode, Country)
values (30, "The 67 Company", "6767 Main Street", "67 Town", "CA", "67676", "USA");

# 2. Add a new product provided by that supplier
INSERT INTO Products (ProductID, ProductName, SupplierID, QuantityPerUnit, UnitPrice, UnitsInStock, UnitsOnOrder,
                      ReorderLevel, Discontinued)
values (78, "The 67 Device", 30, "1 per box", 67.00, 67, 0, 0, 0);

# 3. List all products and their suppliers.
SELECT Products.ProductName, Suppliers.CompanyName
FROM Products
         JOIN Suppliers ON Products.SupplierID = Suppliers.SupplierID
ORDER BY ProductName ASC;

# 4. Raise the price of your new product by 15%.
UPDATE Products
SET UnitPrice = UnitPrice * 1.15
WHERE ProductID = 78;

# 5. List the products and prices of all products from that supplier.
SELECT Products.ProductName, Products.UnitPrice
FROM Products
         JOIN Suppliers ON Products.SupplierID = Suppliers.SupplierID
WHERE Suppliers.SupplierID = 30;

# 6. Delete the new product.
DELETE
FROM Products
WHERE ProductID = 78;

# 7. Delete the new supplier.
DELETE
FROM Suppliers
WHERE SupplierID = 30;

# 8. List all products.
SELECT ProductName
FROM Products
ORDER BY ProductName ASC;

# 9. List all suppliers.
SELECT CompanyName
FROM Suppliers
ORDER BY CompanyName ASC;
