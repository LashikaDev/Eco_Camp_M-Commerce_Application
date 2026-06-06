package lk.ecocamping.ecocamp.navigations;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import lk.ecocamping.ecocamp.CheckoutActivity;
import lk.ecocamping.ecocamp.R;
import lk.ecocamping.ecocamp.adapter.ProductCartAdapter;
import lk.ecocamping.ecocamp.models.CartItem;
import lk.ecocamping.ecocamp.models.Product;

public class CartFragment extends Fragment implements ProductCartAdapter.CartUpdateListener {

    private TextView totalAmount, itemCount, subTotal, securityDeposit;
    private RecyclerView cartRecyclerView;
    private ProductCartAdapter cartAdapter;
    private List<CartItem> cartItemList;

    private FirebaseFirestore firestore;
    private FirebaseAuth auth;

    private String checkoutTotalAmount, checkoutTotalQuantity, checkoutTotalSecurityDeposit;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        //Initialize Firestore
        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        //Initialize Components
        itemCount = view.findViewById(R.id.qtyTextView);
        subTotal = view.findViewById(R.id.priceTextView2);
        totalAmount = view.findViewById(R.id.priceTextView4);
        securityDeposit = view.findViewById(R.id.priceTextView3);
        ImageButton cartBackButton = view.findViewById(R.id.cartBackButton);
        Button cartCheckoutButton = view.findViewById(R.id.button);

        //Set Recycler View
        cartRecyclerView = view.findViewById(R.id.cartRecyclerView);
        cartRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        cartItemList = new ArrayList<>();
        setCartItems();

        //Set Back Button
        cartBackButton.setOnClickListener(v -> {
            FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();
            FragmentTransaction transaction = fragmentManager.beginTransaction();
            transaction.replace(R.id.frame_layout_1, new ProductFragment());
            transaction.addToBackStack(null);
            transaction.commit();
        });

        //set Checkout Button
        cartCheckoutButton.setOnClickListener(v -> {
            if (cartItemList.isEmpty()) {
                showToast("Your cart is empty. Add items to proceed.");
            } else {
                navigateToCheckoutActivity();
            }
        });

        return view;
    }

    private void setCartItems() {
        String userId = auth.getCurrentUser().getUid();

        if (userId == null) {
            showToast("User not logged in");
            return;
        }

        firestore
                .collection("user")
                .document(userId)
                .collection("cart")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                         cartItemList.clear();
                         for (DocumentSnapshot doc : task.getResult()) {
                             CartItem cartItem = doc.toObject(CartItem.class);
                             if (cartItem != null) {
                             setProductDetails(cartItem);
                    }
                }
            } else {
                Log.e("CartFragment", "Error getting cart items");
            }
        });
    }

    private void setProductDetails(CartItem cartItem) {
        firestore.collection("product")
                .document(cartItem.getProductId()).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().exists()) {
                        Product product = task.getResult().toObject(Product.class);
                        if (product != null) {
                            cartItem.setProduct(product);
                            cartItemList.add(cartItem);
                            updateRecyclerView();
                            updateTotalAmount();
                        }
                    } else {
                        Log.e("CartFragment", "Product not found: " + cartItem.getProductId());
                    }
                });
    }

    @SuppressLint("NotifyDataSetChanged")
    private void updateRecyclerView() {
        if (cartAdapter == null) {
            cartAdapter = new ProductCartAdapter(getContext(), cartItemList, this);
            cartRecyclerView.setAdapter(cartAdapter);
        } else {
            cartAdapter.notifyDataSetChanged();
        }
        updateTotalAmount();
    }

    //Update Total Amount & Item Count Set
    @SuppressLint("DefaultLocale")
    private void updateTotalAmount() {

        double subtotal = 0;
        double deposit = 0;
        int totalItems = 0;

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());

        for (CartItem item : cartItemList) {

            double price = Double.parseDouble(item.getProduct().getProductPrice());
            int secDeposit = item.getSecurityDeposit();
            int quantity = item.getQuantity();
            int duration = 1;

            String startDate = item.getStartDate();
            String endDate = item.getEndDate();

            if (startDate != null && endDate != null &&
                    !startDate.equals("00-00-0000") && !endDate.equals("00-00-0000") &&
                    !startDate.isEmpty() && !endDate.isEmpty()) {
                try {
                    Date start = dateFormat.parse(startDate);
                    Date end = dateFormat.parse(endDate);

                    //Calculate Duration in Days
                    long durationInMillis = end.getTime() - start.getTime();
                    duration = (int) (durationInMillis / (1000 * 60 * 60 * 24));

                    duration = Math.max(1, duration);

                } catch (Exception e) {
                    Log.e("CartFragment", "Error calculating duration: ");
                    duration = 1;
                }
            }

            subtotal += quantity * price * duration;
            deposit += quantity * secDeposit;
            totalItems += quantity;

        }
        double total = subtotal + deposit;

        subTotal.setText(String.format("Rs. %.2f", subtotal));
        itemCount.setText(String.format("%d", totalItems));
        securityDeposit.setText(String.format("Rs. %.2f", deposit));
        totalAmount.setText(String.format("Rs. %.2f", total));

        checkoutTotalAmount = String.valueOf(total);
        checkoutTotalQuantity = String.format("%d", totalItems);
        checkoutTotalSecurityDeposit = String.format("Rs. %.2f", deposit);
    }

    @Override
    public void onCartUpdated() {
        updateTotalAmount();
    }

    private void navigateToCheckoutActivity() {

        Intent intent = new Intent(getActivity(), CheckoutActivity.class);

        intent.putExtra("checkoutTotalAmount", checkoutTotalAmount );
        intent.putExtra("checkoutTotalQuantity", checkoutTotalQuantity);
        intent.putExtra("checkoutTotalSecurityDeposit", checkoutTotalSecurityDeposit);
        intent.putExtra("cartItems", new ArrayList<>(cartItemList));
        startActivity(intent);
    }

    //Custom Toast
    private void showToast(String message) {

        LayoutInflater layoutInflater = LayoutInflater.from(requireContext());
        View toastView = layoutInflater.inflate(R.layout.custom_toast_1, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView1);
        toastTextView.setText(message);

        Toast toast = new Toast(requireContext());
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }
}