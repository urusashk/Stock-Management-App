package database;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

public class UserDatabaseHelper {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase database;

    public UserDatabaseHelper(Context context) {
        dbHelper = new DatabaseHelper(context);
        database = dbHelper.getWritableDatabase();
    }

    // Insert User into Database
    public boolean insertUser(String fullname, String phone, String email, String username, String password) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_FULLNAME, fullname);
        values.put(DatabaseHelper.COLUMN_PHONE, phone);
        values.put(DatabaseHelper.COLUMN_EMAIL, email);
        values.put(DatabaseHelper.COLUMN_USERNAME, username);
        values.put(DatabaseHelper.COLUMN_PASSWORD, password);
        values.put(DatabaseHelper.COLUMN_AVAILABLE_BALANCE, 0.0); // Default balance
        values.put(DatabaseHelper.COLUMN_TOTAL_BUY, 0); // Default total buy

        long result = database.insert(DatabaseHelper.TABLE_USERS, null, values);
        return result != -1; // Returns true if inserted successfully
    }

    // Check if Username Exists
    public boolean isUserExists(String username) {
        Cursor cursor = database.query(DatabaseHelper.TABLE_USERS,
                new String[]{DatabaseHelper.COLUMN_USER_ID},
                DatabaseHelper.COLUMN_USERNAME + "=?",
                new String[]{username}, null, null, null);

        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }

    // Check User Login Credentials
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT * FROM " + DatabaseHelper.TABLE_USERS +
                " WHERE " + DatabaseHelper.COLUMN_USERNAME + "=? AND " + DatabaseHelper.COLUMN_PASSWORD + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{username, password});

        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }

    // Update Password
    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_PASSWORD, newPassword); // Store new password

        int rowsAffected = db.update(DatabaseHelper.TABLE_USERS, values, DatabaseHelper.COLUMN_EMAIL + "=?", new String[]{email});
        return rowsAffected > 0; // Returns true if update is successful
    }

    // Check if the Email Exists
    public boolean isEmailRegistered(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_USERS + " WHERE " + DatabaseHelper.COLUMN_EMAIL + "=?", new String[]{email});

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Get User Details
    @SuppressLint("Range")
    public User getUserDetails(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        User user = null;

        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_USERS + " WHERE " + DatabaseHelper.COLUMN_USERNAME + "=?", new String[]{username});

        if (cursor.moveToFirst()) {
            user = new User();
            user.setFullname(cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_FULLNAME)));
            user.setPhone(cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_PHONE)));
            user.setEmail(cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_EMAIL)));
            user.setUsername(cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_USERNAME)));
        }

        cursor.close();
        return user; // Returns the user object with details
    }

    // Update User Profile
    public boolean updateUserProfile(String oldUsername, String newFullName, String newUsername, String newEmail, String newPhone, String newPassword) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_FULLNAME, newFullName);
        values.put(DatabaseHelper.COLUMN_USERNAME, newUsername);
        values.put(DatabaseHelper.COLUMN_EMAIL, newEmail);
        values.put(DatabaseHelper.COLUMN_PHONE, newPhone);

        // Update password only if a new password is provided
        if (!TextUtils.isEmpty(newPassword)) {
            values.put(DatabaseHelper.COLUMN_PASSWORD, newPassword);
        }

        int rowsAffected = db.update(DatabaseHelper.TABLE_USERS, values, DatabaseHelper.COLUMN_USERNAME + "=?", new String[]{oldUsername});
        return rowsAffected > 0;
    }



    // Update Available Balance and Total Buy
    public boolean updateBalanceAndTotalBuy(String username, double newBalance, int totalBuy) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_AVAILABLE_BALANCE, newBalance);
        values.put(DatabaseHelper.COLUMN_TOTAL_BUY, totalBuy);

        int rowsAffected = db.update(DatabaseHelper.TABLE_USERS, values, DatabaseHelper.COLUMN_USERNAME + "=?", new String[]{username});
        return rowsAffected > 0;
    }

    // Fetch Active Orders for User
    public Cursor getActiveOrders(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return db.rawQuery("SELECT stock_name, price, quantity FROM orders WHERE username=? AND status='Active'", new String[]{username});
    }

    // Fetch Financial Overview Data
    public Cursor getFinancialOverview(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return db.rawQuery("SELECT available_balance FROM users WHERE username=?", new String[]{username});
    }

    // Fetch Stock Market Data
    public Cursor getStockMarketData() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return db.rawQuery("SELECT stock_name, stock_price, stock_qty FROM stocks", null);
    }

    public double getAvailableBalance(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT available_balance FROM users WHERE user_id=?", new String[]{String.valueOf(userId)});

        double balance = 0.0;
        if (cursor.moveToFirst()) {
            balance = cursor.getDouble(0);
        }
        cursor.close();
        return balance;
    }

    public void close() {
        database.close();
    }
}
