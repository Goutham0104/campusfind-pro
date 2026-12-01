package com.campusfind.security;

import com.campusfind.entity.Item;
import com.campusfind.entity.ItemStatus;
import com.campusfind.entity.ItemType;
import com.campusfind.entity.Role;
import com.campusfind.entity.User;
import com.campusfind.repository.ItemRepository;
import com.campusfind.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, ItemRepository itemRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            return;
        }

        // 1. Seed Demo Admin
        User admin = User.builder()
                .username("admin")
                .email("admin@campusfind.edu")
                .password(passwordEncoder.encode("admin123"))
                .fullName("Campus Security Admin")
                .department("Campus Safety & Security")
                .phoneNumber("555-0199")
                .studentId("FAC-9021")
                .role(Role.ROLE_ADMIN)
                .active(true)
                .build();
        userRepository.save(admin);

        // 2. Seed Demo Student 1: Alex Johnson
        User alex = User.builder()
                .username("alexj")
                .email("alex.johnson@campus.edu")
                .password(passwordEncoder.encode("password123"))
                .fullName("Alex Johnson")
                .department("Computer Science")
                .phoneNumber("555-0142")
                .studentId("CS-2024-881")
                .role(Role.ROLE_USER)
                .active(true)
                .build();
        userRepository.save(alex);

        // 3. Seed Demo Student 2: Sarah Miller
        User sarah = User.builder()
                .username("sarahm")
                .email("sarah.miller@campus.edu")
                .password(passwordEncoder.encode("password123"))
                .fullName("Sarah Miller")
                .department("Bioengineering")
                .phoneNumber("555-0188")
                .studentId("BIO-2023-412")
                .role(Role.ROLE_USER)
                .active(true)
                .build();
        userRepository.save(sarah);

        // Seed Sample Items for realistic demonstrations
        // Item 1: Lost MacBook by Alex
        Item macbook = Item.builder()
                .title("Space Grey MacBook Air M2 13-inch")
                .description("Lost near Library 2nd floor silent study area. Has a GitHub octocat sticker and small scratch on top right corner. Crucial semester code on it!")
                .type(ItemType.LOST)
                .category("Electronics")
                .location("Library 2nd Floor")
                .incidentDate(LocalDate.now().minusDays(2))
                .status(ItemStatus.OPEN)
                .contactInfo("alex.johnson@campus.edu")
                .reporter(alex)
                .build();
        itemRepository.save(macbook);

        // Item 2: Found Apple Laptop by Sarah (High match candidate)
        Item foundMacbook = Item.builder()
                .title("Apple Laptop MacBook Space Grey with stickers")
                .description("Found on desk 14 at the Main University Library level 2 near study cubicles. Turned over to front desk.")
                .type(ItemType.FOUND)
                .category("Electronics")
                .location("Library 2nd Floor")
                .incidentDate(LocalDate.now().minusDays(2))
                .status(ItemStatus.OPEN)
                .contactInfo("sarah.miller@campus.edu")
                .reporter(sarah)
                .build();
        itemRepository.save(foundMacbook);

        // Item 3: Lost Student ID & Keycard by Sarah
        Item keys = Item.builder()
                .title("Campus ID Card & Dorm Keycard on Red Lanyard")
                .description("Red lanyard with 'State University' print holding Student ID for Sarah Miller and dorm door key.")
                .type(ItemType.LOST)
                .category("ID Cards")
                .location("Student Dining Hall")
                .incidentDate(LocalDate.now().minusDays(1))
                .status(ItemStatus.OPEN)
                .contactInfo("sarah.miller@campus.edu")
                .reporter(sarah)
                .build();
        itemRepository.save(keys);

        // Item 4: Found Hydro Flask water bottle
        Item bottle = Item.builder()
                .title("Olive Green Hydro Flask 32oz with National Parks Stickers")
                .description("Found left behind on the bleachers at the University Recreation Center gymnasium after basketball practice.")
                .type(ItemType.FOUND)
                .category("Accessories")
                .location("Recreation Center Gym")
                .incidentDate(LocalDate.now().minusDays(3))
                .status(ItemStatus.OPEN)
                .contactInfo("admin@campusfind.edu")
                .reporter(admin)
                .build();
        itemRepository.save(bottle);
    }
}
