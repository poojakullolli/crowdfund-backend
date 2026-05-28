package crowdfund2.controller;

import com.razorpay.*;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin("*")
public class PaymentController {

    @Value("${razorpay.key_id}")
    private String KEY;

    @Value("${razorpay.key_secret}")
    private String SECRET;

    // 🔥 CREATE ORDER
    @PostMapping("/create-order")
    public Map<String, Object> createOrder(@RequestParam int amount) throws Exception {

        RazorpayClient client = new RazorpayClient(KEY, SECRET);

        JSONObject options = new JSONObject();
        options.put("amount", amount * 100);
        options.put("currency", "INR");
        options.put("receipt", "txn_" + System.currentTimeMillis());

        Order order = client.orders.create(options);

        Map<String, Object> response = new HashMap<>();
        response.put("id", order.get("id"));
        response.put("amount", order.get("amount"));
        response.put("currency", order.get("currency"));

        return response;
    }

    // 🔥 VERIFY PAYMENT
    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@RequestBody Map<String, String> data) {

        try {
            System.out.println("VERIFY DATA: " + data);

            String orderId = data.get("razorpay_order_id");
            String paymentId = data.get("razorpay_payment_id");
            String signature = data.get("razorpay_signature");

            if (orderId == null || paymentId == null || signature == null) {
                return ResponseEntity.status(400).body("Missing data ❌");
            }

            String payload = orderId + "|" + paymentId;

            boolean isValid = Utils.verifySignature(payload, signature, SECRET);

            if (isValid) {
                System.out.println("VERIFIED SUCCESS ✅");
                return ResponseEntity.ok("success");
            } else {
                System.out.println("INVALID SIGNATURE ❌");
                return ResponseEntity.status(400).body("invalid");
            }

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("error");
        }
    }
}