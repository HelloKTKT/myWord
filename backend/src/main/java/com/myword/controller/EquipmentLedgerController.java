package com.myword.controller;

import com.myword.entity.EquipmentLedger;
import com.myword.service.EquipmentLedgerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment-ledgers")
public class EquipmentLedgerController {

    @Autowired
    private EquipmentLedgerService equipmentLedgerService;

    @GetMapping
    public List<EquipmentLedger> getAllLedgers() {
        return equipmentLedgerService.getAllLedgers();
    }

    @GetMapping("/{id}")
    public EquipmentLedger getLedgerById(@PathVariable Long id) {
        return equipmentLedgerService.getLedgerById(id);
    }

    @PostMapping
    public EquipmentLedger createLedger(@RequestBody EquipmentLedger ledger) {
        return equipmentLedgerService.createLedger(ledger);
    }

    @PutMapping("/{id}")
    public EquipmentLedger updateLedger(@PathVariable Long id, @RequestBody EquipmentLedger ledger) {
        return equipmentLedgerService.updateLedger(id, ledger);
    }

    @DeleteMapping("/{id}")
    public void deleteLedger(@PathVariable Long id) {
        equipmentLedgerService.deleteLedger(id);
    }
}