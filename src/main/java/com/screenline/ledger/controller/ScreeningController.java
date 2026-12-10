package com.screenline.ledger.controller;

import com.screenline.ledger.dto.ScreeningDetailResponse;
import com.screenline.ledger.dto.ScreenRequest;
import com.screenline.ledger.dto.ScreenResponse;
import com.screenline.ledger.model.ScreeningRecord;
import com.screenline.ledger.service.ScreeningService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ScreeningController {

    private final ScreeningService screeningService;

    public ScreeningController(ScreeningService screeningService) {
        this.screeningService = screeningService;
    }

    @PostMapping("/screen")
    public ScreenResponse screen(@Valid @RequestBody ScreenRequest request) {
        return screeningService.screen(request);
    }

    @GetMapping("/screenings")
    public List<ScreeningRecord> recentScreenings() {
        return screeningService.recentScreenings();
    }

    @GetMapping("/screenings/{id}")
    public ScreeningDetailResponse screeningById(@PathVariable UUID id) {
        return screeningService.screeningById(id);
    }
}
