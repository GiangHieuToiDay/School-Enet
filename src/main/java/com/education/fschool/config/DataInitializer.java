package com.education.fschool.config;

import com.education.fschool.entity.AcademicYear;
import com.education.fschool.entity.Clazz;
import com.education.fschool.entity.School;
import com.education.fschool.entity.Subject;
import com.education.fschool.repository.AcademicYearRepository;
import com.education.fschool.repository.ClazzRepository;
import com.education.fschool.repository.SchoolRepository;
import com.education.fschool.repository.SubjectRepository;
import com.education.fschool.service.KeyCloakService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConditionalOnProperty(name = "app.data-initializer.enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final SchoolRepository schoolRepository;
    private final AcademicYearRepository academicYearRepository;
    private final SubjectRepository subjectRepository;
    private final ClazzRepository clazzRepository;
    private final KeyCloakService keycloakService;

    @Override
    public void run(String... args) throws Exception {
        // 1. Initialize Keycloak Roles (protected: Keycloak offline won't crash app)
        log.info("Initializing Keycloak roles...");
        try {
            initRole("USER");
            initRole("ADMIN");
            initRole("USER_TEACHER");
            initRole("USER_PARENT");
            initRole("USER_STUDENT");
        } catch (Exception e) {
            log.warn("Failed to initialize Keycloak roles (Keycloak may be offline): {}", e.getMessage());
        }

        // 2. Initialize School
        if (schoolRepository.count() == 0) {
            log.info("Initializing schools...");
            schoolRepository.saveAll(List.of(
                School.builder().name("FPT School").address("Hoa Lac, Thach That, Ha Noi").phone("02412345678").build(),
                School.builder().name("Vinschool").address("Times City, Hai Ba Trung, Ha Noi").phone("02488889999").build()
            ));
        }

        // 3. Initialize Academic Years
        if (academicYearRepository.count() == 0) {
            log.info("Initializing academic years...");
            academicYearRepository.saveAll(List.of(
                AcademicYear.builder().yearName("2025-2026").startYear(2025).endYear(2026).status("ACTIVE").build(),
                AcademicYear.builder().yearName("2026-2027").startYear(2026).endYear(2027).status("ACTIVE").build()
            ));
        }

        // Re-fetch to get references for subjects and classes
        School fptSchool = schoolRepository.findAll().stream()
                .filter(s -> s.getName().equals("FPT School")).findFirst().orElse(null);
        AcademicYear currentYear = academicYearRepository.findAll().stream()
                .filter(y -> y.getYearName().equals("2025-2026")).findFirst().orElse(null);

        // 4. Initialize Subjects
        if (subjectRepository.count() == 0 && fptSchool != null) {
            log.info("Initializing subjects...");
            subjectRepository.saveAll(List.of(
                Subject.builder().name("Mathematics").subjectCode("MATH101").grade(10).school(fptSchool).build(),
                Subject.builder().name("Physics").subjectCode("PHYS101").grade(10).school(fptSchool).build()
            ));
        }

        // 5. Initialize Classes
        if (clazzRepository.count() == 0 && fptSchool != null && currentYear != null) {
            log.info("Initializing classes...");
            clazzRepository.saveAll(List.of(
                Clazz.builder().name("10A1").grade(10).school(fptSchool).academicYear(currentYear).status("ACTIVE").build(),
                Clazz.builder().name("10A2").grade(10).school(fptSchool).academicYear(currentYear).status("ACTIVE").build()
            ));
        }

        log.info("Sample data check completed.");
    }

    private void initRole(String roleName) {
        if (!keycloakService.existRole(roleName)) {
            keycloakService.createRole(roleName);
            log.info("Created Keycloak role: {}", roleName);
        }
    }
}