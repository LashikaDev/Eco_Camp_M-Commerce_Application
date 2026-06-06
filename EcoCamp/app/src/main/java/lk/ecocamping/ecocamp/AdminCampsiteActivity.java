package lk.ecocamping.ecocamp;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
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

public class AdminCampsiteActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private StorageReference storageReference;

    private TextInputEditText campsiteNameInput, campsiteDescriptionInput, campsiteImageInput, campsiteContactInput, campsiteReviewInput, campsiteWebUrlInput ;
    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_campsite);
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

        Button addCampsiteImageButton1 = findViewById(R.id.addCampsiteImageButton);
        addCampsiteImageButton1.setOnClickListener(v -> uploadImage());

        Button addCampsiteImageButton2 = findViewById(R.id.addCampsiteImageButton2);
        addCampsiteImageButton2.setOnClickListener(v -> openFileChooser());

        Button addCampsiteFirestoreButton = findViewById(R.id.addCampsiteButton);
        addCampsiteFirestoreButton.setOnClickListener(v -> saveCampsiteToFirestore());

        //Initialize Input Fields
        campsiteNameInput = findViewById(R.id.addCampsiteInput1);
        campsiteImageInput= findViewById(R.id.addCampsiteInput3);
        campsiteDescriptionInput = findViewById(R.id.addCampsiteInput2);
        campsiteContactInput = findViewById(R.id.addCampsiteInput4);
        campsiteWebUrlInput = findViewById(R.id.addCampsiteInput5);
        campsiteReviewInput = findViewById(R.id.addCampsiteInput6);
        campsiteImageInput.setEnabled(false);

        //Back Button
        ImageButton adminCampsiteBackButton = findViewById(R.id.adminCampsiteButton1);
        adminCampsiteBackButton.setOnClickListener(v -> finish());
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
            StorageReference fileReference = storageReference.child("camping_image_" + System.currentTimeMillis() + ".jpg");
            fileReference.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> fileReference.getDownloadUrl().addOnSuccessListener(uri -> {
                        String fullUrl = uri.toString();
                        String campsiteImageUrl = extractImagePath(fullUrl);
                        campsiteImageInput.setText(campsiteImageUrl);
                    }))
                    .addOnFailureListener(e -> showToast("Upload failed"));
        } else {
            showToast("No file selected");
        }
    }

    private void saveCampsiteToFirestore() {
        String campsiteName = campsiteNameInput.getText().toString();
        String campsiteDescription = campsiteDescriptionInput.getText().toString();
        String campsiteContact =  campsiteContactInput.getText().toString();
        String campsiteReview = campsiteReviewInput.getText().toString();
        String campsiteWebUrl = campsiteWebUrlInput.getText().toString();
        String campsiteImageUrl = campsiteImageInput.getText().toString();

        Map<String, Object> campsiteMap = new HashMap<>();
        campsiteMap.put("campsiteName",campsiteName);
        campsiteMap.put("campsiteDescription",campsiteDescription);
        campsiteMap.put("campsiteContact",campsiteContact);
        campsiteMap.put("campsiteImageUrl",campsiteImageUrl);
        campsiteMap.put("campsiteWebUrl",campsiteWebUrl);
        campsiteMap.put("campsiteReview",campsiteReview);

        firestore.collection("campsite")
                .add(campsiteMap)
                .addOnSuccessListener(documentReference -> {
                    showSuccessToast("Product added successfully");
                    clearForm();
                })
                .addOnFailureListener(e -> {
                    showToast("Error adding product");
                    clearForm();
                });
    }

    //Clear Text Input
    private void clearForm() {
        campsiteNameInput.setText("");
        campsiteImageInput.setText("");
        campsiteDescriptionInput.setText("");
        campsiteContactInput.setText("");
        campsiteWebUrlInput.setText("");
        campsiteReviewInput.setText("");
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

        LayoutInflater layoutInflater = LayoutInflater.from(AdminCampsiteActivity.this);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_1, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView1);
        toastTextView.setText(message);

        Toast toast = new Toast(AdminCampsiteActivity.this);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }

    //Custom Toast
    private void showSuccessToast(String message) {

        LayoutInflater layoutInflater = LayoutInflater.from(AdminCampsiteActivity.this);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_2, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView2);
        toastTextView.setText(message);

        Toast toast = new Toast(AdminCampsiteActivity.this);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }
}
