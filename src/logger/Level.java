package logger;

public enum Level {
    INFO("INFO"),
    WARNING("WARNING"),
    ERROR("ERROR"),
    ALERT("ALERT");

    private final String title;

    Level(String title) {
        this.title = title;
    }

    public String getTitle() {return title;}
}
