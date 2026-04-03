package com.myword.controller;

import com.myword.entity.DepartmentAsset;
import com.myword.service.DepartmentAssetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/department-assets")
public class DepartmentAssetController {

    @Autowired
    private DepartmentAssetService departmentAssetService;

    @GetMapping
    public List<DepartmentAsset> getAllAssets() {
        return departmentAssetService.getAllAssets();
    }

    @GetMapping("/{id}")
    public DepartmentAsset getAssetById(@PathVariable Long id) {
        return departmentAssetService.getAssetById(id);
    }

    @PostMapping
    public DepartmentAsset createAsset(@RequestBody DepartmentAsset asset) {
        return departmentAssetService.createAsset(asset);
    }

    @PutMapping("/{id}")
    public DepartmentAsset updateAsset(@PathVariable Long id, @RequestBody DepartmentAsset asset) {
        return departmentAssetService.updateAsset(id, asset);
    }

    @DeleteMapping("/{id}")
    public void deleteAsset(@PathVariable Long id) {
        departmentAssetService.deleteAsset(id);
    }
}