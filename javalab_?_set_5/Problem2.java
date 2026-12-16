
class Box<T> {
    private T value;

    public void setValue(T value) {
        this.value = value;
    }

    public T getValue() {
        return value;
    }
}

public class Problem2 {
    public static void main(String[] args) {

        Box<Integer> intBox = new Box<>();
        intBox.setValue(100);

        Box<String> strBox = new Box<>();
        strBox.setValue("Hello Java");

        Box<Double> doubleBox = new Box<>();
        doubleBox.setValue(25.75);

        System.out.println("Integer Value: " + intBox.getValue());
        System.out.println("String Value: " + strBox.getValue());
        System.out.println("Double Value: " + doubleBox.getValue());
    }
}
