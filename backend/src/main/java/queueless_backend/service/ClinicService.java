
package queueless_backend.service;

import org.springframework.stereotype.Service;
import queueless_backend.entity.Clinic;
import queueless_backend.repository.ClinicRepository;

import java.util.List;

@Service
public class ClinicService {

    private final ClinicRepository clinicRepo;

    public ClinicService(ClinicRepository clinicRepo) {
        this.clinicRepo = clinicRepo;
    }

    public List<Clinic> search(String name) {
        if (name == null || name.trim().isEmpty()) {
            return clinicRepo.findAll();
        }

        return clinicRepo.findByClinicNameContainingIgnoreCase(name.trim());
    }
}
