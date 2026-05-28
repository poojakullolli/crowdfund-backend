package crowdfund2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import crowdfund2.entity.VerificationToken; // 🔥 ADD THIS

public interface VerificationTokenRepository
        extends JpaRepository<VerificationToken, Long> {

    Optional<VerificationToken> findByToken(String token);
}