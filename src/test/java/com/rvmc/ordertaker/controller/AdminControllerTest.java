package com.rvmc.ordertaker.controller;

import com.rvmc.ordertaker.dto.AdminAccountResponse;
import com.rvmc.ordertaker.dto.AdminAccountStatus;
import com.rvmc.ordertaker.exception.GlobalExceptionHandler;
import com.rvmc.ordertaker.entity.enums.Role;
import com.rvmc.ordertaker.repository.UserRepository;
import com.rvmc.ordertaker.security.JwtService;
import com.rvmc.ordertaker.service.AdminAccountService;
import com.rvmc.ordertaker.service.RestaurantService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminController.class)
@Import(GlobalExceptionHandler.class)
class AdminControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockitoBean private AdminAccountService accountService;
    @MockitoBean private RestaurantService restaurantService;
    @MockitoBean private JwtService jwtService;
    @MockitoBean private UserRepository userRepository;

    @Test
    void getAccounts_shouldReturnSafeAccountSummaries() throws Exception {
        when(accountService.getAccounts()).thenReturn(List.of(
                new AdminAccountResponse(
                        7L, "customer", "customer@example.com", Role.CUSTOMER,
                        AdminAccountStatus.ACTIVE, "Customer Name"
                )
        ));

        mockMvc.perform(get("/api/v1/admin/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(7))
                .andExpect(jsonPath("$[0].username").value("customer"))
                .andExpect(jsonPath("$[0].email").value("customer@example.com"))
                .andExpect(jsonPath("$[0].role").value("CUSTOMER"))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$[0].displayName").value("Customer Name"))
                .andExpect(jsonPath("$[0].address1").doesNotExist())
                .andExpect(jsonPath("$[0].passwordHash").doesNotExist());
    }

    @Test
    void getAccount_shouldLookupAccountByUserId() throws Exception {
        when(accountService.getAccount(7L)).thenReturn(new AdminAccountResponse(
                7L, "customer", "customer@example.com", Role.CUSTOMER,
                AdminAccountStatus.INACTIVE, "Customer Name"
        ));

        mockMvc.perform(get("/api/v1/admin/accounts/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(7))
                .andExpect(jsonPath("$.status").value("INACTIVE"));

        verify(accountService).getAccount(7L);
    }

    @Test
    void deactivateAccount_shouldReturnUpdatedStatus() throws Exception {
        when(accountService.deactivateAccount(7L)).thenReturn(new AdminAccountResponse(
                7L, "customer", "customer@example.com", Role.CUSTOMER,
                AdminAccountStatus.INACTIVE, "Customer Name"
        ));

        mockMvc.perform(patch("/api/v1/admin/accounts/7/deactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));

        verify(accountService).deactivateAccount(7L);
    }

    @Test
    void reactivateAccount_shouldReturnUpdatedStatus() throws Exception {
        when(accountService.reactivateAccount(7L)).thenReturn(new AdminAccountResponse(
                7L, "customer", "customer@example.com", Role.CUSTOMER,
                AdminAccountStatus.ACTIVE, "Customer Name"
        ));

        mockMvc.perform(patch("/api/v1/admin/accounts/7/reactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(accountService).reactivateAccount(7L);
    }

    @Test
    void deleteRestaurant_shouldInvokeAdminDeletion() throws Exception {
        mockMvc.perform(delete("/api/v1/admin/restaurants/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Restaurant permanently deleted"));
        verify(restaurantService).hardDeleteRestaurantByAdmin(5L);
    }

    @Test
    void reactivateRestaurant_shouldInvokeAdminReactivation() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/restaurants/5/reactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Restaurant reactivated"));
        verify(restaurantService).reactivateRestaurantByAdmin(5L);
    }
}
