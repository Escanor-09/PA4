// Test2.java
// Scenario: Genuinely polymorphic call sites - receiver can point to multiple
// concrete classes. Optimizer must NOT devirtualize any of these 5 call sites.
// Expected: 0 devirtualizable call sites reported by the optimizer

interface Shape {
    void draw();
    int getArea();
    String describe();
}

class Circle implements Shape {
    private int radius;

    public Circle(int radius) { this.radius = radius; }

    @Override
    public void draw() {  }

    @Override
    public int getArea() { return radius * radius * 3; }

    @Override
    public String describe() { return "Circle of radius " + radius; }
}

class Rectangle implements Shape {
    private int width, height;

    public Rectangle(int width, int height) { this.width = width; this.height = height; }

    @Override
    public void draw() {  }

    @Override
    public int getArea() { return width * height; }

    @Override
    public String describe() { return "Rectangle " + width + "x" + height; }
}

class Triangle implements Shape {
    private int base, height;

    public Triangle(int base, int height) { this.base = base; this.height = height; }

    @Override
    public void draw() { /* suppress print inside loop */ }

    @Override
    public int getArea() { return (base * height) / 2; }

    @Override
    public String describe() { return "Triangle base=" + base + " height=" + height; }
}

public class Test2 {

    // Call site 1: Shape.draw() - receiver can be Circle, Rectangle, or Triangle
    static void renderShape(Shape s) {
        s.draw();
    }

    // Call site 2: Shape.getArea() - receiver can be Circle, Rectangle, or Triangle
    static int computeArea(Shape s) {
        return s.getArea();
    }

    // Call site 3: Shape.describe() - receiver can be Circle, Rectangle, or Triangle
    static String describeShape(Shape s) {
        return s.describe();
    }

    // Call site 4: Shape.draw() - mixed array, receiver is genuinely polymorphic
    static void renderAll(Shape[] shapes) {
        for (Shape s : shapes) {
            s.draw();
        }
    }

    // Call site 5: Shape.getArea() - shape chosen at runtime via index
    static int pickAndCompute(Shape[] shapes, int index) {
        return shapes[index].getArea();
    }

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        int area = 0;
        String desc = "";
        int picked = 0;

        for (int i = 0; i < 10000; i++) {
            Circle c    = new Circle(5);
            Rectangle r = new Rectangle(4, 6);
            Triangle t  = new Triangle(3, 8);

            renderShape(c);                     // call site 1 — polymorphic
            renderShape(r);
            renderShape(t);

            area = computeArea(c);              // call site 2 — polymorphic
            computeArea(r);

            desc = describeShape(t);            // call site 3 — polymorphic
            describeShape(c);

            Shape[] all = { c, r, t };
            renderAll(all);                     // call site 4 — polymorphic

            picked = pickAndCompute(all, 1);    // call site 5 — polymorphic
        }

        long end = System.currentTimeMillis();
        System.out.println("Time(ms): " + (end - start));
    }
}
