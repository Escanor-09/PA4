// Test7 Callback Pattern 
//
// Scenario:
// A Worker class accepts a Task (like Runnable) and invokes run().
// Only one concrete implementation (PrintTask) is ever used,
// but the object flows through multiple methods and fields.
//
// Expected:9 devirtualized call sites:
//

interface Task {
    void run();
}

class PrintTask implements Task {
    public void run() { /* hot path */ }
}

class Worker {
    Task task;

    void setTask(Task t) {
        this.task = t;
    }

    // Call site 1
    void executeOnce() {
        task.run();
    }

    // Call site 2
    void executeTwice() {
        task.run();
        task.run();
    }
}

public class Test7 {

    // Call site 3
    static void runDirect(Task t) {
        t.run();
    }

    // Call site 4
    static void runViaWorker(Worker w) {
        w.task.run();
    }

    // Call site 5
    static void runFromLocal(Task t) {
        Task local = t;
        local.run();
    }

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        for (int i = 0; i < 10000; i++) {
            Worker w = new Worker();
            Task t = new PrintTask();

            w.setTask(t);

            w.executeOnce();     // call site 1
            w.executeTwice();    // call site 2 (2 calls inside)

            runDirect(t);        // call site 3
            runViaWorker(w);     // call site 4
            runFromLocal(t);     // call site 5
        }

        long end = System.currentTimeMillis();
        System.out.println("Time(ms): " + (end - start));
    }
}
