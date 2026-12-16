
class Calculator<T extends Number> {
    private T num1;
    private T num2;

    Calculator(T num1, T num2) {
        this.num1 = num1;
        this.num2 = num2;
    }

    double add() {
        return num1.doubleValue() + num2.doubleValue();
    }

    double subtract() {
        return num1.doubleValue() - num2.doubleValue();
    }

    double multiply() {
        return num1.doubleValue() * num2.doubleValue();
    }

    double divide() {
        if (num2.doubleValue() == 0) {
            System.out.println("Error: Division by zero is not allowed.");
            return Double.NaN;
        }
        return num1.doubleValue() / num2.doubleValue();
    }

    void display() {
        System.out.println("Addition: " + add());
        System.out.println("Subtraction: " + subtract());
        System.out.println("Multiplication: " + multiply());
        System.out.println("Division: " + divide());
    }
}

public class Problem1 {
    public static void main(String[] args) {

        System.out.println("Calculator with Integer:");
        Calculator<Integer> c1 = new Calculator<>(20, 5);
        c1.display();

        System.out.println();

        System.out.println("Calculator with Double:");
        Calculator<Double> c2 = new Calculator<>(15.5, 2.5);
        c2.display();

        System.out.println();

        System.out.println("Division by Zero:");
        Calculator<Integer> c3 = new Calculator<>(10, 0);
        c3.display();
    }
}
