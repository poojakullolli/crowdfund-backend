package crowdfund2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import crowdfund2.entity.Campaign;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {
}