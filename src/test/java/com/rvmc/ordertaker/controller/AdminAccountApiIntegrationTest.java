package com.rvmc.ordertaker.controller;

import com.rvmc.ordertaker.entity.Customer;
import com.rvmc.ordertaker.entity.Restaurant;
import com.rvmc.ordertaker.entity.User;
import com.rvmc.ordertaker.entity.enums.Role;
import com.rvmc.ordertaker.repository.CustomerRepository;
import com.rvmc.ordertaker.repository.RestaurantRepository;
import com.rvmc.ordertaker.repository.UserRepository;
import com.rvmc.ordertaker.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:admin-account-api-test;MODE=PostgreSQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class AdminAccountApiIntegrationTest {
    private static final String PASSWORD = "password123";

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private RestaurantRepository restaurantRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;

    private User admin;
    private User customerUser;
    private User ownerUser;
    private String adminToken;
    private String customerToken;
    private String ownerToken;

    @BeforeEach
    void setUp() {
        admin = saveUser("admin", "admin@example.com", Role.ADMIN);
        customerUser = saveUser("customer", "customer@example.com", Role.CUSTOMER);
        ownerUser = saveUser("owner", "owner@example.com", Role.RESTAURANT);

        customerRepository.save(Customer.builder()
                .customerName("Customer Name")
                .address1("Private Customer Address")
                .isActive(true)
                .user(customerUser)
                .build());
        restaurantRepository.save(Restaurant.builder()
                .restaurantName("Example Kitchen")
                .address1("Private Restaurant Address")
                .isActive(true)
                .toDelete(false)
                .owner(ownerUser)
                .build());

        adminToken = jwtService.generateToken(admin);
        customerToken = jwtService.generateToken(customerUser);
        ownerToken = jwtService.generateToken(ownerUser);
    }

    @Test
    void accountDirectory_shouldBeAdminOnlyAndExcludePrivateFields() throws Exception {
        mockMvc.perform(get("/api/v1/admin/accounts")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].userId").value(customerUser.getUserId()))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$[1].userId").value(ownerUser.getUserId()))
                .andExpect(jsonPath("$[1].displayName").value("Example Kitchen"))
                .andExpect(content().string(not(containsString("Private Customer Address"))))
                .andExpect(content().string(not(containsString("Private Restaurant Address"))))
                .andExpect(content().string(not(containsString(customerUser.getPasswordHash()))))
                .andExpect(content().string(not(containsString(ownerUser.getPasswordHash()))))
                .andExpect(content().string(not(containsString("passwordHash"))));

        mockMvc.perform(get("/api/v1/admin/accounts")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void ownerDeactivation_shouldHideRestaurantAndAllowReactivation() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/accounts/{userId}/deactivate", ownerUser.getUserId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));

        mockMvc.perform(get("/api/v1/restaurants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(patch("/api/v1/admin/accounts/{userId}/reactivate", ownerUser.getUserId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(get("/api/v1/restaurants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].restaurantName").value("Example Kitchen"));
    }

    @Test
    void softDeletedOwner_shouldNotBeReactivatedThroughAccountAction() throws Exception {
        Restaurant restaurant = restaurantRepository.findByOwnerUserId(ownerUser.getUserId())
                .orElseThrow();
        restaurant.setIsActive(false);
        restaurant.setToDelete(true);
        restaurantRepository.save(restaurant);

        mockMvc.perform(get("/api/v1/admin/accounts/{userId}", ownerUser.getUserId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SOFT_DELETED"));

        mockMvc.perform(patch("/api/v1/admin/accounts/{userId}/reactivate", ownerUser.getUserId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict());

        Restaurant unchanged = restaurantRepository.findByOwnerUserId(ownerUser.getUserId())
                .orElseThrow();
        assertFalse(unchanged.getIsActive());
        assertTrue(unchanged.getToDelete());
    }

    @Test
    void inactiveAccounts_shouldRejectFutureLoginButKeepExistingTokensValid() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/accounts/{userId}/deactivate", customerUser.getUserId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));
        mockMvc.perform(patch("/api/v1/admin/accounts/{userId}/deactivate", ownerUser.getUserId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));

        String customerInactiveLogin = login("customer@example.com");
        String ownerInactiveLogin = login("owner@example.com");
        assertEquals(customerInactiveLogin, ownerInactiveLogin);
        assertEquals(loginWithInvalidPassword(), customerInactiveLogin);

        mockMvc.perform(get("/api/v1/admin/accounts")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/accounts")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isForbidden());
    }

    private User saveUser(String username, String email, Role role) {
        return userRepository.save(User.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(PASSWORD))
                .role(role)
                .build());
    }

    private String login(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andReturn();
        return result.getResponse().getContentAsString();
    }

    private String loginWithInvalidPassword() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"customer@example.com","password":"wrong-password"}
                                """))
                .andExpect(status().isUnauthorized())
                .andReturn();
        return result.getResponse().getContentAsString();
    }
}
