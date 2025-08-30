package com.litmus7.inventoryfeedv1.constants;

public class SQLConstants {
    public static final String TABLE_NAME = "inventory";
    public static final String COLUMN_SKU = "sku";
    public static final String COLUMN_PRODUCT_NAME = "product_name";
    public static final String COLUMN_QUANTITY = "quantity";
    public static final String COLUMN_PRICE = "price";

    public static final String INSERT_PRODUCT =
        "INSERT INTO " + TABLE_NAME + " (" + COLUMN_SKU + ", " + COLUMN_PRODUCT_NAME + ", " + COLUMN_QUANTITY + ", " + COLUMN_PRICE + ") VALUES (?, ?, ?, ?)";
}
