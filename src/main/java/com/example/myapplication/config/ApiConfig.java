package com.example.myapplication.config;

public class ApiConfig {
    // Remplacez cette URL par l'adresse de votre serveur PHP
    public static final String BASE_URL = "http://192.168.43.108/prets_api_php/";

    // Endpoints
    public static final String GET_ALL_LOANS = BASE_URL + "get_all_loans.php";
    public static final String ADD_LOAN = BASE_URL + "add_loan.php";
    public static final String UPDATE_LOAN = BASE_URL + "update_loan.php";
    public static final String DELETE_LOAN = BASE_URL + "delete_loan.php";
    // Timeout et retry configuration
    public static final int NETWORK_TIMEOUT = 10000; // 10 secondes
    public static final int MAX_RETRIES = 3;
}