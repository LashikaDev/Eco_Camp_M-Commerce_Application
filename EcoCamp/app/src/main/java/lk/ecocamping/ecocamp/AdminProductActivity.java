package lk.ecocamping.ecocamp;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;

public class AdminProductActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private StorageReference storageReference;

    private TextInputEditText productNameInput, productDescriptionInput, productQuantityInput, productImageInput, productPriceInput;
    private static final int PICK_IMAGE_REQUEST = 1;
    private Spinner productCategoryInput;
    private Uri imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_product);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Initialize Firestore and Storage
        firestore = FirebaseFirestore.getInstance();
        storageReference = FirebaseStorage.getInstance().getReference();

        Button addProductImageButton1 = findViewById(R.id.addProductImageButton);
        addProductImageButton1.setOnClickListener(v -> uploadImage());

        Button addProductImageButton2 = findViewById(R.id.addProductImageButton2);
        addProductImageButton2.setOnClickListener(v -> openFileChooser());

        Button addProductFirestoreButton = findViewById(R.id.addProductButton);
        addProductFirestoreButton.setOnClickListener(v -> saveProductToFirestore());

        //Initialize Input Fields
        productNameInput = findViewById(R.id.addProductInput1);
        productImageInput= findViewById(R.id.addProductInput3);
        productDescriptionInput = findViewById(R.id.addProductInput2);
        productCategoryInput = findViewById(R.id.addProductSpinner);
        productQuantityInput = findViewById(R.id.addProductInput4);
        productPriceInput = findViewById(R.id.addProductInput5);
        productImageInput.setEnabled(false);

        //Setup Category
        setupCategorySpinner();

        //Back Button
        ImageButton adminProductBackButton = findViewById(R.id.adminProductButton1);
        adminProductBackButton.setOnClickListener(v -> finish());
    }

    //Select Image
    private void openFileChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
        }
    }

    //Upload Image
    private void uploadImage() {
        if (imageUri != null) {
            StorageReference fileReference = storageReference.child("product_image_" + System.currentTimeMillis() + ".jpg");
            fileReference.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> fileReference.getDownloadUrl().addOnSuccessListener(uri -> {
                        String fullUrl = uri.toString();
                        String productImageUrl = extractImagePath(fullUrl);
                        productImageInput.setText(productImageUrl);
                    }))
                    .addOnFailureListener(e -> showToast("Upload failed"));
        } else {
            showToast("No file selected");
        }
    }

    private void saveProductToFirestore() {
        String productName = productNameInput.getText().toString();
        String productDescription = productDescriptionInput.getText().toString();
        String productPrice = productPriceInput.getText().toString();
        String productCategory = productCategoryInput.getSelectedItem().toString();
        String productQuantity = productQuantityInput.getText().toString();
        String productImageUrl = productImageInput.getText().toString();

        Map<String, Object> productMap = new HashMap<>();
        productMap.put("productName",productName);
        productMap.put("productDescription",productDescription);
        productMap.put("productCategory",productCategory);
        productMap.put("productImageUrl",productImageUrl);
        productMap.put("productPrice",productPrice);
        productMap.put("productQuantity",productQuantity);

        firestore.collection("product")
                .add(productMap)
                .addOnSuccessListener(documentReference -> {

                    String productId = documentReference.getId();
                    productMap.put("productId",productId);
                    documentReference.set(productMap)
                            .addOnSuccessListener(aVoid -> {
                                showSuccessToast("Product added successfully");
                                clearForm();
                            })
                            .addOnFailureListener(e -> showToast("Error adding product"));
                })
                .addOnFailureListener(e -> {
                    showToast("Error adding product");
                    clearForm();
                });
    }

    //Setup Spinners
    private void setupCategorySpinner(){

        String[] category = {"Product Category","Shelter", "Apparel","Furniture","Backpack","Drinkware","Kitchen","Lighting","Other"};

        ArrayAdapter<String> categoryArrayAdapter = new ArrayAdapter<> (AdminProductActivity.this, R.layout.custom_spinner_item, category);
        categoryArrayAdapter.setDropDownViewResource(R.layout.custom_spinner_menu);
        productCategoryInput.setAdapter(categoryArrayAdapter);

    }

    //Clear Text Input
    private void clearForm() {
        productNameInput.setText("");
        productImageInput.setText("");
        productDescriptionInput.setText("");
        productQuantityInput.setText("");
        productPriceInput.setText("");
        productCategoryInput.setSelection(0);
        imageUri = null;
    }

    //Extract Url
    public String extractImagePath(String fullUrl) {
        String[] parts = fullUrl.split("/o/");
        if (parts.length > 1) {
            String filePathWithParams = parts[1];
            String[] filePathParts = filePathWithParams.split("\\?");
            if (filePathParts.length > 0) {
                return filePathParts[0];
            }
        }
        return null;
    }

    //Custom Toast
    private void showToast(String message) {

        LayoutInflater layoutInflater = LayoutInflater.from(AdminProductActivity.this);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_1, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView1);
        toastTextView.setText(message);

        Toast toast = new Toast(AdminProductActivity.this);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }

    //Custom Toast
    private void showSuccessToast(String message) {

        LayoutInflater layoutInflater = LayoutInflater.from(AdminProductActivity.this);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_2, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView2);
        toastTextView.setText(message);

        Toast toast = new Toast(AdminProductActivity.this);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }
}