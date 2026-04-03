package com.myword.repository;

import com.myword.entity.DepartmentAsset;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentAssetRepository extends JpaRepository<DepartmentAsset, Long> {
}