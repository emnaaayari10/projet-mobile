package com.example.myapplication;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ProfileActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private DatabaseHelper databaseHelper;
    private TextInputEditText userName, fstName, etLstName ,etEmail, etPassword;
    private MaterialButton btnEdit;

    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        databaseHelper = new DatabaseHelper(this);

        toolbar = findViewById(R.id.toolbar);
        fstName = findViewById(R.id.fstName);
        userName = findViewById(R.id.userName);
        etLstName = findViewById(R.id.etLstName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnEdit = findViewById(R.id.btnEdit);


        setSupportActionBar(toolbar);
        loadUserData();

        btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateProfile();
            }
        });

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
    }

    private void loadUserData() {

        User currentUser = databaseHelper.getCurrentUser();

        currentUserId = currentUser.getUuid();

        userName.setText(currentUser.getUsername());
        fstName.setText(currentUser.getFirst_name());
        etLstName.setText(currentUser.getLast_name());
        etEmail.setText(currentUser.getEmail());

    }

    private void updateProfile() {



        if (fstName.toString().isEmpty()) {
            fstName.setError("First name is required");
            fstName.requestFocus();
            return;
        }

        if (etLstName.toString().isEmpty()) {
            etLstName.setError("Last name is required");
            etLstName.requestFocus();
            return;
        }

        if (etEmail.toString().isEmpty()) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }


        if (etPassword.toString().isEmpty()) {
            etPassword.setError("Current password is required to update profile");
            etPassword.requestFocus();
            return;
        }



        btnEdit.setEnabled(false);
        btnEdit.setText("Updating...");


        UpdateProfileRequest updateRequest = new UpdateProfileRequest(etEmail.getText().toString(), fstName.getText().toString(), etLstName.getText().toString(), etPassword.getText().toString());


        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:5261/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService apiService = retrofit.create(ApiService.class);

        Call<UpdateProfileResponse> call = apiService.updateProfile(
                currentUserId,
                updateRequest
        );

        call.enqueue(new Callback<UpdateProfileResponse>() {
            @Override
            public void onResponse(Call<UpdateProfileResponse> call, Response<UpdateProfileResponse> response) {


                if (response.isSuccessful()) {
                    UpdateProfileResponse updateResponse = response.body();
                    if (updateResponse != null) {

                            User currentUser = databaseHelper.getCurrentUser();

                            User updatedUser = new User();

                            updatedUser.setUuid(currentUser.getUuid());
                            updatedUser.setUsername(currentUser.getUsername());
                            updatedUser.setFirst_name(updateRequest.getFirstName());
                        updatedUser.setLast_name(updateRequest.getLastName());
                        updatedUser.setEmail(updateRequest.getEmail());

                            databaseHelper.saveUser(updatedUser);

                            Toast.makeText(ProfileActivity.this,
                                    "Profile updated successfully!",
                                    Toast.LENGTH_SHORT).show();


                            loadUserData();

                        btnEdit.setEnabled(true);
                        btnEdit.setText("Edit profile");

                    } else {
                        String errorMessage = updateResponse != null ?
                                updateResponse.getMessage() : "Update failed";
                        Toast.makeText(ProfileActivity.this,
                                errorMessage,
                                Toast.LENGTH_SHORT).show();

                        btnEdit.setEnabled(true);
                        btnEdit.setText("Edit profile");
                    }
                } else {
                    try {
                        String errorBody = response.errorBody() != null ?
                                response.errorBody().string() : "Unknown error";


                            Toast.makeText(ProfileActivity.this,
                                    "Update failed: " + errorBody,
                                    Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Toast.makeText(ProfileActivity.this,
                                "Update failed. Please try again.",
                                Toast.LENGTH_SHORT).show();
                    }

                    btnEdit.setEnabled(true);
                    btnEdit.setText("Edit profile");
                }
            }

            @Override
            public void onFailure(Call<UpdateProfileResponse> call, Throwable t) {
                btnEdit.setEnabled(true);
                btnEdit.setText("Edit profile");
                Toast.makeText(ProfileActivity.this,
                        "Network error: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

}