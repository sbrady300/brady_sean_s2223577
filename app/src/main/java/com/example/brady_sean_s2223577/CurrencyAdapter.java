package com.example.brady_sean_s2223577;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;

public class CurrencyAdapter extends BaseAdapter implements Filterable {

    private Context context;
    private ArrayList<CurrencyItem> originalList;
    private ArrayList<CurrencyItem> filteredList;

    public CurrencyAdapter(Context context, ArrayList<CurrencyItem> list) {
        this.context = context;
        this.originalList = list;
        this.filteredList = new ArrayList<>(list);
    }

    @Override
    public int getCount() {
        return filteredList.size();
    }

    @Override
    public Object getItem(int position) {
        return filteredList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        View row = convertView;

        if (row == null) {
            row = LayoutInflater.from(context).inflate(R.layout.currency_list_row, parent, false);
        }

        // get views
        TextView codeText = row.findViewById(R.id.codeText);
        TextView nameText = row.findViewById(R.id.nameText);
        TextView rateText = row.findViewById(R.id.rateText);
        View strengthDot = row.findViewById(R.id.strengthDot);
        ImageView flagImage = row.findViewById(R.id.flagImage);


        // get item
        CurrencyItem item = filteredList.get(position);

        // set text
        codeText.setText(item.getCurrencyCode());
        nameText.setText(item.getCurrencyName());
        rateText.setText("1 GBP = " + item.getRateToGBP());

        // dot colour
        float rate = item.getRateToGBP();
        int colour;

        if (rate < 1.0f) {
            colour = 0xFF2D9B2B;  // GREEN
        } else if (rate < 5.0f) {
            colour = 0xFFFFD700;  // YELLOW
        } else if (rate < 10.0f) {
            colour = 0xFFFFA500;  // ORANGE
        } else {
            colour = 0xFFD40000;  // RED
        }

        strengthDot.setBackgroundColor(colour);

        // load flag
        String codeLower = item.getCurrencyCode().toLowerCase();
        int flagId = context.getResources().getIdentifier(
                codeLower,   // ex: flag_usd
                "drawable",
                context.getPackageName()
        );

        if (flagId != 0) {
            flagImage.setVisibility(View.VISIBLE);
            flagImage.setImageResource(flagId);
        } else {
            flagImage.setVisibility(View.GONE);  // SAFE: no crash
        }

        Log.d("FLAGCHECK", "Looking for: " + codeLower + " id=" + flagId);

        return row;
    }


    // filtering
    @Override
    public Filter getFilter() {
        return new Filter() {

            @Override
            protected FilterResults performFiltering(CharSequence constraint) {

                FilterResults results = new FilterResults();

                if (constraint == null || constraint.length() == 0) {
                    ArrayList<CurrencyItem> list = new ArrayList<>(originalList);
                    results.values = list;
                    results.count = list.size();
                } else {
                    String query = constraint.toString().toLowerCase();
                    ArrayList<CurrencyItem> filtered = new ArrayList<>();

                    for (CurrencyItem item : originalList) {
                        String code = item.getCurrencyCode().toLowerCase();
                        String name = item.getCurrencyName().toLowerCase();

                        if (code.contains(query) || name.contains(query)) {
                            filtered.add(item);
                        }
                    }

                    results.values = filtered;
                    results.count = filtered.size();
                }

                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                filteredList = (ArrayList<CurrencyItem>) results.values;
                notifyDataSetChanged();
            }
        };
    }
}
