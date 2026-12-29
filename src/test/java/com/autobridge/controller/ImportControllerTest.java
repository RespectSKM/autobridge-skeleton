package com.autobridge.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.autobridge.domain.IdentifierType;
import com.autobridge.domain.ShipmentStatus;
import com.autobridge.dto.ImportResponse;
import com.autobridge.exception.ImportNotFoundException;
import com.autobridge.service.ImportService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ImportController.class)
class ImportControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ImportService service;

    @Test
    void listsImports() throws Exception {
        when(service.findAll()).thenReturn(List.of(new ImportResponse(1L, "AB-000000000001", "Toyota", "Corolla",
                2018, IdentifierType.VIN, "*************4352", ShipmentStatus.REGISTERED,
                LocalDate.of(2026, 12, 24))));

        mvc.perform(get("/api/imports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].make").value("Toyota"))
                .andExpect(jsonPath("$[0].importerName").doesNotExist());
    }

    @Test
    void rejectsMissingFields() throws Exception {
        mvc.perform(post("/api/imports").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.make").exists());
    }

    @Test
    void returnsNotFoundForAnUnknownId() throws Exception {
        when(service.findById(99L)).thenThrow(new ImportNotFoundException(99L));

        mvc.perform(get("/api/imports/99"))
                .andExpect(status().isNotFound());
    }
}
