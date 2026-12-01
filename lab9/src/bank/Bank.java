package bank;

public class Bank {

    /**
     * Transfers money atomically. Both accounts are locked; to avoid deadlocks
     * the locks are always taken in the same global order (by account id),
     * so two opposite transfers A->B and B->A can't wait for each other.
     *
     * @return false if there is not enough money on {@code from}
     */
    public boolean transfer(Account from, Account to, long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (from == to) {
            return true;
        }

        Account first = from.getId() < to.getId() ? from : to;
        Account second = first == from ? to : from;

        first.lock.lock();
        try {
            second.lock.lock();
            try {
                if (from.getBalance() < amount) {
                    return false;
                }
                from.withdraw(amount);
                to.deposit(amount);
                return true;
            } finally {
                second.lock.unlock();
            }
        } finally {
            first.lock.unlock();
        }
    }
}
