package com.autobridge.controller;

import com.autobridge.dto.CreateImportRequest;
import com.autobridge.dto.ImportResponse;
import com.autobridge.service.ImportService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/imports")
public class ImportController {
    private final ImportService service;

    public ImportController(ImportService service) {
        this.service = service;
    }

    @GetMapping
    public List<ImportResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ImportResponse findById(@PathVariable("id") Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<ImportResponse> registerImport(@Valid @RequestBody CreateImportRequest request) {
        ImportResponse created = service.register(request);
        return ResponseEntity.created(URI.create("/api/imports/" + created.id())).body(created);
    }
}
