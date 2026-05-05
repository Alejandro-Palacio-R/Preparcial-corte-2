package com.openbanking.finlink.controller;

import com.openbanking.finlink.dto.FinanceDtos.AddBankRequest;
import com.openbanking.finlink.dto.FinanceDtos.AggregationSummary;
import com.openbanking.finlink.dto.FinanceDtos.ConnectionView;
import com.openbanking.finlink.dto.FinanceDtos.FinancialInsights;
import com.openbanking.finlink.model.User;
import com.openbanking.finlink.service.AggregationService;
import com.openbanking.finlink.service.InsightService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class FinanceController {
    private final AggregationService aggregationService;
    private final InsightService insightService;

    public FinanceController(AggregationService aggregationService, InsightService insightService) {
        this.aggregationService = aggregationService;
        this.insightService = insightService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "FinLink API");
    }

    @GetMapping("/aggregation/summary")
    public AggregationSummary summary(@AuthenticationPrincipal User user) {
        return aggregationService.getSummary(user);
    }

    @GetMapping("/aggregation/connections")
    public List<ConnectionView> connections(@AuthenticationPrincipal User user) {
        return aggregationService.getConnections(user);
    }

    @PostMapping("/aggregation/connections")
    public AggregationSummary addConnection(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AddBankRequest request
    ) {
        return aggregationService.addBank(user, request);
    }

    @DeleteMapping("/aggregation/connections/{id}")
    public AggregationSummary removeConnection(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        return aggregationService.removeBank(user, id);
    }

    @GetMapping("/insights")
    public FinancialInsights insights(@AuthenticationPrincipal User user) {
        return insightService.getInsights(user);
    }
}
