package com.example.individualassignment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    SeekBar seekRebate;
    EditText etUnits;
    TextView tvRebateValue;
    TextView tvTotalCharges;
    TextView tvFinalCost;
    Button btnCalculate;
    Button btnSave;
    Button btnViewHistory;
    Button btnAbout;

    // access Database
    protected Cursor cursor;

    // use polymorphism to access DataHelper
    DataHelper dbcenter;

    // to allow HistoryActivity to call RefreshList
    public static MainActivity ma;

    // store calculated values for saving
    double calculatedTotal = 0;
    double calculatedFinal = 0;

    String[] months = {"-- Select Month --", "January", "February", "March",
            "April", "May", "June", "July", "August",
            "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ma = this;
        dbcenter = new DataHelper(this);

        spinnerMonth  = (Spinner) findViewById(R.id.spinnerMonth);
        seekRebate    = (SeekBar) findViewById(R.id.seekRebate);
        etUnits = (EditText) findViewById(R.id.etUnits);
        tvRebateValue = (TextView) findViewById(R.id.tvRebateValue);
        tvTotalCharges = (TextView) findViewById(R.id.tvTotalCharges);
        tvFinalCost   = (TextView) findViewById(R.id.tvFinalCost);
        btnCalculate  = (Button) findViewById(R.id.btnCalculate);
        btnSave       = (Button) findViewById(R.id.btnSave);
        btnViewHistory = (Button) findViewById(R.id.btnViewHistory);
        btnAbout      = (Button) findViewById(R.id.btnAbout);

        // Setup month spinner
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, months) {
            @Override
            public android.view.View getView(int position, android.view.View convertView, android.view.ViewGroup parent) {
                android.view.View view = super.getView(position, convertView, parent);
                android.widget.TextView tv = (android.widget.TextView) view.findViewById(android.R.id.text1);
                tv.setTextColor(android.graphics.Color.WHITE);
                return view;
            }

            @Override
            public android.view.View getDropDownView(int position, android.view.View convertView, android.view.ViewGroup parent) {
                android.view.View view = super.getDropDownView(position, convertView, parent);
                android.widget.TextView tv = (android.widget.TextView) view.findViewById(android.R.id.text1);
                tv.setTextColor(android.graphics.Color.WHITE);
                tv.setBackgroundColor(android.graphics.Color.parseColor("#455e89"));
                return view;
            }
        };
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);


        // Rebate SeekBar: 0–5%
        seekRebate.setMax(5);
        tvRebateValue.setText("0%");
        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebateValue.setText(progress + "%");
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnViewHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), HistoryActivity.class);
                startActivity(intent);
            }
        });

        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), AboutActivity.class);
                startActivity(intent);
            }
        });
    }

    // Calculate button — onClick set in XML
    public void calculate(View view) {
        // Validate month
        if (spinnerMonth.getSelectedItemPosition() == 0) {
            Toast.makeText(getApplicationContext(), "Please select a month!", Toast.LENGTH_SHORT).show();
            return;
        }

        String unitsStr = etUnits.getText().toString();
        if (unitsStr.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please enter units!", Toast.LENGTH_SHORT).show();
            return;
        }
        double units = Double.parseDouble(unitsStr);
        if (units < 1 || units > 1000) {
            Toast.makeText(getApplicationContext(), "Units must be between 1 and 1000!", Toast.LENGTH_SHORT).show();
            return;
        }

        int rebate = seekRebate.getProgress();

        // Tiered block calculation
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

        calculatedTotal = total;
        calculatedFinal = finalCost;

        tvTotalCharges.setText(String.format("RM %.2f", total));
        tvFinalCost.setText(String.format("RM %.2f", finalCost));

        Toast.makeText(getApplicationContext(), "Calculation complete!", Toast.LENGTH_SHORT).show();
    }

    // Save button — onClick set in XML
    public void saveRecord(View view) {
        if (spinnerMonth.getSelectedItemPosition() == 0) {
            Toast.makeText(getApplicationContext(), "Please calculate first!", Toast.LENGTH_SHORT).show();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        double units = Double.parseDouble(etUnits.getText().toString());
        int rebate = seekRebate.getProgress();

        // Get current date and time
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault());
        String datetime = sdf.format(new Date());

        SQLiteDatabase db = dbcenter.getWritableDatabase();
        db.execSQL("INSERT INTO bills(month, units, rebate, totalcharges, finalcost, datetime) VALUES('" +
                month + "','" +
                units + "','" +
                rebate + "','" +
                calculatedTotal + "','" +
                calculatedFinal + "','" +
                datetime + "')");

        Toast.makeText(getApplicationContext(), "Data Successfully Saved", Toast.LENGTH_SHORT).show();
    }

    // Called from UpdateBillActivity after update
    public void RefreshHistory() {
        // HistoryActivity manages its own list; nothing needed here
    }
}