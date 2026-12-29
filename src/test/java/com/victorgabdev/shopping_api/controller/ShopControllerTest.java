package com.victorgabdev.shopping_api.controller;

import com.victorgabdev.shopping_api.dto.ShopDTO;
import com.victorgabdev.shopping_api.exception.ShopNotFoundException;
import com.victorgabdev.shopping_api.service.ShopService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ShopController.class)
class ShopControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ShopService service;

    private static ShopDTO shop() {
        ShopDTO dto = new ShopDTO();
        dto.setId(1L);
        dto.setUserIdentifier("user-1");
        return dto;
    }

    @Test
    void getAllReturnsShops() throws Exception {
        when(service.getAll()).thenReturn(List.of(shop()));

        mockMvc.perform(get("/shopping"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void findByIdReturnsShop() throws Exception {
        when(service.findById(1L)).thenReturn(shop());

        mockMvc.perform(get("/shopping/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userIdentifier").value("user-1"));
    }

    @Test
    void findByUnknownIdReturns404() throws Exception {
        when(service.findById(99L)).thenThrow(new ShopNotFoundException(99L));

        mockMvc.perform(get("/shopping/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Compra não encontrada: 99"));
    }

    @Test
    void findByInvalidIdReturns400() throws Exception {
        mockMvc.perform(get("/shopping/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void getByUserReturnsShops() throws Exception {
        when(service.getByUser("user-1")).thenReturn(List.of(shop()));

        mockMvc.perform(get("/shopping/user/user-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void getByDateReturnsShops() throws Exception {
        when(service.getByDate(LocalDate.of(2026, 12, 29))).thenReturn(List.of(shop()));

        mockMvc.perform(get("/shopping/date?date=2026-12-29"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/shopping/date", "/shopping/date?date=29-12-2026"})
    void getByMissingOrInvalidDateReturns400(String url) throws Exception {
        mockMvc.perform(get(url)).andExpect(status().isBadRequest());
    }

    @Test
    void getByProductReturnsShops() throws Exception {
        when(service.getByProduct("TV-001")).thenReturn(List.of(shop()));

        mockMvc.perform(get("/shopping/product/TV-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void saveReturns201() throws Exception {
        when(service.save(any(ShopDTO.class))).thenReturn(shop());

        mockMvc.perform(post("/shopping").contentType(MediaType.APPLICATION_JSON).content("""
                        {"userIdentifier":"user-1","items":[{"productIdentifier":"TV-001","price":2499.90}]}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"items\":[{\"productIdentifier\":\"TV-001\",\"price\":10}]}",
            "{\"userIdentifier\":\"user-1\",\"items\":[]}",
            "{\"userIdentifier\":\"user-1\",\"items\":[null]}",
            "{\"userIdentifier\":\"user-1\",\"items\":[{\"productIdentifier\":\"TV-001\",\"price\":-1}]}",
            "{"
    })
    void saveWithInvalidBodyReturns400(String body) throws Exception {
        mockMvc.perform(post("/shopping").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
