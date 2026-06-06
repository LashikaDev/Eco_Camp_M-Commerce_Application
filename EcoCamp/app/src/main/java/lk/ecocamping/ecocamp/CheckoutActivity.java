package lk.ecocamping.ecocamp;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import lk.ecocamping.ecocamp.models.CartItem;
import lk.ecocamping.ecocamp.models.ProfileDatabaseHelper;
import lk.payhere.androidsdk.PHConfigs;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.StatusResponse;

public class CheckoutActivity extends AppCompatActivity {

    private static final int PAYHERE_REQUEST = 1;
    private EditText checkoutFirstName, checkoutLastName, checkoutEmail, checkoutMobile;
    private EditText checkoutPostalCode, checkoutCity, checkoutProvince, checkoutAddress;
    private String firstName, lastName, email, mobile, postalCode, city, province, address;
    private String checkoutTotalAmount, checkoutTotalQuantity, checkoutTotalSecurityDeposit;
    private final String orderId = generateOrderID();
    private String selectedShippingMethod = "";
    private ArrayList<CartItem> cartItems;

    private FirebaseFirestore firestore;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_checkout);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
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

        //Initialize Text Input
        checkoutFirstName = findViewById(R.id.checkoutFirstNameInput);
        checkoutLastName  = findViewById(R.id.checkoutLastNameInput);
        checkoutEmail = findViewById(R.id.checkoutEmailInput);
        checkoutMobile = findViewById(R.id.checkoutMobileInput);
        checkoutPostalCode = findViewById(R.id.checkoutPostalCodeInput);
        checkoutCity = findViewById(R.id.checkoutCityInput);
        checkoutProvince = findViewById(R.id.checkoutProvinceInput);
        checkoutAddress = findViewById(R.id.checkoutAddressInput);

        //Initialize Button
        Button checkoutPlaceOrder = findViewById(R.id.placeOrderButton);
        ImageButton checkoutBackButton = findViewById(R.id.checkoutBackButton);
        CheckBox checkoutInfoCheckBox = findViewById(R.id.informationCheckBox);
        RadioGroup shippingRadioGroup = findViewById(R.id.radioGroup);

        //Retrieve Data from the Intent
        Intent CartIntent = getIntent();
        checkoutTotalAmount = CartIntent.getStringExtra("checkoutTotalAmount");
        checkoutTotalQuantity = CartIntent.getStringExtra("checkoutTotalQuantity");
        checkoutTotalSecurityDeposit = CartIntent.getStringExtra("checkoutTotalSecurityDeposit");
        cartItems = (ArrayList<CartItem>) CartIntent.getSerializableExtra("cartItems");

        //Checkout Information Button
        checkoutInfoCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    checkoutUserData();
                } else {
                    clearInputFields();
                }
            }
        });

        //Shipping Method
        shippingRadioGroup.setOnCheckedChangeListener((group, checkedId) -> handleShippingMethodSelection(checkedId));

        //PayHere
        checkoutPlaceOrder.setOnClickListener(v -> {

            double amount = Double.parseDouble(checkoutTotalAmount);

            InitRequest req = new InitRequest();
            req.setMerchantId("1228179");
            req.setMerchantSecret("MzU4MjQ3NzM1OTE0MDQxNDk2NDQzMzE5MTczMzk2Mjc0NzA3NQ==");
            req.setCurrency("LKR");
            req.setAmount(amount);
            req.setOrderId("24589");
            req.setItemsDescription("Rent Camping Equipments");
            req.setCustom1("Payment");
            req.setCustom2("Payment");
            req.getCustomer().setFirstName("firstName");
            req.getCustomer().setLastName("lastName");
            req.getCustomer().setEmail("lashikasahan@gmail.com");
            req.getCustomer().setPhone("+94771234567");
            req.getCustomer().getAddress().setAddress("No.1, Galle Road");
            req.getCustomer().getAddress().setCity("Colombo");
            req.getCustomer().getAddress().setCountry("Sri Lanka");

            Intent intent = new Intent(CheckoutActivity.this, PHMainActivity.class);
            intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);
            PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);
            startActivityForResult(intent, PAYHERE_REQUEST);
        });

        //Back Button
        checkoutBackButton.setOnClickListener(v -> finish());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PAYHERE_REQUEST && data != null && data.hasExtra(PHConstants.INTENT_EXTRA_RESULT)) {
            PHResponse<StatusResponse> response = (PHResponse<StatusResponse>) data.getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);
            if (resultCode == Activity.RESULT_OK) {
                String msg;
                if (response != null) {
                    if (response.isSuccess()) {
                        msg = "Activity result:" + response.getData();
                        Log.i("App", msg);
                        saveOrderData();
                        clearInputFields();
                        navigateHome();
                    } else {
                        msg = "Result:" + response;
                        Log.i("App", msg);
                        clearInputFields();
                    }
                } else {
                    msg = "Result: no response";
                    Log.i("App", msg);
                    clearInputFields();
                }
            } else if (resultCode == Activity.RESULT_CANCELED) {
                if (response != null) {
                    String msg = "Result:" + response;
                    Log.i("App", msg);
                    clearInputFields();
                } else {
                    Log.i("App", "User canceled the request");
                    clearInputFields();
                }
            }
        }
    }

    //Load Data Text Input
    private void checkoutUserData() {
        if (currentUser != null) {
            String firestoreUserId = currentUser.getUid();

            ProfileDatabaseHelper dbHelper = new ProfileDatabaseHelper(this);
            Cursor cursor = dbHelper.getProfileById(firestoreUserId);

            if (cursor != null && cursor.moveToFirst()) {
                String firstName = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_FIRST_NAME));
                String lastName = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_LAST_NAME));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_EMAIL));
                String mobile = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_MOBILE));
                String postalCode = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_POSTALCODE));
                String city = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_CITY));
                String province = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_PROVINCE));
                String address = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_ADDRESS));

                checkoutFirstName.setText(firstName);
                checkoutLastName.setText(lastName);
                checkoutEmail.setText(email);
                checkoutMobile.setText(mobile);
                checkoutPostalCode.setText(postalCode);
                checkoutCity.setText(city);
                checkoutProvince.setText(province);
                checkoutAddress.setText(address);

                cursor.close();
            } else {
                showToast("User profile not found in the database.");
            }
            dbHelper.closeDatabase();
        } else {
            showToast("User not logged in.");
        }
    }

    //Shipping Method
    private void handleShippingMethodSelection(int checkedId) {

        if (checkedId == R.id.radioButton1) {
            selectedShippingMethod = "Kandy Eco Hub";
        } else if (checkedId == R.id.radioButton2) {
            selectedShippingMethod = "Matale Eco Hub";
        } else if (checkedId == R.id.radioButton3) {
            selectedShippingMethod = "Colombo Eco Hub";
        } else if (checkedId == R.id.radioButton4) {
            selectedShippingMethod = "Dambulla Eco Hub";
        }
    }

    //Clear Input Fields
    private void clearInputFields() {
        checkoutFirstName.setText("");
        checkoutLastName.setText("");
        checkoutEmail.setText("");
        checkoutMobile.setText("");
        checkoutPostalCode.setText("");
        checkoutCity.setText("");
        checkoutProvince.setText("");
        checkoutAddress.setText("");
    }

    //Generate Order Id
    public static String generateOrderID() {
        return "ORD-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    //Get All Product IDs
    private List<String> getProductIDsFromCart(List<CartItem> cartItemList) {
        List<String> productIDs = new ArrayList<>();

        for (CartItem item : cartItemList) {
            productIDs.add(item.getProductId());
        }
        return productIDs;
    }

    //Save Order Data Firestore
    private void saveOrderData() {

        firstName = checkoutFirstName.getText().toString().trim();
        lastName = checkoutLastName.getText().toString().trim();
        email = checkoutEmail.getText().toString().trim();
        mobile = checkoutMobile.getText().toString().trim();
        postalCode = checkoutPostalCode.getText().toString().trim();
        city = checkoutCity.getText().toString().trim();
        province = checkoutProvince.getText().toString().trim();
        address = checkoutAddress.getText().toString().trim();

        //User Full Name
        String userFullName = firstName+ " " +lastName;

        //User Address
        String userFullAddress = address+ ", " +city+ ", " +province+ ", " +postalCode;

        //Get the Current Date
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault());
        String orderDate = dateFormat.format(new Date());

        //Get Product IDs
        List<String> productIDs = getProductIDsFromCart(cartItems);

        Map<String, Object> orderData = new HashMap<>();
        orderData.put("orderId", orderId);
        orderData.put("name", userFullName);
        orderData.put("email", email);
        orderData.put("mobile", mobile);
        orderData.put("orderDate", orderDate);
        orderData.put("productIDs", productIDs);
        orderData.put("address", userFullAddress);
        orderData.put("shippingMethod", selectedShippingMethod);
        orderData.put("totalAmount", checkoutTotalAmount);
        orderData.put("totalSecurityDeposit", checkoutTotalSecurityDeposit);
        orderData.put("totalQuantity", checkoutTotalQuantity);

        firestore.collection("orders")
                .add(orderData)
                .addOnSuccessListener(documentReference -> showSuccessToast("Order placed successfully!"))
                .addOnFailureListener(e -> showToast("Failed to place order"));
    }

    //Navigate Home
    private void navigateHome() {
        Intent i = new Intent(CheckoutActivity.this,MainActivity.class);
        startActivity(i);
    }

    //Custom Toast
    private void showToast(String message) {

        LayoutInflater layoutInflater = LayoutInflater.from(CheckoutActivity.this);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_1, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView1);
        toastTextView.setText(message);

        Toast toast = new Toast(CheckoutActivity.this);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }

    //Custom Toast
    private void showSuccessToast(String message) {

        LayoutInflater layoutInflater = LayoutInflater.from(CheckoutActivity.this);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_2, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView2);
        toastTextView.setText(message);

        Toast toast = new Toast(CheckoutActivity.this);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }

}