package crowdfund2.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Contribution {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    private Campaign campaign;

    @ManyToOne
    private User user;

    private double amount;

    // 🔥 TRANSACTION TRACKING
    private String razorpayPaymentId;

    private String razorpayOrderId;

    private String paymentStatus;

    private String paymentMethod;

    private String transactionTime;

    private LocalDateTime time =
            LocalDateTime.now();

    // =========================
    // GETTERS & SETTERS
    // =========================

    public Long getId() {
        return id;
    }

    public Campaign getCampaign() {
        return campaign;
    }

    public void setCampaign(
            Campaign campaign
    ) {
        this.campaign = campaign;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getRazorpayPaymentId() {
        return razorpayPaymentId;
    }

    public void setRazorpayPaymentId(
            String razorpayPaymentId
    ) {
        this.razorpayPaymentId =
                razorpayPaymentId;
    }

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public void setRazorpayOrderId(
            String razorpayOrderId
    ) {
        this.razorpayOrderId =
                razorpayOrderId;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(
            String paymentStatus
    ) {
        this.paymentStatus =
                paymentStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(
            String paymentMethod
    ) {
        this.paymentMethod =
                paymentMethod;
    }

    public String getTransactionTime() {
        return transactionTime;
    }

    public void setTransactionTime(
            String transactionTime
    ) {
        this.transactionTime =
                transactionTime;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(
            LocalDateTime time
    ) {
        this.time = time;
    }
}