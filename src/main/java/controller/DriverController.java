package com.example.task23.controller;

import com.example.task23.dto.DriverLoginRequest;
import com.example.task23.dto.DriverRegisterRequest;
import com.example.task23.entity.Driver;
import com.example.task23.repository.DriverRepository;
import com.example.task23.security.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/drivers")
public class DriverController {

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    // REGISTER DRIVER
    @PostMapping("/register")
    public ResponseEntity<?> registerDriver(
            @RequestBody DriverRegisterRequest request) {

        Driver driver = new Driver();

        driver.setName(request.getName());
        driver.setEmail(request.getEmail());
        driver.setPhone(request.getPhone());
        driver.setVehicleNumber(request.getVehicleNumber());
        driver.setVehicleType(request.getVehicleType());

        // Encrypt Password
        driver.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        driver.setAvailable(false);
        driver.setOnline(false);

        driverRepository.save(driver);

        return ResponseEntity.ok(
                "Driver registered successfully"
        );
    }

    // LOGIN DRIVER
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody DriverLoginRequest request) {

        Driver driver = driverRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Driver not found"));

        boolean passwordMatch =
                passwordEncoder.matches(
                        request.getPassword(),
                        driver.getPassword());

        if (!passwordMatch) {

            return ResponseEntity.badRequest()
                    .body("Invalid password");
        }

        String token =
                jwtUtil.generateToken(driver.getEmail());

        return ResponseEntity.ok(token);
    }

    // UPDATE AVAILABILITY
    @PutMapping("/availability")
    public ResponseEntity<?> updateAvailability(
            @RequestParam Boolean available,
            @RequestParam String email) {

        Driver driver =
                driverRepository.findByEmail(email).get();

        driver.setAvailable(available);

        driverRepository.save(driver);

        return ResponseEntity.ok(
                "Availability updated"
        );
    }

    // UPDATE ONLINE STATUS
    @PutMapping("/status")
    public ResponseEntity<?> updateStatus(
            @RequestParam Boolean online,
            @RequestParam String email) {

        Driver driver =
                driverRepository.findByEmail(email).get();

        driver.setOnline(online);

        driverRepository.save(driver);

        return ResponseEntity.ok(
                "Driver status updated"
        );
    }

    // FETCH AVAILABLE DRIVERS
    @GetMapping("/available")
    public List<Driver> getAvailableDrivers() {

        return driverRepository
                .findByAvailableTrueAndOnlineTrue();
    }
}