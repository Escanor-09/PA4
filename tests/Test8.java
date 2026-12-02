// Test — Inherited Method, No Override
//
// Scenario:
// A subclass (Dog) inherits a method from its parent (Animal)
// without overriding it. Calls are made through the subclass type.
//
// Expected: 4 devirtualized call sites:


class Animal {
    String speak() {
        return "generic";
    }
}

class Dog extends Animal {
    // No override of speak()
}

public class Test8 {

    // Call site 1
    static String callDirect(Dog d) {
        return d.speak();
    }

    // Call site 2
    static String callViaParam(Animal a) {
        return a.speak();
    }

    // Call site 3
    static String callViaLocal(Dog d) {
        Animal a = d;
        return a.speak();
    }

    // Call site 4
    static String callViaField(Holder h) {
        return h.a.speak();
    }

    static class Holder {
        Animal a;
        Holder(Animal a) { this.a = a; }
    }

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        String r = "";

        for (int i = 0; i < 10000; i++) {
            Dog d = new Dog();
            Holder h = new Holder(d);

            r = callDirect(d);     // site 1
            r = callViaParam(d);   // site 2
            r = callViaLocal(d);   // site 3
            r = callViaField(h);   // site 4
        }

        long end = System.currentTimeMillis();
        System.out.println("Result: " + r); // "generic"
        System.out.println("Time(ms): " + (end - start));
    }
}
