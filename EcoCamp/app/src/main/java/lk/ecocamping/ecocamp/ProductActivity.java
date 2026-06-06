package lk.ecocamping.ecocamp;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.StrikethroughSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

public class ProductActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private FirebaseUser currentUser;

    private TextView productName, productDescription, productPrice, productOldPrice,
            productDescriptionView, productSecurityDeposite, productInStock, productQuantity,
            startSelectedDate, endSelectedDate;
    private final Calendar startDateCalendar = Calendar.getInstance();
    private Button decrementButton, incrementButton;
    private ImageView productImage;
    private RatingBar productRatingView;
    private boolean isStartDateSelected = true;
    private boolean isExpanded = false;
    private int quantity = 1;
    private int maxQuantity;
    private String id;
    private float securityDeposit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Initialize Firestore
        firestore = FirebaseFirestore.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();
        currentUser = auth.getCurrentUser();

        //Initialize Components
        productImage = findViewById(R.id.productView);
        productName = findViewById(R.id.productTextView1);
        productDescription = findViewById(R.id.productTextView4);
        productPrice = findViewById(R.id.productTextView2);
        productOldPrice = findViewById(R.id.productTextView10);
        productRatingView = findViewById(R.id.productViewRatingBar);
        productDescriptionView  = findViewById(R.id.productTextView5);
        productSecurityDeposite = findViewById(R.id.productTextView8);

        //Initialize Button
        ImageButton shopContactButton = findViewById(R.id.shopContactButton);
        ImageButton productBackButton = findViewById(R.id.productBackButton);
        Button productRentButton = findViewById(R.id.productRentButton);
        Button productAddCartButton = findViewById(R.id.productAddCartButton);
        
        //Rent Duration Components
        Button pickDateButton = findViewById(R.id.pickDateButton);
        startSelectedDate = findViewById(R.id.startSelectedDate);
        endSelectedDate = findViewById(R.id.endSelectedDate);

        //Rent Quantity Components
        productQuantity = findViewById(R.id.productTextView6);
        productInStock = findViewById(R.id.productTextView7);
        decrementButton = findViewById(R.id.decrementButton);
        incrementButton = findViewById(R.id.incrementButton);

        //Pick Start Date & End Date
        pickDateButton.setOnClickListener(v -> showDatePicker());

        //Set Product Quantity
        setProductQuantity();

        //Set Product Details
        setProductDetails();

        //Set Back Button
        productBackButton.setOnClickListener(v -> finish());

        //Set Read More Button
        productDescriptionView.setOnClickListener(v -> toggleDescription());

        //Set Contact Button
        shopContactButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            Uri uri = Uri.parse("tel:0112333444");
            intent.setData(uri);
            startActivity(intent);
        });

        //Set Rent Now Button
        productRentButton.setOnClickListener(v -> saveToFirestore(true));

        //Set Add to Cart Button
        productAddCartButton.setOnClickListener(v -> saveToFirestore(false));
    }

    //Set Product Details
    @SuppressLint({"SetTextI18n", "DefaultLocale"})
    private void setProductDetails() {
        Intent intent = getIntent();
        if (intent != null) {
            id = intent.getStringExtra("productId");
            String name = intent.getStringExtra("productName");
            String description = intent.getStringExtra("productDescription");
            String price = intent.getStringExtra("productPrice");
            String image = intent.getStringExtra("productImage");
            String stock = intent.getStringExtra("productQuantity");
            float rating = intent.getFloatExtra("productRating", 0);

            //Set Data to Views
            productName.setText(name);
            productDescription.setText(description);
            productPrice.setText(price + "/=");
            productRatingView.setRating(rating);
            productInStock.setText("In Stock : " + stock);

            Glide.with(ProductActivity.this)
                    .load("https://firebasestorage.googleapis.com/v0/b/ecocamp-9d963.firebasestorage.app/o/"+image+"?alt=media")
                    .placeholder(R.drawable.product_image_1)
                    .into(productImage);

            //Set Old Price
            float itemNowPrice = Float.parseFloat(price);
            float itemOldPrice = itemNowPrice * 0.20f + itemNowPrice;
            SpannableString strikethroughPrice = new SpannableString(String.format("%06.2f",itemOldPrice));
            strikethroughPrice.setSpan(new StrikethroughSpan(), 0, strikethroughPrice.length(), 0);
            productOldPrice.setText(strikethroughPrice);

            //Set Security Deposite
            securityDeposit = (float) (itemNowPrice * 2.5);
            productSecurityDeposite.setText("Rs."+String.format("%06.2f", securityDeposit)+"/=");

            //Set Max Quantity
            maxQuantity = Integer.parseInt(stock);

        }
    }

    //Save Item To Firestore
    private void saveToFirestore(boolean shouldNavigate) {

        if (currentUser == null) {
            showToast("User not logged in.");
            return;
        }

        String userId = currentUser.getUid();

        HashMap<String, Object> cartItemData = new HashMap<>();
        cartItemData.put("productId", id);
        cartItemData.put("securityDeposit", securityDeposit);
        cartItemData.put("quantity", quantity);

        String startDate = startSelectedDate.getText().toString().trim();
        String endDate = endSelectedDate.getText().toString().trim();
        cartItemData.put("startDate", startDate);
        cartItemData.put("endDate", endDate);

        if (startDate.equals("00-00-0000")) {
            showToast("Please Select Start Date.");
        } else if (endDate.equals("00-00-0000")) {
            showToast("Please Select End Date.");
        } else {
            //Add the cart Item to the User's Cart Collection
            firestore.collection("user")
                    .document(userId)
                    .collection("cart")
                    .add(cartItemData)
                    .addOnSuccessListener(documentReference -> {
                        //Cart Document Id Add
                        String cartDocId = documentReference.getId();
                        documentReference.update("cartDocumentId", cartDocId)
                                .addOnSuccessListener(aVoid -> showSuccessToast("Product added to cart."))
                                .addOnFailureListener(e -> showToast("Error updating cartDocumentID."));

                        showSuccessToast("Product added to cart.");
                        if (shouldNavigate) {
                            navigateToCartFragment();
                        }
                    })
                    .addOnFailureListener(e -> showToast("Error added to cart."));
        }
    }

    private void navigateToCartFragment() {
        Intent intent = new Intent(ProductActivity.this, MainActivity.class);
        intent.putExtra("openFragment", "cart");
        startActivity(intent);
        finish();
    }

    //Set Product Quantity
    private void setProductQuantity() {
        productQuantity.setText(String.valueOf(quantity));

        //Decrease Quantity
        decrementButton.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                productQuantity.setText(String.valueOf(quantity));
            }
        });

        //Increase Quantity
        incrementButton.setOnClickListener(v -> {
            if (quantity < maxQuantity) {
                quantity++;
                productQuantity.setText(String.valueOf(quantity));
            }
        });
    }

    //Show Date Picker
    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                R.style.CustomDatePickerDialog,
                null,
                year, month, day
        );

        if (isStartDateSelected) {
            datePickerDialog.getDatePicker().setMinDate(calendar.getTimeInMillis());
        } else {
            datePickerDialog.getDatePicker().setMinDate(startDateCalendar.getTimeInMillis());
        }

        datePickerDialog.setOnShowListener(dialog -> {
            datePickerDialog.getButton(DialogInterface.BUTTON_POSITIVE).setVisibility(View.GONE);
            datePickerDialog.getButton(DialogInterface.BUTTON_NEGATIVE).setVisibility(View.GONE);
        });

        datePickerDialog.getDatePicker().init(year, month, day, (view, selectedYear, selectedMonth, selectedDay) -> {
            //Format Selected Date
            String formattedMonth = String.format(Locale.getDefault(), "%02d", selectedMonth + 1);
            String formattedDay = String.format(Locale.getDefault(), "%02d", selectedDay);
            String selectedDate = formattedDay + "-" + formattedMonth + "-" + selectedYear;

            //Set Date
            if (isStartDateSelected) {
                startSelectedDate.setText(selectedDate);
                isStartDateSelected = false;
                startDateCalendar.set(selectedYear, selectedMonth, selectedDay);
            } else {
                endSelectedDate.setText(selectedDate);
                isStartDateSelected = true;
            }
            datePickerDialog.dismiss();
        });
        datePickerDialog.show();
    }

    //Description Read More
    private void toggleDescription() {
        if (isExpanded) {
            productDescription.setMaxLines(3);
            productDescriptionView.setText(getString(R.string.product_read_more));
        } else {
            // Expand the description
            productDescription.setMaxLines(Integer.MAX_VALUE);
            productDescriptionView.setText(getString(R.string.product_read_less));
        }
        isExpanded = !isExpanded;
    }

    //Custom Toast
    private void showToast(String message) {

        LayoutInflater layoutInflater = LayoutInflater.from(ProductActivity.this);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_1, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView1);
        toastTextView.setText(message);

        Toast toast = new Toast(ProductActivity.this);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }

    //Custom Toast
    private void showSuccessToast(String message) {

        LayoutInflater layoutInflater = LayoutInflater.from(ProductActivity.this);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_2, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView2);
        toastTextView.setText(message);

        Toast toast = new Toast(ProductActivity.this);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }

}
