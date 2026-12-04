package com.conference.i18n;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Labeled;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.DatePicker;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import java.util.function.Supplier;


/**
 * Switches screen text between English and French without reloading the screen
 *
 * @author Jesse
 */
public final class I18n {
    private static Locale locale = Locale.CANADA;

    private I18n() { }

    public static String get(String key) {
        return ResourceBundle.getBundle("i18n.messages", locale).getString(key);
    }

    // Formats a stored ISO date-time for the current language
    public static String date(String iso) {
        return LocalDateTime.parse(iso)
                .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withLocale(locale));
    }

    public static void toggle(Parent root) {
        locale = locale.equals(Locale.CANADA) ? Locale.CANADA_FRENCH : Locale.CANADA;
        Locale.setDefault(locale);
        apply(root);
    }

    public static <T extends Parent> T apply(T root) {
        visit(root);
        return root;
    }

    private static void visit(Node node) {
        if (node instanceof Labeled l) translate(node, "text", l::getText, l::setText);
        if (node instanceof TextInputControl t) translate(node, "prompt", t::getPromptText, t::setPromptText);
        if (node instanceof DatePicker d) translate(node, "prompt", d::getPromptText, d::setPromptText);
        if (node instanceof TableView<?> table) {
            for (TableColumn<?, ?> c : table.getColumns()) {
                String key = (String) c.getProperties().get("key");
                if (key == null && c.getText().startsWith("%")) {
                    key = c.getText().substring(1);
                    c.getProperties().put("key", key);
                }
                if (key != null) c.setText(get(key));
            }
        } else if (node instanceof Parent p) {
            p.getChildrenUnmodifiable().forEach(I18n::visit);
        }
    }

    private static void translate(Node node, String slot, Supplier<String> getter, Consumer<String> setter) {
        String key = (String) node.getProperties().get(slot + ".key");
        String current = getter.get();
        if (current != null && current.startsWith("%")) {
            key = current.substring(1);
        } else if (key == null || !current.equals(node.getProperties().get(slot + ".shown"))) {
            return; // a controller has put its own text here
        }
        String shown = get(key);
        node.getProperties().put(slot + ".key", key);
        node.getProperties().put(slot + ".shown", shown);
        setter.accept(shown);
    }
}
