package com.myAirtel.MyAirtel.inventory.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.myAirtel.MyAirtel.inventory.model.DeviceAsset;

public interface DeviceAssetRepository extends JpaRepository<DeviceAsset, Long> {

    boolean existsByAssetTag(String assetTag);

    boolean existsBySerialNumber(String serialNumber);

    List<DeviceAsset> findAllByOrderByUpdatedAtDesc();
}
