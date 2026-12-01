import bank.Account;
import bank.Bank;
import buffer.RingBuffer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("===== Task 1: Bank transfers =====");
        bankTest();
        System.out.println();
        System.out.println("===== Task 2: Producer-consumer =====");
        producerConsumer();
    }

    // ------------------------------------------------------------ task 1

    private static void bankTest() throws InterruptedException {
        final int accountsCount = 100;
        final int threadsCount = 5000;

        Bank bank = new Bank();
        List<Account> accounts = new ArrayList<>();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < accountsCount; i++) {
            accounts.add(new Account(i, random.nextInt(1_000, 10_000)));
        }

        long before = total(accounts);
        System.out.println("Accounts: " + accountsCount + ", threads: " + threadsCount);
        System.out.println("Total before: " + before);

        List<Thread> threads = new ArrayList<>();
        AtomicInteger failed = new AtomicInteger();
        for (int i = 0; i < threadsCount; i++) {
            Thread thread = new Thread(() -> {
                ThreadLocalRandom r = ThreadLocalRandom.current();
                Account from = accounts.get(r.nextInt(accountsCount));
                Account to = accounts.get(r.nextInt(accountsCount));
                if (!bank.transfer(from, to, r.nextInt(1, 5_000))) {
                    failed.incrementAndGet();
                }
            });
            threads.add(thread);
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }

        long after = total(accounts);
        boolean anyNegative = accounts.stream().anyMatch(a -> a.getBalance() < 0);
        System.out.println("Total after:  " + after);
        System.out.println("Rejected (insufficient funds): " + failed.get());
        System.out.println("Negative balances: " + anyNegative);
        System.out.println(before == after ? "OK: totals match" : "ERROR: totals differ");
    }

    private static long total(List<Account> accounts) {
        return accounts.stream().mapToLong(Account::getBalance).sum();
    }

    // ------------------------------------------------------------ task 2

    private static void producerConsumer() throws InterruptedException {
        RingBuffer<String> first = new RingBuffer<>(10);
        RingBuffer<String> second = new RingBuffer<>(10);

        for (int i = 1; i <= 5; i++) {
            int number = i;
            startDaemon(() -> {
                for (int message = 1; ; message++) {
                    first.put("Потік № " + number + " згенерував повідомлення " + message);
                }
            });
        }

        for (int i = 6; i <= 7; i++) {
            int number = i;
            startDaemon(() -> {
                while (true) {
                    String message = first.take();
                    second.put("Потік № " + number + " переклав повідомлення: " + message);
                }
            });
        }

        for (int i = 1; i <= 100; i++) {
            System.out.println(i + ". " + second.take());
        }
    }

    interface InterruptibleTask {
        void run() throws InterruptedException;
    }

    private static void startDaemon(InterruptibleTask task) {
        Thread thread = new Thread(() -> {
            try {
                task.run();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        thread.setDaemon(true);
        thread.start();
    }
}
