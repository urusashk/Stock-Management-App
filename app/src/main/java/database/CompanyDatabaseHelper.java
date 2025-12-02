package database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class CompanyDatabaseHelper {
    private final DatabaseHelper dbHelper;

    public CompanyDatabaseHelper(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Add a new company
    public long addCompany(Company company) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_COMPANY_NAME, company.getCompanyName());
        values.put(DatabaseHelper.COLUMN_SHARES_QTY, company.getSharesQty());
        values.put(DatabaseHelper.COLUMN_SHARE_PRICE, company.getSharePrice());

        long result = -1;
        try {
            result = db.insert(DatabaseHelper.TABLE_COMPANIES, null, values);
            if (result == -1) {
                System.out.println("Failed to insert company: " + company.getCompanyName());
            } else {
                System.out.println("Company added successfully: " + company.getCompanyName());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            db.close();
        }
        return result;
    }

    // Get all companies
    public List<Company> getAllCompanies() {
        List<Company> companies = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_COMPANIES, null);

        if (cursor.moveToFirst()) {
            do {
                Company company = new Company();
                company.setCompanyId(cursor.getInt(0));
                company.setCompanyName(cursor.getString(1));
                company.setSharesQty(cursor.getInt(2));
                company.setSharePrice(cursor.getDouble(3));
                companies.add(company);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return companies;
    }

    // Update a company
    public int updateCompany(Company company) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_COMPANY_NAME, company.getCompanyName());
        values.put(DatabaseHelper.COLUMN_SHARES_QTY, company.getSharesQty());
        values.put(DatabaseHelper.COLUMN_SHARE_PRICE, company.getSharePrice());

        int rowsAffected = db.update(DatabaseHelper.TABLE_COMPANIES, values,
                DatabaseHelper.COLUMN_COMPANY_ID + " = ?",
                new String[]{String.valueOf(company.getCompanyId())});
        db.close();
        return rowsAffected;
    }

    // Delete a company
    public void deleteCompany(int companyId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_COMPANIES,
                DatabaseHelper.COLUMN_COMPANY_ID + " = ?",
                new String[]{String.valueOf(companyId)});
        db.close();
    }

    // Get company by ID
    public Company getCompanyById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_COMPANIES,
                new String[]{DatabaseHelper.COLUMN_COMPANY_ID,
                        DatabaseHelper.COLUMN_COMPANY_NAME,
                        DatabaseHelper.COLUMN_SHARES_QTY,
                        DatabaseHelper.COLUMN_SHARE_PRICE},
                DatabaseHelper.COLUMN_COMPANY_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Company company = new Company(
                    cursor.getString(1),
                    cursor.getInt(2),
                    cursor.getDouble(3));
            company.setCompanyId(cursor.getInt(0));
            cursor.close();
            db.close();
            return company;
        }
        db.close();
        return null;
    }

    // Update shares
    public boolean updateShares(int companyId, int quantityChange) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        db.beginTransaction();
        try {
            Cursor cursor = db.rawQuery("SELECT " + DatabaseHelper.COLUMN_SHARES_QTY + " FROM " + DatabaseHelper.TABLE_COMPANIES +
                            " WHERE " + DatabaseHelper.COLUMN_COMPANY_ID + " = ?",
                    new String[]{String.valueOf(companyId)});

            if (cursor.moveToFirst()) {
                int currentQty = cursor.getInt(0);
                int newQty = currentQty + quantityChange;

                if (newQty < 0) {
                    return false; // Prevent negative shares
                }

                values.put(DatabaseHelper.COLUMN_SHARES_QTY, newQty);
                int rows = db.update(DatabaseHelper.TABLE_COMPANIES, values,
                        DatabaseHelper.COLUMN_COMPANY_ID + " = ?",
                        new String[]{String.valueOf(companyId)});
                db.setTransactionSuccessful();
                return rows > 0;
            }
            return false;
        } finally {
            db.endTransaction();
            db.close();
        }
    }


    // Search companies by name
    public List<Company> searchCompaniesByName(String query) {
        List<Company> companies = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String selection = DatabaseHelper.COLUMN_COMPANY_NAME + " LIKE ? COLLATE NOCASE";
        String[] selectionArgs = new String[]{"%" + query + "%"};

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_COMPANIES,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        if (cursor.moveToFirst()) {
            do {
                Company company = new Company();
                company.setCompanyId(cursor.getInt(0));
                company.setCompanyName(cursor.getString(1));
                company.setSharesQty(cursor.getInt(2));
                company.setSharePrice(cursor.getDouble(3));
                companies.add(company);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return companies;
    }
}