package com.myword.service.impl;

import com.myword.entity.EquipmentLedger;
import com.myword.repository.EquipmentLedgerRepository;
import com.myword.service.EquipmentLedgerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EquipmentLedgerServiceImpl implements EquipmentLedgerService {

    @Autowired
    private EquipmentLedgerRepository equipmentLedgerRepository;

    @Override
    public List<EquipmentLedger> getAllLedgers() {
        return equipmentLedgerRepository.findAll();
    }

    @Override
    public EquipmentLedger getLedgerById(Long id) {
        return equipmentLedgerRepository.findById(id).orElse(null);
    }

    @Override
    public EquipmentLedger createLedger(EquipmentLedger ledger) {
        return equipmentLedgerRepository.save(ledger);
    }

    @Override
    public EquipmentLedger updateLedger(Long id, EquipmentLedger ledger) {
        EquipmentLedger existingLedger = equipmentLedgerRepository.findById(id).orElse(null);
        if (existingLedger != null) {
            existingLedger.setEquipmentName(ledger.getEquipmentName());
            existingLedger.setEquipmentDetails(ledger.getEquipmentDetails());
            existingLedger.setCreatedBy(ledger.getCreatedBy());
            existingLedger.setCreatedAt(ledger.getCreatedAt());
            existingLedger.setRemark(ledger.getRemark());
            return equipmentLedgerRepository.save(existingLedger);
        }
        return null;
    }

    @Override
    public void deleteLedger(Long id) {
        equipmentLedgerRepository.deleteById(id);
    }
}