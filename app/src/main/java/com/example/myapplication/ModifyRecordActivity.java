package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ModifyRecordActivity extends AppCompatActivity {

    // 🔸 宣告畫面上要用到的元件變數
    EditText editName, editAge, editWeight, editHeight;
    RadioGroup genderGroup;
    RadioButton radioMale, radioFemale;
    Button btnUpdate;

    int recordId = -1;  // 🔸 用來記錄這筆資料的 id（用來更新）

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modify_record);  // 連結到畫面 XML

        // 🔸 把畫面元件連結起來
        editName = findViewById(R.id.editName);
        editAge = findViewById(R.id.editAge);
        editWeight = findViewById(R.id.editWeight);
        editHeight = findViewById(R.id.editHeight);
        genderGroup = findViewById(R.id.genderGroup);
        radioMale = findViewById(R.id.radioMale);
        radioFemale = findViewById(R.id.radioFemale);
        btnUpdate = findViewById(R.id.btnUpdate);

        // 🔸 從前一頁 ViewRecordsActivity 傳進來的資料
        Intent intent = getIntent();
        recordId = intent.getIntExtra("id", -1);  // 如果沒傳就是 -1
        String name = intent.getStringExtra("name");
        int age = intent.getIntExtra("age", 0);
        double weight = intent.getDoubleExtra("weight", 0);
        double height = intent.getDoubleExtra("height", 0);
        String gender = intent.getStringExtra("gender");

        // 🔸 把資料顯示在輸入框上
        editName.setText(name);
        editAge.setText(String.valueOf(age));
        editWeight.setText(String.valueOf(weight));
        editHeight.setText(String.valueOf(height));
        if ("Male".equals(gender)) {
            radioMale.setChecked(true);
        } else if ("Female".equals(gender)) {
            radioFemale.setChecked(true);
        }

        // 🔸 當按下提交修改按鈕
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 取得輸入資料
                String newName = editName.getText().toString();
                String ageStr = editAge.getText().toString();
                String weightStr = editWeight.getText().toString();
                String heightStr = editHeight.getText().toString();
                String newGender = radioMale.isChecked() ? "Male" : "Female";

                // ✅ 檢查資料是否有填寫完整
                if (newName.isEmpty() || ageStr.isEmpty() || weightStr.isEmpty() || heightStr.isEmpty()) {
                    Toast.makeText(ModifyRecordActivity.this, "請填寫所有欄位", Toast.LENGTH_SHORT).show();
                    return;
                }

                // ✅ 計算 BMR
                int newAge = Integer.parseInt(ageStr);
                float newWeight = Float.parseFloat(weightStr);
                float newHeight = Float.parseFloat(heightStr);

                double newBMR;
                if ("Male".equals(newGender)) {
                    newBMR = 66 + (13.7 * newWeight) + (5 * newHeight) - (6.8 * newAge);
                } else {
                    newBMR = 655 + (9.6 * newWeight) + (1.8 * newHeight) - (4.7 * newAge);
                }

                // ✅ 呼叫函式送出更新
                updateRecord(recordId, newName, newAge, newWeight, newHeight, newGender, newBMR);
            }
        });
    }

    // 🔸 實作：把資料送到 PHP 的 update.php（POST 方法）
    private void updateRecord(int id, String name, int age, float weight, float height, String gender, double bmr) {
        String url = "http://10.0.2.2/bmr_api/update.php";  // ✅ 這裡請對應你 XAMPP 的路徑

        RequestQueue queue = Volley.newRequestQueue(this);  // 建立 Volley 連線佇列
        StringRequest request = new StringRequest(
                Request.Method.POST, url,
                response -> {
                    Log.d("ServerResponse", "伺服器回傳內容: " + response);  // ✅ 看伺服器真實回傳

                    try {
                        JSONObject obj = new JSONObject(response);
                        boolean success = obj.getBoolean("success");
                        String message = obj.getString("message");

                        if (success) {
                            Toast.makeText(this, "✅ " + message, Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "❌ 修改失敗：" + message, Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "⚠️ 回應解析錯誤：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(this, "❌ 修改失敗：" + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
        ) {
            // 🔸 傳送給伺服器的參數（對應 update.php）
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(id));
                params.put("name", name);
                params.put("age", String.valueOf(age));
                params.put("weight", String.valueOf(weight));
                params.put("height", String.valueOf(height));
                params.put("gender", gender);
                params.put("bmr", String.format("%.2f", bmr));
                return params;
            }
        };

        queue.add(request);  // 把這個請求加入佇列執行
    }
}
