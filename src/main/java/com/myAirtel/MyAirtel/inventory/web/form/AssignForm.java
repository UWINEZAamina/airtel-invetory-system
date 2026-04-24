package com.myAirtel.MyAirtel.inventory.web.form;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class AssignForm {

    @NotBlank
    @Size(max = 120)
    private String owner;

    @NotBlank
    @Size(max = 80)
    private String department;

    @Size(max = 500)
    private String notes;

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
