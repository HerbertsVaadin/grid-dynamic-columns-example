package com.example.application.views.treatmentsscheduleeager;

import com.example.application.views.treatmentschedulelazy.TreatmentRow;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@PageTitle("(Eager) Column Grid")
@Route("treatment-schedule-eager")
@Menu(order = 2, icon = LineAwesomeIconUrl.PILLS_SOLID)
public class TreatmentScheduleEagerView extends Div {

    private static final int COLUMN_COUNT = 400;
    private static final LocalDate START_DATE = LocalDate.now();
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yy");

    public TreatmentScheduleEagerView() {
        addClassName("treatment-schedule-view");
        setSizeFull();

        var div = new Div("This is a Grid with eager column rendering. ");
        add(div);

        Grid<TreatmentRow> grid = new Grid<>();
        grid.setWidthFull();
        grid.addThemeVariants(
                GridVariant.LUMO_COLUMN_BORDERS,
                GridVariant.LUMO_ROW_STRIPES,
                GridVariant.LUMO_NO_BORDER);

        var contextMenu = grid.addContextMenu();
        /*contextMenu.addGridContextMenuOpenedListener(event -> {
            contextMenu.removeAll();
            var columnIdO = event.getColumnId();
            if (columnIdO.isPresent()) {
                contextMenu.addComponent(new Div("Column: " + columnIdO.get()));
                contextMenu.addItem("View", event2 -> {
                    var dialog = new Dialog("View");
                    event.getItem().ifPresent(row -> {
                        dialog.add("Medicine: " + row.getMedicineName());
                        dialog.open();
                    });
                });
                contextMenu.addItem("Edit", event2 -> {
                    new Dialog("Edit").open();
                });
                contextMenu.addItem("Delete", event2 -> {
                    new Dialog("Delete").open();
                });
            } else {
                contextMenu.close();
            }

        });*/

        contextMenu.addGridContextMenuOpenedListener(event -> {
            contextMenu.removeAll();
            var columnIdO = event.getColumnId();
            if (columnIdO.isPresent()) {
                contextMenu.addComponent(new Div("Column: " + columnIdO.get()));
                contextMenu.addItem("View", event2 -> {
                    var dialog = new Dialog("View");
                    dialog.open();

                    event2.getItem().ifPresent(row -> {
                        dialog.add("Medicine: " + row.getMedicineName());
                        dialog.open();
                    });
                });
                contextMenu.addItem("Edit", event2 -> {
                    new Dialog("Edit").open();
                });
                contextMenu.addItem("Delete", event2 -> {
                    new Dialog("Delete").open();
                });
            } else {
                contextMenu.close();
            }

        });

        /*contextMenu.addItem("View", event2 -> {
            var dialog = new Dialog("View");
            event2.getItem().ifPresent(row -> {
                dialog.add("Medicine: " + row.getMedicineName());
                dialog.open();
            });
        });
        contextMenu.addItem("Edit", event2 -> {
            new Dialog("Edit").open();
        });
        contextMenu.addItem("Delete", event2 -> {
            new Dialog("Delete").open();
        });*/

        // Frozen medicine name column
        grid.addColumn(TreatmentRow::getMedicineName)
                .setHeader("Medicine")
                .setFrozen(true)
                .setWidth("220px")
                .setFlexGrow(0);

        // 400 date columns — one per day starting from today
        for (int i = 0; i < COLUMN_COUNT; i++) {
            final LocalDate date = START_DATE.plusDays(i);
            Grid.Column<TreatmentRow> col = grid
                    .addColumn(row -> row.getDosage(date))
                    .setWidth("95px")
                    .setFlexGrow(0);
            if (date.equals(START_DATE)) {
                Span todayHeader = new Span(date.format(DATE_FORMAT));
                todayHeader.addClassName("today-header");
                col.setHeader(todayHeader);
            } else {
                col.setHeader(date.format(DATE_FORMAT));
            }
            col.setPartNameGenerator(row -> row.getDosage(date).isEmpty() ? "" : "has-dosage");
        }
        grid.setAllRowsVisible(true);

        grid.setItems(createTreatmentRows());
        add(grid);
    }

    private List<TreatmentRow> createTreatmentRows() {
        List<TreatmentRow> rows = new ArrayList<>();

        // Daily oral targeted therapies
        rows.add(createDailyRow("Imatinib (Gleevec)", "400mg"));
        rows.add(createDailyRow("Erlotinib (Tarceva)", "150mg"));

        // Twice-weekly (Mon / Thu)
        rows.add(createTwiceWeeklyRow("Methotrexate", "2.5mg"));

        // Weekly infusions / injections
        rows.add(createCyclicRow("Paclitaxel", "175mg", 7));
        rows.add(createCyclicRow("Vincristine", "2mg", 7));

        // Days 1-5 of a 28-day cycle
        rows.add(createDaysOfCycleRow("Fluorouracil (5-FU)", "500mg", 28, new int[]{0, 1, 2, 3, 4}));

        // Days 1, 8, 15 of a 28-day cycle
        rows.add(createDaysOfCycleRow("Gemcitabine", "1000mg", 28, new int[]{0, 7, 14}));

        // Every 14 days
        rows.add(createCyclicRow("Oxaliplatin", "100mg", 14));

        // Every 21 days (day 1 of cycle)
        rows.add(createCyclicRow("Docetaxel", "75mg", 21));
        rows.add(createCyclicRow("Carboplatin", "450mg", 21));
        rows.add(createCyclicRow("Cisplatin", "75mg", 21));
        rows.add(createCyclicRow("Doxorubicin", "60mg", 21));
        rows.add(createCyclicRow("Cyclophosphamide", "600mg", 21));
        rows.add(createCyclicRow("Bevacizumab", "400mg", 21));
        rows.add(createCyclicRow("Trastuzumab", "440mg", 21));

        // Rituximab: induction weekly ×4, then maintenance every 56 days
        rows.add(createRituximabRow("Rituximab", "700mg"));

        return rows;
    }

    /** Dose every day for the full schedule window. */
    private TreatmentRow createDailyRow(String medicine, String dosage) {
        Map<LocalDate, String> schedule = new HashMap<>();
        for (int i = 0; i < COLUMN_COUNT; i++) {
            schedule.put(START_DATE.plusDays(i), dosage);
        }
        return new TreatmentRow(medicine, schedule);
    }

    /** Dose on day 0 and then every {@code cycleLength} days. */
    private TreatmentRow createCyclicRow(String medicine, String dosage, int cycleLength) {
        Map<LocalDate, String> schedule = new HashMap<>();
        for (int i = 0; i < COLUMN_COUNT; i += cycleLength) {
            schedule.put(START_DATE.plusDays(i), dosage);
        }
        return new TreatmentRow(medicine, schedule);
    }

    /** Dose on Mondays and Thursdays. */
    private TreatmentRow createTwiceWeeklyRow(String medicine, String dosage) {
        Map<LocalDate, String> schedule = new HashMap<>();
        for (int i = 0; i < COLUMN_COUNT; i++) {
            LocalDate date = START_DATE.plusDays(i);
            DayOfWeek dow = date.getDayOfWeek();
            if (dow == DayOfWeek.MONDAY || dow == DayOfWeek.THURSDAY) {
                schedule.put(date, dosage);
            }
        }
        return new TreatmentRow(medicine, schedule);
    }

    /**
     * Dose on specific offsets within a repeating cycle.
     * For example, {@code activeDays = {0, 7, 14}} with {@code cycleLength = 28}
     * means days 1, 8, and 15 of every 28-day cycle.
     */
    private TreatmentRow createDaysOfCycleRow(String medicine, String dosage,
            int cycleLength, int[] activeDays) {
        Map<LocalDate, String> schedule = new HashMap<>();
        Set<Integer> activeDaySet = new HashSet<>();
        for (int d : activeDays) {
            activeDaySet.add(d);
        }
        for (int i = 0; i < COLUMN_COUNT; i++) {
            if (activeDaySet.contains(i % cycleLength)) {
                schedule.put(START_DATE.plusDays(i), dosage);
            }
        }
        return new TreatmentRow(medicine, schedule);
    }

    /** Rituximab induction (weekly ×4) then maintenance every 56 days. */
    private TreatmentRow createRituximabRow(String medicine, String dosage) {
        Map<LocalDate, String> schedule = new HashMap<>();
        for (int i = 0; i < 4; i++) {
            int day = i * 7;
            if (day < COLUMN_COUNT) {
                schedule.put(START_DATE.plusDays(day), dosage);
            }
        }
        for (int i = 56; i < COLUMN_COUNT; i += 56) {
            schedule.put(START_DATE.plusDays(i), dosage);
        }
        return new TreatmentRow(medicine, schedule);
    }
}
