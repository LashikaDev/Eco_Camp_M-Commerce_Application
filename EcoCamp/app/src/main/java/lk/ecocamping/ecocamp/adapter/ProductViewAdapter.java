package lk.ecocamping.ecocamp.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import lk.ecocamping.ecocamp.ProductActivity;
import lk.ecocamping.ecocamp.R;
import lk.ecocamping.ecocamp.models.Product;

public class ProductViewAdapter extends RecyclerView.Adapter<ProductViewAdapter.ProductViewHolder>{

    private List<Product> productList;

    public ProductViewAdapter(List<Product> productList) {
        this.productList = productList;
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {

        ImageView rentItemImage;
        TextView  rentItemName;
        TextView  rentItemPrice;
        RatingBar rentItemRating;
        Button rentItemButton;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            rentItemImage = itemView.findViewById(R.id.rentItemImageView);
            rentItemName = itemView.findViewById(R.id.rentItemNameText);
            rentItemPrice = itemView.findViewById(R.id.rentItemPriceText);
            rentItemRating = itemView.findViewById(R.id.rentItemRatingBar);
            rentItemButton = itemView.findViewById(R.id.rentItemButton);
        }
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.item_rent,parent,false);
        return new ProductViewHolder(view);

    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {

        Product product = productList.get(position);
        float finalRating = 4.5f;

        //Bind Data
        holder.rentItemName.setText(product.getProductName());
        holder.rentItemPrice.setText(product.getProductPrice());
        holder.rentItemRating.setRating(finalRating);

        //Load Image
        Glide.with(holder.itemView.getContext())
                .load("https://firebasestorage.googleapis.com/v0/b/ecocamp-9d963.firebasestorage.app/o/"+product.getProductImage()+"?alt=media")
                .placeholder(R.drawable.product_image_4)
                .into(holder.rentItemImage);

        holder.rentItemButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), ProductActivity.class);

                intent.putExtra("productId", product.getProductId());
                intent.putExtra("productName", product.getProductName());
                intent.putExtra("productDescription", product.getProductDescription());
                intent.putExtra("productPrice", product.getProductPrice());
                intent.putExtra("productImage", product.getProductImage());
                intent.putExtra("productRating", finalRating);
                intent.putExtra("productQuantity", product.getProductQuantity());

                v.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }
}
