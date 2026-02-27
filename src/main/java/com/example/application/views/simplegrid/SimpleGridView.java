package com.example.application.views.simplegrid;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.List;
import java.util.Optional;

import org.vaadin.lineawesome.LineAwesomeIconUrl;

@PageTitle("Simple Grid")
@Route("simple-grid")
@Menu(order = 1, icon = LineAwesomeIconUrl.TABLE_SOLID)
public class SimpleGridView extends Div {

    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_CITY = "city";
    private static final String COLUMN_COUNTRY = "country";


    public record Person(String name, String city, String country) {}

    public SimpleGridView() {
        setSizeFull();

        Grid<Person> grid = new Grid<>(Person.class, false);
        grid.addColumn(Person::name).setHeader("Name").setId(COLUMN_NAME);
        grid.addColumn(Person::city).setHeader("City").setId(COLUMN_CITY);
        grid.addColumn(Person::country).setHeader("Country").setId(COLUMN_COUNTRY);
        grid.setItems(List.of(
            new Person("Alice Johnson", "New York", "USA"),
            new Person("Bob Smith", "London", "UK"),
            new Person("Carlos Rivera", "Madrid", "Spain"),
            new Person("Diana Chen", "Shanghai", "China"),
            new Person("Eva Müller", "Berlin", "Germany")
        ));

        addContextMenuWithDomEvents(grid);

        add(grid);
    }

	private void addContextMenuThroughMenuOpenListener(Grid<Person> grid) {
		var contextMenu = grid.addContextMenu();
        contextMenu.addGridContextMenuOpenedListener(event -> {
            var item = event.getItem();
            var columnId = event.getColumnId().orElse("");
            contextMenu.removeAll();
            if (COLUMN_NAME.equals(columnId)) {
                var name = item.map(Person::name).orElse("");
                contextMenu.addItem("Add as contact", event2 -> {
                    Notification.show(name + " added as contact");
                });
                contextMenu.addItem("Call", event2 -> {
                    Notification.show("Calling " + name);
                });
            } else if (COLUMN_CITY.equals(columnId)) {
                var city = item.map(Person::city).orElse("");
                contextMenu.addItem("Add to favorites", event2 -> {
                    Notification.show(city + " added to favorites");
                });
                contextMenu.addItem("Destroy", event2 -> {
                    Notification.show(city + " destroyed");
                });
            } else if (COLUMN_COUNTRY.equals(columnId)) {
                var country = item.map(Person::country).orElse("");
                contextMenu.addItem("Negotiate a trade deal with " + country, event2 -> {
                    Notification.show(country + " accepted the trade deal.");
                });
                contextMenu.addItem("Invade", event2 -> {
                        Notification.show("Another war started with " + country);
                });
            }
        });
	}

    private String column;

    private void addContextMenuDynamic(Grid<Person> grid) {
        var contextMenu = grid.addContextMenu();
        contextMenu.addGridContextMenuOpenedListener(event -> {
            column = event.getColumnId().orElse("");
        });

        contextMenu.setDynamicContentHandler(person -> {
            var item = Optional.ofNullable(person);
            var columnId = column;
            contextMenu.removeAll();
            if (COLUMN_NAME.equals(columnId)) {
                var name = item.map(Person::name).orElse("");
                contextMenu.addItem("Add as contact", event2 -> {
                    Notification.show(name + " added as contact");
                });
                contextMenu.addItem("Call", event2 -> {
                    Notification.show("Calling " + name);
                });
            } else if (COLUMN_CITY.equals(columnId)) {
                var city = item.map(Person::city).orElse("");
                contextMenu.addItem("Add to favorites", event2 -> {
                    Notification.show(city + " added to favorites");
                });
                contextMenu.addItem("Destroy", event2 -> {
                    Notification.show(city + " destroyed");
                });
            } else if (COLUMN_COUNTRY.equals(columnId)) {
                var country = item.map(Person::country).orElse("");
                contextMenu.addItem("Negotiate a trade deal with " + country, event2 -> {
                    Notification.show(country + " accepted the trade deal.");
                });
                contextMenu.addItem("Invade", event2 -> {
                    Notification.show("Another war started with " + country);
                });
            }
            return true;
        });
    }


    private void addContextMenuWithDomEvents(Grid<Person> grid) {
        var contextMenu = grid.addContextMenu();

        String expression = "function(){const col=element.getEventContext(event).column;return col ? col.id : '';}()";
        grid.getElement().addEventListener("contextmenu", event -> {
            column = event.getEventData().get(expression).asString();
        }).addEventData(expression);
        contextMenu.setDynamicContentHandler(person -> {
            var item = Optional.ofNullable(person);
            var columnId = column;
            contextMenu.removeAll();
            if (COLUMN_NAME.equals(columnId)) {
                var name = item.map(Person::name).orElse("");
                contextMenu.addItem("Add as contact", event2 -> {
                    Notification.show(name + " added as contact");
                });
                contextMenu.addItem("Call", event2 -> {
                    Notification.show("Calling " + name);
                });
            } else if (COLUMN_CITY.equals(columnId)) {
                var city = item.map(Person::city).orElse("");
                contextMenu.addItem("Add to favorites", event2 -> {
                    Notification.show(city + " added to favorites");
                });
                contextMenu.addItem("Destroy", event2 -> {
                    Notification.show(city + " destroyed");
                });
            } else if (COLUMN_COUNTRY.equals(columnId)) {
                var country = item.map(Person::country).orElse("");
                contextMenu.addItem("Negotiate a trade deal with " + country, event2 -> {
                    Notification.show(country + " accepted the trade deal.");
                });
                contextMenu.addItem("Invade", event2 -> {
                    Notification.show("Another war started with " + country);
                });
            }
            return true;
        });

    }
}
