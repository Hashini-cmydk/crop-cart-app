package com.s23010538.cropcartapp;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {
    private List<Order> orderList;
    private Context context;
    private SellDatabaseHelper dbHelper;

    public OrderAdapter(List<Order> orderList, Context context) {
        this.orderList = orderList;
        this.context = context;
        this.dbHelper = new SellDatabaseHelper(context);
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.order_item, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.tvItem.setText("Item: " + order.getItem());
        holder.tvSize.setText("Size: " + order.getSize());
        holder.tvArea.setText("Area: " + order.getArea());

        if (order.getStatus().equals("accepted")) {
            holder.btnAccept.setVisibility(View.GONE);
            holder.btnReject.setVisibility(View.GONE);
            holder.btnComplete.setVisibility(View.VISIBLE);
        } else if (order.getStatus().equals("rejected")) {
            holder.btnAccept.setVisibility(View.GONE);
            holder.btnReject.setVisibility(View.GONE);
            holder.btnComplete.setVisibility(View.GONE);
        } else {
            holder.btnAccept.setVisibility(View.VISIBLE);
            holder.btnReject.setVisibility(View.VISIBLE);
            holder.btnComplete.setVisibility(View.GONE);
        }

        holder.btnAccept.setOnClickListener(v -> {
            dbHelper.updateOrderStatus(order.getId(), "accepted");
            order.setStatus("accepted");
            notifyItemChanged(position);
        });

        holder.btnReject.setOnClickListener(v -> {
            dbHelper.updateOrderStatus(order.getId(), "rejected");
            order.setStatus("rejected");
            notifyItemChanged(position);
        });

        holder.btnComplete.setOnClickListener(v -> {
            // Handle order completion if needed
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvItem, tvSize, tvArea;
        Button btnAccept, btnReject, btnComplete;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItem = itemView.findViewById(R.id.tvItem);
            tvSize = itemView.findViewById(R.id.tvSize);
            tvArea = itemView.findViewById(R.id.tvArea);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnReject = itemView.findViewById(R.id.btnReject);
            btnComplete = itemView.findViewById(R.id.btnComplete);
        }
    }

    public void updateList(List<Order> newList) {
        orderList = newList;
        notifyDataSetChanged();
    }
}