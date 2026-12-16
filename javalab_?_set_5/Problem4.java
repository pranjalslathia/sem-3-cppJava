
import java.util.ArrayList;

class Stack<T> {

    private ArrayList<T> list = new ArrayList<>();

    public void push(T value) {
        list.add(value);
        System.out.println(value + " pushed into stack");
    }

    public T pop() {
        if (isEmpty()) {
            System.out.println("Stack is empty! Cannot pop.");
            return null;
        }

        return list.remove(list.size() - 1);
    }

    public T peek() {
        if (isEmpty()) {
            System.out.println("Stack is empty!");
            return null;
        }

        return list.get(list.size() - 1);
    }

    public boolean isEmpty() {
        return list.isEmpty();
    }
}

public class Problem4 {
    public static void main(String[] args) {

        // Integer Stack
        Stack<Integer> intStack = new Stack<>();

        System.out.println("Integer Stack:");

        intStack.push(10);
        intStack.push(20);
        intStack.push(30);

        System.out.println("Top element: " + intStack.peek());
        System.out.println("Popped element: " + intStack.pop());
        System.out.println("Top element: " + intStack.peek());

        // String Stack
        Stack<String> strStack = new Stack<>();

        System.out.println("\nString Stack:");

        strStack.push("Apple");
        strStack.push("Banana");
        strStack.push("Mango");

        System.out.println("Top element: " + strStack.peek());
        System.out.println("Popped element: " + strStack.pop());

        // Testing empty stack
        System.out.println("\nTesting Empty Stack:");

        strStack.pop();
        strStack.pop();

        strStack.pop();
    }
}
