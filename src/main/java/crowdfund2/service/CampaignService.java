
package crowdfund2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import crowdfund2.entity.Campaign;
import crowdfund2.entity.User;
import crowdfund2.repository.CampaignRepository;
import crowdfund2.repository.UserRepository;

import java.util.List;

@Service
public class CampaignService {

    @Autowired
    private CampaignRepository repo;

    @Autowired
    private UserRepository userRepo;

    public Campaign create(Long userId, Campaign campaign) {
        User user = userRepo.findById(userId).orElseThrow();
        campaign.setOwner(user);
        campaign.setStatus("OPEN");
        campaign.setCollectedAmount(0.0); // 🔥 ADD THIS
        return repo.save(campaign);
    }

    public List<Campaign> getAll() {
        return repo.findAll();
    }
}