package ru.gnidenko.authmodule.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.gnidenko.authmodule.model.RegistrationEntity;

public interface RegistrationRepository extends JpaRepository<RegistrationEntity, Long> {
    RegistrationEntity findByEmail(String email);

    boolean existsByEmail(String email);
}
