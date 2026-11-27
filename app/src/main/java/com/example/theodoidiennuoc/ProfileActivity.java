package com.example.theodoidiennuoc;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.theodoidiennuoc.database.DatabaseHelper;
import com.example.theodoidiennuoc.model.RoomAccount;
import com.example.theodoidiennuoc.util.SessionManager;

public class ProfileActivity extends AppCompatActivity {

    public static final String EXTRA_ROOM_CODE = "MA_PHONG";

    private DatabaseHelper db;
    private SessionManager session;
    private String roomCode;

    private TextView tvProfileHeaderName;
    private TextView tvProfileFullName;
    private TextView tvProfileRoomCode;
    private TextView tvProfilePhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        roomCode = getIntent().getStringExtra(EXTRA_ROOM_CODE);
        if (roomCode == null || roomCode.isEmpty()) {
            roomCode = session.getRoomCode();
        }

        connectViews();
        if (!loadRoomInformation()) {
            return;
        }
        setupEvents();
    }

    private void connectViews() {
        tvProfileHeaderName = findViewById(R.id.tvProfileHeaderName);
        tvProfileFullName = findViewById(R.id.tvProfileFullName);
        tvProfileRoomCode = findViewById(R.id.tvProfileRoomCode);
        tvProfilePhone = findViewById(R.id.tvProfilePhone);
    }

    private boolean loadRoomInformation() {
        if (roomCode == null || roomCode.isEmpty()) {
            returnToLogin("Không tìm thấy thông tin đăng nhập");
            return false;
        }

        RoomAccount room = db.getRoomByCode(roomCode);
        if (room == null) {
            returnToLogin("Không tìm thấy thông tin phòng");
            return false;
        }

        tvProfileHeaderName.setText(room.getTenantName() + " - " + room.getRoomCode());
        tvProfileFullName.setText(room.getTenantName());
        tvProfileRoomCode.setText(room.getRoomCode());

        String phone = room.getPhone();
        if (phone == null || phone.trim().isEmpty()) {
            phone = "Chưa cập nhật";
        }
        tvProfilePhone.setText(phone);
        return true;
    }

    private void setupEvents() {
        TextView navHome = findViewById(R.id.navHome);
        TextView btnLogout = findViewById(R.id.btnLogout);

        navHome.setOnClickListener(v -> finish());
        btnLogout.setOnClickListener(v -> confirmLogout());
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Đăng xuất")
                .setMessage("Em có muốn đăng xuất khỏi tài khoản này không?")
                .setNegativeButton("Ở lại", null)
                .setPositiveButton("Đăng xuất", (dialog, which) -> {
                    session.logout();

                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .show();
    }

    private void returnToLogin(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        session.logout();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
