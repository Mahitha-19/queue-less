package queueless_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import queueless_backend.entity.Clinic;
import queueless_backend.service.ClinicService;

import java.util.List;

@RestController
@RequestMapping("/api/clinics")
public class ClinicController {

    @Autowired
    private ClinicService clinicService;

    @GetMapping
    public List<Clinic> search(@RequestParam(required = false) String search) {
        return clinicService.search(search);
    }
}