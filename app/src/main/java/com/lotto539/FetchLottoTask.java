package com.lotto539;

import android.content.Context;
import android.os.AsyncTask;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class FetchLottoTask extends AsyncTask<Void, Void, List<LottoRecord>> {

    public interface Callback {
        void onResult(List<LottoRecord> records);
        void onError(String msg);
    }

    Context context;
    int rocStart, rocEnd;
    String dateStart, dateEnd;
    Callback callback;
    String errorMsg = "";

    static final String BASE_URL = "https://www.taiwanlottery.com/lotto/history/result_download/download?year=%d&type=539";

    public FetchLottoTask(Context ctx, int rocStart, int rocEnd,
                          String dateStart, String dateEnd, Callback cb) {
        this.context = ctx;
        this.rocStart = rocStart;
        this.rocEnd = rocEnd;
        this.dateStart = dateStart;
        this.dateEnd = dateEnd;
        this.callback = cb;
    }

    @Override
    protected List<LottoRecord> doInBackground(Void... voids) {
        List<LottoRecord> results = new ArrayList<>();
        try {
            for (int roc = rocStart; roc <= rocEnd; roc++) {
                String urlStr = String.format(BASE_URL, roc);
                String csv = fetchUrl(urlStr);
                if (csv == null) continue;
                parseCSV(csv, results);
            }
        } catch (Exception e) {
            errorMsg = e.getMessage();
        }
        return results;
    }

    String fetchUrl(String urlStr) {
        try {
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);
            conn.connect();
            if (conn.getResponseCode() != 200) return null;
            BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
            br.close();
            return sb.toString();
        } catch (Exception e) {
            errorMsg = e.getMessage();
            return null;
        }
    }

    void parseCSV(String csv, List<LottoRecord> results) {
        String[] lines = csv.split("\n");
        for (String line : lines) {
            if (line.contains("今彩539")) {
                String[] cols = line.split(",");
                if (cols.length < 11) continue;
                String period = cols[1].trim();
                String rawDate = cols[2].trim();
                String displayDate = convertDate(rawDate);
                String compareDate = toComparableDate(rawDate);
                if (compareDate.compareTo(dateStart) >= 0 &&
                    compareDate.compareTo(dateEnd) <= 0) {
                    StringBuilder nums = new StringBuilder();
                    for (int i = 6; i <= 10 && i < cols.length; i++) {
                        String n = cols[i].trim();
                        if (!n.isEmpty()) nums.append(n).append("  ");
                    }
                    results.add(new LottoRecord(period, displayDate, nums.toString().trim()));
                }
            }
        }
    }

    String convertDate(String rocDate) {
        try {
            if (rocDate.length() == 7) {
                int roc = Integer.parseInt(rocDate.substring(0, 3));
                String mm = rocDate.substring(3, 5);
                String dd = rocDate.substring(5, 7);
                return (roc + 1911) + "/" + mm + "/" + dd;
            }
        } catch (Exception e) {}
        return rocDate;
    }

    String toComparableDate(String rocDate) {
        try {
            if (rocDate.length() == 7) {
                int roc = Integer.parseInt(rocDate.substring(0, 3));
                return (roc + 1911) + rocDate.substring(3);
            }
        } catch (Exception e) {}
        return rocDate;
    }

    @Override
    protected void onPostExecute(List<LottoRecord> records) {
        if (!errorMsg.isEmpty() && records.isEmpty()) {
            callback.onError(errorMsg);
        } else {
            callback.onResult(records);
        }
    }
}