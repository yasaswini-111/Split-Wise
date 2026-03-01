package org.example;

import org.example.Controllers.BalanceSheetController;
import org.example.Controllers.GroupController;
import org.example.Expense.ExpenseSplitType;
import org.example.Group.Group;
import org.example.Split.Split;
import org.example.User.User;
import org.example.User.UserController;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Splitwise {
    private static Splitwise instance;
    private final UserController userController;
    private final GroupController groupController;
    private final BalanceSheetController balanceSheetController;

    private Splitwise() {
        userController = new UserController();
        groupController = new GroupController();
        balanceSheetController = new BalanceSheetController();
    }

    public static Splitwise getInstance() {
        if (instance == null) {
            synchronized (Splitwise.class) {
                if (instance == null) {
                    instance = new Splitwise();
                }
            }
        }
        return instance;
    }

    public void runSplitwiseDemo() {
        Scanner scanner = new Scanner(System.in);
        setupUsersAndGroup();

        Group group = groupController.getGroup("G1001");
        if (group == null) {
            System.out.println("Group not found. Exiting...");
            return;
        }

        while (true) {
            System.out.println("\n--- Create New Expense ---");

            System.out.print("Enter Expense ID: ");
            String expenseId = scanner.nextLine();

            System.out.print("Enter Description: ");
            String description = scanner.nextLine();

            System.out.print("Enter Total Amount: ");
            double amount = Double.parseDouble(scanner.nextLine());

            // ✅ Paid By User input with null check
            User paidByUser = null;
            while (paidByUser == null) {
                System.out.print("Enter Paid By User ID: ");
                String paidById = scanner.nextLine();
                paidByUser = userController.getUser(paidById);
                if (paidByUser == null) {
                    System.out.println("❌ User not found. Please enter a valid User ID.");
                }
            } 

            // ✅ Get Split Type
            ExpenseSplitType splitType = null;
            while (splitType == null) {
                System.out.println("Select Expense Split Type (EQUAL / UNEQUAL / PERCENTAGE): ");
                try {
                    splitType = ExpenseSplitType.valueOf(scanner.nextLine().toUpperCase());
                } catch (IllegalArgumentException e) {
                    System.out.println("❌ Invalid split type. Please enter EQUAL, UNEQUAL, or PERCENTAGE.");
                }
            }

            System.out.print("Enter number of users involved in the expense: ");
            int numUsers = Integer.parseInt(scanner.nextLine());

            List<Split> splits = new ArrayList<>();

            for (int i = 0; i < numUsers; i++) {
                User user = null;
                while (user == null) {
                    System.out.print("Enter User ID for user " + (i + 1) + ": ");
                    String userId = scanner.nextLine();
                    user = userController.getUser(userId);
                    if (user == null) {
                        System.out.println("❌ User ID not found. Please try again.");
                    }
                }

                System.out.print("Enter amount/percentage for " + user.getUserName() + ": ");
                double value = Double.parseDouble(scanner.nextLine());

                splits.add(new Split(user, value));
            }

            // ✅ Create the expense
            createExpenseWithExceptionHandling(group, expenseId, description, amount, splits, splitType, paidByUser);

            System.out.println("\nDo you want to add another expense? (yes/no): ");
            String continueChoice = scanner.nextLine();
            if (!continueChoice.equalsIgnoreCase("yes")) break;
        }

        // ✅ Show final balances
        showAllBalances();
    }

    private void createExpenseWithExceptionHandling(Group group, String expenseId,
                                                    String description, double amount, List<Split> splits,
                                                    ExpenseSplitType splitType, User paidByUser) {

        System.out.println("\nCreating expense: " + description + " | Type: " + splitType + " | Amount: " + amount);

        try {
            group.createExpense(expenseId, description, amount, splits, splitType, paidByUser);
            System.out.println("Expense created successfully!");
        } catch (IllegalArgumentException e) {
            System.out.println("Failed to create expense: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
        }
    }

    private void showAllBalances() {
        System.out.println("\n=== Final Balances ===");
        for (User user : userController.getAllUsers()) {
            balanceSheetController.showBalanceSheetOfUser(user);
        }
    }

    private void setupUsersAndGroup() {
        // Add users to the system
        userController.addUser(new User("U1001", "Alice"));
        userController.addUser(new User("U2001", "Bob"));
        userController.addUser(new User("U3001", "Charlie"));
        userController.addUser(new User("U4001", "Yashu"));
        userController.addUser(new User("U5001", "Mokshith"));

        // Create group and add users
        groupController.createNewGroup("G1001", "Outing with Friends", userController.getUser("U1001"));
        Group group = groupController.getGroup("G1001");
        if (group != null) {
            group.addMember(userController.getUser("U2001"));
            group.addMember(userController.getUser("U3001"));
        } 
    }
}