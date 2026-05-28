package crowdfund2.service;

import org.springframework.beans.factory.annotation.Autowired;
import crowdfund2.dto.ContributionRequest;
import org.springframework.stereotype.Service;

import crowdfund2.entity.*;
import crowdfund2.repository.*;

import java.util.List;

@Service
public class ContributionService {

    @Autowired
    private ContributionRepository repo;

    @Autowired
    private CampaignRepository campaignRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private EmailService emailService;

    // 🔥 MAIN CONTRIBUTE METHOD
    public Contribution contribute(Long userId,
            Long campaignId,
            ContributionRequest req) {
    	double amount = req.getAmount();

        // ❗ validate amount
        if (amount <= 0) {
            throw new RuntimeException("Invalid amount");
        }

        Campaign campaign = campaignRepo.findById(campaignId)
                .orElseThrow(() -> new RuntimeException("Campaign not found"));

        // ❌ BLOCK if already completed
        if ("COMPLETED".equals(campaign.getStatus())) {
            throw new RuntimeException("Campaign already completed");
        }

        double current = campaign.getCollectedAmount();
        double target = campaign.getTargetAmount();

        // 🔥 calculate new amount safely
        double newAmount = current + amount;

        if (newAmount >= target) {
            campaign.setCollectedAmount(target);
            campaign.setStatus("COMPLETED");
        } else {
            campaign.setCollectedAmount(newAmount);
        }

        campaignRepo.save(campaign);

        // 🔥 SAVE CONTRIBUTION
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Contribution c = new Contribution();

        c.setAmount(amount);

        c.setCampaign(campaign);

        c.setUser(user);

        // 🔥 TRANSACTION TRACKING
        c.setRazorpayPaymentId(
                req.getRazorpayPaymentId());

        c.setRazorpayOrderId(
                req.getRazorpayOrderId());

        c.setPaymentStatus(
                req.getPaymentStatus());

        c.setPaymentMethod(
                req.getPaymentMethod());

        c.setTransactionTime(
                req.getTransactionTime());

        repo.save(c);

        // =========================
        // 🔥 EMAIL NOTIFICATIONS
        // =========================

        try {
            // ✅ Email to contributor
            emailService.sendContributionThankYou(
                    user.getEmail(),
                    user.getName(),
                    campaign.getTitle(),
                    amount
            );

            // ✅ Email to campaign owner
            emailService.notifyCampaignOwner(
                    campaign.getOwner().getEmail(),
                    campaign.getOwner().getName(),
                    user.getName(),
                    campaign.getTitle(),
                    amount
            );

        } catch (Exception e) {
            System.out.println("Email sending failed (but contribution saved)");
            e.printStackTrace();
        }

        return c;
    }

    // 🔥 GET USER CONTRIBUTIONS
    public List<Contribution> getByUser(Long userId) {
        return repo.findByUserId(userId);
    }
}