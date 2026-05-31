package com.lotto539;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    TextView tvStartDate, tvEndDate, tvStatus;
    Button btnPickStart, btnPickEnd, btnQuery, btnToday;
    RecyclerView recyclerView;
    LottoAdapter adapter;

    int startYear, startMonth, startDay;
    int endYear, endMonth, endDay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStartDate = findViewById(R.id.tvStartDate);
        tvEndDate   = findViewById(R.id.tvEndDate);
        tvStatus    = findViewById(R.id.tvStatus);
        btnPickStart = findViewById(R.id.btnPickStart);
        btnPickEnd   = findViewById(R.id.btnPickEnd);
        btnQuery     = findViewById(R.id.btnQuery);
        btnToday     = findViewById(R.id.btnToday);
        recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LottoAdapter();
        recyclerView.setAdapter(adapter);

        Calendar cal = Calendar.getInstance();
        endYear = cal.get(Calendar.YEAR);
        endMonth = cal.get(Calendar.MONTH) + 1;
        endDay = cal.get(Calendar.DAY_OF_MONTH);
        startYear = endYear;
        startMonth = endMonth;
        startDay = 1;
        updateDateDisplay();

        btnPickStart.setOnClickListener(v -> {
            DatePickerDialog dp = new DatePickerDialog(this,
                (view, y, m, d) -> {
                    startYear = y; startMonth = m + 1; startDay = d;
                    updateDateDisplay();
                }, startYear, startMonth - 1, startDay);
            dp.show();
        });

        btnPickEnd.setOnClickListener(v -> {
            DatePickerDialog dp = new DatePickerDialog(this,
                (view, y, m, d) -> {
                    endYear = y; endMonth = m + 1; endDay = d;
                    updateDateDisplay();
                }, endYear, endMonth - 1, endDay);
            dp.show();
        });

        btnToday.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            startYear = endYear = now.get(Calendar.YEAR);
            startMonth = endMonth = now.get(Calendar.MONTH) + 1;
            startDay = endDay = now.get(Calendar.DAY_OF_MONTH);
            updateDateDisplay();
            doQuery();
        });

        btnQuery.setOnClickListener(v -> doQuery());
    }

    void updateDateDisplay() {
        tvStartDate.setText(String.format("%d/%02d/%02d", startYear, startMonth, startDay));
        tvEndDate.setText(String.format("%d/%02d/%02d", endYear, endMonth, endDay));
    }

    void doQuery() {
        tvStatus.setText("查詢中...");
        adapter.clear();
        String start = String.format("%d%02d%02d", startYear, startMonth, startDay);
        String end   = String.format("%d%02d%02d", endYear, endMonth, endDay);
        int rocStart = startYear - 1911;
        int rocEnd   = endYear - 1911;
        new FetchLottoTask(this, rocStart, rocEnd, start, end, new FetchLottoTask.Callback() {
            @Override
            public void onResult(java.util.List<LottoRecord> records) {
                runOnUiThread(() -> {
                    if (records.isEmpty()) {
                        tvStatus.setText("查無資料（可能尚未開獎或非開獎日）");
                    } else {
                        tvStatus.setText("共找到 " + records.size() + " 期");
                        adapter.setData(records);
                    }
                });
            }
            @Override
            public void onError(String msg) {
                runOnUiThread(() -> tvStatus.setText("錯誤：" + msg));
            }
        }).execute();
    }
}