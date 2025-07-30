package com.example.myapplication;

// ✅ 匯入 Android 所需元件與函式庫
import android.content.Intent; // 負責跳畫面用
import android.os.Bundle;      // 負責接收畫面傳來的資料
import android.view.View;      // 提供元件的互動監聽功能
import android.widget.Button;  // 按鈕
import android.widget.EditText; // 文字輸入框
import android.widget.RadioButton; // 單選按鈕
import android.widget.RadioGroup;  // 單選群組
import android.widget.TextView;    // 顯示文字用

import androidx.appcompat.app.AppCompatActivity; // 所有畫面都要繼承的基底類別

// ✅ 匯入 Java 網路函式庫（傳送資料給 PHP）
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

// 📌 這是一個 Activity（畫面），負責新增紀錄與計算 BMR
public class AddRecordActivity extends AppCompatActivity {

    // 🔧 宣告元件變數
    EditText editName, editAge, editWeight, editHeight;
    RadioGroup genderGroup;
    RadioButton radioMale, radioFemale;
    Button btnCalculate, btnSave, btnView; // 三個按鈕
    TextView textResult; // 顯示 BMR 結果

    // 🚀 畫面啟動時會先執行這個方法（Activity 生命週期 onCreate）
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_record); // 指定使用的畫面配置 XML

        // 🔗 綁定 XML 元件與 Java 程式變數
        editName = findViewById(R.id.editName);
        editAge = findViewById(R.id.editAge);
        editWeight = findViewById(R.id.editWeight);
        editHeight = findViewById(R.id.editHeight);
        genderGroup = findViewById(R.id.genderGroup);
        radioMale = findViewById(R.id.radioMale);
        radioFemale = findViewById(R.id.radioFemale);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnView = findViewById(R.id.btnView);
        textResult = findViewById(R.id.textResult);

        // 🧮 計算 BMR 按鈕的功能實作
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // 取得輸入資料
                String name = editName.getText().toString();
                String ageStr = editAge.getText().toString();
                String weightStr = editWeight.getText().toString();
                String heightStr = editHeight.getText().toString();

                // 檢查是否有空欄位
                if (name.isEmpty() || ageStr.isEmpty() || weightStr.isEmpty() || heightStr.isEmpty()) {
                    textResult.setText("❗請完整填寫所有欄位");
                    return;
                }

                // 將字串轉數字
                int age = Integer.parseInt(ageStr);
                float weight = Float.parseFloat(weightStr);
                float height = Float.parseFloat(heightStr);
                double bmr;

                // 根據性別選擇不同公式
                if (radioMale.isChecked()) {
                    bmr = 66 + (13.7 * weight) + (5 * height) - (6.8 * age);
                } else if (radioFemale.isChecked()) {
                    bmr = 655 + (9.6 * weight) + (1.8 * height) - (4.7 * age);
                } else {
                    textResult.setText("請選擇性別");
                    return;
                }

                // 顯示結果
                textResult.setText("Hello " + name + ", your BMR is: " + String.format("%.2f", bmr) + " calories/day");
            }
        });

        // 💾 儲存資料按鈕功能：將資料送出給伺服器
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // 取得輸入值
                String name = editName.getText().toString();
                String ageStr = editAge.getText().toString();
                String weightStr = editWeight.getText().toString();
                String heightStr = editHeight.getText().toString();

                String gender = "";
                if (radioMale.isChecked()) {
                    gender = "Male";
                } else if (radioFemale.isChecked()) {
                    gender = "Female";
                }

                // 檢查欄位
                if (name.isEmpty() || ageStr.isEmpty() || weightStr.isEmpty() || heightStr.isEmpty()) {
                    textResult.setText(" ❗請完整選填所有欄位");
                    return;
                } else if (gender.isEmpty()) {
                    textResult.setText(" ❗請選填性別");
                    return;
                }

                // 計算 BMR 再送出
                double bmr;
                if (gender.equals("Male")) {
                    bmr = 66 + (13.7 * Float.parseFloat(weightStr)) + (5 * Float.parseFloat(heightStr)) - (6.8 * Integer.parseInt(ageStr));
                } else {
                    bmr = 655 + (9.6 * Float.parseFloat(weightStr)) + (1.8 * Float.parseFloat(heightStr)) - (4.7 * Integer.parseInt(ageStr));
                }

                // 呼叫方法傳送資料給伺服器（PHP）
                sendDataToServer(name, ageStr, weightStr, heightStr, gender, String.format("%.2f", bmr));
            }
        });

        // 📂 查看紀錄按鈕：跳轉到 ViewRecordsActivity
        btnView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AddRecordActivity.this, ViewRecordsActivity.class);
                startActivity(intent);
            }
        });
    }

    // 🌐 傳送資料到 PHP create.php（使用 Thread 開新執行緒）
    private void sendDataToServer(String name, String age, String weight, String height, String gender, String bmr) {
        new Thread(() -> {
            try {
                URL url = new URL("http://10.0.2.2/bmr_api/create.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                // 編碼表單資料（用 POST 傳送）
                String postData = "name=" + URLEncoder.encode(name, "UTF-8") +
                        "&age=" + URLEncoder.encode(age, "UTF-8") +
                        "&weight=" + URLEncoder.encode(weight, "UTF-8") +
                        "&height=" + URLEncoder.encode(height, "UTF-8") +
                        "&gender=" + URLEncoder.encode(gender, "UTF-8") +
                        "&bmr=" + URLEncoder.encode(bmr, "UTF-8");

                // 傳送資料
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                // 檢查回應狀態
                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    runOnUiThread(() -> textResult.setText("YA~ 資料儲存成功"));
                } else {
                    runOnUiThread(() -> textResult.setText("❌ 儲存失敗，伺服器錯誤"));
                }

                conn.disconnect();

            } catch (Exception e) {
                runOnUiThread(() -> textResult.setText("❌ 儲存失敗：" + e.getMessage()));
            }
        }).start(); // 啟動執行緒
    }
}
