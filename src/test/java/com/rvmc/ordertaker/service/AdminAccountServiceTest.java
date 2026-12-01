package com.rvmc.ordertaker.service;

import com.rvmc.ordertaker.dto.AdminAccountResponse;
import com.rvmc.ordertaker.dto.AdminAccountStatus;
import com.rvmc.ordertaker.entity.Customer;
import com.rvmc.ordertaker.entity.Restaurant;
import com.rvmc.ordertaker.entity.User;
import com.rvmc.ordertaker.entity.enums.Role;
import com.rvmc.ordertaker.exception.ResourceAlreadyTaggedAsDeletedException;
import com.rvmc.ordertaker.exception.ResourceNotFoundException;
import com.rvmc.ordertaker.repository.CustomerRepository;
import com.rvmc.ordertaker.repository.RestaurantRepository;
import com.rvmc.ordertaker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminAccountServiceTest {
    private CustomerRepository customerRepository;
    private RestaurantRepository restaurantRepository;
    private UserRepository userRepository;
    private AdminAccountService service;

    @BeforeEach
    void setUp() {
        customerRepository = mock(CustomerRepository.class);
        restaurantRepository = mock(RestaurantRepository.class);
        userRepository = mock(UserRepository.class);
        service = new AdminAccountService(customerRepository, restaurantRepository, userRepository);
    }

    @Test
    void getAccounts_shouldCombineCustomerAndOwnerProfilesInUserIdOrder() {
        Customer customer = Customer.builder()
                .customerName("Customer Name")
                .isActive(false)
                .user(user(2L, Role.CUSTOMER))
                .build();
        Restaurant restaurant = Restaurant.builder()
                .restaurantName("Restaurant Name")
                .isActive(true)
                .toDelete(false)
                .owner(user(1L, Role.RESTAURANT))
                .build();
        when(customerRepository.findAll()).thenReturn(List.of(customer));
        when(restaurantRepository.findAll()).thenReturn(List.of(restaurant));

        assertEquals(List.of(
                new AdminAccountResponse(
                        1L, "user-1", "user-1@example.com", Role.RESTAURANT,
                        AdminAccountStatus.ACTIVE, "Restaurant Name"
                ),
                new AdminAccountResponse(
                        2L, "user-2", "user-2@example.com", Role.CUSTOMER,
                        AdminAccountStatus.INACTIVE, "Customer Name"
                )
        ), service.getAccounts());
    }

    @Test
    void getAccount_shouldReturnNotFoundForAdminUsers() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L, Role.ADMIN)));

        assertThrows(ResourceNotFoundException.class, () -> service.getAccount(1L));
    }

    @Test
    void getAccount_shouldReturnNotFoundForUnknownUsers() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getAccount(99L));
    }

    @Test
    void deactivateAccount_shouldDeactivateCustomer() {
        Customer customer = Customer.builder()
                .customerName("Customer Name")
                .isActive(true)
                .user(user(2L, Role.CUSTOMER))
                .build();
        when(userRepository.findById(2L)).thenReturn(Optional.of(user(2L, Role.CUSTOMER)));
        when(customerRepository.findByUserUserId(2L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(customer)).thenReturn(customer);

        AdminAccountResponse response = service.deactivateAccount(2L);

        assertEquals(AdminAccountStatus.INACTIVE, response.status());
        verify(customerRepository).save(customer);
    }

    @Test
    void deactivateAccount_shouldHideRestaurantWithoutChangingSoftDeleteState() {
        Restaurant restaurant = Restaurant.builder()
                .restaurantId(4L)
                .restaurantName("Restaurant Name")
                .isActive(true)
                .toDelete(false)
                .owner(user(1L, Role.RESTAURANT))
                .build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L, Role.RESTAURANT)));
        when(restaurantRepository.findByOwnerUserId(1L)).thenReturn(Optional.of(restaurant));
        when(restaurantRepository.save(restaurant)).thenReturn(restaurant);

        AdminAccountResponse response = service.deactivateAccount(1L);

        assertEquals(AdminAccountStatus.INACTIVE, response.status());
        assertFalse(restaurant.getToDelete());
        verify(restaurantRepository).save(restaurant);
    }

    @Test
    void reactivateAccount_shouldNotRestoreSoftDeletedRestaurant() {
        Restaurant restaurant = Restaurant.builder()
                .restaurantId(4L)
                .restaurantName("Restaurant Name")
                .isActive(false)
                .toDelete(true)
                .owner(user(1L, Role.RESTAURANT))
                .build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L, Role.RESTAURANT)));
        when(restaurantRepository.findByOwnerUserId(1L)).thenReturn(Optional.of(restaurant));

        assertThrows(ResourceAlreadyTaggedAsDeletedException.class,
                () -> service.reactivateAccount(1L));
        verify(restaurantRepository, never()).save(restaurant);
        assertTrue(restaurant.getToDelete());
        assertFalse(restaurant.getIsActive());
    }

    @Test
    void reactivateAccount_shouldRestoreInactiveRestaurant() {
        Restaurant restaurant = Restaurant.builder()
                .restaurantId(4L)
                .restaurantName("Restaurant Name")
                .isActive(false)
                .toDelete(false)
                .owner(user(1L, Role.RESTAURANT))
                .build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L, Role.RESTAURANT)));
        when(restaurantRepository.findByOwnerUserId(1L)).thenReturn(Optional.of(restaurant));
        when(restaurantRepository.save(restaurant)).thenReturn(restaurant);

        AdminAccountResponse response = service.reactivateAccount(1L);

        assertEquals(AdminAccountStatus.ACTIVE, response.status());
        assertTrue(restaurant.getIsActive());
        assertFalse(restaurant.getToDelete());
    }

    @Test
    void reactivateAccount_shouldReactivateCustomer() {
        Customer customer = Customer.builder()
                .customerName("Customer Name")
                .isActive(false)
                .user(user(2L, Role.CUSTOMER))
                .build();
        when(userRepository.findById(2L)).thenReturn(Optional.of(user(2L, Role.CUSTOMER)));
        when(customerRepository.findByUserUserId(2L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(customer)).thenReturn(customer);

        AdminAccountResponse response = service.reactivateAccount(2L);

        assertEquals(AdminAccountStatus.ACTIVE, response.status());
        assertTrue(customer.getIsActive());
    }

    private User user(Long id, Role role) {
        return User.builder()
                .userId(id)
                .username("user-" + id)
                .email("user-" + id + "@example.com")
                .passwordHash("not-returned")
                .role(role)
                .build();
    }
}
