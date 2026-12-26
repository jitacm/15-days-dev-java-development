# StockMate — Inventory Management System

JIT ACM 15 Days Dev Challenge 2026 · Java Development · Beginner

## Problem statement

A campus stationery shop counts its stock at closing time. The shopkeeper needs to record each product, correct the quantity after a physical count and see how much the remaining stock is worth. Extend StockMate to make this daily routine easier.

## Run StockMate

Use JDK 21. From the StockMate folder, run the following commands.

```sh
javac -d out src/Product.java src/Main.java
java -cp out Main
```

The starter uses the Java standard library. Each session begins with an empty inventory. Closing the program clears all records.

## Try a stock count

| Menu choice | Input in order | Expected result |
| --- | --- | --- |
| 1 · Add product | 101, Blue Pen, 12.50, 8 | Eight pens worth INR 100.00 |
| 1 · Add product | 102, Notebook, 45, 3 | Three notebooks worth INR 135.00 |
| 2 · View inventory | No input | Total stock value is INR 235.00 |
| 3 · Set stock quantity | 101, 5 | The shop now has five pens |
| 2 · View inventory | No input | Total stock value is INR 197.50 |
| 4 · Exit | No input | Session ends |

Product IDs must be unique positive integers. Prices must be positive with at most two decimal places. A quantity of zero keeps a sold-out product in the register. Setting a quantity replaces the previous count.

## Explore the code

- [Main.java](src/Main.java) manages the menu, input validation and inventory using an ArrayList.
- [Product.java](src/Product.java) stores product details and uses BigDecimal to calculate the value of each product's stock.

## Contribution ideas

| Improvement | How to check it |
| --- | --- |
| Search by name | Searching for “pen” finds “Blue Pen” regardless of case. |
| Low-stock report | A threshold of five includes products with zero through five units. |
| Price editing | A new price changes the stock value while preserving the quantity. |
| Remove products | Cancelling a deletion leaves the register unchanged. |
| Record sales | Reject sales larger than available stock and show the remaining quantity. |
| Save and reload inventory | Restart the program and verify that names, prices and quantities are preserved. |
| Sort by stock value | Show the most valuable stock first, including when prices are equal. |

Keep changes inside StockMate and include the steps you used to test it in your pull request. Leave compiled class files out of the commit. Your pull request is your submission.
