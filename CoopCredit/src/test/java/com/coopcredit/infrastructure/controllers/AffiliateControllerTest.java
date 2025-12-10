package com.coopcredit.infrastructure.controllers;

import com.coopcredit.domain.model.Affiliate;
import com.coopcredit.domain.ports.in.AffiliateUseCases;
import com.coopcredit.infrastructure.mappers.AffiliateMapper;
import com.coopcredit.infrastructure.web.dto.AffiliateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Affiliate Controller Integration Tests")
class AffiliateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AffiliateUseCases affiliateUseCases;

    @MockBean
    private AffiliateMapper affiliateMapper;

    @Test
    @DisplayName("Should create affiliate with valid data")
    @WithMockUser(roles = "ADMIN")
    void testCreateAffiliateSuccess() throws Exception {
        AffiliateRequest request = new AffiliateRequest();
        request.setDocumento("1017654311");
        request.setNombre("Juan Perez");
        request.setSalario(new BigDecimal("2000000"));
        request.setJoinedAt(LocalDate.now());

        UUID affiliateId = UUID.randomUUID();
        Affiliate affiliate = Affiliate.create(
                affiliateId,
                "1017654311",
                "Juan Perez",
                new BigDecimal("2000000"),
                LocalDate.now()
        );

        when(affiliateUseCases.register(any())).thenReturn(affiliate);
        when(affiliateMapper.affiliateToResponse(affiliate)).thenReturn(
                new com.coopcredit.infrastructure.web.dto.AffiliateResponse(
                        affiliateId, "1017654311", "Juan Perez", new BigDecimal("2000000"), LocalDate.now(), "ACTIVE"
                )
        );

        mockMvc.perform(post("/api/affiliates")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.documento").value("1017654311"));
    }

    @Test
    @DisplayName("Should return 401 when not authenticated")
    void testCreateAffiliateUnauthorized() throws Exception {
        AffiliateRequest request = new AffiliateRequest();
        request.setDocumento("1017654311");
        request.setNombre("Juan Perez");
        request.setSalario(new BigDecimal("2000000"));

        mockMvc.perform(post("/api/affiliates")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 403 when user lacks ADMIN role")
    @WithMockUser(roles = "AFILIADO")
    void testCreateAffiliateForbidden() throws Exception {
        AffiliateRequest request = new AffiliateRequest();
        request.setDocumento("1017654311");
        request.setNombre("Juan Perez");
        request.setSalario(new BigDecimal("2000000"));

        mockMvc.perform(post("/api/affiliates")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should get affiliate by ID")
    @WithMockUser(roles = "ADMIN")
    void testGetAffiliateSuccess() throws Exception {
        UUID affiliateId = UUID.randomUUID();
        Affiliate affiliate = Affiliate.create(
                affiliateId,
                "1017654311",
                "Juan Perez",
                new BigDecimal("2000000"),
                LocalDate.now()
        );

        when(affiliateUseCases.findById(affiliateId)).thenReturn(Optional.of(affiliate));
        when(affiliateMapper.affiliateToResponse(affiliate)).thenReturn(
                new com.coopcredit.infrastructure.web.dto.AffiliateResponse(
                        affiliateId, "1017654311", "Juan Perez", new BigDecimal("2000000"), LocalDate.now(), "ACTIVE"
                )
        );

        mockMvc.perform(get("/api/affiliates/{id}", affiliateId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists());
    }
}