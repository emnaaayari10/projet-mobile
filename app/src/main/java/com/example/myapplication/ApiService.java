package com.example.myapplication;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {
    @POST("api/Auth/login")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);

    @POST("api/Auth/register")
    Call<RegisterResponse> register(@Body RegisterRequest registerRequest);

    @PUT("api/Users/update/{userId}")
    Call<UpdateProfileResponse> updateProfile(
            @Path("userId") String userId,
            @Body UpdateProfileRequest updateRequest
    );
}
