// Test9.java — Array of Interface-Typed Objects 
//
// Scenario:
// An array of Shape holds mixed objects (Circle + Rectangle).
// Iteration calls area() on each element.
//
// Expected: 0 Call site


interface Shape {
    int area();
}

class Circle implements Shape {
    int r;
    Circle(int r) { this.r = r; }
    public int area() { return r * r * 3; }
}

class Rectangle implements Shape {
    int w, h;
    Rectangle(int w, int h) { this.w = w; this.h = h; }
    public int area() { return w * h; }
}

public class Test9 {


    static int sumAreas(Shape[] shapes) {
        int sum = 0;
        for (Shape s : shapes) {
            sum += s.area();   // polymorphic: {Circle, Rectangle}
        }
        return sum;
    }

    static int firstArea(Shape[] shapes) {
        return shapes[0].area();
    }

    static int secondArea(Shape[] shapes) {
        return shapes[1].area();
    }

    static int pickArea(Shape[] shapes, int i) {
        return shapes[i].area();
    }

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        int result = 0;

        for (int i = 0; i < 10000; i++) {
            Shape[] shapes = new Shape[2];
            shapes[0] = new Circle(5);
            shapes[1] = new Rectangle(4, 6);

            result += sumAreas(shapes);   // site 1
            result += firstArea(shapes);  // site 2
            result += secondArea(shapes); // site 3
            result += pickArea(shapes, 1); // site 4
        }

        long end = System.currentTimeMillis();
        System.out.println("Time(ms): " + (end - start));
    }
}
