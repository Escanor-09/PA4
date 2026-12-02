// Test10 — Collections + Heap Cloning Test
//
// Scenario:
// Two different ArrayList instances:
//   listA → only Circle
//   listB → only Rectangle
//
// Expected:
// - useA → Circle.area()
// - useB → Rectangle.area()

import java.util.ArrayList;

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

public class Test10 {

    // Call site 1 → should become Circle.area() 
    static int useA(ArrayList<Shape> list) {
        Shape s = list.get(0);
        return s.area();
    }

    // Call site 2 → should become Rectangle.area() 
    static int useB(ArrayList<Shape> list) {
        Shape s = list.get(0);
        return s.area();
    }

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        int result = 0;

        for (int i = 0; i < 10000; i++) {

            ArrayList<Shape> listA = new ArrayList(); // alloc site A
            ArrayList<Shape> listB = new ArrayList(); // alloc site B

            listA.add(new Circle(5));        // ONLY Circle
            listB.add(new Rectangle(4, 6)); // ONLY Rectangle

            result += useA(listA); // should resolve to Circle
            result += useB(listB); // should resolve to Rectangle
        }

        long end = System.currentTimeMillis();
        System.out.println("Result: " + result);
        System.out.println("Time(ms): " + (end - start));
    }
}
