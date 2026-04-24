package com.myAirtel.MyAirtel.inventory.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.myAirtel.MyAirtel.inventory.model.AssetCondition;
import com.myAirtel.MyAirtel.inventory.model.AssetStatus;
import com.myAirtel.MyAirtel.inventory.model.DeviceType;
import com.myAirtel.MyAirtel.inventory.repo.DeviceAssetRepository;
import com.myAirtel.MyAirtel.inventory.service.InventoryService;
import com.myAirtel.MyAirtel.inventory.web.form.AssetForm;
import com.myAirtel.MyAirtel.inventory.web.form.AssignForm;

@Component
public class DataSeeder implements CommandLineRunner {

    private final DeviceAssetRepository assetRepository;
    private final InventoryService inventoryService;

    public DataSeeder(DeviceAssetRepository assetRepository, InventoryService inventoryService) {
        this.assetRepository = assetRepository;
        this.inventoryService = inventoryService;
    }

    @Override
    public void run(String... args) {
        if (assetRepository.count() > 0) {
            return;
        }

        AssetForm laptop = new AssetForm();
        laptop.setAssetTag("ATL-LTP-0001");
        laptop.setSerialNumber("SN-LTP-AX12345");
        laptop.setBrand("Dell");
        laptop.setModel("Latitude 5430");
        laptop.setDeviceType(DeviceType.LAPTOP);
        laptop.setCpu("Intel Core i5");
        laptop.setRamGb(16);
        laptop.setStorageGb(512);
        laptop.setOsVersion("Windows 11 Pro");
        laptop.setDepartment("Finance");
        laptop.setConditionStatus(AssetCondition.GOOD);
        laptop.setStatus(AssetStatus.IN_STOCK);
        laptop.setNotes("Ready for assignment");

        Long laptopId = inventoryService.createAsset(laptop).getId();

        AssignForm assignForm = new AssignForm();
        assignForm.setOwner("Ada Okafor");
        assignForm.setDepartment("Finance");
        assignForm.setNotes("Issued for Q2 operations");
        inventoryService.assignAsset(laptopId, assignForm);

        AssetForm mobile = new AssetForm();
        mobile.setAssetTag("ATL-MBL-0007");
        mobile.setSerialNumber("SN-MBL-BX00911");
        mobile.setBrand("Samsung");
        mobile.setModel("Galaxy A54");
        mobile.setDeviceType(DeviceType.MOBILE_PHONE);
        mobile.setRamGb(8);
        mobile.setStorageGb(128);
        mobile.setOsVersion("Android 14");
        mobile.setDepartment("Field Ops");
        mobile.setConditionStatus(AssetCondition.EXCELLENT);
        mobile.setStatus(AssetStatus.IN_STOCK);
        mobile.setNotes("Backup field device");

        inventoryService.createAsset(mobile);
    }
}
