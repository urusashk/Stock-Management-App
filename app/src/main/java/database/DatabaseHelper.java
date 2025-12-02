package database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "StockManagement.db";
    private static final int DATABASE_VERSION = 4;


    // Table Names
    public static final String TABLE_USERS = "Users";
    public static final String TABLE_COMPANIES = "Companies";
    public static final String TABLE_STOCKS = "Stocks";
    public static final String TABLE_USER_STOCKS = "UserStocks";
    public static final String TABLE_ORDER_HISTORY = "OrderHistory";

    // Users Table Columns
    public static final String COLUMN_USER_ID = "user_id";
    public static final String COLUMN_FULLNAME = "fullname";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_AVAILABLE_BALANCE = "available_balance";
    public static final String COLUMN_TOTAL_BUY = "total_buy";

    // Companies Table Columns
    public static final String COLUMN_COMPANY_ID = "company_id";
    public static final String COLUMN_COMPANY_NAME = "company_name";
    public static final String COLUMN_SHARES_QTY = "shares_qty";
    public static final String COLUMN_SHARE_PRICE = "share_price";

    // Stocks Table Columns (Linked to Companies)
    public static final String COLUMN_STOCK_ID = "stock_id";
    public static final String COLUMN_STOCK_NAME = "stock_name";
    public static final String COLUMN_STOCK_SHARES_QTY = "shares_qty";
    public static final String COLUMN_STOCK_PRICE = "price_per_share";
    public static final String COLUMN_PENDING = "pending";

    // User Stocks Table (Active Orders)
    public static final String COLUMN_USER_STOCK_ID = "user_stock_id";
    public static final String COLUMN_USER_ID_FK = "user_id";
    public static final String COLUMN_STOCK_ID_FK = "stock_id";
    public static final String COLUMN_STATUS = "status"; // Pending / Completed

    // Order History Table
    public static final String COLUMN_ORDER_ID = "order_id";
    public static final String COLUMN_ORDER_STOCK_ID = "stock_id";
    public static final String COLUMN_ORDER_USER_ID = "user_id";
    public static final String COLUMN_ORDER_STOCK_NAME = "stock_name";
    public static final String COLUMN_ORDER_QTY = "qty";
    public static final String COLUMN_ORDER_PRICE = "price";
    public static final String COLUMN_ORDER_STATUS = "status"; // Accepted / Rejected

    // Create Users Table
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + " ("
            + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_FULLNAME + " TEXT, "
            + COLUMN_PHONE + " TEXT, "
            + COLUMN_EMAIL + " TEXT, "
            + COLUMN_USERNAME + " TEXT UNIQUE, "
            + COLUMN_PASSWORD + " TEXT, "
            + COLUMN_AVAILABLE_BALANCE + " REAL DEFAULT 0.0, "
            + COLUMN_TOTAL_BUY + " INTEGER DEFAULT 0 );";

    // Create Companies Table
    private static final String CREATE_TABLE_COMPANIES = "CREATE TABLE " + TABLE_COMPANIES + " ("
            + COLUMN_COMPANY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_COMPANY_NAME + " TEXT UNIQUE, "
            + COLUMN_SHARES_QTY + " INTEGER NOT NULL, "
            + COLUMN_SHARE_PRICE + " REAL NOT NULL );";

    // Create Stocks Table
    private static final String CREATE_TABLE_STOCKS = "CREATE TABLE " + TABLE_STOCKS + " ("
            + COLUMN_STOCK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_COMPANY_ID + " INTEGER, "
            + COLUMN_STOCK_NAME + " TEXT UNIQUE, "
            + COLUMN_STOCK_SHARES_QTY + " INTEGER NOT NULL, "
            + COLUMN_STOCK_PRICE + " REAL NOT NULL, "
            + "ltp REAL DEFAULT 0.0, "  // Add this line
            + COLUMN_PENDING + " INTEGER DEFAULT 0, "
            + "FOREIGN KEY (" + COLUMN_COMPANY_ID + ") REFERENCES " + TABLE_COMPANIES + "(" + COLUMN_COMPANY_ID + ") ON DELETE CASCADE );";

    // Create User Stocks Table (Active Orders)
    private static final String CREATE_TABLE_USER_STOCKS = "CREATE TABLE " + TABLE_USER_STOCKS + " ("
            + COLUMN_USER_STOCK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_USER_ID_FK + " INTEGER, "
            + COLUMN_STOCK_ID_FK + " INTEGER, "
            + COLUMN_STOCK_PRICE + " REAL NOT NULL, "
            + COLUMN_STATUS + " TEXT CHECK(" + COLUMN_STATUS + " IN ('Pending', 'Completed')), "
            + "FOREIGN KEY (" + COLUMN_USER_ID_FK + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ") ON DELETE CASCADE, "
            + "FOREIGN KEY (" + COLUMN_STOCK_ID_FK + ") REFERENCES " + TABLE_STOCKS + "(" + COLUMN_STOCK_ID + ") ON DELETE CASCADE );";

    // Create Order History Table
    // Modify Order History Table creation query
    private static final String CREATE_TABLE_ORDER_HISTORY = "CREATE TABLE " + TABLE_ORDER_HISTORY + " ("
            + COLUMN_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_ORDER_STOCK_ID + " INTEGER, "
            + COLUMN_ORDER_USER_ID + " INTEGER, "
            + COLUMN_ORDER_STOCK_NAME + " TEXT NOT NULL, "
            + COLUMN_ORDER_QTY + " INTEGER NOT NULL, "
            + COLUMN_ORDER_PRICE + " REAL NOT NULL, "
            + COLUMN_ORDER_STATUS + " TEXT CHECK(" + COLUMN_ORDER_STATUS + " IN ('Accepted', 'Rejected')), "
            + "order_mode TEXT, "  // New Column
            + "order_type TEXT, "  // New Column
            + "FOREIGN KEY (" + COLUMN_ORDER_STOCK_ID + ") REFERENCES " + TABLE_STOCKS + "(" + COLUMN_STOCK_ID + ") ON DELETE CASCADE, "
            + "FOREIGN KEY (" + COLUMN_ORDER_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ") ON DELETE CASCADE );";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_COMPANIES);
        db.execSQL(CREATE_TABLE_STOCKS);
        db.execSQL(CREATE_TABLE_USER_STOCKS);
        db.execSQL(CREATE_TABLE_ORDER_HISTORY);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMPANIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STOCKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_STOCKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER_HISTORY);
        onCreate(db);
    }


    // Method to fetch the available balance of a user
    public double getAvailableBalance(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        double balance = 0.0;

        Cursor cursor = db.rawQuery("SELECT " + COLUMN_AVAILABLE_BALANCE + " FROM " + TABLE_USERS + " WHERE " + COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            balance = cursor.getDouble(0);
        }
        cursor.close();
        db.close();

        return balance;
    }

    public boolean updateBalance(int userId, double amount) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT balance FROM users WHERE id = ?", new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            double currentBalance = cursor.getDouble(0);
            double newBalance = currentBalance + amount;

            ContentValues values = new ContentValues();
            values.put("balance", newBalance);

            int rowsUpdated = db.update("users", values, "id=?", new String[]{String.valueOf(userId)});
            cursor.close();
            return rowsUpdated > 0;
        }
        cursor.close();
        return false;
    }


}
