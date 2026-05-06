package com.example.task23.dto;

import lombok.Data;

@Data
public class DriverRegisterRequest {

    private String name;
    private String email;
    private String password;
    private String phone;
    private String vehicleNumber;
    private String vehicleType;
}
