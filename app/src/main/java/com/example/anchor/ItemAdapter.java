package com.example.anchor;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ViewHolder> {

    private ArrayList<Item> items;

    public interface OnItemClickListener {
        void onItemClick(Item item);
    }

    private OnItemClickListener listener;

    public ItemAdapter(ArrayList<Item> items,
                       OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ItemAdapter.ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_product, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ItemAdapter.ViewHolder holder, int position) {

        Item item = items.get(position);

        // إعادة ضبط الصور أولًا لمنع ظهور صورة منتج آخر
        holder.productImage.setImageDrawable(null);
        holder.productImage.setVisibility(View.GONE);
        holder.productEmoji.setVisibility(View.VISIBLE);

        // عرض الصورة التي اختارها صاحب المنتج
        String imageUri = item.getImageUri();

        if (imageUri != null && !imageUri.trim().isEmpty()) {

            try {
                holder.productImage.setImageURI(Uri.parse(imageUri));

                if (holder.productImage.getDrawable() != null) {
                    holder.productImage.setVisibility(View.VISIBLE);
                    holder.productEmoji.setVisibility(View.GONE);
                }

            } catch (Exception e) {
                holder.productImage.setVisibility(View.GONE);
                holder.productEmoji.setVisibility(View.VISIBLE);
            }
        }

        holder.productEmoji.setText(item.getEmoji());
        holder.productName.setText(item.getName());
        holder.productCategory.setText(item.getCategory());

        holder.detailsButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void updateItems(ArrayList<Item> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        ImageView productImage;
        TextView productEmoji;
        TextView productName;
        TextView productCategory;
        Button detailsButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            productImage = itemView.findViewById(R.id.productImage);
            productEmoji = itemView.findViewById(R.id.productEmoji);
            productName = itemView.findViewById(R.id.productName);
            productCategory = itemView.findViewById(R.id.productCategory);
            detailsButton = itemView.findViewById(R.id.detailsButton);
        }
    }
}