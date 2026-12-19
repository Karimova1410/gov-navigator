package kg.alatoo.navigator.repository;

import kg.alatoo.navigator.domain.RequestLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequestLogRepository extends JpaRepository<RequestLog, Long> {
}
