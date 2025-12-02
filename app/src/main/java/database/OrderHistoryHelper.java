package database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class OrderHistoryHelper {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase database;

    public OrderHistoryHelper(Context context) {
        dbHelper = new DatabaseHelper(context);
        database = dbHelper.getWritableDatabase();
    }

    // Insert Order History Entry
    public boolean insertOrder(int stockId, int userId, String stockName, int qty, double price, String status) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_ORDER_STOCK_ID, stockId);
        values.put(DatabaseHelper.COLUMN_ORDER_USER_ID, userId);
        values.put(DatabaseHelper.COLUMN_ORDER_STOCK_NAME, stockName);
        values.put(DatabaseHelper.COLUMN_ORDER_QTY, qty);
        values.put(DatabaseHelper.COLUMN_ORDER_PRICE, price);
        values.put(DatabaseHelper.COLUMN_ORDER_STATUS, status);

        long result = database.insert(DatabaseHelper.TABLE_ORDER_HISTORY, null, values);
        return result != -1;
    }

    // Get All Orders
    public Cursor getAllOrders() {
        return database.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_ORDER_HISTORY, null);
    }

    // Get Orders by User ID
    public Cursor getOrdersByUserId(int userId) {
        return database.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_ORDER_HISTORY +
                        " WHERE " + DatabaseHelper.COLUMN_ORDER_USER_ID + "=?",
                new String[]{String.valueOf(userId)});
    }

    // Update Order Status
    public boolean updateOrderStatus(int orderId, String newStatus) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_ORDER_STATUS, newStatus);

        int rowsAffected = database.update(DatabaseHelper.TABLE_ORDER_HISTORY, values,
                DatabaseHelper.COLUMN_ORDER_ID + "=?",
                new String[]{String.valueOf(orderId)});
        return rowsAffected > 0;
    }

    // Delete Order
    public boolean deleteOrder(int orderId) {
        int rowsDeleted = database.delete(DatabaseHelper.TABLE_ORDER_HISTORY,
                DatabaseHelper.COLUMN_ORDER_ID + "=?",
                new String[]{String.valueOf(orderId)});
        return rowsDeleted > 0;
    }

    // Close Database Connection
    public void close() {
        database.close();
    }
}
