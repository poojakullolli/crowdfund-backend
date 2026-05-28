
package crowdfund2.controller;
import crowdfund2.repository.CampaignRepository;

import crowdfund2.entity.Withdraw;
import crowdfund2.entity.User;
import crowdfund2.repository.WithdrawRepository;
import crowdfund2.repository.UserRepository;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import crowdfund2.entity.Campaign;
import crowdfund2.security.JwtUtil;
import crowdfund2.service.CampaignService;
import java.nio.file.Path;

import java.util.List;

@RestController
@RequestMapping("/api/campaigns")
@CrossOrigin("*")
public class CampaignController {

    @Autowired
    private CampaignService service;
    
    @Autowired
    private CampaignRepository repo;
    
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private WithdrawRepository withdrawRepo;

    @Autowired
    private UserRepository userRepo;

    private Long getUserFromToken(String header) {
        String token = header.replace("Bearer ", "");
        return jwtUtil.extractUserId(token);
    }

    // create campaign
    @PostMapping(
            consumes = "multipart/form-data"
    )
    public Campaign create(

            @RequestHeader("Authorization")
            String header,

            @RequestParam String title,

            @RequestParam String description,

            @RequestParam double targetAmount,

            @RequestParam MultipartFile image,

            @RequestParam MultipartFile pdf

    ) throws Exception {

        Long userId =
                getUserFromToken(header);

        // 🔥 SAVE IMAGE
        String imageName =
                System.currentTimeMillis()
                + "_"
                + image.getOriginalFilename();

        Path imagePath = Paths.get(
                "uploads/images/"
                + imageName
        );

        Files.copy(
                image.getInputStream(),
                imagePath
        );

        // 🔥 SAVE PDF
        String pdfName =
                System.currentTimeMillis()
                + "_"
                + pdf.getOriginalFilename();

        Path pdfPath =Paths.get(
                "uploads/pdfs/"
                + pdfName
        );

        Files.copy(
                pdf.getInputStream(),
                pdfPath
        );

        Campaign c = new Campaign();

        c.setTitle(title);

        c.setDescription(description);

        c.setTargetAmount(targetAmount);

        c.setImageName(imageName);

        c.setPdfName(pdfName);

        return service.create(userId, c);
    }
    // get all campaigns
    @GetMapping
    public List<Campaign> getAll() {
        return service.getAll();
    }
    @PostMapping("/withdraw/{id}")
    public Campaign withdrawMoney(
            @RequestHeader("Authorization") String header,
            @PathVariable Long id,
            @RequestParam double amount
    ) {

        String token = header.replace("Bearer ", "");

        Long userId = jwtUtil.extractUserId(token);

        Campaign campaign = repo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Campaign not found"));

        // ✅ OWNER CHECK
        if (!campaign.getOwner().getId().equals(userId)) {

            throw new RuntimeException(
                    "Only owner can withdraw");

        }

        User user = userRepo.findById(userId)
                .orElseThrow();

        // ✅ BANK DETAILS VALIDATION
        if (user.getBankName() == null ||
                user.getBankName().isEmpty()) {

            throw new RuntimeException(
                    "Please complete profile first");

        }

        double available =
                campaign.getCollectedAmount()
                - campaign.getWithdrawnAmount();

        if (amount <= 0) {
            throw new RuntimeException("Invalid amount");
        }

        if (amount > available) {
            throw new RuntimeException(
                    "Insufficient balance");
        }

        // ✅ UPDATE CAMPAIGN
        campaign.setWithdrawnAmount(
                campaign.getWithdrawnAmount() + amount
        );

        repo.save(campaign);

        // ✅ SAVE WITHDRAW HISTORY
        Withdraw withdraw = new Withdraw();

        withdraw.setAmount(amount);
        withdraw.setDate(LocalDateTime.now());

        withdraw.setUser(user);
        withdraw.setCampaign(campaign);

        withdrawRepo.save(withdraw);

        return campaign;
    }
    @DeleteMapping("/{id}")
    public String deleteCampaign(

            @RequestHeader("Authorization")
            String header,

            @PathVariable Long id

    ) {

        String token = header.replace(
                "Bearer ", ""
        );

        Long userId = jwtUtil.extractUserId(token);

        Campaign campaign = repo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Campaign not found"
                        ));

        // OWNER CHECK
        if (!campaign.getOwner()
                .getId()
                .equals(userId)) {

            throw new RuntimeException(
                    "Only owner can delete"
            );
        }

        repo.delete(campaign);

        return "Campaign Deleted";
    }
}