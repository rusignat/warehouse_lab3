package mediator.valueProject;

public class Price {
    private int price;
    public Price(int price) {
        if (price < 0) {
            throw new IllegalArgumentException("Ошибка: цена не может быть отрицательным");
        }
        this.price = price;
    }

    public int getValue() {
        return price;
    }

    public void setValue(int price) {
        if (price < 0) {
            throw new IllegalArgumentException("Ошибка: цена не может быть отрицательным");
        }
        this.price = price;
    }

    public  void changePrice(int delta) {
        if (price + delta < 0) {
            throw new IllegalArgumentException("Ошибка: изменение цены приведет к отрицательной стоимости");
        }
        price += delta;
    }
}
