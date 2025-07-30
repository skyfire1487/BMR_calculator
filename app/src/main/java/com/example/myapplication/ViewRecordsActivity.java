package com.example.myapplication;

// 🔽 匯入 Android 標準元件與功能
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// 🔽 匯入 Volley 函式庫（網路請求用）
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

// 🔽 匯入處理 JSON 的套件
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * 📄 ViewRecordsActivity 是顯示 BMR 紀錄清單的畫面
 * 功能包括：從 PHP 讀取資料、顯示到 ListView、修改與刪除資料
 */
public class ViewRecordsActivity extends AppCompatActivity {

    // 🔧 宣告畫面元件
    private ListView listViewRecords;
    private Button btnDelete, btnModify, btnBack;

    // 🔧 宣告資料儲存陣列（顯示用 + 原始 JSON）
    private ArrayList<String> displayList = new ArrayList<>();      // 顯示在 ListView 的文字
    private ArrayList<JSONObject> recordList = new ArrayList<>();   // 原始 JSON 資料，供修改/刪除使用
    private ArrayAdapter<String> adapter;

    private int selectedPosition = -1; // 👉 紀錄目前使用者點選哪一筆資料

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_records); // 使用對應的畫面配置

        // 🔗 把 XML 的元件和 Java 變數連接
        listViewRecords = findViewById(R.id.listViewRecords);
        btnDelete = findViewById(R.id.btnDelete);
        btnModify = findViewById(R.id.btnModify);
        btnBack = findViewById(R.id.btnBack);

        // 📋 初始化 Adapter 並綁定 ListView，顯示文字用
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listViewRecords.setAdapter(adapter);
        listViewRecords.setChoiceMode(ListView.CHOICE_MODE_SINGLE); // 每次只能選一筆

        // 🚀 載入 PHP 提供的 JSON 資料
        loadRecords();

        // ✅ 使用者點 ListView 的某一筆 → 記住位置 + 改變背景
        listViewRecords.setOnItemClickListener((parent, view, position, id) -> {
            selectedPosition = position;
            listViewRecords.setItemChecked(position, true);
            Toast.makeText(this, "選擇第 " + (position + 1) + " 筆", Toast.LENGTH_SHORT).show();
        });

        // 🔙 返回上一頁（結束目前畫面）
        btnBack.setOnClickListener(v -> finish());

        // 🗑️ 刪除紀錄：使用 GET 呼叫 PHP 刪除 API
        btnDelete.setOnClickListener(v -> {
            if (selectedPosition == -1) {
                Toast.makeText(this, "請先選擇一筆紀錄", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                JSONObject selectedRecord = recordList.get(selectedPosition);
                int recordId = selectedRecord.getInt("id"); // 取得該筆資料的主鍵 id

                deleteRecord(recordId); // 呼叫刪除方法
            } catch (JSONException e) {
                Toast.makeText(this, "資料解析錯誤: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // ✏️ 修改紀錄：帶資料跳轉到 ModifyRecordActivity
        btnModify.setOnClickListener(v -> {
            if (selectedPosition == -1) {
                Toast.makeText(this, "請先選擇一筆紀錄", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                JSONObject selectedRecord = recordList.get(selectedPosition);

                Intent intent = new Intent(ViewRecordsActivity.this, ModifyRecordActivity.class);
                // 將 JSON 裡的欄位個別取出並傳給下一個畫面
                intent.putExtra("id", selectedRecord.getInt("id"));
                intent.putExtra("name", selectedRecord.getString("name"));
                intent.putExtra("age", selectedRecord.getInt("age"));
                intent.putExtra("weight", selectedRecord.getDouble("weight"));
                intent.putExtra("height", selectedRecord.getDouble("height"));
                intent.putExtra("gender", selectedRecord.getString("gender"));

                startActivity(intent); // 跳轉到修改畫面
            } catch (JSONException e) {
                Toast.makeText(this, "資料讀取錯誤: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 📥 向 PHP API 請求紀錄資料（JSON），並顯示到 ListView
     */
    private void loadRecords() {
        String url = "http://10.0.2.2/bmr_api/read.php"; // 連到本機模擬器的 PHP API

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET, url, null,
                response -> {
                    displayList.clear();  // 清空顯示陣列
                    recordList.clear();   // 清空原始資料

                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            recordList.add(obj); // 加入 JSON 陣列

                            // 把資料組成一行文字給使用者看
                            String item = "ID: " + obj.getInt("id") +
                                    " | Name: " + obj.getString("name") +
                                    " | Age: " + obj.getInt("age") +
                                    " | Weight: " + obj.getDouble("weight") +
                                    " | Height: " + obj.getDouble("height") +
                                    " | Gender: " + obj.getString("gender") +
                                    " | BMR: " + obj.getDouble("bmr");

                            displayList.add(item); // 放進顯示陣列
                        }

                        adapter.notifyDataSetChanged(); // 通知 ListView 資料更新
                        selectedPosition = -1; // 重置選取位置
                    } catch (JSONException e) {
                        Toast.makeText(this, "解析錯誤: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "連線錯誤: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        );

        queue.add(request); // 把請求加入佇列執行
    }

    /**
     * 🔄 當從修改畫面返回時，重新載入資料
     */
    @Override
    protected void onResume() {
        super.onResume();
        loadRecords(); // 每次回來就更新資料
    }

    /**
     * 🗑️ 呼叫 delete.php 刪除指定 ID 的紀錄
     */
    private void deleteRecord(int id) {
        String url = "http://10.0.2.2/bmr_api/delete.php?id=" + id;

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(
                Request.Method.GET, url,
                response -> {
                    Toast.makeText(this, "✅ 已刪除紀錄", Toast.LENGTH_SHORT).show();
                    loadRecords(); // 刪除完重新整理畫面
                },
                error -> Toast.makeText(this, "刪除失敗: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        );

        queue.add(request);
    }
}
