package kg.alatoo.navigator.repository;

import kg.alatoo.navigator.domain.LifeSituation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LifeSituationRepository extends JpaRepository<LifeSituation, Long> {
    Optional<LifeSituation> findByCode(String code);
}
