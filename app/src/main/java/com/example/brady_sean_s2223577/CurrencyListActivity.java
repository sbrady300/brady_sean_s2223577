package com.example.brady_sean_s2223577;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.EditText;
import android.text.TextWatcher;
import android.text.Editable;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;

public class CurrencyListActivity extends AppCompatActivity {

    private ListView listView;
    private EditText searchBar;
    private CurrencyAdapter adapter;
    private ArrayList<CurrencyItem> list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_currency_list);

        // back button
        Toolbar toolbar = findViewById(R.id.toolbarList);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("All Currencies");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        listView = findViewById(R.id.currencyListView);
        searchBar = findViewById(R.id.searchBar);

        list = CurrencyHolder.list;

        if (list == null || list.isEmpty()) {
            Toast.makeText(this, "Currency data not loaded yet.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        adapter = new CurrencyAdapter(this, list);
        listView.setAdapter(adapter);

        searchBar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                adapter.getFilter().filter(s);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            CurrencyItem clicked = (CurrencyItem) adapter.getItem(position);
            ConverterHolder.item = clicked;
            startActivity(new Intent(CurrencyListActivity.this, ConverterActivity.class));
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
