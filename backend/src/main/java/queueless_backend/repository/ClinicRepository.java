
package queueless_backend.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import queueless_backend.entity.Clinic;

import java.util.List;
import java.util.Optional;

public interface ClinicRepository extends JpaRepository<Clinic, Long> {

    List<Clinic> findByClinicNameContainingIgnoreCase(String name);

    @Query("""
           SELECT c FROM Clinic c
           WHERE c.id = :clinicId
             AND c.owner.email = :ownerEmail
           """)
    Optional<Clinic> findByIdAndOwnerEmail(
            @Param("clinicId") Long clinicId,
            @Param("ownerEmail") String ownerEmail
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Clinic c WHERE c.id = :clinicId")
    Optional<Clinic> findByIdForUpdate(
            @Param("clinicId") Long clinicId
    );
}
