//Hoàng Anh - Chức năng: Đăng nhập
package com.example.theodoidiennuoc;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.theodoidiennuoc.database.DatabaseHelper;
import com.example.theodoidiennuoc.model.RoomAccount;
import com.example.theodoidiennuoc.util.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private EditText edtRoomCode;
    private EditText edtPassword;
    private DatabaseHelper db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        String savedRoomCode = session.getRoomCode();
        if (savedRoomCode != null) {
            openHome(savedRoomCode);
            return;
        }

        setContentView(R.layout.activity_login);

        edtRoomCode = findViewById(R.id.edtRoomCode);
        edtPassword = findViewById(R.id.edtPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> login());
    }

    private void login() {
        String roomCode = edtRoomCode.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (roomCode.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mã phòng và mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }

        RoomAccount account = db.authenticateRoom(roomCode, password);
        if (account == null) {
            Toast.makeText(this, "Mã phòng hoặc mật khẩu không đúng", Toast.LENGTH_SHORT).show();
            return;
        }

        session.save(account.getRoomCode());
        openHome(account.getRoomCode());
    }

    private void openHome(String roomCode) {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra("MA_PHONG", roomCode);
        startActivity(intent);
        finish();
    }
}
