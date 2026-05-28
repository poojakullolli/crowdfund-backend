package crowdfund2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import crowdfund2.entity.User;
import crowdfund2.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserService {

    @Autowired
    private UserRepository repo;

    @Autowired
    private EmailService emailService;

    // 🔥 TEMP STORAGE (IMPORTANT)
    private Map<String, User> tempUsers = new ConcurrentHashMap<>();


    // 🔥 STEP 1: SEND OTP (DO NOT SAVE USER)
    public String sendOtp(User user) {

    	String email = user.getEmail().trim().toLowerCase();

        // generate OTP
        String otp = String.valueOf((int)(Math.random() * 900000) + 100000);

        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(10));
        user.setEnabled(false);

        // store temporarily
        tempUsers.put(email, user);

        // send email
        emailService.sendOtpEmail(email, otp);

        System.out.println("Generated OTP: " + otp);

        return "OTP Sent";
    }


    // 🔥 STEP 2: VERIFY OTP + SAVE USER
    public String verifyOtp(String email, String otp) {

        email = email.trim().toLowerCase();

        User user = tempUsers.get(email);

        // ✅ HANDLE SECOND CALL GRACEFULLY
        if (user == null) {
            return "Already verified";   // 🔥 IMPORTANT FIX
        }

        System.out.println("Entered OTP: " + otp);
        System.out.println("Saved OTP: " + user.getOtp());

        if (user.getOtp() == null) {
            return "Already verified";
        }

        if (!user.getOtp().trim().equals(otp.trim())) {
            throw new RuntimeException("Invalid OTP");
        }

        if (user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP expired");
        }

        // ✅ SUCCESS
        user.setEnabled(true);
        user.setOtp(null);

        repo.save(user);

        tempUsers.remove(email);

        return "Account created successfully";
    }


    // 🔥 LOGIN
    public User login(String email, String password) {

        email = email.toLowerCase();

        User user = repo.findFirstByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not registered");
        }

        if (!user.isEnabled()) {
            throw new RuntimeException("Verify email first");
        }

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Wrong password");
        }

        return user;
    }


    public List<User> getAllUsers() {
        return repo.findAll();
    }
 // 🔥 STEP 1: SEND RESET OTP
    public String sendResetOtp(String email) {

        email = email.trim().toLowerCase();

        User user = repo.findFirstByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        String otp = String.valueOf((int)(Math.random() * 900000) + 100000);

        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(10));

        repo.save(user);

        emailService.sendOtpEmail(email, otp);

        return "OTP sent";
    }


    // 🔥 STEP 2: VERIFY OTP
    public String verifyResetOtp(String email, String otp) {

        User user = repo.findFirstByEmail(email);

        if (user == null) throw new RuntimeException("User not found");

        if (!user.getOtp().equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }

        if (user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP expired");
        }

        return "OTP verified";
    }


    // 🔥 STEP 3: RESET PASSWORD
    public String resetPassword(String email, String newPassword) {

        User user = repo.findFirstByEmail(email);

        user.setPassword(newPassword);
        user.setOtp(null);

        repo.save(user);

        return "Password updated";
    }
}