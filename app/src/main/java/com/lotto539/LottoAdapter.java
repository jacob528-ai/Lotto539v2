package com.lotto539;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class LottoAdapter extends RecyclerView.Adapter<LottoAdapter.ViewHolder> {

    List<LottoRecord> data = new ArrayList<>();

    public void setData(List<LottoRecord> records) {
        data = records;
        notifyDataSetChanged();
    }

    public void clear() {
        data.clear();
        notifyDataSetChanged();
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_lotto, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        LottoRecord r = data.get(position);
        holder.tvDate.setText(r.date + "  第 " + r.period + " 期");
        holder.tvNumbers.setText(r.numbers);
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvNumbers;
        ViewHolder(View v) {
            super(v);
            tvDate    = v.findViewById(R.id.tvDate);
            tvNumbers = v.findViewById(R.id.tvNumbers);
        }
    }
}