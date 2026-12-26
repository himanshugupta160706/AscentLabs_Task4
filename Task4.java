import java.util.*;
import java.math.BigDecimal;

class Expense {
    private final String payer, purpose;
    private final long amount;

    Expense(String payer, long amount, String purpose) {
        this.payer = payer;
        this.amount = amount;
        this.purpose = purpose;
    }

    String getPayer() {
        return payer;
    }

    long getAmount() {
        return amount;
    }

    String getPurpose() {
        return purpose;
    }
}

class ExpenseTracker {
    private final ArrayList<String> members = new ArrayList<>();
    private final ArrayList<Expense> expenses = new ArrayList<>();
    private final HashMap<String, Long> balances = new HashMap<>();

    boolean addMember(String name) {
        if (name.isEmpty() || findMember(name) != null)
            return false;
        members.add(name);
        balances.put(name, 0L);
        return true;
    }

    private String findMember(String name) {
        for (String member : members)
            if (member.equalsIgnoreCase(name))
                return member;
        return null;
    }

    boolean hasMember(String name) {
        return findMember(name) != null;
    }

    int memberCount() {
        return members.size();
    }

    void addExpense(String payer, long amount, String purpose) {
        String name = findMember(payer);
        expenses.add(new Expense(name, amount, purpose));
        balances.put(name, balances.get(name) + amount);
    }

    private long totalExpenses() {
        long total = 0;
        for (Expense e : expenses)
            total += e.getAmount();
        return total;
    }

    private void calculateBalances(long total) {
        long share = total / members.size();
        long extra = total % members.size();
        for (int i = 0; i < members.size(); i++) {
            String name = members.get(i);
            long memberShare = share + (i < extra ? 1 : 0);
            balances.put(name, balances.get(name) - memberShare);
        }
    }

    void printReport() {
        long total = totalExpenses();
        calculateBalances(total);
        System.out.println("\n========== EXPENSE DETAILS ==========");
        for (Expense e : expenses)
            System.out.printf("%-18s Rs. %-9.2f %s%n",
                    e.getPayer(), e.getAmount() / 100.0, e.getPurpose());
        System.out.printf("\nTotal spent: Rs. %.2f%n", total / 100.0);
        System.out.println("Members: " + members.size());
        System.out.println("\n========== BALANCES ==========");
        for (String name : members) {
            long balance = balances.get(name);
            if (balance > 0)
                System.out.printf("%-18s gets back Rs. %.2f%n", name, balance / 100.0);
            else if (balance < 0)
                System.out.printf("%-18s owes Rs. %.2f%n", name, -balance / 100.0);
            else
                System.out.println(name + " is settled.");
        }
        settlePayments();
        long check = 0;
        for (long balance : balances.values())
            check += balance;
        System.out.printf("\nBalance check: Rs. %.2f%n", check / 100.0);
    }

    private void settlePayments() {
        ArrayList<String> debtors = new ArrayList<>();
        ArrayList<String> creditors = new ArrayList<>();
        HashMap<String, Long> remaining = new HashMap<>(balances);
        for (String name : members) {
            long amount = remaining.get(name);
            if (amount < 0)
                debtors.add(name);
            else if (amount > 0)
                creditors.add(name);
        }
        System.out.println("\n========== SETTLEMENT ==========");
        int d = 0, c = 0;
        while (d < debtors.size() && c < creditors.size()) {
            String debtor = debtors.get(d);
            String creditor = creditors.get(c);
            long payment = Math.min(-remaining.get(debtor), remaining.get(creditor));
            System.out.printf("%s pays %s Rs. %.2f%n",
                    debtor, creditor, payment / 100.0);
            remaining.put(debtor, remaining.get(debtor) + payment);
            remaining.put(creditor, remaining.get(creditor) - payment);
            if (remaining.get(debtor) == 0)
                d++;
            if (remaining.get(creditor) == 0)
                c++;
        }
        if (debtors.isEmpty())
            System.out.println("No payments needed.");
    }
}

public class Task4 {
    private static int readCount(Scanner sc) {
        while (true) {
            try {
                int count = Integer.parseInt(sc.nextLine().trim());
                if (count >= 0)
                    return count;
            } catch (NumberFormatException e) {
                System.out.print("Enter a whole number: ");
                continue;
            }
            System.out.print("Enter zero or a positive number: ");
        }
    }

    private static long readAmount(Scanner sc) {
        while (true) {
            try {
                BigDecimal value = new BigDecimal(sc.nextLine().trim());
                if (value.signum() > 0 && value.scale() <= 2)
                    return value.movePointRight(2).longValueExact();
            } catch (NumberFormatException | ArithmeticException e) {
                System.out.print("Enter a valid amount: ");
                continue;
            }
            System.out.print("Enter an amount above zero with up to 2 decimal places: ");
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ExpenseTracker tracker = new ExpenseTracker();
        System.out.print("Enter member names (comma separated): ");
        String[] names = sc.nextLine().split(",");
        for (String name : names)
            tracker.addMember(name.trim());
        if (tracker.memberCount() == 0) {
            System.out.println("No members were added.");
            sc.close();
            return;
        }
        System.out.print("Number of expenses: ");
        int count = readCount(sc);
        for (int i = 1; i <= count; i++) {
            System.out.println("\nExpense " + i);
            System.out.print("Who paid? ");
            String payer = sc.nextLine().trim();
            while (!tracker.hasMember(payer)) {
                System.out.print("Member not found. Enter a name from the list: ");
                payer = sc.nextLine().trim();
            }
            System.out.print("Amount (Rs.): ");
            long amount = readAmount(sc);
            System.out.print("What was it for? ");
            String purpose = sc.nextLine().trim();
            while (purpose.isEmpty()) {
                System.out.print("Enter a short description: ");
                purpose = sc.nextLine().trim();
            }
            tracker.addExpense(payer, amount, purpose);
        }
        tracker.printReport();
        sc.close();
    }
}
