//Hoàng Anh - Chức năng: Các chức năng cơ bản trên giao diện Home 
package com.example.theodoidiennuoc;

import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.theodoidiennuoc.adapter.BillCardAdapter;
import com.example.theodoidiennuoc.database.DatabaseHelper;
import com.example.theodoidiennuoc.model.BillDisplayItem;
import com.example.theodoidiennuoc.model.RoomAccount;
import com.example.theodoidiennuoc.model.UtilityBill;
import com.example.theodoidiennuoc.util.CurrencyUtils;
import com.example.theodoidiennuoc.util.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    public static final String ACTION_BILL_UPDATED =
            "com.example.theodoidiennuoc.ACTION_BILL_UPDATED";

    private static final int SHOW_ALL = 0;
    private static final int SHOW_ELECTRIC = 1;
    private static final int SHOW_WATER = 2;

    private DatabaseHelper db;
    private SessionManager session;
    private RoomAccount room;
    private String roomCode;

    private TextView tvHomeRoomTitle;
    private TextView tvOverviewPeriod;
    private TextView tvOverviewTotalAmount;
    private TextView tabAll;
    private TextView tabElectric;
    private TextView tabWater;
    private Spinner spinnerPeriod;
    private ListView listViewBills;
    private TextView tvEmptyBills;

    private ArrayList<BillDisplayItem> displayBills;
    private BillCardAdapter billAdapter;
    private ArrayList<String> periodList;
    private ArrayAdapter<String> periodAdapter;

    private int currentMode = SHOW_ALL;
    private String selectedPeriod = "Tất cả các kỳ";
    private boolean billReceiverRegistered = false;

    // Khang: Nhan Broadcast khi hoa don thay doi de tu dong tai lai Trang chu
    private final BroadcastReceiver billUpdatedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (ACTION_BILL_UPDATED.equals(intent.getAction())) {
                refreshData();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        roomCode = getIntent().getStringExtra("MA_PHONG");
        if (roomCode == null) {
            roomCode = session.getRoomCode();
        }

        room = db.getRoomByCode(roomCode);
        if (room == null) {
            session.logout();
            Toast.makeText(this, "Không tìm thấy thông tin phòng", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        connectViews();
        setupLists();
        setupEvents();
        refreshData();
        registerBillUpdatedReceiver();
    }
    // Khang: Dang ky va huy dang ky BroadcastReceiver theo vong doi Activity
    private void registerBillUpdatedReceiver() {
        IntentFilter filter = new IntentFilter(ACTION_BILL_UPDATED);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(billUpdatedReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(billUpdatedReceiver, filter);
        }

        billReceiverRegistered = true;
    }

    @Override
    protected void onDestroy() {
        if (billReceiverRegistered) {
            unregisterReceiver(billUpdatedReceiver);
            billReceiverRegistered = false;
        }
        super.onDestroy();
    }

    private void connectViews() {
        tvHomeRoomTitle = findViewById(R.id.tvHomeRoomTitle);
        tvOverviewPeriod = findViewById(R.id.tvOverviewPeriod);
        tvOverviewTotalAmount = findViewById(R.id.tvOverviewTotalAmount);
        tabAll = findViewById(R.id.tabAll);
        tabElectric = findViewById(R.id.tabElectric);
        tabWater = findViewById(R.id.tabWater);
        spinnerPeriod = findViewById(R.id.spinnerPeriod);
        listViewBills = findViewById(R.id.listViewBills);
        tvEmptyBills = findViewById(R.id.tvEmptyBills);

        tvHomeRoomTitle.setText("Phòng " + room.getRoomCode());
    }

    private void setupLists() {
        displayBills = new ArrayList<>();
        billAdapter = new BillCardAdapter(this, displayBills);
        listViewBills.setAdapter(billAdapter);

        periodList = new ArrayList<>();
        periodAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, periodList);
        periodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPeriod.setAdapter(periodAdapter);
    }

    private void setupEvents() {
        findViewById(R.id.cardOverview).setOnClickListener(v -> showReadingDialog(null));
        findViewById(R.id.btnInputReading).setOnClickListener(v -> showReadingDialog(null));

        findViewById(R.id.navProfile).setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            intent.putExtra(ProfileActivity.EXTRA_ROOM_CODE, roomCode);
            startActivity(intent);
        });

        tabAll.setOnClickListener(v -> changeTab(SHOW_ALL));
        tabElectric.setOnClickListener(v -> changeTab(SHOW_ELECTRIC));
        tabWater.setOnClickListener(v -> changeTab(SHOW_WATER));

        spinnerPeriod.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < periodList.size()) {
                    selectedPeriod = periodList.get(position);
                    loadBills();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
// Khang : Bam vao the hoa don -> truyen BILL_ID qua Intent mo man hinh Chi tiet
        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            BillDisplayItem item = displayBills.get(position);
            Intent intent = new Intent(HomeActivity.this, BillDetailActivity.class);
            intent.putExtra("BILL_ID", item.getBill().getId());
            intent.putExtra("MA_PHONG", roomCode);
            startActivity(intent);
        });

        listViewBills.setOnItemLongClickListener((parent, view, position, id) -> {
            showBillOptions(displayBills.get(position).getBill());
            return true;
        });
    }

    private void changeTab(int mode) {
        currentMode = mode;
        setTabStyle(tabAll, mode == SHOW_ALL);
        setTabStyle(tabElectric, mode == SHOW_ELECTRIC);
        setTabStyle(tabWater, mode == SHOW_WATER);
        loadBills();
    }

    private void setTabStyle(TextView tab, boolean selected) {
        if (selected) {
            tab.setBackgroundResource(R.drawable.bg_segment_active);
            tab.setTypeface(null, Typeface.BOLD);
            tab.setTextColor(0xFF212121);
        } else {
            tab.setBackgroundResource(R.drawable.bg_segment_inactive);
            tab.setTypeface(null, Typeface.NORMAL);
            tab.setTextColor(0xFF424242);
        }
    }
    // Khang Lam moi du lieu Trang chu (Tong quan, Spinner ky, danh sach the)
    private void refreshData() {
        updateOverview();
        loadPeriods();
        loadBills();
    }

    private void updateOverview() {
        UtilityBill latestBill = db.getLatestBill(roomCode);

        if (latestBill == null) {
            tvOverviewPeriod.setText("Chưa có dữ liệu ghi chỉ số");
            tvOverviewTotalAmount.setText("Chạm để nhập chỉ số điện, nước mới");
            return;
        }

        tvOverviewPeriod.setText("Kỳ gần nhất: " + latestBill.getPeriodMonth());
        tvOverviewTotalAmount.setText(
                "Điện: " + latestBill.getElecUsage() + " kWh | Nước: " + latestBill.getWaterUsage() +
                        " m³ - " + CurrencyUtils.formatVnd(latestBill.getTotalAmount())
        );
    }

    private void loadPeriods() {
        ArrayList<String> periods = db.getPeriods(roomCode);
        periodList.clear();
        periodList.addAll(periods);
        periodAdapter.notifyDataSetChanged();

        int position = periodList.indexOf(selectedPeriod);
        if (position < 0) {
            selectedPeriod = "Tất cả các kỳ";
            position = 0;
        }
        spinnerPeriod.setSelection(position);
    }

    //Khang: Lay hoa don tu SQLite, loc theo Tab & ky roi cap nhat len ListView
    private void loadBills() {
        if (displayBills == null) {
            return;
        }

        ArrayList<UtilityBill> bills = db.getBills(roomCode, selectedPeriod);
        displayBills.clear();

        for (UtilityBill bill : bills) {
            if (currentMode == SHOW_ALL || currentMode == SHOW_ELECTRIC) {
                displayBills.add(new BillDisplayItem(bill, BillDisplayItem.TYPE_ELECTRIC));
            }
            if (currentMode == SHOW_ALL || currentMode == SHOW_WATER) {
                displayBills.add(new BillDisplayItem(bill, BillDisplayItem.TYPE_WATER));
            }
        }

        billAdapter.notifyDataSetChanged();

        if (displayBills.isEmpty()) {
            listViewBills.setVisibility(View.GONE);
            tvEmptyBills.setVisibility(View.VISIBLE);
        } else {
            listViewBills.setVisibility(View.VISIBLE);
            tvEmptyBills.setVisibility(View.GONE);
        }
    }

    private void showBillOptions(UtilityBill bill) {
        String[] options = {"Xem chi tiết", "Sửa chỉ số", "Xóa kỳ ghi này"};

        new AlertDialog.Builder(this)
                .setTitle("Kỳ " + bill.getPeriodMonth())
                .setItems(options, (dialog, selected) -> {
                    if (selected == 0) {
                        openBillDetail(bill);
                    } else if (selected == 1) {
                        showReadingDialog(bill);
                    } else {
                        confirmDelete(bill);
                    }
                })
                .show();
    }

    private void openBillDetail(UtilityBill bill) {
        Intent intent = new Intent(this, BillDetailActivity.class);
        intent.putExtra("BILL_ID", bill.getId());
        intent.putExtra("MA_PHONG", roomCode);
        startActivity(intent);
    }

    private void confirmDelete(UtilityBill bill) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa kỳ ghi")
                .setMessage("Em có chắc muốn xóa dữ liệu kỳ " + bill.getPeriodMonth() + " không?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {
                    db.deleteBill(bill.getId());
                    refreshData();
                    Toast.makeText(this, "Đã xóa dữ liệu", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void showReadingDialog(UtilityBill editingBill) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_calculate_bill, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();

        TextView title = view.findViewById(R.id.tvDialogCalcTitle);
        EditText edtPeriod = view.findViewById(R.id.edtCalcPeriod);
        EditText edtElecOld = view.findViewById(R.id.edtElecOld);
        EditText edtElecNew = view.findViewById(R.id.edtElecNew);
        EditText edtElecPrice = view.findViewById(R.id.edtElecPrice);
        EditText edtWaterOld = view.findViewById(R.id.edtWaterOld);
        EditText edtWaterNew = view.findViewById(R.id.edtWaterNew);
        EditText edtWaterPrice = view.findViewById(R.id.edtWaterPrice);
        CheckBox cbPaid = view.findViewById(R.id.cbIsPaid);
        TextView tvPreview = view.findViewById(R.id.tvCalcPreview);
        Button btnCancel = view.findViewById(R.id.btnCalcCancel);
        Button btnPreview = view.findViewById(R.id.btnCalcPreviewNow);
        Button btnSave = view.findViewById(R.id.btnCalcSave);

        if (editingBill != null) {
            title.setText("Sửa chỉ số kỳ " + editingBill.getPeriodMonth());
            edtPeriod.setText(editingBill.getPeriodMonth());
            edtElecOld.setText(String.valueOf(editingBill.getElecOld()));
            edtElecNew.setText(String.valueOf(editingBill.getElecNew()));
            edtElecPrice.setText(String.valueOf(editingBill.getElecPrice()));
            edtWaterOld.setText(String.valueOf(editingBill.getWaterOld()));
            edtWaterNew.setText(String.valueOf(editingBill.getWaterNew()));
            edtWaterPrice.setText(String.valueOf(editingBill.getWaterPrice()));
            cbPaid.setChecked(editingBill.isPaid());
        } else {
            edtPeriod.setText(new SimpleDateFormat("MM/yyyy", Locale.getDefault()).format(new Date()));
            UtilityBill latestBill = db.getLatestBill(roomCode);
            if (latestBill != null) {
                edtElecOld.setText(String.valueOf(latestBill.getElecNew()));
                edtWaterOld.setText(String.valueOf(latestBill.getWaterNew()));
            } else {
                edtElecOld.setText("0");
                edtWaterOld.setText("0");
            }
            edtElecPrice.setText(String.valueOf(room.getDefaultElecPrice()));
            edtWaterPrice.setText(String.valueOf(room.getDefaultWaterPrice()));
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnPreview.setOnClickListener(v -> calculateAndShow(
                edtPeriod, edtElecOld, edtElecNew, edtElecPrice,
                edtWaterOld, edtWaterNew, edtWaterPrice, cbPaid, tvPreview,
                false, editingBill, dialog));

        btnSave.setOnClickListener(v -> calculateAndShow(
                edtPeriod, edtElecOld, edtElecNew, edtElecPrice,
                edtWaterOld, edtWaterNew, edtWaterPrice, cbPaid, tvPreview,
                true, editingBill, dialog));

        dialog.show();
    }

    private void calculateAndShow(EditText edtPeriod, EditText edtElecOld, EditText edtElecNew,
                                  EditText edtElecPrice, EditText edtWaterOld, EditText edtWaterNew,
                                  EditText edtWaterPrice, CheckBox cbPaid, TextView tvPreview,
                                  boolean save, UtilityBill editingBill, AlertDialog dialog) {

        String period = edtPeriod.getText().toString().trim();
        String elecOldText = edtElecOld.getText().toString().trim();
        String elecNewText = edtElecNew.getText().toString().trim();
        String elecPriceText = edtElecPrice.getText().toString().trim();
        String waterOldText = edtWaterOld.getText().toString().trim();
        String waterNewText = edtWaterNew.getText().toString().trim();
        String waterPriceText = edtWaterPrice.getText().toString().trim();

        if (period.isEmpty() || elecOldText.isEmpty() || elecNewText.isEmpty() || elecPriceText.isEmpty()
                || waterOldText.isEmpty() || waterNewText.isEmpty() || waterPriceText.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!period.matches("(0[1-9]|1[0-2])/20\\d{2}")) {
            Toast.makeText(this, "Kỳ ghi phải có dạng MM/yyyy", Toast.LENGTH_SHORT).show();
            return;
        }

        int elecOld;
        int elecNew;
        int elecPrice;
        int waterOld;
        int waterNew;
        int waterPrice;

        try {
            elecOld = Integer.parseInt(elecOldText);
            elecNew = Integer.parseInt(elecNewText);
            elecPrice = Integer.parseInt(elecPriceText);
            waterOld = Integer.parseInt(waterOldText);
            waterNew = Integer.parseInt(waterNewText);
            waterPrice = Integer.parseInt(waterPriceText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Chỉ số và đơn giá phải là số", Toast.LENGTH_SHORT).show();
            return;
        }

        if (elecOld < 0 || elecNew < 0 || waterOld < 0 || waterNew < 0 || elecPrice <= 0 || waterPrice <= 0) {
            Toast.makeText(this, "Chỉ số không âm và đơn giá phải lớn hơn 0", Toast.LENGTH_SHORT).show();
            return;
        }

        if (elecNew < elecOld || waterNew < waterOld) {
            Toast.makeText(this, "Chỉ số mới không được nhỏ hơn chỉ số cũ", Toast.LENGTH_SHORT).show();
            return;
        }

        int elecUsage = elecNew - elecOld;
        int waterUsage = waterNew - waterOld;
        long elecCost = (long) elecUsage * elecPrice;
        long waterCost = (long) waterUsage * waterPrice;
        long totalCost = elecCost + waterCost;

        String result = "Điện: " + elecUsage + " kWh = " + CurrencyUtils.formatVnd(elecCost) + "\n" +
                "Nước: " + waterUsage + " m³ = " + CurrencyUtils.formatVnd(waterCost) + "\n" +
                "Tổng tiền: " + CurrencyUtils.formatVnd(totalCost);
        tvPreview.setText(result);

        if (save) {
            int billId = editingBill == null ? -1 : editingBill.getId();
            String status = cbPaid.isChecked() ? "Đã thanh toán" : "Chưa thanh toán";

            long savedId = db.saveBill(billId, roomCode, period,
                    elecOld, elecNew, elecPrice, waterOld, waterNew, waterPrice, status);

            if (savedId == -1) {
                Toast.makeText(this, "Kỳ này đã có dữ liệu. Hãy chọn sửa kỳ cũ.", Toast.LENGTH_LONG).show();
                return;
            }

            dialog.dismiss();
            selectedPeriod = "Tất cả các kỳ";
            currentMode = SHOW_ALL;
            setTabStyle(tabAll, true);
            setTabStyle(tabElectric, false);
            setTabStyle(tabWater, false);
            refreshData();
            Toast.makeText(this, "Đã lưu dữ liệu ghi chỉ số", Toast.LENGTH_SHORT).show();
        }
    }

}
