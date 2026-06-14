package com.example.individualassignment;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class UpdateBillActivity extends AppCompatActivity {

    protected Cursor cursor;

    DataHelper dbHelper;
    Button btnUpdate;
    Button btnBack;
    TextView textViewId;
    EditText editTextMonth;
    EditText editTextUnits;
    EditText editTextRebate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_bill);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DataHelper(this);

        textViewId    = (TextView) findViewById(R.id.textViewId);
        editTextMonth = (EditText) findViewById(R.id.editTextMonth);
        editTextUnits = (EditText) findViewById(R.id.editTextUnits);
        editTextRebate = (EditText) findViewById(R.id.editTextRebate);
        btnUpdate = (Button) findViewById(R.id.btnUpdate);
        btnBack   = (Button) findViewById(R.id.btnBack);

        // Retrieve data from database based on selected record id
        int recordId = getIntent().getIntExtra("record_id", -1);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        cursor = db.rawQuery("SELECT * FROM bills WHERE id = '" + recordId + "'", null);
        cursor.moveToFirst();
        if (cursor.getCount() > 0) {
            cursor.moveToPosition(0);
            textViewId.setText(cursor.getString(0));
            editTextMonth.setText(cursor.getString(1));
            editTextUnits.setText(cursor.getString(2));
            editTextRebate.setText(cursor.getString(3));
        }

        // Update Button Logic
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                // Recalculate with new values
                double units = Double.parseDouble(editTextUnits.getText().toString());
                double rebate = Double.parseDouble(editTextRebate.getText().toString());

                double total = 0;
                if (units <= 200) {
                    total = units * 0.218;
                } else if (units <= 300) {
                    total = 200 * 0.218;
                    total += (units - 200) * 0.334;
                } else if (units <= 600) {
                    total = 200 * 0.218;
                    total += 100 * 0.334;
                    total += (units - 300) * 0.516;
                } else {
                    total = 200 * 0.218;
                    total += 100 * 0.334;
                    total += 300 * 0.516;
                    total += (units - 600) * 0.546;
                }
                double finalCost = total - (total * rebate / 100.0);

                SQLiteDatabase db = dbHelper.getWritableDatabase();
                // Get current date and time
                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault());
                String datetime = sdf.format(new Date());

                db.execSQL("UPDATE bills SET " +
                        "month='" + editTextMonth.getText().toString() + "', " +
                        "units='" + units + "', " +
                        "rebate='" + rebate + "', " +
                        "totalcharges='" + total + "', " +
                        "finalcost='" + finalCost + "', " +
                        "datetime='" + datetime + "' " +
                        "WHERE id='" + textViewId.getText().toString() + "'");

                Toast.makeText(getApplicationContext(), "Data Successfully Updated", Toast.LENGTH_SHORT).show();
                MainActivity.ma.RefreshHistory();
                finish();
            }
        });

        // Back Button Logic
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                finish();
            }
        });
    }
}
