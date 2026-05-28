package crowdfund2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import crowdfund2.dto.ContributionRequest;
import org.springframework.web.bind.annotation.*;

import crowdfund2.entity.Contribution;
import crowdfund2.entity.User;
import crowdfund2.repository.UserRepository;
import crowdfund2.security.JwtUtil;
import crowdfund2.service.ContributionService;

import java.util.List;

@RestController
@RequestMapping("/api/contributions")
@CrossOrigin("*")
public class ContributionController {

    @Autowired
    private ContributionService service;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepo;

    // 🔥 CONTRIBUTE (JWT BASED)
    @PostMapping("/{campaignId}")
    public Contribution contribute(

            @RequestHeader("Authorization")
            String header,

            @PathVariable Long campaignId,

            @RequestBody ContributionRequest req
    ) {

        String token = header.replace(
                "Bearer ",
                ""
        );

        Long userId =
                jwtUtil.extractUserId(token);

        return service.contribute(
                userId,
                campaignId,
                req
        );
    }

    // 🔥 EXTRACT USER FROM JWT
    private Long getUserFromToken(String header) {

        String token = header.replace("Bearer ", "");

        String email = jwtUtil.extractUsername(token);

        User user = userRepo.findFirstByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        return user.getId();
    }

    // GET USER CONTRIBUTIONS
    @GetMapping("/my")
    public List<Contribution> getMyContributions(
            @RequestHeader("Authorization") String header) {

        Long userId = getUserFromToken(header);

        return service.getByUser(userId);
    }
}