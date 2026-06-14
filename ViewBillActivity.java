package com.example.individualassignment;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ViewBillActivity extends AppCompatActivity {

    protected Cursor cursor;

    DataHelper dbHelper;

    TextView textViewDatetime;
    TextView textViewMonth;
    TextView textViewUnits;
    TextView textViewRebate;
    TextView textViewTotal;
    TextView textViewFinal;
    Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_bill);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DataHelper(this);

        textViewDatetime = (TextView) findViewById(R.id.textViewDatetime);
        textViewMonth = (TextView) findViewById(R.id.textViewMonth);
        textViewUnits = (TextView) findViewById(R.id.textViewUnits);
        textViewRebate = (TextView) findViewById(R.id.textViewRebate);
        textViewTotal = (TextView) findViewById(R.id.textViewTotal);
        textViewFinal = (TextView) findViewById(R.id.textViewFinal);
        btnBack = (Button) findViewById(R.id.btnBack);

        // Retrieve data from database
        int recordId = getIntent().getIntExtra("record_id", -1);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM bills WHERE id = '" + recordId + "'", null);
        if (cursor.moveToFirst()) {
            textViewMonth.setText(cursor.getString(1));
            textViewUnits.setText(cursor.getString(2) + " kWh");
            textViewRebate.setText(cursor.getString(3) + "%");
            textViewTotal.setText("RM " + String.format("%.2f", cursor.getDouble(4)));
            textViewFinal.setText("RM " + String.format("%.2f", cursor.getDouble(5)));
            textViewDatetime.setText(cursor.getString(6));
        }
        cursor.close();

        // Back button action
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}
