package com.example.application.views.simplegrid;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.List;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

@PageTitle("Simple Grid")
@Route("simple-grid")
@Menu(order = 1, icon = LineAwesomeIconUrl.TABLE_SOLID)
public class SimpleGridView extends Div {

    public record Person(String name, String city, String country) {}

    public SimpleGridView() {
        setSizeFull();

        Grid<Person> grid = new Grid<>(Person.class, false);
        grid.addColumn(Person::name).setHeader("Name");
        grid.addColumn(Person::city).setHeader("City");
        grid.addColumn(Person::country).setHeader("Country");
        grid.setItems(List.of(
            new Person("Alice Johnson", "New York", "USA"),
            new Person("Bob Smith", "London", "UK"),
            new Person("Carlos Rivera", "Madrid", "Spain"),
            new Person("Diana Chen", "Shanghai", "China"),
            new Person("Eva Müller", "Berlin", "Germany")
        ));

        addContextMenu(grid);

        add(grid);
    }

	private void addContextMenu(Grid<Person> grid) {
		var contextMenu = grid.addContextMenu();
        contextMenu.
	}
}
