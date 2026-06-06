package lk.ecocamping.ecocamp.navigations;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;

import lk.ecocamping.ecocamp.R;
import lk.ecocamping.ecocamp.models.Validations;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ContactFragment extends Fragment {

    private TextInputEditText contactName, contactEmail, contactSubject, contactMessage;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_contact, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        //Initialize Components
        contactName = view.findViewById(R.id.contactInput1);
        contactEmail = view.findViewById(R.id.contactInput2);
        contactSubject = view.findViewById(R.id.contactInput3);
        contactMessage = view.findViewById(R.id.contactInput4);
        ImageButton contactBackButton = view.findViewById(R.id.contactButton1);
        Button contactSendButton = view.findViewById(R.id.contactButton2);

        //Send Button
        contactSendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendContactForm();
            }
        });

        //Back Button
        contactBackButton.setOnClickListener(new View.OnClickListener() {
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

    private void sendContactForm() {

        String name = contactName.getText().toString().trim();
        String email = contactEmail.getText().toString().trim();
        String subject = contactSubject.getText().toString().trim();
        String message = contactMessage.getText().toString().trim();

        //Validate User Input
        if (name.isEmpty()) {
            showToast("Please enter your full name.");
        } else if (email.isEmpty()) {
            showToast("Please enter your email.");
        } else if (!Validations.isEmailValid(email)) {
            showToast("Enter a valid email address.");
        } else if (subject.isEmpty()) {
            showToast("Please enter message subject.");
        } else if (message.isEmpty()) {
            showToast("Please enter your message.");
        } else {

            new Thread(new Runnable() {
                @Override
                public void run() {

                    Gson gson = new Gson();
                    JsonObject jsonObject = new JsonObject();
                    jsonObject.addProperty("name", name);
                    jsonObject.addProperty("email", email);
                    jsonObject.addProperty("subject", subject);
                    jsonObject.addProperty("message", message);

                    //Setup OKHttp
                    OkHttpClient client = new OkHttpClient();
                    RequestBody requestBody = RequestBody.create(gson.toJson(jsonObject), MediaType.get("application/json"));
                    Request request = new Request.Builder()
                            .url("http://192.168.8.125:8080/EcoCamp/contact")
                            .post(requestBody)
                            .build();

                    client.newCall(request).enqueue(new Callback() {
                        @Override
                        public void onFailure(@NonNull Call call, @NonNull IOException e) {
                            getActivity().runOnUiThread(() -> showToast("Failed to send message"));
                        }

                        @Override
                        public void onResponse(@NonNull Call call, @NonNull Response response) {
                            if (response.isSuccessful()) {
                                getActivity().runOnUiThread(() -> {
                                    showSuccessToast("Message sent successfully");
                                    clearInputFields();
                                });
                            } else {
                                getActivity().runOnUiThread(() -> showToast("Failed to send message"));
                            }
                        }
                    });
                }
            }).start();
        }
    }

    //Clear Text inputs
    private void clearInputFields() {
        contactName.setText("");
        contactEmail.setText("");
        contactSubject.setText("");
        contactMessage.setText("");
        contactName.requestFocus();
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