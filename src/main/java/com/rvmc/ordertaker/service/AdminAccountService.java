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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class AdminAccountService {
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public List<AdminAccountResponse> getAccounts() {
        Stream<AdminAccountResponse> customers = customerRepository.findAll().stream()
                .map(this::toResponse);
        Stream<AdminAccountResponse> restaurantOwners = restaurantRepository.findAll().stream()
                .map(this::toResponse);
        return Stream.concat(customers, restaurantOwners)
                .sorted(Comparator.comparing(AdminAccountResponse::userId))
                .toList();
    }

    public AdminAccountResponse getAccount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", userId));
        return switch (user.getRole()) {
            case CUSTOMER -> customerRepository.findByUserUserId(userId)
                    .map(this::toResponse)
                    .orElseThrow(() -> new ResourceNotFoundException("Account", userId));
            case RESTAURANT -> restaurantRepository.findByOwnerUserId(userId)
                    .map(this::toResponse)
                    .orElseThrow(() -> new ResourceNotFoundException("Account", userId));
            case ADMIN -> throw new ResourceNotFoundException("Account", userId);
        };
    }

    public AdminAccountResponse deactivateAccount(Long userId) {
        return updateAccountStatus(userId, false);
    }

    public AdminAccountResponse reactivateAccount(Long userId) {
        return updateAccountStatus(userId, true);
    }

    private AdminAccountResponse updateAccountStatus(Long userId, boolean active) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", userId));
        return switch (user.getRole()) {
            case CUSTOMER -> {
                Customer customer = customerRepository.findByUserUserId(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Account", userId));
                customer.setIsActive(active);
                yield toResponse(customerRepository.save(customer));
            }
            case RESTAURANT -> {
                Restaurant restaurant = restaurantRepository.findByOwnerUserId(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Account", userId));
                if (active && Boolean.TRUE.equals(restaurant.getToDelete())) {
                    throw new ResourceAlreadyTaggedAsDeletedException(
                            restaurant.getRestaurantId(),
                            "Restaurant"
                    );
                }
                restaurant.setIsActive(active);
                yield toResponse(restaurantRepository.save(restaurant));
            }
            case ADMIN -> throw new ResourceNotFoundException("Account", userId);
        };
    }

    private AdminAccountResponse toResponse(Customer customer) {
        User user = customer.getUser();
        return new AdminAccountResponse(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                Boolean.TRUE.equals(customer.getIsActive())
                        ? AdminAccountStatus.ACTIVE
                        : AdminAccountStatus.INACTIVE,
                customer.getCustomerName()
        );
    }

    private AdminAccountResponse toResponse(Restaurant restaurant) {
        User user = restaurant.getOwner();
        AdminAccountStatus status;
        if (Boolean.TRUE.equals(restaurant.getToDelete())) {
            status = AdminAccountStatus.SOFT_DELETED;
        } else if (Boolean.TRUE.equals(restaurant.getIsActive())) {
            status = AdminAccountStatus.ACTIVE;
        } else {
            status = AdminAccountStatus.INACTIVE;
        }
        return new AdminAccountResponse(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                status,
                restaurant.getRestaurantName()
        );
    }
}
