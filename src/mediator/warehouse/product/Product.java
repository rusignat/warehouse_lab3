package mediator.warehouse.product;

import mediator.valueProject.Price;
import mediator.valueProject.Quantity;
import mediator.valueProject.Weight;

public abstract class Product {
    private int id;
    private final String name;
    private final Quantity quantity;
    private Price price;
    private final Weight weight;
    private String category;

    private static int nextID = 1;

    public Product(String name, String category, Quantity quantity, Price price, Weight weight) {
        id = nextID;
        nextID++;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.weight = weight;
        this.price = price;
    }

    protected Product(Product other) {
        this.id = other.id;
        this.name = other.name;
        this.category = other.category;
        this.quantity = new Quantity(other.quantity.getValue());
        this.price = new Price(other.price.getValue());
        this.weight = new Weight(other.weight.getValue());

    }

    public abstract Product copy();

    public Quantity getQuantity() {return quantity;}
    public Price getPrice() {return price;}
    public int getId() {return id;}
    public Weight getWeight() {return weight;}
    public String getName() {return name;}
    public String getCategory() {return category;}

    public void changeQuantity(int delta) {quantity.changeQuantity(delta);}
    public void changePrice(int delta) {price.changePrice(delta);}

    @Override
    public String toString() {
        return "ID: " + id + " name: " + name + " category: " + category
                + " price: " + price.getValue() + "$ quantity: " + quantity.getValue()
                + " weight: " + weight.getValue() + " kg";
    }
}