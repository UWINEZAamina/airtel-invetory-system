package com.myAirtel.MyAirtel.inventory.service;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.myAirtel.MyAirtel.inventory.model.AssetCondition;
import com.myAirtel.MyAirtel.inventory.model.AssetMovement;
import com.myAirtel.MyAirtel.inventory.model.AssetStatus;
import com.myAirtel.MyAirtel.inventory.model.DeviceAsset;
import com.myAirtel.MyAirtel.inventory.model.DeviceType;
import com.myAirtel.MyAirtel.inventory.model.MovementType;
import com.myAirtel.MyAirtel.inventory.repo.AssetMovementRepository;
import com.myAirtel.MyAirtel.inventory.repo.DeviceAssetRepository;
import com.myAirtel.MyAirtel.inventory.web.form.AssetForm;
import com.myAirtel.MyAirtel.inventory.web.form.AssignForm;
import com.myAirtel.MyAirtel.inventory.web.form.ConditionForm;
import com.myAirtel.MyAirtel.inventory.web.form.ReturnForm;

@Service
public class InventoryService {

    private final DeviceAssetRepository assetRepository;
    private final AssetMovementRepository movementRepository;

    public InventoryService(DeviceAssetRepository assetRepository, AssetMovementRepository movementRepository) {
        this.assetRepository = assetRepository;
        this.movementRepository = movementRepository;
    }

    public List<DeviceAsset> findAssets(String search, DeviceType deviceType, AssetStatus status, String department) {
        String normalizedSearch = normalize(search);
        String normalizedDepartment = normalize(department);

        return assetRepository.findAllByOrderByUpdatedAtDesc().stream()
                .filter(asset -> !StringUtils.hasText(normalizedSearch)
                        || contains(asset.getAssetTag(), normalizedSearch)
                        || contains(asset.getSerialNumber(), normalizedSearch)
                        || contains(asset.getBrand(), normalizedSearch)
                        || contains(asset.getModel(), normalizedSearch)
                        || contains(asset.getCurrentOwner(), normalizedSearch))
                .filter(asset -> deviceType == null || asset.getDeviceType() == deviceType)
                .filter(asset -> status == null || asset.getStatus() == status)
                .filter(asset -> !StringUtils.hasText(normalizedDepartment)
                        || contains(asset.getDepartment(), normalizedDepartment))
                .collect(Collectors.toList());
    }

    public List<AssetMovement> findMovements(LocalDate fromDate,
                                             LocalDate toDate,
                                             String department,
                                             DeviceType deviceType,
                                             AssetStatus status) {
        String normalizedDepartment = normalize(department);

        return movementRepository.findAllByOrderByMovementDateDescCreatedAtDesc().stream()
                .filter(movement -> fromDate == null || !movement.getMovementDate().isBefore(fromDate))
                .filter(movement -> toDate == null || !movement.getMovementDate().isAfter(toDate))
                .filter(movement -> !StringUtils.hasText(normalizedDepartment)
                        || contains(movement.getAsset().getDepartment(), normalizedDepartment)
                        || contains(movement.getToDepartment(), normalizedDepartment)
                        || contains(movement.getFromDepartment(), normalizedDepartment))
                .filter(movement -> deviceType == null || movement.getAsset().getDeviceType() == deviceType)
                .filter(movement -> status == null || movement.getAsset().getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<AssetMovement> latestMovements() {
        return movementRepository.findTop20ByOrderByMovementDateDescCreatedAtDesc();
    }

    public DeviceAsset getAsset(Long id) {
        return assetRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Asset not found: " + id));
    }

    public Map<AssetStatus, Long> countByStatus() {
        Map<AssetStatus, Long> counts = new EnumMap<>(AssetStatus.class);
        for (AssetStatus status : AssetStatus.values()) {
            counts.put(status, 0L);
        }
        assetRepository.findAll().forEach(asset -> counts.compute(asset.getStatus(), (k, v) -> v + 1));
        return counts;
    }

    public long totalAssets() {
        return assetRepository.count();
    }

    @Transactional
    public DeviceAsset createAsset(AssetForm form) {
        if (assetRepository.existsByAssetTag(form.getAssetTag())) {
            throw new IllegalArgumentException("Asset tag already exists.");
        }
        if (assetRepository.existsBySerialNumber(form.getSerialNumber())) {
            throw new IllegalArgumentException("Serial number already exists.");
        }

        DeviceAsset asset = new DeviceAsset();
        mapAssetForm(asset, form);
        DeviceAsset saved = assetRepository.save(asset);

        logMovement(saved, MovementType.REGISTERED, null, saved.getCurrentOwner(),
                null, saved.getDepartment(), "Asset registered in system");
        return saved;
    }

    @Transactional
    public DeviceAsset updateAsset(Long id, AssetForm form) {
        DeviceAsset asset = getAsset(id);
        if (!Objects.equals(asset.getAssetTag(), form.getAssetTag()) && assetRepository.existsByAssetTag(form.getAssetTag())) {
            throw new IllegalArgumentException("Asset tag already exists.");
        }
        if (!Objects.equals(asset.getSerialNumber(), form.getSerialNumber())
                && assetRepository.existsBySerialNumber(form.getSerialNumber())) {
            throw new IllegalArgumentException("Serial number already exists.");
        }

        String fromOwner = asset.getCurrentOwner();
        String fromDepartment = asset.getDepartment();

        mapAssetForm(asset, form);
        DeviceAsset saved = assetRepository.save(asset);

        if (!Objects.equals(fromOwner, saved.getCurrentOwner()) || !Objects.equals(fromDepartment, saved.getDepartment())) {
            logMovement(saved, MovementType.OWNERSHIP_UPDATED,
                    fromOwner, saved.getCurrentOwner(), fromDepartment, saved.getDepartment(),
                    "Ownership or department updated from asset edit");
        }
        return saved;
    }

    @Transactional
    public void assignAsset(Long id, AssignForm form) {
        DeviceAsset asset = getAsset(id);

        String fromOwner = asset.getCurrentOwner();
        String fromDepartment = asset.getDepartment();

        asset.setCurrentOwner(form.getOwner().trim());
        asset.setDepartment(form.getDepartment().trim());
        asset.setStatus(AssetStatus.ASSIGNED);
        assetRepository.save(asset);

        logMovement(asset, MovementType.ASSIGNED, fromOwner, asset.getCurrentOwner(),
                fromDepartment, asset.getDepartment(), form.getNotes());
    }

    @Transactional
    public void returnAsset(Long id, ReturnForm form) {
        DeviceAsset asset = getAsset(id);

        String fromOwner = asset.getCurrentOwner();
        String fromDepartment = asset.getDepartment();

        asset.setCurrentOwner(null);
        asset.setConditionStatus(form.getConditionStatus());
        asset.setStatus(AssetStatus.IN_STOCK);
        assetRepository.save(asset);

        logMovement(asset, MovementType.RETURNED, fromOwner, null,
                fromDepartment, fromDepartment, form.getNotes());
    }

    @Transactional
    public void updateCondition(Long id, ConditionForm form) {
        DeviceAsset asset = getAsset(id);

        asset.setConditionStatus(form.getConditionStatus());
        assetRepository.save(asset);

        logMovement(asset, MovementType.CONDITION_UPDATED,
                asset.getCurrentOwner(), asset.getCurrentOwner(),
                asset.getDepartment(), asset.getDepartment(), form.getNotes());
    }

    @Transactional
    public void deleteAsset(Long id) {
        DeviceAsset asset = getAsset(id);
        movementRepository.deleteByAsset_Id(asset.getId());
        assetRepository.delete(asset);
    }

    private void mapAssetForm(DeviceAsset asset, AssetForm form) {
        asset.setAssetTag(form.getAssetTag().trim());
        asset.setSerialNumber(form.getSerialNumber().trim());
        asset.setBrand(form.getBrand().trim());
        asset.setModel(form.getModel().trim());
        asset.setDeviceType(form.getDeviceType());
        asset.setCpu(trimToNull(form.getCpu()));
        asset.setRamGb(form.getRamGb());
        asset.setStorageGb(form.getStorageGb());
        asset.setOsVersion(trimToNull(form.getOsVersion()));
        asset.setDepartment(form.getDepartment().trim());
        asset.setCurrentOwner(trimToNull(form.getCurrentOwner()));
        asset.setConditionStatus(form.getConditionStatus());
        asset.setStatus(form.getStatus());
        asset.setPurchaseDate(form.getPurchaseDate());
        asset.setNotes(trimToNull(form.getNotes()));
    }

    private void logMovement(DeviceAsset asset,
                             MovementType movementType,
                             String fromOwner,
                             String toOwner,
                             String fromDepartment,
                             String toDepartment,
                             String notes) {
        AssetMovement movement = new AssetMovement();
        movement.setAsset(asset);
        movement.setMovementType(movementType);
        movement.setFromOwner(trimToNull(fromOwner));
        movement.setToOwner(trimToNull(toOwner));
        movement.setFromDepartment(trimToNull(fromDepartment));
        movement.setToDepartment(trimToNull(toDepartment));
        movement.setMovementDate(LocalDate.now());
        movement.setNotes(trimToNull(notes));
        movementRepository.save(movement);
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private boolean contains(String source, String query) {
        return source != null && source.toLowerCase().contains(query);
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toLowerCase();
    }
}
