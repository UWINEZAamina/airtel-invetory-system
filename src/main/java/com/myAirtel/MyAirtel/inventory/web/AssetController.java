package com.myAirtel.MyAirtel.inventory.web;

import javax.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.myAirtel.MyAirtel.inventory.model.AssetCondition;
import com.myAirtel.MyAirtel.inventory.model.AssetStatus;
import com.myAirtel.MyAirtel.inventory.model.DeviceAsset;
import com.myAirtel.MyAirtel.inventory.model.DeviceType;
import com.myAirtel.MyAirtel.inventory.service.InventoryService;
import com.myAirtel.MyAirtel.inventory.web.form.AssetForm;
import com.myAirtel.MyAirtel.inventory.web.form.AssignForm;
import com.myAirtel.MyAirtel.inventory.web.form.ConditionForm;
import com.myAirtel.MyAirtel.inventory.web.form.ReturnForm;

@Controller
@RequestMapping("/assets")
public class AssetController {

    private final InventoryService inventoryService;

    public AssetController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @ModelAttribute("deviceTypes")
    public DeviceType[] deviceTypes() {
        return DeviceType.values();
    }

    @ModelAttribute("assetStatuses")
    public AssetStatus[] assetStatuses() {
        return AssetStatus.values();
    }

    @ModelAttribute("assetConditions")
    public AssetCondition[] assetConditions() {
        return AssetCondition.values();
    }

    @GetMapping
    public String listAssets(@RequestParam(required = false) String search,
                             @RequestParam(required = false) DeviceType deviceType,
                             @RequestParam(required = false) AssetStatus status,
                             @RequestParam(required = false) String department,
                             Model model) {
        model.addAttribute("assets", inventoryService.findAssets(search, deviceType, status, department));
        model.addAttribute("search", search);
        model.addAttribute("selectedDeviceType", deviceType);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("department", department);
        return "assets/list";
    }

    @GetMapping("/new")
    public String newAssetForm(Model model) {
        AssetForm form = new AssetForm();
        form.setStatus(AssetStatus.IN_STOCK);
        form.setConditionStatus(AssetCondition.GOOD);
        model.addAttribute("assetForm", form);
        model.addAttribute("isEdit", false);
        return "assets/form";
    }

    @PostMapping
    public String createAsset(@Valid @ModelAttribute("assetForm") AssetForm assetForm,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "assets/form";
        }

        try {
            DeviceAsset saved = inventoryService.createAsset(assetForm);
            redirectAttributes.addFlashAttribute("successMessage", "Asset registered successfully.");
            return "redirect:/assets/" + saved.getId();
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("asset.save.failed", ex.getMessage());
            model.addAttribute("isEdit", false);
            return "assets/form";
        }
    }

    @GetMapping("/{id}")
    public String assetDetails(@PathVariable Long id, Model model) {
        model.addAttribute("asset", inventoryService.getAsset(id));
        model.addAttribute("assignForm", new AssignForm());
        model.addAttribute("returnForm", new ReturnForm());
        model.addAttribute("conditionForm", new ConditionForm());
        return "assets/details";
    }

    @GetMapping("/{id}/edit")
    public String editAssetForm(@PathVariable Long id, Model model) {
        DeviceAsset asset = inventoryService.getAsset(id);
        AssetForm form = new AssetForm();
        form.setAssetTag(asset.getAssetTag());
        form.setSerialNumber(asset.getSerialNumber());
        form.setBrand(asset.getBrand());
        form.setModel(asset.getModel());
        form.setDeviceType(asset.getDeviceType());
        form.setCpu(asset.getCpu());
        form.setRamGb(asset.getRamGb());
        form.setStorageGb(asset.getStorageGb());
        form.setOsVersion(asset.getOsVersion());
        form.setDepartment(asset.getDepartment());
        form.setCurrentOwner(asset.getCurrentOwner());
        form.setConditionStatus(asset.getConditionStatus());
        form.setStatus(asset.getStatus());
        form.setPurchaseDate(asset.getPurchaseDate());
        form.setNotes(asset.getNotes());

        model.addAttribute("asset", asset);
        model.addAttribute("assetForm", form);
        model.addAttribute("isEdit", true);
        return "assets/form";
    }

    @PostMapping("/{id}/edit")
    public String updateAsset(@PathVariable Long id,
                              @Valid @ModelAttribute("assetForm") AssetForm assetForm,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("asset", inventoryService.getAsset(id));
            model.addAttribute("isEdit", true);
            return "assets/form";
        }

        try {
            inventoryService.updateAsset(id, assetForm);
            redirectAttributes.addFlashAttribute("successMessage", "Asset updated successfully.");
            return "redirect:/assets/" + id;
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("asset.update.failed", ex.getMessage());
            model.addAttribute("asset", inventoryService.getAsset(id));
            model.addAttribute("isEdit", true);
            return "assets/form";
        }
    }

    @PostMapping("/{id}/assign")
    public String assignAsset(@PathVariable Long id,
                              @Valid @ModelAttribute("assignForm") AssignForm assignForm,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Owner and department are required for assignment.");
            return "redirect:/assets/" + id;
        }

        inventoryService.assignAsset(id, assignForm);
        redirectAttributes.addFlashAttribute("successMessage", "Asset assigned successfully.");
        return "redirect:/assets/" + id;
    }

    @PostMapping("/{id}/return")
    public String returnAsset(@PathVariable Long id,
                              @Valid @ModelAttribute("returnForm") ReturnForm returnForm,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Condition is required for return operation.");
            return "redirect:/assets/" + id;
        }

        inventoryService.returnAsset(id, returnForm);
        redirectAttributes.addFlashAttribute("successMessage", "Asset returned to stock.");
        return "redirect:/assets/" + id;
    }

    @PostMapping("/{id}/condition")
    public String updateCondition(@PathVariable Long id,
                                  @Valid @ModelAttribute("conditionForm") ConditionForm conditionForm,
                                  BindingResult bindingResult,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a valid condition.");
            return "redirect:/assets/" + id;
        }

        inventoryService.updateCondition(id, conditionForm);
        redirectAttributes.addFlashAttribute("successMessage", "Condition updated.");
        return "redirect:/assets/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteAsset(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        inventoryService.deleteAsset(id);
        redirectAttributes.addFlashAttribute("successMessage", "Asset deleted successfully.");
        return "redirect:/assets";
    }
}
