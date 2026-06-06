package lk.ecocamping.ecocamp.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import lk.ecocamping.ecocamp.R;
import lk.ecocamping.ecocamp.models.CartItem;
import lk.ecocamping.ecocamp.models.Product;

public class ProductCartAdapter extends RecyclerView.Adapter<ProductCartAdapter.CartViewHolder> {

    private final Context context;
    private final List<CartItem> cartItemList;
    private final CartUpdateListener cartUpdateListener;

    public ProductCartAdapter(Context context, List<CartItem> cartItemList, CartUpdateListener cartUpdateListener) {
        this.context = context;
        this.cartItemList = cartItemList;
        this.cartUpdateListener = cartUpdateListener;
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productName;
        TextView productDuration;
        TextView productPrice;
        TextView productRentDate;
        TextView productQty;
        ImageView productRemove;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.productImageView);
            productName = itemView.findViewById(R.id.productNameText1);
            productDuration = itemView.findViewById(R.id.productDurationText);
            productPrice = itemView.findViewById(R.id.productPriceText);
            productRentDate = itemView.findViewById(R.id.productDateText);
            productQty = itemView.findViewById(R.id.productQtyText);
            productRemove = itemView.findViewById(R.id.imageView3);
        }
    }

    public interface CartUpdateListener {
        void onCartUpdated();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem cartItem = cartItemList.get(position);
        Product product = cartItem.getProduct();

        holder.productName.setText(product.getProductName());
        holder.productQty.setText(String.format("QTY :%s", (cartItem.getQuantity())));
        holder.productPrice.setText(String.format("Rs.%s", product.getProductPrice()));
        holder.productRemove.setOnClickListener(v -> removeItem(cartItem, position));

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
        String startDate = cartItem.getStartDate();
        String endDate = cartItem.getEndDate();

        if (startDate.equals("00-00-0000") || endDate.equals("00-00-0000") || startDate.isEmpty() || endDate.isEmpty()) {
            holder.productRentDate.setVisibility(View.GONE);
            holder.productDuration.setText("Duration(In Days)");
        } else {
            try {
                Date start = dateFormat.parse(startDate);
                Date end = dateFormat.parse(endDate);

                //Calculate Duration In Days
                long duration = (end.getTime() - start.getTime()) / (1000 * 60 * 60 * 24);

                if (duration < 0) {
                    holder.productDuration.setText("Invalid Date Range");
                } else {
                    holder.productDuration.setText(String.format(Locale.getDefault(), "Duration(In Days) : %d", duration));
                }
                holder.productRentDate.setText(String.format("From: %s To: %s", startDate, endDate));
                holder.productRentDate.setVisibility(View.VISIBLE);
            } catch (Exception e){
                e.printStackTrace();
                holder.productDuration.setText("Duration(In Days)");
            }
        }

        Glide.with(context)
                .load("https://firebasestorage.googleapis.com/v0/b/ecocamp-9d963.firebasestorage.app/o/"+product.getProductImage()+"?alt=media")
                .placeholder(R.drawable.product_image_1)
                .into(holder.productImage);
    }

    private void removeItem(CartItem cartItem, int position) {
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        firestore.collection("user")
                .document(currentUserId)
                .collection("cart")
                .document(cartItem.getCartDocumentId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    cartItemList.remove(position);
                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, cartItemList.size());

                    if (cartUpdateListener != null) {
                        cartUpdateListener.onCartUpdated();
                    }

                    showSuccessToast("Item removed from cart");
                })
                .addOnFailureListener(e -> showToast("Failed to remove item"));
    }

    @Override
    public int getItemCount() {
        return cartItemList.size();
    }

    //Custom Toast
    private void showToast(String message) {

        LayoutInflater layoutInflater = LayoutInflater.from(context);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_1, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView1);
        toastTextView.setText(message);

        Toast toast = new Toast(context);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }

    //Custom Toast
    private void showSuccessToast(String message) {

        LayoutInflater layoutInflater = LayoutInflater.from(context);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_2, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView2);
        toastTextView.setText(message);

        Toast toast = new Toast(context);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }
}
