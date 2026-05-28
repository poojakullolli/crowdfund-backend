package crowdfund2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import crowdfund2.entity.User;
import crowdfund2.repository.UserRepository;
import crowdfund2.security.JwtUtil;
import crowdfund2.service.UserService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin("*")
public class UserController {

    @Autowired
    private UserService service;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private JwtUtil jwtUtil;

    // 🔥 STEP 1: SEND OTP (NO DB SAVE)
    @PostMapping("/send-otp")
    public String sendOtp(@RequestBody User user) {
        return service.sendOtp(user);
    }

    // 🔥 STEP 2: VERIFY OTP + CREATE ACCOUNT
    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestBody Map<String, String> data) {
        return service.verifyOtp(data.get("email"), data.get("otp"));
    }

    // 🔥 LOGIN (ONLY AFTER VERIFIED)
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> req) {

        User user = service.login(req.get("email"), req.get("password"));

        String token = jwtUtil.generateToken(user.getId(), user.getEmail());

        return Map.of(
            "token", token,
            "userId", user.getId()
        );
    }

    // 🔥 GET ALL USERS
    @GetMapping
    public List<User> getAll() {
        return service.getAllUsers();
    }

    // 🔥 UPDATE PROFILE
    @PutMapping("/profile")
    public User updateProfile(
            @RequestHeader("Authorization") String header,
            @RequestBody User updatedUser
    ) {

        String token = header.replace("Bearer ", "");
        Long userId = jwtUtil.extractUserId(token);

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setAccountHolderName(updatedUser.getAccountHolderName());
        user.setBankName(updatedUser.getBankName());
        user.setAccountNumber(updatedUser.getAccountNumber());
        user.setIfscCode(updatedUser.getIfscCode());
        user.setUpiId(updatedUser.getUpiId());

        return userRepo.save(user);
    }

    // 🔥 GET PROFILE
    @GetMapping("/profile")
    public User getProfile(
            @RequestHeader("Authorization") String header
    ) {

        String token = header.replace("Bearer ", "");
        Long userId = jwtUtil.extractUserId(token);

        return userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    @PostMapping("/forgot/send-otp")
    public String sendResetOtp(@RequestBody Map<String, String> data) {
        return service.sendResetOtp(data.get("email"));
    }

    @PostMapping("/forgot/verify-otp")
    public String verifyResetOtp(@RequestBody Map<String, String> data) {
        return service.verifyResetOtp(data.get("email"), data.get("otp"));
    }

    @PostMapping("/forgot/reset-password")
    public String resetPassword(@RequestBody Map<String, String> data) {
        return service.resetPassword(data.get("email"), data.get("password"));
    }
}