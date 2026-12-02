// Test1.java
// Scenario: Trivial monomorphic devirtualization - only one concrete class per interface
// exists in the entire program. All 7 virtual call sites should be devirtualized.
// Expected: 7 devirtualizable call sites reported by the optimizer

interface Drawable {
    void draw();
    int getArea();
}

interface Resizable {
    void resize(int factor);
    int getScale();
}

interface Printable {
    String getLabel();
}

class Circle implements Drawable, Resizable, Printable {
    private int radius;
    private int scale;
    private String label;

    public Circle(int radius, String label) {
        this.radius = radius;
        this.scale = 1;
        this.label = label;
    }

    @Override
    public void draw() { /* hot path — suppress print inside loop */ }

    @Override
    public int getArea() {
        return radius * radius * 3;
    }

    @Override
    public void resize(int factor) {
        this.scale = factor;
        this.radius = radius * factor;
    }

    @Override
    public int getScale() {
        return scale;
    }

    @Override
    public String getLabel() {
        return label;
    }
}

public class Test1 {

    // Call site 1: Drawable.draw() -> Circle.draw()
    static void renderShape(Drawable d) {
        d.draw();
    }

    // Call site 2: Drawable.getArea() -> Circle.getArea()
    static int computeArea(Drawable d) {
        return d.getArea();
    }

    // Call site 3: Resizable.resize() -> Circle.resize()
    // Call site 4: Resizable.getScale() -> Circle.getScale()
    static int scaleShape(Resizable r, int factor) {
        r.resize(factor);
        return r.getScale();
    }

    // Call site 5: Printable.getLabel() -> Circle.getLabel()
    static String printLabel(Printable p) {
        return p.getLabel();
    }

    // Call site 6: Drawable.draw() -> Circle.draw() (array receiver)
    static void renderAll(Drawable[] shapes) {
        for (Drawable d : shapes) {
            d.draw();
        }
    }

    // Call site 7: Drawable.getArea() -> Circle.getArea() (through local copy)
    static int renderAndMeasure(Drawable d) {
        Drawable local = d;
        return local.getArea();
    }

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        int area = 0;
        int scale = 0;
        String label = "";
        int measured = 0;

        for (int i = 0; i < 10000; i++) {
            Circle c1 = new Circle(5, "Alpha");
            Circle c2 = new Circle(10, "Beta");
            Circle c3 = new Circle(3, "Gamma");

            renderShape(c1);                        // call site 1
            area    = computeArea(c2);              // call site 2
            scale   = scaleShape(c1, 2);            // call sites 3 & 4
            label   = printLabel(c3);               // call site 5

            Drawable[] allShapes = { c1, c2, c3 };
            renderAll(allShapes);                   // call site 6

            measured = renderAndMeasure(c2);        // call site 7
        }

        long end = System.currentTimeMillis();
        System.out.println("Time(ms): " + (end - start));
    }
}
