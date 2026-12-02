// Test4 — Deep Call Chain / Transitive Monomorphism
//
// Scenario:
// A chain of 5 interface-based calls propagates through multiple objects.
// Receivers are injected via constructors and stored as fields.
// Each call is monomorphic but requires interprocedural field tracking.
//
// Expected Optimization: 5 devirtualized call sites:


interface E { void quux(); }
class EImpl implements E {
    public void quux() {  }
}

interface D { void qux(); }
class DImpl implements D {
    private E e;
    DImpl(E e) { this.e = e; }
    public void qux() { e.quux(); }   // → EImpl.quux()
}

interface C { void baz(); }
class CImpl implements C {
    private D d;
    CImpl(D d) { this.d = d; }
    public void baz() { d.qux(); }    // → DImpl.qux()
}

interface B { void bar(); }
class BImpl implements B {
    private C c;
    BImpl(C c) { this.c = c; }
    public void bar() { c.baz(); }    // → CImpl.baz()
}

interface A { void foo(); }
class AImpl implements A {
    private B b;
    AImpl(B b) { this.b = b; }
    public void foo() { b.bar(); }    // → BImpl.bar()
}

public class Test4 {
    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        for (int i = 0; i < 10000; i++) {
            E e = new EImpl();
            D d = new DImpl(e);
            C c = new CImpl(d);
            B b = new BImpl(c);
            A a = new AImpl(b);
            a.foo();                  // → AImpl.foo() — top of the chain
        }

        long end = System.currentTimeMillis();
        System.out.println("Done.");
        System.out.println("Time(ms): " + (end - start));
    }
}
