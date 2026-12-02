// Test3.java — Object-sensitive devirtualization
//
// Scenario:
// Two ShapeBox objects store different Shape implementations (Circle, Rectangle)
// via a shared store() method, and virtual calls are made on their stored content.
//
// Expected: 4 devirtualized call sites.

interface Shape {
    void draw();
}

class Circle implements Shape {
    private int radius;
    Circle(int radius) { this.radius = radius; }

    @Override
    public void draw() {  }
}

class Rectangle implements Shape {
    private int width, height;
    Rectangle(int w, int h) { this.width = w; this.height = h; }

    @Override
    public void draw() {  }
}

class ShapeBox {
    Shape content;

    // Shared method — breaks context-insensitive precision
    void store(Shape s) {
        this.content = s;
    }
}

public class Test3 {

    // Call site 1 → should resolve to Circle.draw()
    static void renderCircle(ShapeBox box) {
        box.content.draw();
    }

    // Call site 2 → should resolve to Rectangle.draw()
    static void renderRect(ShapeBox box) {
        box.content.draw();
    }

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        for (int i = 0; i < 10000; i++) {
            ShapeBox circleBox = new ShapeBox(); // alloc site A
            ShapeBox rectBox   = new ShapeBox(); // alloc site B

            circleBox.store(new Circle(5));
            rectBox.store(new Rectangle(3, 4));

            renderCircle(circleBox);  // call site 1 — monomorphic with obj sensitivity
            renderRect(rectBox);      // call site 2 — monomorphic with obj sensitivity
        }

        long end = System.currentTimeMillis();
        System.out.println("Time(ms): " + (end - start));
    }
}
