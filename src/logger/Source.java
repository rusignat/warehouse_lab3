package logger;

public enum Source {
    USER("USER"),
    ORDER("ORDER"),
    PRICE("PRICE"),
    WAREHOUSE("WAREHOUSE"),
    ERROR("ERROR");

    private final String title;

    Source(String title) {
        this.title = title;
    }

    public String getTitle() {return title;}
}