package com.cyboard.app;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MarketAdapter extends RecyclerView.Adapter<MarketAdapter.MarketViewHolder>{

    public interface MarketItemListener {
        void onMessageSeller(MarketItem item);
        void onSaveItem(MarketItem item);
    }

    private final List<MarketItem> items;
    private final MarketItemListener listener;

    public MarketAdapter(List<MarketItem> items, MarketItemListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MarketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_market, parent, false);
        return new MarketViewHolder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull MarketViewHolder holder, int position) {
        MarketItem item = items.get(position);
        holder.bind(item, listener);
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public static class MarketViewHolder extends RecyclerView.ViewHolder{
        private final ImageView ivItemImage;
        private final TextView tvPrice;
        private final TextView tvCondition;
        private final TextView tvAddress;
        private final TextView tvSold;
        private final Button btnMessageSeller;
        private final Button btnSaveItem;

        public MarketViewHolder(@NonNull View itemView) {
            super(itemView);

            ivItemImage = itemView.findViewById(R.id.ivItemImage);
            tvPrice = itemView.findViewById(R.id.tvItemPrice);
            tvCondition = itemView.findViewById(R.id.tvItemCondition);
            tvAddress = itemView.findViewById(R.id.tvItemAddress);
            tvSold = itemView.findViewById(R.id.tvItemSold);
            btnMessageSeller = itemView.findViewById(R.id.btnMessageSeller);
            btnSaveItem = itemView.findViewById(R.id.btnSaveItem);
        }

        public void bind(MarketItem item, MarketItemListener listener){
            if (item == null) {
                return;
            }
            tvPrice.setText("$" + String.format("%.2f", item.getPrice()));
            tvCondition.setText("Condition: " + item.getItemCondition());
            tvAddress.setText("Address: " + item.getAddress());
            tvSold.setText(item.isSold() ? "SOLD" : "Available");


            btnMessageSeller.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onMessageSeller(item);
                }
            });

            btnSaveItem.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSaveItem(item);
                }
            });

        }





    }

}
