package com.example.to_do_list;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class ManageTypeActivity extends AppCompatActivity {
    private static final String DATABASE_NAME = "ToDoList.db";
    private static final int DATABASE_VERSION = 1;
    private static String DATABASE_TABLE1 = "Todo_list";
    private static String DATABASE_TABLE2 = "ToDoListTypes";
    private SQLiteDatabase db;
    private MyDBHelper dbHelper;

    Button Createbutton, DeleteTypeButton;
    Button ReturnToMainActivity, ClearOutput, add_task_button;
    EditText Type, OldType;
    TextView txtOutput;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.managetype);

        dbHelper = new MyDBHelper(this, DATABASE_NAME, null, DATABASE_VERSION);
        db = dbHelper.getWritableDatabase();
        try
        {
            Type = findViewById(R.id.Type);
            OldType = findViewById(R.id.OldType);
            Createbutton = findViewById(R.id.CreateButton);
            DeleteTypeButton = findViewById(R.id.DeleteTypeButton);
            ReturnToMainActivity = findViewById(R.id.ReturnToMainActivity);
            ClearOutput = findViewById(R.id.ClearOutput);
            txtOutput = findViewById(R.id.txtOutput);

            @SuppressLint("Recycle") Cursor cursor = db.rawQuery("SELECT * FROM " + DATABASE_TABLE2, null);
            if (cursor != null)
            {  // 若有傳回類別，則進行以下處理
                int n = cursor.getCount(); //取得類別紀錄筆數
                StringBuilder str= new StringBuilder("目前已建立" + n + "個類別:\n");
                cursor.moveToFirst();  // 將指標移到第1筆紀錄
                for (int i = 0; i < n; i++) //利用迴圈讀取每一筆紀錄
                {
                    //讀取第1個欄位值(類別Type)，然後串接到顯示字串(str)中
                    str.append((i + 1)).append(": ").append(cursor.getString(1)).append("\n");
                    cursor.moveToNext();  // 將指標移到下一筆紀錄
                }
                txtOutput.setText(str.toString()); //將顯示字串的內容顯示在"顯示類別"之文字盒上
            }
            else // 若沒有傳回類別，則在"顯示類別"之文字盒上顯示提醒訊息
            {
                txtOutput.setText("目前並沒有建立任何類別!\n");
            }

        }catch(Exception ex)
        {
            txtOutput.setText("取得GUI元件及目前使用者帳號密碼時發生例外，原因如下： " + ex.getMessage());
        }

    }

    // 當Activity停止時關閉database
    @Override
    protected void onStop(){
        super.onStop();
        db.close(); // 關閉資料庫
    }
    @SuppressLint("Recycle")
    public void CreateTypeClick (View v){
        String todolistTypeString =Type.getText().toString().trim(); //.trim()去掉字串兩端之空白
        int empty=0;
        if(todolistTypeString.length()==0){
            Toast.makeText(this, "沒有填寫任何類別!", Toast.LENGTH_LONG).show();
            empty++;
        }
        if (empty==0){
            try{
                @SuppressLint("Recycle") Cursor cursor = db.rawQuery("SELECT * FROM " + DATABASE_TABLE2 + " WHERE todolistType = '" +
                        todolistTypeString + "'", null);
                int count = cursor.getCount();
                if(count==0){
                    db.execSQL("INSERT INTO " + DATABASE_TABLE2 + " (todolistType) VALUES ('" +
                            todolistTypeString +"')");

                    Toast.makeText(this, "已新增【" + todolistTypeString + "】類別!", Toast.LENGTH_LONG).show();
                    Type.setText("");

                    cursor = db.rawQuery("SELECT * FROM " + DATABASE_TABLE2, null); //執行資料表查詢命令
                    int n = cursor.getCount(); //取得資料筆數
                    StringBuilder str= new StringBuilder("目前已建立" + n + "個類別:\n");

                    cursor.moveToFirst();  // 將指標移到第1筆紀錄
                    for (int i = 0; i < n; i++) //利用迴圈讀取每一筆紀錄
                    {
                        str.append((i + 1)).append(": ").append(cursor.getString(1)).append("\n"); //讀取第1個欄位值(Type)，然後串接到顯示字串(str)中
                        cursor.moveToNext();  // 將指標移到下一筆紀錄
                    }
                    txtOutput.setText(str.toString()); //將顯示字串的內容顯示在"顯示類別"之文字盒上
                }
                else // 若傳回的資料筆數不為0，表示新類別已存在於目前資料表中，則利用吐司訊息告知使用者
                {
                    Toast.makeText(this, "該類別已經存在!", Toast.LENGTH_LONG).show();
                }

            } catch (Exception ex) {
                Toast.makeText(this, "程式出現例外: " + ex.getMessage(), Toast.LENGTH_LONG).show();
            }
        }

    }
    @SuppressLint("Recycle")
    public void DeleteTypeClick(View v) {
        String oldTypeIndexString = OldType.getText().toString().trim();
        int empty = 0;
        if (oldTypeIndexString.length() == 0) {
            Toast.makeText(this, "請輸入要刪除的類別編號！", Toast.LENGTH_LONG).show();
            empty++;
        }
        if (empty == 0) {
            try {
                int oldTypeIndex = Integer.parseInt(oldTypeIndexString);
                @SuppressLint("Recycle") Cursor cursor = db.rawQuery("SELECT * FROM " + DATABASE_TABLE2, null);
                int count = cursor.getCount();
                if (oldTypeIndex > count || oldTypeIndex < 1) {
                    Toast.makeText(this, "類別編號超出範圍！", Toast.LENGTH_LONG).show();
                } else {
                    cursor.moveToPosition(oldTypeIndex - 1);
                    String typeToDelete = cursor.getString(1);
                    db.execSQL("DELETE FROM " + DATABASE_TABLE2 + " WHERE todolistType = '" + typeToDelete + "'");
                    Toast.makeText(this, "已刪除【" + typeToDelete + "】類別！", Toast.LENGTH_LONG).show();
                    OldType.setText("");

                    cursor = db.rawQuery("SELECT * FROM " + DATABASE_TABLE2, null);
                    if (cursor != null) {
                        int n = cursor.getCount();
                        StringBuilder str = new StringBuilder("目前已建立" + n + "個類別:\n");
                        cursor.moveToFirst();
                        for (int i = 0; i < n; i++) {
                            str.append((i + 1)).append(": ").append(cursor.getString(1)).append("\n");
                            cursor.moveToNext();
                        }
                        txtOutput.setText(str.toString());
                    } else {
                        txtOutput.setText("目前並沒有任何類別!\n");
                    }
                }
            } catch (Exception ex) {
                Toast.makeText(this, "程式出現例外: " + ex.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    //回到主介面
    @SuppressLint("SetTextI18n")
    public void come_back(View v){
        try
        {

            Intent intent = new Intent(this, MainActivity.class);

            startActivity(intent);
            finish(); //關閉本活動
        }
        catch(Exception ex)
        {
            txtOutput.setText("關閉對話方塊時發生例外，原因如下： " + ex.getMessage());
        }
    }
    //添加任務介面
    public void Add_Task(View v){
        try
        {
            Intent intent = new Intent(this, AddTaskActivity.class);
            startActivity(intent);
            finish(); //關閉本活動
        }
        catch(Exception ex)
        {
            txtOutput.setText("關閉對話方塊時發生例外，原因如下： " + ex.getMessage());
        }
    }


    // "清除主顯示區"按鈕之點擊事件處理方法
    @SuppressLint("SetTextI18n")
    public void ClearClick(View v){
        try {
            // 創建確認對話框
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage("確定要恢復默認類別嗎？此舉將不可挽回")
                    .setTitle("警告")
                    .setPositiveButton("確定", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            // 確定按鈕點擊事件
                            try {
                                // 同步更新數據庫中的類別信息
                                SQLiteDatabase db = dbHelper.getWritableDatabase();
                                db.execSQL("DELETE FROM " + DATABASE_TABLE2); // 刪除所有類別
                                db.execSQL("INSERT INTO " + DATABASE_TABLE2 + " (todolistType) VALUES ('工作')");
                                db.execSQL("INSERT INTO " + DATABASE_TABLE2 + " (todolistType) VALUES ('個人')");
                                db.execSQL("INSERT INTO " + DATABASE_TABLE2 + " (todolistType) VALUES ('生活')");
                                db.close();

                                // 更新顯示的已建立類別
                                txtOutput.setText("目前已建立3個類別:\n1: 工作\n2: 個人\n3: 生活");
                            } catch(Exception ex) {
                                txtOutput.setText("清除主顯示區時發生例外，原因如下： " + ex.getMessage());
                            }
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
        } catch(Exception ex) {
            txtOutput.setText("清除主顯示區時發生例外，原因如下： " + ex.getMessage());
        }
    }

}
