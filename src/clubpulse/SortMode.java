package clubpulse;

/** Sort options available from the Sort button across the application. */
public enum SortMode {
    NAME_ASC("Name (A-Z)"),
    NAME_DESC("Name (Z-A)"),
    MODIFIED_NEWEST("Date modified (Newest)"),
    MODIFIED_OLDEST("Date modified (Oldest)"),
    TIME_ASC("Time (Schedule)"),
    FEE_ASC("Fee (Low to High)");

    private final String label;

    SortMode(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
