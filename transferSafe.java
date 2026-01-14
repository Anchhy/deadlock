import java.util.concurrent.Semaphore;

public class transferSafe {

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

    // SAFE Transfer function - prevents deadlock via ordered resource allocation
    static void transferSafe(Account a, Account b, int amount) {
        // Always acquire locks in ID order (lower ID first)
        Account first = (a.id < b.id) ? a : b;
        Account second = (a.id < b.id) ? b : a;

        try {
            System.out.println(Thread.currentThread().getName()
                    + " trying to lock Account " + first.id);
            first.mutex.acquire();
            System.out.println(Thread.currentThread().getName()
                    + " locked Account " + first.id);

            // Small delay
            Thread.sleep(200);

            System.out.println(Thread.currentThread().getName()
                    + " trying to lock Account " + second.id);
            second.mutex.acquire();
            System.out.println(Thread.currentThread().getName()
                    + " locked Account " + second.id);

            // CRITICAL SECTION
            if (a.balance >= amount) {
                a.balance -= amount;
                b.balance += amount;
                System.out.println(Thread.currentThread().getName()
                        + " transferred " + amount + " from " + a.id + " to " + b.id);
            } else {
                System.out.println(Thread.currentThread().getName()
                        + " insufficient funds in " + a.id);
            }

            second.mutex.release();
            first.mutex.release();
            System.out.println(Thread.currentThread().getName()
                    + " released locks");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // Create shared resources: account1, account2
        Account account1 = new Account(6004, 1000);
        Account account2 = new Account(6005, 1000);

        System.out.println("=====================================");
        System.out.println("DEADLOCK PREVENTION: Ordered Resources");
        System.out.println("=====================================\n");

        // Thread 1: transfer from account1 -> account2
        Thread t1 = new Thread(() -> transferSafe(account1, account2, 50), "Thread-1");

        // Thread 2: transfer from account2 -> account1 (same order as T1 due to ID ordering)
        Thread t2 = new Thread(() -> transferSafe(account2, account1, 50), "Thread-2");

        // Start both threads at the same time
        t1.start();
        t2.start();

        // Join
        t1.join();
        t2.join();

        System.out.println("\n=====================================");
        System.out.println("✓ DONE - No deadlock! (ordered prevention works)");
        System.out.println("Account 6004 balance = " + account1.balance);
        System.out.println("Account 6005 balance = " + account2.balance);
        System.out.println("=====================================");
    }
}
