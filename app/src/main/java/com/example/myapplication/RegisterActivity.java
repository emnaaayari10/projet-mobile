package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPassword, etFsName, etLsName;
    private MaterialButton btnRegister;
    private TextView tvLogin;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        databaseHelper = new DatabaseHelper(this);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etFsName = findViewById(R.id.etFsName);
        etLsName = findViewById(R.id.etLsName);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        tvLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                finish();
            }
        });

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });



    }

    private void registerUser() {


        if (etName.toString().isEmpty()) {
            etName.setError("Username is required");
            etName.requestFocus();
            return;
        }

        if (etEmail.toString().isEmpty()) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }


        if (etFsName.toString().isEmpty()) {
            etFsName.setError("First name is required");
            etFsName.requestFocus();
            return;
        }

        if (etLsName.toString().isEmpty()) {
            etLsName.setError("Last name is required");
            etLsName.requestFocus();
            return;
        }

        if (etPassword.toString().isEmpty()) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }



        btnRegister.setEnabled(false);
        btnRegister.setText("Registering...");


        RegisterRequest registerRequest = new RegisterRequest(
                etName.getText().toString(), etEmail.getText().toString(), etFsName.getText().toString(), etLsName.getText().toString(), etPassword.getText().toString()
        );


        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:5261/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService apiService = retrofit.create(ApiService.class);


        Call<RegisterResponse> call = apiService.register(registerRequest);
        call.enqueue(new Callback<RegisterResponse>() {
            @Override
            public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                btnRegister.setEnabled(true);
                btnRegister.setText("Register");

                if (response.isSuccessful()) {
                    RegisterResponse  registerResponse = response.body();
                    if (registerResponse != null) {


                        LoginResponse loginResponse = registerResponse.getValue();

                        databaseHelper.saveUser(loginResponse.getUser());

                        Toast.makeText(RegisterActivity.this,
                                "Registration successful! Welcome " +
                                        loginResponse.getUser().getFullName(),
                                Toast.LENGTH_LONG).show();


                        Intent intent = new Intent(RegisterActivity.this, HomeActivity.class);
                        startActivity(intent);
                        finish();
                    }
                } else {

                    try {
                        String errorBody = response.errorBody().string();
                        Toast.makeText(RegisterActivity.this,
                                "Registration failed: " + errorBody,
                                Toast.LENGTH_LONG).show();
                        Log.e("TAG", errorBody);
                    } catch (IOException e) {
                        e.printStackTrace();
                        Log.e("TAG", e.getMessage());

                        Toast.makeText(RegisterActivity.this,
                                "Registration failed. Please try again.",
                                Toast.LENGTH_LONG).show();

                    }
                }
            }

            @Override
            public void onFailure(Call<RegisterResponse> call, Throwable t) {
                btnRegister.setEnabled(true);
                btnRegister.setText("Register");
                Toast.makeText(RegisterActivity.this,
                        "Network error: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }


}