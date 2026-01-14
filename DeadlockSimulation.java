import java.util.concurrent.Semaphore;

public class DeadlockSimulation {

    // Shared Resource class (Bank Account)
    static class Account {
        int id;
        int balance;
        Semaphore mutex = new Semaphore(1); // semaphore as a mutex lock

        Account(int id, int balance) {
            this.id = id;
            this.balance = balance;
        }
    }

    // Transfer function with critical section + semaphore locks
    static void transfer(Account from, Account to, int amount) {
        try {
            System.out.println(Thread.currentThread().getName()
                    + " trying to lock Account " + from.id);
            from.mutex.acquire(); // lock first account
            System.out.println(Thread.currentThread().getName()
                    + " locked Account " + from.id);

            // Small delay to make deadlock happen easier
            Thread.sleep(200);

            System.out.println(Thread.currentThread().getName()
                    + " trying to lock Account " + to.id);
            to.mutex.acquire(); // lock second account (can deadlock here)
            System.out.println(Thread.currentThread().getName()
                    + " locked Account " + to.id);

            // ----- CRITICAL SECTION -----
            if (from.balance >= amount) {
                from.balance -= amount;
                to.balance += amount;
                System.out.println(Thread.currentThread().getName()
                        + " transferred " + amount + " from " + from.id + " to " + to.id);
            } else {
                System.out.println(Thread.currentThread().getName()
                        + " insufficient funds in " + from.id);
            }
            // ----------------------------

            // unlock second then first
            to.mutex.release();
            from.mutex.release();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // Create shared resources: account1, account2
        Account account1 = new Account(6004, 1000);
        Account account2 = new Account(6005, 1000);

        // Thread 1: transfer from account1 -> account2
        Thread t1 = new Thread(() -> transfer(account1, account2, 50), "Thread-1");

        // Thread 2: transfer from account2 -> account1 (opposite order)
        Thread t2 = new Thread(() -> transfer(account2, account1, 50), "Thread-2");

        // Start both threads at the same time
        t1.start();
        t2.start();

        // Join (program may freeze here due to deadlock)
        t1.join();
        t2.join();

        System.out.println("DONE (If you see this, no deadlock happened)");
        System.out.println("Account1 balance = " + account1.balance);
        System.out.println("Account2 balance = " + account2.balance);
    }
}
