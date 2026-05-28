package crowdfund2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import crowdfund2.entity.Contribution;

import java.util.List;

public interface ContributionRepository extends JpaRepository<Contribution, Long> {
    List<Contribution> findByUserId(Long userId);
}