package crowdfund2.repository;

import crowdfund2.entity.Withdraw;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WithdrawRepository
        extends JpaRepository<Withdraw, Long> {

    List<Withdraw> findByUserId(Long userId);
}