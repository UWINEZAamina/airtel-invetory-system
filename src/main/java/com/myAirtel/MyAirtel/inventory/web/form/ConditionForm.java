package com.myAirtel.MyAirtel.inventory.web.form;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import com.myAirtel.MyAirtel.inventory.model.AssetCondition;

public class ConditionForm {

    @NotNull
    private AssetCondition conditionStatus;

    @Size(max = 500)
    private String notes;

    public AssetCondition getConditionStatus() {
        return conditionStatus;
    }

    public void setConditionStatus(AssetCondition conditionStatus) {
        this.conditionStatus = conditionStatus;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
