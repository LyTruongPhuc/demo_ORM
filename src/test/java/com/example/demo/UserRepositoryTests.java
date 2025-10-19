package com.example.demo;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Transactional
public class UserRepositoryTests {

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setup() {
        User admin = new User(null, "admin", "admin@mail.com", "ADMIN", 30, true, LocalDate.now().minusDays(10), "HN");
        User john = new User(null, "john", "john@mail.com", "USER", 25, true, LocalDate.now().minusDays(5), "HCM");
        User jane = new User(null, "jane", "jane@company.com", "USER", 22, false, LocalDate.now().minusDays(2), "DN");

        userRepository.saveAll(List.of(admin, john, jane));
    }

    @Test
    void testFindByUsername() {
        var user = userRepository.findByUsername("admin");
        assertThat(user).isPresent();
    }

    @Test
    void testFindByRole() {
        var users = userRepository.findByRole("USER");
        assertThat(users).hasSize(2);
    }

    @Test
    void testCountByRole() {
        long count = userRepository.countByRole("USER");
        assertThat(count).isEqualTo(2);
    }

    @Test
    void testFindActiveUsers() {
        var users = userRepository.findByActiveTrue();
        assertThat(users).hasSize(2);
    }

    @Test
    void testSearchDynamicByUsernameAndRole() {
        var users = userRepository.searchByUsernameAndRole("jo", "USER");
        assertThat(users).hasSize(1);
    }

    @Test
    void testFilterDynamicUsers() {
        var users = userRepository.filterUsers(null, 23, true);
        assertThat(users).hasSize(2);
    }

    @Test
    void testSearchNative() {
        var users = userRepository.searchNative("j");
        assertThat(users).hasSize(2);
    }

    @Test
    void testFindByCreatedAtBetweenDynamic() {
        var users = userRepository.findByCreatedAtBetweenDynamic(LocalDate.now().minusDays(6), LocalDate.now());
        assertThat(users).hasSize(2);
    }

    @Test
    void testFindByRoles() {
        var users = userRepository.findByRoles(List.of("USER", "ADMIN"));
        assertThat(users).hasSize(3);
    }

    @Test
    void testCountDynamic() {
        long count = userRepository.countDynamic(25, true);
        assertThat(count).isEqualTo(2);
    }
}
