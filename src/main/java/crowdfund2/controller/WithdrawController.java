package crowdfund2.controller;

import crowdfund2.entity.Withdraw;
import crowdfund2.repository.WithdrawRepository;
import crowdfund2.security.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/withdraws")
@CrossOrigin("*")
public class WithdrawController {

    @Autowired
    private WithdrawRepository repo;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/my")
    public List<Withdraw> myWithdraws(
            @RequestHeader("Authorization")
            String header
    ) {

        String token = header.replace(
                "Bearer ",
                ""
        );

        Long userId =
                jwtUtil.extractUserId(token);

        return repo.findByUserId(userId);
    }
}