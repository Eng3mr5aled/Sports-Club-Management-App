package clubpulse;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/** A caption, a text box and an error message under it. */
public class Field extends VBox {
    private final TextField input;
    private final Label error;

    public Field(String caption, String prompt) {
        this(caption, new TextField(), prompt);
    }

    public Field(String caption, TextField input, String prompt) {
        super(5);
        this.input = input;
        input.setPromptText(prompt);
        input.setFont(Theme.regular(13));
        error = Theme.colored("", Theme.regular(12), Theme.RED);
        error.setWrapText(true);
        if (!caption.isEmpty()) getChildren().add(Theme.colored(caption, Theme.bold(12), Theme.MUTED));
        getChildren().add(input);

        input.focusedProperty().addListener(observable -> updateStyle());
        input.textProperty().addListener(observable -> setError(null)); // typing hides the old message
        updateStyle();
    }

    private void updateStyle() {
        String border = input.isFocused() ? Theme.ORANGE : "#c9d0df";
        input.setStyle(Theme.box(Theme.WHITE, border, 10) + " -fx-background-insets: 0; -fx-padding: 9 12 9 12;"
                + " -fx-text-fill: " + Theme.INK + "; -fx-prompt-text-fill: #8a93a9;");
    }

    public TextField getInput() {
        return input;
    }

    public String getText() {
        return input.getText().trim();
    }

    public void setText(String text) {
        input.setText(text);
    }

    public void clear() {
        input.clear();
        setError(null);
    }

    /** Shows a message under the box, or removes it when the message is null. */
    public void setError(String message) {
        getChildren().remove(error);
        if (message != null) {
            error.setText(message);
            getChildren().add(error);
        }
    }
}
