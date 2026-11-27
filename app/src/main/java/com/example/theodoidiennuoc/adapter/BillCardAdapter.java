package com.example.theodoidiennuoc.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.theodoidiennuoc.R;
import com.example.theodoidiennuoc.model.BillDisplayItem;
import com.example.theodoidiennuoc.model.UtilityBill;
import com.example.theodoidiennuoc.util.CurrencyUtils;

import java.util.List;

public class BillCardAdapter extends ArrayAdapter<BillDisplayItem> {

    public BillCardAdapter(Context context, List<BillDisplayItem> bills) {
        super(context, 0, bills);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;

        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(R.layout.item_bill_card, parent, false);
        }

        BillDisplayItem item = getItem(position);
        UtilityBill bill = item.getBill();

        FrameLayout iconBox = view.findViewById(R.id.layoutBillIcon);
        ImageView icon = view.findViewById(R.id.imgBillIcon);
        TextView title = view.findViewById(R.id.tvBillTitle);
        TextView amount = view.findViewById(R.id.tvBillAmount);

        if (item.isElectric()) {
            iconBox.setBackgroundResource(R.drawable.bg_icon_electric);
            icon.setImageResource(R.drawable.ic_electric);
            title.setText("Điện kỳ " + bill.getPeriodMonth() + " - " + bill.getElecUsage() + " kWh");
            amount.setText(CurrencyUtils.formatVnd(bill.getElecAmount()) + " (" + bill.getStatus() + ")");
        } else {
            iconBox.setBackgroundResource(R.drawable.bg_icon_water);
            icon.setImageResource(R.drawable.ic_water);
            title.setText("Nước kỳ " + bill.getPeriodMonth() + " - " + bill.getWaterUsage() + " m³");
            amount.setText(CurrencyUtils.formatVnd(bill.getWaterAmount()) + " (" + bill.getStatus() + ")");
        }

        return view;
    }
}
