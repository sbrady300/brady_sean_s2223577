package com.example.brady_sean_s2223577;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ConverterActivity extends AppCompatActivity {

    private TextView header;
    private TextView rateInfo;
    private EditText inputAmount;
    private TextView resultView;
    private Button btnConvert;
    private Button btnFlip;

    private boolean gbpToFx = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_converter);

        // back button toolbar
        Toolbar toolbar = findViewById(R.id.toolbarConverter);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Converter");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        CurrencyItem item = ConverterHolder.item;

        header = findViewById(R.id.headerText);
        rateInfo = findViewById(R.id.rateInfo);
        inputAmount = findViewById(R.id.inputAmount);
        resultView = findViewById(R.id.resultView);
        btnConvert = findViewById(R.id.btnConvert);
        btnFlip = findViewById(R.id.btnFlip);

        header.setText(item.getCurrencyName() + " (" + item.getCurrencyCode() + ")");
        rateInfo.setText("1 GBP = " + item.getRateToGBP());

        updateButtonText(item);

        btnConvert.setOnClickListener(v -> convert(item));

        btnFlip.setOnClickListener(v -> {
            gbpToFx = !gbpToFx;
            updateButtonText(item);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void updateButtonText(CurrencyItem item) {
        if (gbpToFx) {
            btnConvert.setText("GBP → " + item.getCurrencyCode());
        } else {
            btnConvert.setText(item.getCurrencyCode() + " → GBP");
        }
    }

    private void convert(CurrencyItem item) {
        String input = inputAmount.getText().toString().trim();

        if (TextUtils.isEmpty(input)) {
            resultView.setText("Enter an amount");
            return;
        }

        float amount;
        try {
            amount = Float.parseFloat(input);
        } catch (Exception e) {
            resultView.setText("Invalid number");
            return;
        }

        float rate = item.getRateToGBP();
        float result;

        if (gbpToFx) {
            result = amount * rate;
        } else {
            result = amount / rate;
        }

        resultView.setText(String.format("%.2f", result));
    }
}
