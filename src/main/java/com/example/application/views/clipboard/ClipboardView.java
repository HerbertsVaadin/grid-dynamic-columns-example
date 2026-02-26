package com.example.application.views.clipboard;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.vaadin.addon.stefan.clipboard.ClientsideClipboard;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

@PageTitle("Clipboard")
@Route("clipboard")
@Menu(order = 4, icon = LineAwesomeIconUrl.CLIPBOARD_SOLID)
public class ClipboardView extends VerticalLayout {

    private final TextArea writeField;
    private final Div readResult;

    public ClipboardView() {
        setSpacing(true);
        setPadding(true);

        // --- Write section ---
        H3 writeHeading = new H3("Write to Clipboard");

        writeField = new TextArea("Text to copy");
        writeField.setPlaceholder("Enter text to copy to clipboard...");
        writeField.setWidth("400px");
        writeField.setMinHeight("100px");

        Button writeButton = new Button("Copy to Clipboard", e -> writeToClipboard());
        writeButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        VerticalLayout writeSection = new VerticalLayout(writeHeading, writeField, writeButton);
        writeSection.setPadding(false);
        writeSection.setSpacing(true);

        // --- Read section ---
        H3 readHeading = new H3("Read from Clipboard");

        Button readButton = new Button("Paste from Clipboard", e -> readFromClipboard());
        readButton.addThemeVariants(ButtonVariant.LUMO_CONTRAST);

        readResult = new Div();
        readResult.getStyle()
                .set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("padding", "var(--lumo-space-m)")
                .set("min-height", "80px")
                .set("width", "400px")
                .set("background", "var(--lumo-contrast-5pct)")
                .set("white-space", "pre-wrap")
                .set("word-break", "break-word");
        readResult.add(new Paragraph("Clipboard contents will appear here..."));

        VerticalLayout readSection = new VerticalLayout(readHeading, readButton, readResult);
        readSection.setPadding(false);
        readSection.setSpacing(true);

        HorizontalLayout content = new HorizontalLayout(writeSection, readSection);
        content.setSpacing(true);
        content.setAlignItems(Alignment.START);

        add(content);
    }

    private void writeToClipboard() {
        String text = writeField.getValue();
        if (text.isBlank()) {
            Notification.show("Nothing to copy — field is empty", 3000, Notification.Position.BOTTOM_CENTER);
            return;
        }
        ClientsideClipboard.writeToClipboard(text, success -> {
            if (Boolean.TRUE.equals(success)) {
                getUI().ifPresent(ui -> ui.access(() ->
                        showNotification("Copied to clipboard!", NotificationVariant.LUMO_SUCCESS)));
            } else {
                getUI().ifPresent(ui -> ui.access(() ->
                        showNotification("Failed to write to clipboard", NotificationVariant.LUMO_ERROR)));
            }
        });
    }

    private void readFromClipboard() {
        ClientsideClipboard.readFromClipboard(text -> {
            readResult.removeAll();
            if (text != null && !text.isEmpty()) {
                readResult.add(new Paragraph(text));
            } else {
                readResult.add(new Paragraph("(Clipboard is empty or access was denied)"));
            }
        });
    }

    private void showNotification(String message, NotificationVariant variant) {
        Notification notification = Notification.show(message, 3000, Notification.Position.BOTTOM_CENTER);
        notification.addThemeVariants(variant);
    }
}
