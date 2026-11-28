package com.pulsefit.member.config;

import com.pulsefit.member.entity.Member;
import com.pulsefit.member.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private MemberRepository repository;

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            Member m1 = new Member("PF-1001", "John Doe", "john@example.com", "+1-555-0101", "FAC-DOWNTOWN", true, "ACTIVE");
            m1.setEmergencyContactName("Mary Doe");
            m1.setEmergencyContactPhone("+1-555-0109");
            repository.save(m1);

            Member m2 = new Member("PF-1002", "Jane Smith", "jane@example.com", "+1-555-0202", "FAC-UPTOWN", true, "ACTIVE");
            m2.setEmergencyContactName("Bob Smith");
            m2.setEmergencyContactPhone("+1-555-0209");
            repository.save(m2);

            Member m3 = new Member("PF-1003", "Robert King", "robert@example.com", "+1-555-0303", "FAC-SUBURB", false, "INACTIVE");
            m3.setEmergencyContactName("Alice King");
            m3.setEmergencyContactPhone("+1-555-0309");
            repository.save(m3);
        }
    }
}
