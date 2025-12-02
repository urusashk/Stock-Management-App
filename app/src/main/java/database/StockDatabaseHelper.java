package database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class StockDatabaseHelper {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase database;

    public StockDatabaseHelper(Context context) {
        dbHelper = new DatabaseHelper(context);
        database = dbHelper.getWritableDatabase();
    }

    // Insert Stock into Database
    public boolean insertStock(String stockName, int sharesQty, double pricePerShare, int pending) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_STOCK_NAME, stockName);
        values.put(DatabaseHelper.COLUMN_STOCK_SHARES_QTY, sharesQty);
        values.put(DatabaseHelper.COLUMN_STOCK_PRICE, pricePerShare);
        values.put(DatabaseHelper.COLUMN_PENDING, pending);

        long result = database.insert(DatabaseHelper.TABLE_STOCKS, null, values);
        return result != -1;
    }

    // Update Stock Quantity and Price
    public boolean updateStock(int stockId, int newSharesQty, double newPrice) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_STOCK_SHARES_QTY, newSharesQty);
        values.put(DatabaseHelper.COLUMN_STOCK_PRICE, newPrice);

        int rowsAffected = database.update(DatabaseHelper.TABLE_STOCKS, values,
                DatabaseHelper.COLUMN_STOCK_ID + "=?",
                new String[]{String.valueOf(stockId)});
        return rowsAffected > 0;
    }

    // Fetch All Stocks
    public Cursor getAllStocks() {
        return database.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_STOCKS, null);
    }

    // Fetch Specific Stock by Name
    public Cursor getStockByName(String stockName) {
        return database.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_STOCKS +
                        " WHERE " + DatabaseHelper.COLUMN_STOCK_NAME + "=?",
                new String[]{stockName});
    }

    // Delete Stock
    public boolean deleteStock(int stockId) {
        int rowsDeleted = database.delete(DatabaseHelper.TABLE_STOCKS,
                DatabaseHelper.COLUMN_STOCK_ID + "=?",
                new String[]{String.valueOf(stockId)});
        return rowsDeleted > 0;
    }

    // Get Stock Quantity
    public int getStockQuantity(int stockId) {
        Cursor cursor = database.rawQuery("SELECT " + DatabaseHelper.COLUMN_STOCK_SHARES_QTY +
                        " FROM " + DatabaseHelper.TABLE_STOCKS +
                        " WHERE " + DatabaseHelper.COLUMN_STOCK_ID + "=?",
                new String[]{String.valueOf(stockId)});

        int quantity = 0;
        if (cursor.moveToFirst()) {
            quantity = cursor.getInt(0);
        }
        cursor.close();
        return quantity;
    }

    // Close Database Connection
    public void close() {
        database.close();
    }
}
