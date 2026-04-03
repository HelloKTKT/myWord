package com.myword.service;

import com.myword.entity.DepartmentAsset;

import java.util.List;

public interface DepartmentAssetService {
    List<DepartmentAsset> getAllAssets();
    DepartmentAsset getAssetById(Long id);
    DepartmentAsset createAsset(DepartmentAsset asset);
    DepartmentAsset updateAsset(Long id, DepartmentAsset asset);
    void deleteAsset(Long id);
}