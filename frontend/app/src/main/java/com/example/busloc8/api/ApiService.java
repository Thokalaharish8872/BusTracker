package com.example.busloc8.api;

import com.example.busloc8.dto.Bus;
import com.example.busloc8.dto.BusLocationDto;
import com.example.busloc8.dto.BusStopDto;
import com.example.busloc8.dto.LocationUpdateRequest;
import com.example.busloc8.dto.LoginRequest;
import com.example.busloc8.dto.LoginResponse;
import com.example.busloc8.dto.SignUpRequest;
import com.example.busloc8.dto.TripRequest;
import com.example.busloc8.dto.TripResponse;
import com.example.busloc8.dto.UserDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // Authentication
    @POST("/auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("/auth/signup")
    Call<LoginResponse> signup(@Body SignUpRequest request);

    // Buses
    @GET("/buses")
    Call<List<Bus>> getAllBuses();

    @GET("/buses/{id}")
    Call<Bus> getBusById(@Path("id") Long id);

    @POST("/buses")
    Call<Bus> createBus(@Body Bus bus);

    @PUT("/buses/{id}")
    Call<Bus> updateBus(@Path("id") Long id, @Body Bus bus);

    @DELETE("/buses/{id}")
    Call<Void> deleteBus(@Path("id") Long id);

    // Bus Stops
    @GET("/api/stops/{busNumber}")
    Call<List<BusStopDto>> getStopsByBus(@Path("busNumber") String busNumber);

    @POST("/api/stops/{busNumber}")
    Call<List<BusStopDto>> saveStopsForBus(@Path("busNumber") String busNumber, @Body List<BusStopDto> stops);

    // Users (Admin management)
    @GET("/api/users")
    Call<List<UserDto>> getUsers(@Query("userType") Integer userType);

    @GET("/api/users/by-email")
    Call<UserDto> getUserByEmail(@Query("email") String email);

    @POST("/api/users")
    Call<UserDto> createUser(@Body UserDto user);

    @PUT("/api/users/{id}")
    Call<UserDto> updateUser(@Path("id") Long id, @Body UserDto user);

    @DELETE("/api/users/{id}")
    Call<Void> deleteUser(@Path("id") Long id);

    // Real-Time Location
    @POST("/api/location/update")
    Call<BusLocationDto> updateLocation(@Body LocationUpdateRequest request);

    @GET("/api/location/{busNumber}")
    Call<BusLocationDto> getBusLocation(@Path("busNumber") String busNumber);

    @GET("/api/location/all")
    Call<List<BusLocationDto>> getAllLiveLocations();

    // Trip Management
    @POST("/api/trips/start")
    Call<TripResponse> startTrip(@Body TripRequest request);

    @POST("/api/trips/end")
    Call<TripResponse> endTrip(@Body TripRequest request);

    @GET("/api/trips/active")
    Call<List<TripResponse>> getActiveTrips();
}
