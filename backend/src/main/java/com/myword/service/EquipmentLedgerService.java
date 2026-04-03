package com.myword.service;

import com.myword.entity.EquipmentLedger;

import java.util.List;

public interface EquipmentLedgerService {
    List<EquipmentLedger> getAllLedgers();
    EquipmentLedger getLedgerById(Long id);
    EquipmentLedger createLedger(EquipmentLedger ledger);
    EquipmentLedger updateLedger(Long id, EquipmentLedger ledger);
    void deleteLedger(Long id);
}