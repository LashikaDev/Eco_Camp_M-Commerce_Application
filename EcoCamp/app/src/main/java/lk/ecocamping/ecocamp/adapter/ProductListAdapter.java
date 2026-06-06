package lk.ecocamping.ecocamp.adapter;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.util.Log;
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

import java.util.ArrayList;
import java.util.List;

import lk.ecocamping.ecocamp.ProductActivity;
import lk.ecocamping.ecocamp.R;
import lk.ecocamping.ecocamp.models.Product;

public class ProductListAdapter extends RecyclerView.Adapter<ProductListAdapter.ProductListHolder> {

    public List<Product> productList;
    private List<Product> originalList;

    public ProductListAdapter(List<Product> productList) {
        this.productList = new ArrayList<>(productList);
        this.originalList = new ArrayList<>(productList);
    }

    public static class ProductListHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productName;
        TextView productDescription;
        TextView productPrice;
        RatingBar productRating;
        Button productViewButton;

        public ProductListHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.productImageView1);
            productName = itemView.findViewById(R.id.productNameText1);
            productDescription = itemView.findViewById(R.id.productDetalisText1);
            productPrice = itemView.findViewById(R.id.productPriceText1);
            productRating = itemView.findViewById(R.id.productRatingBar1);
            productViewButton = itemView.findViewById(R.id.productViewButton1);
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    public void updateProducts(List<Product> newProducts) {
        this.productList = new ArrayList<>(newProducts);
        this.originalList = new ArrayList<>(newProducts);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductListHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.item_product,parent,false);
        return new ProductListHolder(view);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull ProductListHolder holder, int position) {
        Product product = productList.get(position);
        //Bind Data
        holder.productName.setText(product.getProductName());
        holder.productDescription.setText(product.getProductDescription());
        holder.productPrice.setText("Rs." + product.getProductPrice()+" / DAY");

        Glide.with(holder.itemView.getContext())
                .load("https://firebasestorage.googleapis.com/v0/b/ecocamp-9d963.firebasestorage.app/o/"+product.getProductImage()+"?alt=media")
                .placeholder(R.drawable.product_image_4)
                .into(holder.productImage);

        float rating = 0f;
        try {
            if (product.getProductRating() != null && !product.getProductRating().isEmpty()) {
                rating = Float.parseFloat(product.getProductRating());
            }
        } catch (NumberFormatException e) {
            Log.e("ProductListAdapter", "Error parsing rating");
        }

        float finalRating = rating;
        holder.productRating.setRating(rating);

        holder.productViewButton.setOnClickListener(new View.OnClickListener() {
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

    @SuppressLint("NotifyDataSetChanged")
    public void searchedProduct(String query) {
        if (query.isEmpty()) {
            productList = new ArrayList<>(originalList);
        } else {
            List<Product> searchedList = new ArrayList<>();
            String lowerCaseQuery = query.toLowerCase();

            for (Product product : originalList) {
                if (product.getProductName().toLowerCase().contains(lowerCaseQuery)) {
                    searchedList.add(product);
                }
            }
            productList = searchedList;
        }
        notifyDataSetChanged();
    }

    //Sorting Products
    @SuppressLint("NotifyDataSetChanged")
    public void sortProducts(String sortingOption) {
        switch (sortingOption) {
            case "Price Low to High":
                productList.sort((product1, product2) -> {
                    double price1 = Double.parseDouble(product1.getProductPrice().replaceAll("[^\\d.]", ""));
                    double price2 = Double.parseDouble(product2.getProductPrice().replaceAll("[^\\d.]", ""));
                    return Double.compare(price1, price2);
                });
                break;
            case "Price High to Low":
                productList.sort((product1, product2) -> {
                    double price1 = Double.parseDouble(product1.getProductPrice().replaceAll("[^\\d.]", ""));
                    double price2 = Double.parseDouble(product2.getProductPrice().replaceAll("[^\\d.]", ""));
                    return Double.compare(price2, price1);
                });
                break;
            case "Default Sorting":
            default:
                productList = new ArrayList<>(originalList);
                break;
        }
        notifyDataSetChanged();
    }

    //Category Products
    @SuppressLint("NotifyDataSetChanged")
    public void filterByCategory(String category, String currentSearchQuery) {
        List<Product> filteredList = new ArrayList<>();

        for (Product product : originalList) {
            boolean matchesQuery = product.getProductName().toLowerCase().contains(currentSearchQuery.toLowerCase());
            boolean matchesCategory = category.equals("All") || product.getProductCategory().equals(category);

            if (matchesQuery && matchesCategory) {
                filteredList.add(product);
            }
        }
        productList = filteredList;
        notifyDataSetChanged();
    }
}

