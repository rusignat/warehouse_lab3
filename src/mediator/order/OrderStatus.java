package mediator.order;

public enum OrderStatus {
    Pending(1, "В ожидании", false, false),
    Paid(2, "Оплачено", false, true),
    Shipped(3, "Отгружено", false, true),
    Delivered(4, "Доставлено", true, true),
    Cancelled(5, "Отменен", true, false);

    private final int priority;
    private final String title;
    private final boolean isFinal;
    private final boolean isOpportunityCancel;

    OrderStatus(int priority, String title, boolean isFinal, boolean isOpportunityCancel) {
        this.priority = priority;
        this.title = title;
        this.isFinal = isFinal;
        this.isOpportunityCancel = isOpportunityCancel;
    }

    public int getPriority() { return priority; }
    public String getTitle() { return title; }
    public boolean isFinal() { return isFinal; }
    public boolean isOpportunityCancel() {return isOpportunityCancel;}
}

