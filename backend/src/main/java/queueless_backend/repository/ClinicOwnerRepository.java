package queueless_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import queueless_backend.entity.ClinicOwner;

import java.util.Optional;

public interface ClinicOwnerRepository
        extends JpaRepository<ClinicOwner, Long> {

    Optional<ClinicOwner> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);
}