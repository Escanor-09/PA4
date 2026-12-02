// Test5.java — Context-Sensitive Factory Pattern
//
// Scenario:
// A ShapeFactory has two instance methods: makeCircle() and makeRectangle().
// Each returns a different concrete Shape.
// A Canvas object stores the shape and calls draw() on it via an instance method.
// Two Canvas objects are created — one storing a Circle, one storing a Rectangle.
//
// Expected: 6 devirtualized call sites

interface Shape {
    String draw();
}

class Circle implements Shape {
    public String draw() { return "circle"; }
}

class Rectangle implements Shape {
    public String draw() { return "rectangle"; }
}

class ShapeFactory {
    Shape makeCircle()    { return new Circle(); }
    Shape makeRectangle() { return new Rectangle(); }
}

class Canvas {
    Shape shape;

    void store(Shape s) { this.shape = s; }

    String render() { return shape.draw(); }
}

public class Test5 {

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        String r1 = "", r2 = "";
        for (int i = 0; i < 10000; i++) {
            ShapeFactory factory = new ShapeFactory();

            Canvas canvasA = new Canvas(); // alloc site A
            Canvas canvasB = new Canvas(); // alloc site B

            canvasA.store(factory.makeCircle());    // canvasA.shape = Circle
            canvasB.store(factory.makeRectangle()); // canvasB.shape = Rectangle

            r1 = canvasA.render(); // object sens: shape = {Circle}    → Circle.draw()
            r2 = canvasB.render(); // object sens: shape = {Rectangle} → Rectangle.draw()
        }

        long end = System.currentTimeMillis();
        System.out.println("Time(ms): " + (end - start));
    }
}
