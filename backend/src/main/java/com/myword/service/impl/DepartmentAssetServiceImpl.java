package com.myword.service.impl;

import com.myword.entity.DepartmentAsset;
import com.myword.repository.DepartmentAssetRepository;
import com.myword.service.DepartmentAssetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentAssetServiceImpl implements DepartmentAssetService {

    @Autowired
    private DepartmentAssetRepository departmentAssetRepository;

    @Override
    public List<DepartmentAsset> getAllAssets() {
        return departmentAssetRepository.findAll();
    }

    @Override
    public DepartmentAsset getAssetById(Long id) {
        return departmentAssetRepository.findById(id).orElse(null);
    }

    @Override
    public DepartmentAsset createAsset(DepartmentAsset asset) {
        return departmentAssetRepository.save(asset);
    }

    @Override
    public DepartmentAsset updateAsset(Long id, DepartmentAsset asset) {
        DepartmentAsset existingAsset = departmentAssetRepository.findById(id).orElse(null);
        if (existingAsset != null) {
            existingAsset.setAssetName(asset.getAssetName());
            existingAsset.setDetails(asset.getDetails());
            existingAsset.setCreatedBy(asset.getCreatedBy());
            existingAsset.setCreatedAt(asset.getCreatedAt());
            existingAsset.setRemark(asset.getRemark());
            return departmentAssetRepository.save(existingAsset);
        }
        return null;
    }

    @Override
    public void deleteAsset(Long id) {
        departmentAssetRepository.deleteById(id);
    }
}