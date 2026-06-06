package lk.ecocamping.ecocamp.navigations;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import android.provider.MediaStore;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import lk.ecocamping.ecocamp.R;
import lk.ecocamping.ecocamp.SignInActivity;
import lk.ecocamping.ecocamp.models.ProfileDatabaseHelper;

public class ProfileFragment extends Fragment {

    private ProfileDatabaseHelper dbHelper;
    private boolean isProfileExists = false;
    private String profileId = "";
    private String imagePath = "";
    private String userId = "";
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int CAPTURE_IMAGE_REQUEST = 2;
    private Uri capturedImageUri;


    private EditText profileFirstName, profileLastName, profileEmail, profileMobile;
    private EditText profilePostalCode, profileCity, profileProvince, profileAddress;
    private Button profileImageButton, profileDataSaveButton;
    private ImageView profileImageView;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        //Initialize Button
        ImageButton profileBackButton = view.findViewById(R.id.profileButton1);
        ImageButton profileEditButton = view.findViewById(R.id.profileButton2);
        profileImageView = view.findViewById(R.id.profileImageView1);
        profileImageButton = view.findViewById(R.id.profileButton3);
        profileDataSaveButton = view.findViewById(R.id.profileButton4);

        //Initialize Text Input
        profileFirstName = view.findViewById(R.id.profileInput1);
        profileLastName  = view.findViewById(R.id.profileInput2);
        profileEmail = view.findViewById(R.id.profileInput3);
        profileMobile = view.findViewById(R.id.profileInput4);
        profilePostalCode = view.findViewById(R.id.profileInput5);
        profileCity = view.findViewById(R.id.profileInput6);
        profileProvince = view.findViewById(R.id.profileInput7);
        profileAddress = view.findViewById(R.id.profileInput8);

        //Disable Text Input
        disableTextinput();

        //Initialize the Database Helper
        dbHelper = new ProfileDatabaseHelper(requireContext());

        //Initialize Firebase Auth
        FirebaseAuth mAuth = FirebaseAuth.getInstance();

        //Get Sign-In User
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            userId = currentUser.getUid();
            checkProfileExists(userId);

            String displayName = currentUser.getDisplayName();
            String firstName = "";
            String lastName = "";

            if (displayName != null) {
                String[] nameParts = displayName.split(" ");
                if (nameParts.length > 0) {
                    firstName = nameParts[0];
                }
                if (nameParts.length > 1) {
                    lastName = nameParts[nameParts.length - 1];
                }
            }
            String email = currentUser.getEmail();

            //User's Information Set UI
            if (!isProfileExists) {
            profileFirstName.setText(firstName);
            profileLastName.setText(lastName);
            profileEmail.setText(email);
            }

        } else {
            Intent intent = new Intent(requireContext(), SignInActivity.class);
            startActivity(intent);
        }

        //Profile Image Add Button Process
        profileImageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGallery();
            }
        });

        profileImageButton.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                openCamera();
                return true;
            }
        });

        //Edit Button Process
        profileEditButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Enable Editing Text Fields
                profileFirstName.setEnabled(true);
                profileLastName.setEnabled(true);
                profileEmail.setEnabled(true);
                profileMobile.setEnabled(true);
                profilePostalCode.setEnabled(true);
                profileCity.setEnabled(true);
                profileProvince.setEnabled(true);
                profileAddress.setEnabled(true);
                profileImageButton.setEnabled(true);
                profileDataSaveButton.setEnabled(true);

                //Save & Update Button
                profileDataSaveButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        disableTextinput();
                        saveOrUpdateProfile();
                    }
                });
            }
        });

        //Back Button Listener
        profileBackButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.frame_layout_1, new HomeFragment())
                        .setReorderingAllowed(true)
                        .addToBackStack(null)
                        .commit();
            }
        });
    }

    private void loadProfileImage(String imagePath) {
        RequestOptions requestOptions = new RequestOptions()
                .circleCrop()
                .placeholder(R.drawable.bg_image_9)
                .error(R.drawable.bg_image_9)
                .skipMemoryCache(true)
                .diskCacheStrategy(DiskCacheStrategy.NONE);

        if (imagePath != null && !imagePath.isEmpty()) {
            File imageFile = new File(imagePath);
            if (imageFile.exists()) {
                Glide.with(requireContext())
                        .load(imageFile)
                        .apply(requestOptions)
                        .into(profileImageView);
            }
        }
    }

    //Check Profile Already Exists
    private void checkProfileExists(String userId) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                Cursor cursor = dbHelper.getProfileById(userId);
                if (cursor != null && cursor.moveToFirst()) {
                    isProfileExists = true;
                    profileId = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_ID));
                    String firstName = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_FIRST_NAME));
                    String lastName = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_LAST_NAME));
                    String email = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_EMAIL));
                    String mobile = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_MOBILE));
                    String postalCode = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_POSTALCODE));
                    String city = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_CITY));
                    String province = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_PROVINCE));
                    String address = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_ADDRESS));
                    imagePath = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_IMAGE_PATH));

                    requireActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            profileFirstName.setText(firstName);
                            profileLastName.setText(lastName);
                            profileEmail.setText(email);
                            profileMobile.setText(mobile);
                            profilePostalCode.setText(postalCode);
                            profileCity.setText(city);
                            profileProvince.setText(province);
                            profileAddress.setText(address);
                            loadProfileImage(imagePath);
                        }
                    });
                    cursor.close();
                } else {
                    isProfileExists = false;
                    profileId = userId;
                    requireActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            profileImageView.setImageResource(R.drawable.bg_image_9);
                        }
                    });
                }
            }
        }).start();
    }

    //Open the Gallery to Select an Image
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    //Open Camera
    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(requireContext().getPackageManager()) != null) {
            File photoFile = new File(requireContext().getExternalFilesDir(null), "profile_" + userId + ".jpg");

            capturedImageUri = FileProvider.getUriForFile(
                    requireContext(),
                    "lk.ecocamping.ecocamp.provider",
                    photoFile
            );

            cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, capturedImageUri);
            cameraIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            cameraIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

            startActivityForResult(cameraIntent, CAPTURE_IMAGE_REQUEST);
        } else {
            showToast("Camera not available.");
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            Uri selectedImageUri = data.getData();
            imagePath = saveImageToInternalStorage(selectedImageUri);
            if (imagePath != null) {
                loadProfileImage(imagePath);
            }
        } else if (requestCode == CAPTURE_IMAGE_REQUEST && resultCode == Activity.RESULT_OK) {
            if (capturedImageUri != null) {
                String realPath = getRealPathFromURI(capturedImageUri);
                if (realPath != null) {
                    imagePath = realPath;
                } else {
                    imagePath = saveImageToInternalStorage(capturedImageUri);
                }
                loadProfileImage(imagePath);
            }
        }
    }

    private String getRealPathFromURI(Uri contentUri) {
        try {
            if (contentUri.getScheme().equals("file")) {
                return contentUri.getPath();
            }

            if (contentUri.getAuthority().equals("lk.ecocamping.ecocamp.provider")) {
                String fileName = "profile_" + userId + ".jpg";
                File file = new File(requireContext().getExternalFilesDir(null), fileName);
                return file.getAbsolutePath();
            }

            String[] projection = {MediaStore.Images.Media.DATA};
            Cursor cursor = requireContext().getContentResolver().query(contentUri, projection, null, null, null);
            if (cursor != null) {
                int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                cursor.moveToFirst();
                String path = cursor.getString(column_index);
                cursor.close();
                return path;
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    //Save Image to Internal Storage
    private String saveImageToInternalStorage(Uri imageUri) {
        try {
            InputStream inputStream = requireContext().getContentResolver().openInputStream(imageUri);
            File directory = requireContext().getDir("profile_images", Context.MODE_PRIVATE);

            String fileName = "profile_" + userId + ".jpg";
            File imageFile = new File(directory, fileName);

            if (imageFile.exists()) {
                imageFile.delete();
            }

            FileOutputStream outputStream = new FileOutputStream(imageFile);
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            inputStream.close();
            outputStream.close();

            return imageFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    //Save or Update Profile
    private void saveOrUpdateProfile() {
        String firstName = profileFirstName.getText().toString();
        String lastName = profileLastName.getText().toString();
        String email = profileEmail.getText().toString();
        String mobile = profileMobile.getText().toString();
        String postal_code = profilePostalCode.getText().toString();
        String city = profileCity.getText().toString();
        String province = profileProvince.getText().toString();
        String address = profileAddress.getText().toString();

        new Thread(new Runnable() {
            @Override
            public void run() {
                if (isProfileExists) {

                    //Update Existing Profile
                    int rowsUpdated = dbHelper.updateProfile(profileId, firstName, lastName, email, mobile, postal_code, city, province, address, imagePath);
                    requireActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (rowsUpdated > 0) {
                                showSuccessToast("Profile Updated Successfully");
                            } else {
                                showToast("Failed to Update Profile.");
                            }
                        }
                    });
                } else {

                    //Insert New Profile
                    long result = dbHelper.insertProfile(profileId, firstName, lastName, email, mobile, postal_code, city, province, address, imagePath);
                    requireActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (result != -1) {
                                showSuccessToast("Profile Updated Successfully");
                                isProfileExists = true;
                                profileId = userId;
                            } else {
                                showToast("Failed to Update Profile.");
                            }
                        }
                    });
                }
            }
        }).start();
    }

    private void disableTextinput() {
        profileFirstName.setEnabled(false);
        profileLastName .setEnabled(false);
        profileEmail.setEnabled(false);
        profileMobile.setEnabled(false);
        profilePostalCode.setEnabled(false);
        profileCity.setEnabled(false);
        profileProvince.setEnabled(false);
        profileAddress.setEnabled(false);
        profileImageButton.setEnabled(false);
        profileDataSaveButton.setEnabled(false);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProfileImage(imagePath);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        dbHelper.closeDatabase();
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

    //Custom Toast
    private void showSuccessToast(String message) {

        LayoutInflater layoutInflater = LayoutInflater.from(requireContext());
        View toastView = layoutInflater.inflate(R.layout.custom_toast_2, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView2);
        toastTextView.setText(message);

        Toast toast = new Toast(requireContext());
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }
}