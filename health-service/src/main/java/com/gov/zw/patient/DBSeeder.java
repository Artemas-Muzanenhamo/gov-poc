package com.gov.zw.patient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@Profile({"dev", "docker"}) // Prevents wiping data in production
@RequiredArgsConstructor
public class DBSeeder implements CommandLineRunner {

    private final PatientRepository patientRepository;

    @Override
    public void run(String... args) {
        List<Patient> patients = List.of(
                new Patient("MUZAN123", "Artemas", "Muzanenhamo",
                        LocalDate.of(1990, 1, 21),
                        "68 Jeremy Street, London, W1 7AA"),
                new Patient("THOMJ123", "Thomas", "Jefferson",
                        LocalDate.of(1988, 7, 31),
                        "12 Wall Street, London, W1 7AA"),
                new Patient("MARKS123", "Mark", "Smith",
                        LocalDate.of(1966, 5, 12),
                        "38 Jim Street, London, W1 7AA")
        );

        patientRepository.deleteAll()
                .thenMany(patientRepository.saveAll(Flux.fromIterable(patients)))
                .doOnNext(saved -> log.info("Seeded patient: {} {}", saved.name(), saved.surname()))
                .doOnError(error -> log.error("Failed to seed patient database", error))
                .blockLast();
    }
}
