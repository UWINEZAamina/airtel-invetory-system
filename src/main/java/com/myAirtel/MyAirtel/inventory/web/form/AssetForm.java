package com.myAirtel.MyAirtel.inventory.web.form;

import java.time.LocalDate;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;

import com.myAirtel.MyAirtel.inventory.model.AssetCondition;
import com.myAirtel.MyAirtel.inventory.model.AssetStatus;
import com.myAirtel.MyAirtel.inventory.model.DeviceType;

public class AssetForm {

    @NotBlank
    @Size(max = 50)
    private String assetTag;

    @NotBlank
    @Size(max = 100)
    private String serialNumber;

    @NotBlank
    @Size(max = 80)
    private String brand;

    @NotBlank
    @Size(max = 80)
    private String model;

    @NotNull
    private DeviceType deviceType;

    @Size(max = 80)
    private String cpu;

    private Integer ramGb;

    private Integer storageGb;

    @Size(max = 100)
    private String osVersion;

    @NotBlank
    @Size(max = 80)
    private String department;

    @Size(max = 120)
    private String currentOwner;

    @NotNull
    private AssetCondition conditionStatus;

    @NotNull
    private AssetStatus status;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate purchaseDate;

    @Size(max = 500)
    private String notes;

    public String getAssetTag() {
        return assetTag;
    }

    public void setAssetTag(String assetTag) {
        this.assetTag = assetTag;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public DeviceType getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(DeviceType deviceType) {
        this.deviceType = deviceType;
    }

    public String getCpu() {
        return cpu;
    }

    public void setCpu(String cpu) {
        this.cpu = cpu;
    }

    public Integer getRamGb() {
        return ramGb;
    }

    public void setRamGb(Integer ramGb) {
        this.ramGb = ramGb;
    }

    public Integer getStorageGb() {
        return storageGb;
    }

    public void setStorageGb(Integer storageGb) {
        this.storageGb = storageGb;
    }

    public String getOsVersion() {
        return osVersion;
    }

    public void setOsVersion(String osVersion) {
        this.osVersion = osVersion;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getCurrentOwner() {
        return currentOwner;
    }

    public void setCurrentOwner(String currentOwner) {
        this.currentOwner = currentOwner;
    }

    public AssetCondition getConditionStatus() {
        return conditionStatus;
    }

    public void setConditionStatus(AssetCondition conditionStatus) {
        this.conditionStatus = conditionStatus;
    }

    public AssetStatus getStatus() {
        return status;
    }

    public void setStatus(AssetStatus status) {
        this.status = status;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
