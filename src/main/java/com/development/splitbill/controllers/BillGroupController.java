package com.development.splitbill.controllers;

import com.development.splitbill.models.*;
import com.development.splitbill.services.BillGroupService;
import com.development.splitbill.services.ExpenseService;
import com.development.splitbill.services.SettlementService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
@Tag(name = "Split Bill API", description = "Manage groups, expenses, and settlements")
public class BillGroupController {
    private final BillGroupService billGroupService;
    private final ExpenseService expenseService;
    private final SettlementService settlementService;

    @PostMapping
    public ResponseEntity<BillGroupDto> createGroup(@Valid @RequestBody BillGroupRequest request) {
        return ResponseEntity.status(HttpStatus.OK).body(billGroupService.createGroup(request));
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<BillGroupDto> getGroup(@PathVariable String groupId) {
        return ResponseEntity.ok(billGroupService.getGroup(groupId));
    }

    @PostMapping("/{groupId}/expenses")
    public ResponseEntity<ExpenseDto> addExpense(
            @PathVariable String groupId,
            @Valid @RequestBody ExpenseRequest request) {
        return ResponseEntity.status(HttpStatus.OK).body(expenseService.addExpense(groupId, request));
    }

    @GetMapping("/{groupId}/expenses")
    public ResponseEntity<List<ExpenseDto>> getExpenses(@PathVariable String groupId) {
        return ResponseEntity.ok(expenseService.getExpenses(groupId));
    }

    @GetMapping("/{groupId}/settlement")
    public ResponseEntity<SettlementResponse> getSettlement(@PathVariable String groupId) {
        return ResponseEntity.ok(settlementService.getSettlement(groupId));
    }
}
