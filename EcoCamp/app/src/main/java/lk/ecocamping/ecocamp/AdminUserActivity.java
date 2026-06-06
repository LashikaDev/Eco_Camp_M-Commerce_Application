package lk.ecocamping.ecocamp;

import android.annotation.SuppressLint;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class AdminUserActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private TextInputEditText editText1, editText2, editText3;
    private String searchedUserId;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_user);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        firestore = FirebaseFirestore.getInstance();

        //Initialize Components
        editText1 = findViewById(R.id.userDataInput1);
        editText2 = findViewById(R.id.userDataInput2);
        editText3 = findViewById(R.id.userDataInput3);
        EditText searchEditText = findViewById(R.id.addProductSearchTextView);

        searchEditText.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (event.getRawX() >= (searchEditText.getRight() - searchEditText.getCompoundDrawables()[2].getBounds().width())) {
                    String query = searchEditText.getText().toString().trim();
                    if (!query.isEmpty()) {
                        searchUser(query);
                    } else {
                        Toast.makeText(this, "Please enter a search query", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
            }
            return false;
        });

        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                String query = searchEditText.getText().toString().trim();
                if (!query.isEmpty()) {
                    searchUser(query);
                } else {
                    Toast.makeText(this, "Please enter a search query", Toast.LENGTH_SHORT).show();
                }
                return true;
            }
            return false;
        });

        //Back Button
        ImageButton adminUserBackButton = findViewById(R.id.adminUserButton1);
        adminUserBackButton.setOnClickListener(v -> finish());

        Button removeButton = findViewById(R.id.userRemoveButton);
        removeButton.setOnClickListener(v -> {
            if (searchedUserId != null && !searchedUserId.isEmpty()) {
                deleteUser(searchedUserId);
            } else {
                showToast("Please search for a user first");
            }
        });

        Button disableButton = findViewById(R.id.userDisableButton);
        disableButton.setOnClickListener(v -> {
            if (searchedUserId != null && !searchedUserId.isEmpty()) {
                disableUser(searchedUserId);
            } else {
                showToast("Please search for a user first");
            }
        });
    }

    private void searchUser(String query) {
        firestore.collection("user")
                .whereEqualTo("email", query)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult().isEmpty()) {
                            editText1.setText("");
                            editText2.setText("");
                            editText3.setText("");
                            searchedUserId = null;
                            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                        } else {
                            for (QueryDocumentSnapshot document : task.getResult()) {

                                searchedUserId = document.getId();
                                String firstName = document.getString("firstName");
                                String lastName = document.getString("lastName");
                                String email = document.getString("email");

                                editText1.setText(firstName);
                                editText2.setText(lastName);
                                editText3.setText(email);
                            }
                        }
                    } else {
                        Log.d("SearchUser", "Error getting documents: ", task.getException());
                        Toast.makeText(this, "Error searching for user", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void deleteUser(String userId) {
        deleteUserFromFirestore(userId);
    }

    private void deleteUserFromFirestore(String userId) {
        firestore.collection("user").document(userId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d("DeleteUser", "User data deleted from Firestore.");
                    showSuccessToast("User account deleted successfully");

                    editText1.setText("");
                    editText2.setText("");
                    editText3.setText("");
                    searchedUserId = null;
                })
                .addOnFailureListener(e -> {
                    Log.d("DeleteUser", "Error deleting user data: ", e);
                    showToast("Failed to delete user data: " + e.getMessage());
                });
    }

    private void disableUser(String userId) {
        firestore.collection("user").document(userId)
                .update("disabled", true)
                .addOnSuccessListener(aVoid -> {
                    showSuccessToast("User account disabled successfully");
                    editText1.append(" (Disabled)");
                })
                .addOnFailureListener(e -> {
                    Log.d("DisableUser", "Error disabling user: ", e);
                    showToast("Failed to disable user: " + e.getMessage());
                });
    }

    //Custom Toast
    private void showToast(String message) {
        LayoutInflater layoutInflater = LayoutInflater.from(AdminUserActivity.this);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_1, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView1);
        toastTextView.setText(message);

        Toast toast = new Toast(AdminUserActivity.this);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }

    //Custom Toast
    private void showSuccessToast(String message) {
        LayoutInflater layoutInflater = LayoutInflater.from(AdminUserActivity.this);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_2, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView2);
        toastTextView.setText(message);

        Toast toast = new Toast(AdminUserActivity.this);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }
}