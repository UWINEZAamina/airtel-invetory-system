package com.myAirtel.MyAirtel.inventory.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.myAirtel.MyAirtel.inventory.model.AssetMovement;

public interface AssetMovementRepository extends JpaRepository<AssetMovement, Long> {

    List<AssetMovement> findTop20ByOrderByMovementDateDescCreatedAtDesc();

    List<AssetMovement> findAllByOrderByMovementDateDescCreatedAtDesc();

    long deleteByAsset_Id(Long assetId);
}
