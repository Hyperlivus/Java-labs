package bank;

import java.util.concurrent.locks.ReentrantLock;

public class Account {
    private final int id;
    private long balance;
    final ReentrantLock lock = new ReentrantLock();

    public Account(int id, long balance) {
        this.id = id;
        this.balance = balance;
    }

    public int getId() {
        return id;
    }

    public long getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    void withdraw(long amount) {
        if (amount > balance) {
            throw new IllegalStateException("insufficient funds on account " + id);
        }
        balance -= amount;
    }

    void deposit(long amount) {
        balance += amount;
    }
}
