// Test6 — Recursion Test
//
// Scenario:
// A recursive traversal over a linked structure of AnimalNodes.
// Each node holds THREE Animal references.
// All animals are Dogs, so calls are monomorphic even under recursion.
//
// Expected:
// - 3 devirtualized call sites


interface Animal {
    String speak();
}

class Dog implements Animal {
    public String speak() { return "woof"; }
}

class AnimalNode {
    Animal a1;
    Animal a2;
    Animal a3;
    AnimalNode next;

    AnimalNode(Animal x, Animal y, Animal z, AnimalNode n) {
        this.a1 = x;
        this.a2 = y;
        this.a3 = z;
        this.next = n;
    }
}

public class Test6 {

    static String process(AnimalNode node) {
        if (node == null) return "";

        // Call site 1 → Dog.speak()
        String s1 = node.a1.speak();

        // Call site 2 → Dog.speak()
        String s2 = node.a2.speak();

        // Call site 3 → Dog.speak()
        String s3 = node.a3.speak();

        return s1 + s2 + s3 + process(node.next);
    }

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        String result = "";

        for (int i = 0; i < 10000; i++) {
            AnimalNode n3 = new AnimalNode(new Dog(), new Dog(), new Dog(), null);
            AnimalNode n2 = new AnimalNode(new Dog(), new Dog(), new Dog(), n3);
            AnimalNode n1 = new AnimalNode(new Dog(), new Dog(), new Dog(), n2);

            result = process(n1);
        }

        long end = System.currentTimeMillis();
        System.out.println("Time(ms): " + (end - start));
    }
}
