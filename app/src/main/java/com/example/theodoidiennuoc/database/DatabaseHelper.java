//Hoàng Anh - Chức năng: Quản lý dữ liệu người dùng trong app
package com.example.theodoidiennuoc.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.theodoidiennuoc.model.RoomAccount;
import com.example.theodoidiennuoc.model.UtilityBill;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "DienNuocPhongTroToiGian.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createRooms = "CREATE TABLE rooms (" +
                "room_code TEXT PRIMARY KEY, " +
                "password TEXT NOT NULL, " +
                "tenant_name TEXT NOT NULL, " +
                "phone TEXT, " +
                "floor_info TEXT, " +
                "start_date TEXT, " +
                "default_elec_price INTEGER, " +
                "default_water_price INTEGER)";

        String createBills = "CREATE TABLE bills (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "room_code TEXT NOT NULL, " +
                "period_month TEXT NOT NULL, " +
                "elec_old INTEGER NOT NULL, " +
                "elec_new INTEGER NOT NULL, " +
                "elec_price INTEGER NOT NULL, " +
                "water_old INTEGER NOT NULL, " +
                "water_new INTEGER NOT NULL, " +
                "water_price INTEGER NOT NULL, " +
                "status TEXT NOT NULL, " +
                "created_date TEXT NOT NULL, " +
                "UNIQUE(room_code, period_month))";

        db.execSQL(createRooms);
        db.execSQL(createBills);
        addSampleData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS bills");
        db.execSQL("DROP TABLE IF EXISTS rooms");
        onCreate(db);
    }

    private void addSampleData(SQLiteDatabase db) {
        addRoom(db, "P319", "123456", "Trần Minh Khang", "0987654321", "Tầng 3", "01/09/2025", 3800, 20000);
        addRoom(db, "P101", "123456", "Vũ Hoàng Anh", "0912345678", "Tầng 1", "15/08/2025", 3800, 20000);
        addRoom(db, "P202", "123456", "Đoàn Văn Phúc", "0934567890", "Tầng 2", "10/10/2025", 3800, 20000);

        String[] rooms = {"P319", "P101", "P202"};

        for (String room : rooms) {
            addBill(db, room, "08/2026", 750, 910, 3800, 58, 66, 20000, "Đã thanh toán", "15/08/2026");
            addBill(db, room, "09/2026", 910, 1080, 3800, 66, 75, 20000, "Đã thanh toán", "15/09/2026");
            addBill(db, room, "10/2026", 1080, 1240, 3800, 75, 85, 20000, "Đã thanh toán", "15/10/2026");
        }
    }

    private void addRoom(SQLiteDatabase db, String code, String password, String name,
                         String phone, String floor, String date, int elecPrice, int waterPrice) {
        ContentValues values = new ContentValues();
        values.put("room_code", code);
        values.put("password", password);
        values.put("tenant_name", name);
        values.put("phone", phone);
        values.put("floor_info", floor);
        values.put("start_date", date);
        values.put("default_elec_price", elecPrice);
        values.put("default_water_price", waterPrice);
        db.insert("rooms", null, values);
    }

    private void addBill(SQLiteDatabase db, String room, String period,
                         int elecOld, int elecNew, int elecPrice,
                         int waterOld, int waterNew, int waterPrice,
                         String status, String date) {
        ContentValues values = new ContentValues();
        values.put("room_code", room);
        values.put("period_month", period);
        values.put("elec_old", elecOld);
        values.put("elec_new", elecNew);
        values.put("elec_price", elecPrice);
        values.put("water_old", waterOld);
        values.put("water_new", waterNew);
        values.put("water_price", waterPrice);
        values.put("status", status);
        values.put("created_date", date);
        db.insert("bills", null, values);
    }

    public RoomAccount authenticateRoom(String roomCode, String password) {
        RoomAccount account = getRoomByCode(roomCode);
        if (account != null && account.getPassword().equals(password)) {
            return account;
        }
        return null;
    }

    public RoomAccount getRoomByCode(String roomCode) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM rooms WHERE UPPER(room_code) = UPPER(?)",
                new String[]{roomCode}
        );

        RoomAccount account = null;
        if (cursor.moveToFirst()) {
            account = new RoomAccount(
                    cursor.getString(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getString(5),
                    cursor.getInt(6),
                    cursor.getInt(7)
            );
        }

        cursor.close();
        return account;
    }
    // Khang: Truy van danh sach hoa don theo ma phong va ky/thang
    public ArrayList<UtilityBill> getBills(String roomCode, String period) {
        ArrayList<UtilityBill> bills = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String sql = "SELECT * FROM bills WHERE UPPER(room_code) = UPPER(?)";
        ArrayList<String> args = new ArrayList<>();
        args.add(roomCode);

        if (period != null && !period.equals("Tất cả các kỳ")) {
            period = period.replace("Tháng ", "").trim();
            sql += " AND period_month = ?";
            args.add(period);
        }

        sql += " ORDER BY id DESC";
        Cursor cursor = db.rawQuery(sql, args.toArray(new String[0]));

        while (cursor.moveToNext()) {
            bills.add(readBill(cursor));
        }

        cursor.close();
        return bills;
    }
//Khang Lay chi tiet 1 hoa don theo ID
    public UtilityBill getBillById(int billId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM bills WHERE id = ?",
                new String[]{String.valueOf(billId)}
        );

        UtilityBill bill = null;
        if (cursor.moveToFirst()) {
            bill = readBill(cursor);
        }

        cursor.close();
        return bill;
    }

    public UtilityBill getLatestBill(String roomCode) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM bills WHERE UPPER(room_code) = UPPER(?) ORDER BY id DESC LIMIT 1",
                new String[]{roomCode}
        );

        UtilityBill bill = null;
        if (cursor.moveToFirst()) {
            bill = readBill(cursor);
        }

        cursor.close();
        return bill;
    }
    // Khang Lay danh sach cac ky/thang nap vao Spinner loc
    public ArrayList<String> getPeriods(String roomCode) {
        ArrayList<String> periods = new ArrayList<>();
        periods.add("Tất cả các kỳ");

        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT period_month FROM bills WHERE UPPER(room_code) = UPPER(?) GROUP BY period_month ORDER BY MAX(id) DESC",
                new String[]{roomCode}
        );

        while (cursor.moveToNext()) {
            periods.add("Tháng " + cursor.getString(0));
        }

        cursor.close();
        return periods;
    }
    // Khang : Doc du lieu tu Cursor SQLite thanh doi tuong UtilityBill
    private UtilityBill readBill(Cursor cursor) {
        return new UtilityBill(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getString(2),
                cursor.getInt(3),
                cursor.getInt(4),
                cursor.getInt(5),
                cursor.getInt(6),
                cursor.getInt(7),
                cursor.getInt(8),
                cursor.getString(9),
                cursor.getString(10)
        );
    }

    public long saveBill(int id, String roomCode, String period,
                         int elecOld, int elecNew, int elecPrice,
                         int waterOld, int waterNew, int waterPrice, String status) {
        SQLiteDatabase db = getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM bills WHERE UPPER(room_code) = UPPER(?) AND period_month = ? AND id != ?",
                new String[]{roomCode, period, String.valueOf(id)}
        );
        boolean duplicatePeriod = cursor.moveToFirst();
        cursor.close();

        if (duplicatePeriod) {
            return -1;
        }

        String today = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        ContentValues values = new ContentValues();
        values.put("room_code", roomCode);
        values.put("period_month", period);
        values.put("elec_old", elecOld);
        values.put("elec_new", elecNew);
        values.put("elec_price", elecPrice);
        values.put("water_old", waterOld);
        values.put("water_new", waterNew);
        values.put("water_price", waterPrice);
        values.put("status", status);
        values.put("created_date", today);

        if (id > 0) {
            db.update("bills", values, "id = ?", new String[]{String.valueOf(id)});
            return id;
        }

        return db.insert("bills", null, values);
    }
    // Khang: Cap nhat trang thai Da/Chua thanh toan vao SQLite
    public int updateBillStatus(int billId, String status) {
        ContentValues values = new ContentValues();
        values.put("status", status);

        SQLiteDatabase db = getWritableDatabase();
        return db.update("bills", values, "id = ?",
                new String[]{String.valueOf(billId)});
    }

    public void deleteBill(int billId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("bills", "id = ?", new String[]{String.valueOf(billId)});
    }
}
