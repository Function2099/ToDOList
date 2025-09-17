package com.example.to_do_list;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String DATABASE_NAME = "ToDoList.db";
    private static final int DATABASE_VERSION = 1;
    private static String DATABASE_TABLE1 = "Todo_list";
    private static String DATABASE_TABLE2 = "ToDoListTypes";
    private SQLiteDatabase db;
    private MyDBHelper dbHelper;

    private ArrayList<Integer> selectedIds = new ArrayList<>();

    String[] initialTypes = {"工作", "個人", "生活"};
    String [] todolistTypes; //用來類別之陣列(用於建立警示對話方塊之單選單)
    Cursor cursor;
    Button add_task_button, CategoryType;

    int n;


    @SuppressLint("Range")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        // 建立資料庫輔助類別物件
        dbHelper = new MyDBHelper(getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
        // 透過資料庫輔助類別物件建立一個可以讀寫的SQLite資料庫
        db = dbHelper.getWritableDatabase();

        // 檢查資料表DATABASE_TABLE1是否已經存在，如果不存在，就建立一個
        // _id integer primary key autoincrement為該表的主鍵列，用於唯一標識每個記錄，會自動增加
        // todolistType為代辦事項的類型，使用 nvarchar(15) 來存儲，最大長度為 15 個字符，不能為空
        // comment為代辦事項的註釋，使用 nvarchar(30) 來存儲，最大長度為 30 個字符
        // date為代辦事項的日期，不能為空
        db.execSQL("CREATE TABLE IF NOT EXISTS Todo_list (_id integer primary key autoincrement, "+
                "todolistType nvarchar(15) not null, comment nvarchar(30), "
                + "date not null)");

        // 檢查資料表DATABASE_TABLE2是否已經存在，如果不存在，就建立一個
        // _id integer primary key autoincrement為該表的主鍵列，用於唯一標識每個記錄，會自動增加
        // todolistType為代辦事項，用nvarch(15)存儲，不能為空
        db.execSQL("CREATE TABLE IF NOT EXISTS todolistTypes (_id integer primary key autoincrement, "
                + "todolistType nvarch(15) not null)");


        // 若是資料表DATABASE_TABLE2中沒有任何類別，則在該資料表中建立預設的類別
        cursor = db.rawQuery("SELECT * FROM " + DATABASE_TABLE2, null);
        if(cursor!=null)
        {
            n = cursor.getCount();//取得資料
            if(n==0) //若沒有類別，則將初始類別存入資料表DATABASE_TABLE2中
            {
                for (int i=0; i<initialTypes.length; i++)
                    db.execSQL("INSERT INTO " + DATABASE_TABLE2 + " (todolistType) VALUES ('" +
                            initialTypes[i] +  "')");
            }
            cursor.close();
        }

        // 讀取DATABASE_TABLE2中每一筆類別，並存入一個動態產生的字串陣列中
        cursor = db.rawQuery("SELECT * FROM " + DATABASE_TABLE2, null);
        if(cursor!=null)
        {

            n = cursor.getCount(); //取得資料
            todolistTypes = new String[n]; //動態建立類別字串陣列
            cursor.moveToFirst();  // 將指標移到第1筆紀錄
            for (int i=0; i<n; i++)
            {
                todolistTypes[i]= cursor.getString(1); //讀取第1個欄位值(類別)
                cursor.moveToNext();  // 將指標移到下一筆紀錄
            }

        }
        //取得介面上上對應的跳轉按鈕元件
        add_task_button = findViewById(R.id.add_task_button);
        CategoryType = findViewById(R.id.CategoryType);
        //跳轉新增任務介面
        add_task_button.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, AddTaskActivity.class);
                startActivity(intent);
                finish();
        });
        //跳轉新增類別介面
        CategoryType.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ManageTypeActivity.class);
                startActivity(intent);
            }
        });

        //為Checkbox設置ID，以方便後續勾選刪除
        LinearLayout taskList = findViewById(R.id.task_list);
        Cursor cursor = db.rawQuery("SELECT * FROM " + DATABASE_TABLE1 + " ORDER BY date ASC", null);
        while(cursor.moveToNext()) {
            // 從查詢結果中獲取代辦事項的類型、說明和日期
            String taskType = cursor.getString(cursor.getColumnIndex("todolistType"));
            String taskComment = cursor.getString(cursor.getColumnIndex("comment"));
            String taskDate = cursor.getString(cursor.getColumnIndex("date"));

            // 創建一個新的勾選框控件
            CheckBox taskCheckbox = new CheckBox(this);
            // 獲取代辦事項的 ID
            int taskId = cursor.getInt(cursor.getColumnIndex("_id"));
            // 將 ID 設置為勾選框的 ID
            taskCheckbox.setId(taskId);

            // 設置勾選框狀態改變時的監聽器
            taskCheckbox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    // checkbox 狀態改變時，當被選中時將 id 夾入 selectedIds，反之則由 selectedIds 移除本 id
                    int id = buttonView.getId();
                    if (isChecked) {
                        selectedIds.add(id);
                    } else {
                        selectedIds.remove(Integer.valueOf(id));
                    }
                }
            });

            //設定顯示資料的文字屬性
            TextView dateView = new TextView(this);
            dateView.setTextSize(20);
            dateView.setGravity(Gravity.CENTER);
            dateView.setText(taskDate);

            TextView commentView = new TextView(this);
            commentView.setTextSize(15);
            commentView.setGravity(Gravity.CENTER);
            commentView.setText(taskComment);

            TextView typeView = new TextView(this);
            typeView.setTextSize(20);
            typeView.setGravity(Gravity.CENTER);
            typeView.setText(taskType);


            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1.0f
            );

            dateView.setLayoutParams(params);
            commentView.setLayoutParams(params);
            typeView.setLayoutParams(params);

            LinearLayout taskView = new LinearLayout(this);
            taskView.setOrientation(LinearLayout.HORIZONTAL);
            taskView.addView(dateView);
            taskView.addView(commentView);
            taskView.addView(typeView);
            // add checkBox in each taskView
            taskView.addView(taskCheckbox);
            // add taskView in main LinearLayout (taskList)
            taskList.addView(taskView);


        }
        cursor.close();

        //刪除按鈕
        Button deleteButton = findViewById(R.id.delete_to_do);
        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 檢查是否有代辦事項被勾選
                boolean isChecked = false;
                for (int i = 0; i < taskList.getChildCount(); i++) {
                    View taskView = taskList.getChildAt(i);
                    if (taskView instanceof LinearLayout) {
                        LinearLayout taskLinearLayout = (LinearLayout) taskView;
                        for (int j = 0; j < taskLinearLayout.getChildCount(); j++) {
                            View innerView = taskLinearLayout.getChildAt(j);
                            if (innerView instanceof CheckBox) {
                                CheckBox taskCheckbox = (CheckBox) innerView;
                                if (taskCheckbox.isChecked()) {
                                    isChecked = true; // 標記有代辦事項被勾選
                                    break;
                                }
                            }
                        }

                    }
                }

                // 若沒有代辦事項被勾選，顯示 Toast 說明
                if (!isChecked) {
                    Toast.makeText(getApplicationContext(), "未勾選任何事項", Toast.LENGTH_SHORT).show();
                    return; // 結束點擊事件
                }

                AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                builder.setMessage("")
                        .setTitle("確定要刪除？")
                        .setPositiveButton("確定", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                // 確定按鈕點擊事件
                                int i = 0;
                                while (i < taskList.getChildCount()) {  // 仍然使用while迴圈
                                    View taskView = taskList.getChildAt(i);
                                    if (taskView instanceof LinearLayout) {
                                        LinearLayout taskLinearLayout = (LinearLayout) taskView;
                                        CheckBox taskCheckbox = null;
                                        for (int j = 0; j < taskLinearLayout.getChildCount(); j++) {
                                            View innerView = taskLinearLayout.getChildAt(j);
                                            if (innerView instanceof CheckBox) {
                                                taskCheckbox = (CheckBox) innerView;
                                                break;
                                            }
                                        }
                                        if (taskCheckbox != null && taskCheckbox.isChecked()) {
                                            id = taskCheckbox.getId();
                                            db.delete(DATABASE_TABLE1, "_id = ?", new String[]{Integer.toString(id)});
                                            taskList.removeViewAt(i);
                                            continue;  // 若視圖被移除則略過此次遞增，讓下一次迴圈檢查同樣的索引
                                        }
                                    }
                                    i++;  // 只在沒有視圖被移除時增加索引
                                }
                                Toast.makeText(getApplicationContext(), "已經刪除所選代辦事項", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("取消", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                // 取消按鈕點擊事件，不執行任何操作
                            }
                        });

                // 顯示對話框
                AlertDialog dialog = builder.create();
                dialog.show();
            }
        });

    }

}