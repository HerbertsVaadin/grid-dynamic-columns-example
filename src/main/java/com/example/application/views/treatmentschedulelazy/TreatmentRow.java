package com.example.application.views.treatmentschedulelazy;

import java.time.LocalDate;
import java.util.Map;

public class TreatmentRow {

    private final String medicineName;
    private final Map<LocalDate, String> dosageByDate;

    public TreatmentRow(String medicineName, Map<LocalDate, String> dosageByDate) {
        this.medicineName = medicineName;
        this.dosageByDate = dosageByDate;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public String getDosage(LocalDate date) {
        return dosageByDate.getOrDefault(date, "");
    }
}
