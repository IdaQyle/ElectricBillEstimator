package com.example.individualassignment;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DataHelper extends SQLiteOpenHelper {

    // Database Name
    private static final String DATABASE_NAME = "billestimator.db";

    // Database Version
    private static final int DATABASE_VERSION = 1;

    // Create Constructor for DataHelper
    public DataHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    // Create Table
    public void onCreate(SQLiteDatabase db) {
        String sql = "create table bills(id integer primary key autoincrement, month text null, units real null, rebate real null, totalcharges real null, finalcost real null, datetime text null);";        Log.d("Data", "onCreate: " + sql);
        db.execSQL(sql);
    }

    // create method to upgrade database version if database exist
    @Override
    public void onUpgrade(SQLiteDatabase arg0, int arg1, int arg2) {
    }
}
