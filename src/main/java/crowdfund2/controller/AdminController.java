package crowdfund2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import crowdfund2.entity.*;
import crowdfund2.repository.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin("*")
public class AdminController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private CampaignRepository campaignRepo;

    @Autowired
    private ContributionRepository contributionRepo;

    @GetMapping("/users")
    public List<User> getUsers() {
        return userRepo.findAll();
    }

    @GetMapping("/campaigns")
    public List<Campaign> getCampaigns() {
        return campaignRepo.findAll();
    }

    @GetMapping("/contributions")
    public List<Contribution> getContributions() {
        return contributionRepo.findAll();
    }
}