//Hoàng Anh - Chức năng: Lưu tạm thời phiên đăng nhập của người dùng
package com.example.theodoidiennuoc.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences("simple_session", Context.MODE_PRIVATE);
    }

    public void save(String roomCode) {
        preferences.edit().putString("room_code", roomCode).apply();
    }

    public String getRoomCode() {
        return preferences.getString("room_code", null);
    }

    public void logout() {
        preferences.edit().clear().apply();
    }
}
