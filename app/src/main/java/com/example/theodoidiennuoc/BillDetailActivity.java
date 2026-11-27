package com.example.theodoidiennuoc;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.theodoidiennuoc.database.DatabaseHelper;
import com.example.theodoidiennuoc.model.UtilityBill;
import com.example.theodoidiennuoc.util.CurrencyUtils;

public class BillDetailActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private int billId;
    // Khang: Nhan BILL_ID tu Intent, gan su kien nut quay lai va doi trang thai
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        db = new DatabaseHelper(this);
        billId = getIntent().getIntExtra("BILL_ID", -1);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnTogglePaymentStatus).setOnClickListener(v -> togglePaymentStatus());
        showBillDetails();
    }
    // Khang: Lay hoa don theo BILL_ID va hien thi bien lai chi tiet
    private void showBillDetails() {
        UtilityBill bill = db.getBillById(billId);

        if (bill == null) {
            Toast.makeText(this, "Không tìm thấy dữ liệu kỳ ghi", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvPeriod = findViewById(R.id.tvDetailPeriodRoom);
        TextView tvTotal = findViewById(R.id.tvDetailTotalAmount);
        TextView tvStatus = findViewById(R.id.tvDetailStatus);
        TextView tvElecIndex = findViewById(R.id.tvReceiptElecIndex);
        TextView tvElecPrice = findViewById(R.id.tvReceiptElecUnitLabel);
        TextView tvElecAmount = findViewById(R.id.tvReceiptElecAmount);
        TextView tvWaterIndex = findViewById(R.id.tvReceiptWaterIndex);
        TextView tvWaterPrice = findViewById(R.id.tvReceiptWaterUnitLabel);
        TextView tvWaterAmount = findViewById(R.id.tvReceiptWaterAmount);
        TextView tvGrandTotal = findViewById(R.id.tvReceiptGrandTotal);
        Button btnToggleStatus = findViewById(R.id.btnTogglePaymentStatus);

        tvPeriod.setText("Kỳ ghi: Tháng " + bill.getPeriodMonth() + " - Phòng " + bill.getRoomCode());
        tvTotal.setText(CurrencyUtils.formatVnd(bill.getTotalAmount()));
        tvStatus.setText(bill.getStatus());
        if (bill.isPaid()) {
            btnToggleStatus.setText("Chuyển thành chưa thanh toán");
        } else {
            btnToggleStatus.setText("Đánh dấu đã thanh toán");
        }

        tvElecIndex.setText("Chỉ số cũ - mới: " + bill.getElecOld() + " - " + bill.getElecNew()
                + " (" + bill.getElecUsage() + " kWh)");
        tvElecPrice.setText("Đơn giá điện: " + CurrencyUtils.formatNumber(bill.getElecPrice()) + " đ/kWh");
        tvElecAmount.setText("Tiền điện: " + CurrencyUtils.formatVnd(bill.getElecAmount()));

        tvWaterIndex.setText("Chỉ số cũ - mới: " + bill.getWaterOld() + " - " + bill.getWaterNew()
                + " (" + bill.getWaterUsage() + " m³)");
        tvWaterPrice.setText("Đơn giá nước: " + CurrencyUtils.formatNumber(bill.getWaterPrice()) + " đ/m³");
        tvWaterAmount.setText("Tiền nước: " + CurrencyUtils.formatVnd(bill.getWaterAmount()));
        tvGrandTotal.setText("Tổng cộng: " + CurrencyUtils.formatVnd(bill.getTotalAmount()));
    }
    // Khang: Doi trang thai thanh toan trong SQLite va phat Broadcast ve Trang chu
    private void togglePaymentStatus() {
        UtilityBill bill = db.getBillById(billId);

        if (bill == null) {
            Toast.makeText(this, "Không tìm thấy hóa đơn", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String newStatus;
        if (bill.isPaid()) {
            newStatus = "Chưa thanh toán";
        } else {
            newStatus = "Đã thanh toán";
        }

        int updatedRows = db.updateBillStatus(billId, newStatus);
        if (updatedRows > 0) {
            Intent intent = new Intent(HomeActivity.ACTION_BILL_UPDATED);
            intent.setPackage(getPackageName());
            intent.putExtra("BILL_ID", billId);
            sendBroadcast(intent);

            Toast.makeText(this, "Đã cập nhật trạng thái hóa đơn", Toast.LENGTH_SHORT).show();
            showBillDetails();
        }
    }

}
