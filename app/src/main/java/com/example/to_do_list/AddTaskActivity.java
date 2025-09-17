package com.example.to_do_list;


import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.icu.text.SimpleDateFormat;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Arrays;


public class AddTaskActivity extends AppCompatActivity {
    private ArrayAdapter<String> adapter;
    private static final String DATABASE_NAME = "ToDoList.db";
    private static final int DATABASE_VERSION = 1;
    private static String DATABASE_TABLE1 = "Todo_list";
    private static String DATABASE_TABLE2 = "todolistTypes";
    private SQLiteDatabase db;
    private MyDBHelper dbHelper;

    private TextView tvDate;
    private Button dateButton;
    private EditText description_edit;
    private Button save;
    private Button come_back;

    Spinner spinner;
    String[] initialTypes = {"工作", "個人", "生活"};
    String [] todolistTypes; //用來類別之陣列(用於建立警示對話方塊之單選單)


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.addtask);

        try {
            // 取得使用者介面上之所有元件
            dateButton = findViewById(R.id.dateButton); //選擇日期之按鈕元件
            tvDate = findViewById(R.id.tvDate); //日期之文字盒元件
            spinner = findViewById(R.id.spinner); //選擇類型類別下拉式清單元件
            description_edit = findViewById(R.id.description_edit);
            save = findViewById(R.id.save);
            come_back = findViewById(R.id.come_back);

            // 建立資料庫輔助類別物件
            dbHelper = new MyDBHelper(getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
            // 透過資料庫輔助類別物件建立一個可以讀寫的SQLite資料庫
            db = dbHelper.getWritableDatabase();

            // 讀取資料庫中的 todolistTypes
            readTodolistTypesFromDatabase();

            // 初始化 ArrayAdapter
            adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, todolistTypes);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner.setAdapter(adapter);

            todolistTypes = initialTypes;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveData();
            }
        });

        @SuppressLint("CutPasteId") Button buttonBack = findViewById(R.id.come_back);
        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AddTaskActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });

        Calendar c = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String currentDate = sdf.format(c.getTime());

        // Set the current date to your TextView
        tvDate.setText(currentDate);
    }

    private void readTodolistTypesFromDatabase() {
        ArrayList<String> typesList = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM " + DATABASE_TABLE2, null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                @SuppressLint("Range") String type = cursor.getString(cursor.getColumnIndex("todolistType"));

                typesList.add(type);
            }
            cursor.close();
        }
        // 將 ArrayList 轉換為 String[]
        todolistTypes = typesList.toArray(new String[0]);
    }

    public void showDatePickerDialog(View v) {
        java.util.Calendar dt = java.util.Calendar.getInstance(); //取得一個日曆物件
        DatePickerDialog dDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            // 覆寫選擇日期後的事件處理方法onDateSet()，所傳入的是所選擇的年、月、日
            // 注意:月份的索引值從0開始，因此正確的月份為(monthOfYear+1)
            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) //傳入使用者所選的時間資訊(年、月、日)
            {
                @SuppressLint("DefaultLocale") String formattedMonth = String.format("%02d", (monthOfYear + 1)); // 轉換月份為雙位數
                @SuppressLint("DefaultLocale") String formattedDay = String.format("%02d", dayOfMonth); // 轉換日期為雙位數
                String PayDateString = year + "-" + formattedMonth + "-" + formattedDay; // 用 yyyy-mm-dd 的格式展示
                tvDate.setText(PayDateString);
            }
        }, dt.get(java.util.Calendar.YEAR), dt.get(java.util.Calendar.MONTH), dt.get(java.util.Calendar.DAY_OF_MONTH));  //以目前日期為預設日期
        dDialog.show(); //顯示日期選擇器對話方塊
    }

    public void saveData() {
        String listType = spinner.getSelectedItem().toString(); // 直接從 Spinner 中獲取選擇的類型

        // 確保輸入的內容不為空
        String comment = description_edit.getText().toString().trim();
        if (comment.isEmpty()) {
            Toast.makeText(this, "請輸入內容", Toast.LENGTH_SHORT).show();
            return; // 如果內容為空，終止保存操作
        }

        String date = tvDate.getText().toString(); // 獲取日期文字

        ContentValues values = new ContentValues();
        values.put("todolistType", listType);
        values.put("comment", comment);
        values.put("date", date);

        long rowId = db.insert(DATABASE_TABLE1, null, values);
        if (rowId == -1) {
            Toast.makeText(this, "保存數據失敗", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "數據已保存", Toast.LENGTH_SHORT).show();
        }

        // 清除輸入欄位
        description_edit.getText().clear();
        spinner.setSelection(0); // 將 Spinner 選擇重設為第一項

        // 重設日期選擇器到當前日期
        Calendar c = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String currentDate = sdf.format(c.getTime());
        tvDate.setText(currentDate); // 將日期文字設定為當前日期
    }

    public void come_back_type(View v){
        try
        {

            Intent intent = new Intent(this, ManageTypeActivity.class);

            startActivity(intent);
            finish(); //關閉本活動
        }
        catch(Exception ignored)
        {

        }
    }

}