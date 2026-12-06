package project8;

import java.util.Scanner;

/**
 * Career Development, Internship, and Mentorship Management System.
 * Run from the project root folder so the program can find the data folder.
 */
public class Main {

    public static void main(String[] args) {
        String dataFolder = args.length > 0 ? args[0] : "data";
        CareerSystem system = new CareerSystem(new FileManager(dataFolder));
        InputHelper input = new InputHelper(new Scanner(System.in));

        System.out.println("Career Development, Internship and Mentorship Management System");
        System.out.println("Loading records from the '" + dataFolder + "' folder...");
        system.loadData();
        System.out.println("Loaded " + system.getUsers().length + " users, " + system.getOpportunities().length
                + " postings, " + system.getEvents().length + " events.");

        while (true) {
            System.out.println();
            System.out.println("========== Main Menu ==========");
            System.out.println("1. Login");
            System.out.println("2. Register as a student");
            System.out.println("3. Register as an industry mentor");
            System.out.println("0. Exit");
            int choice = input.readInt("Choose an option", 0, 3);

            if (choice == 0) {
                system.saveData();
                System.out.println("Goodbye!");
                break;
            }
            try {
                if (choice == 1) {
                    login(system, input);
                } else if (choice == 2) {
                    Student s = system.registerStudent(input.readRequired("Full name"), input.readRequired("Email"),
                            input.readRequired("Username"), input.readRequired("Password (at least 6 characters)"));
                    system.saveData();
                    System.out.println("Account created (ID " + s.getId() + "). Log in to fill in your profile.");
                } else {
                    Mentor m = system.registerMentor(input.readRequired("Full name"), input.readRequired("Email"),
                            input.readRequired("Username"), input.readRequired("Password (at least 6 characters)"));
                    system.saveData();
                    System.out.println("Account created (ID " + m.getId() + "). Log in to add your experience and expertise.");
                }
            } catch (CareerException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // three tries to get the password right
    private static void login(CareerSystem system, InputHelper input) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            String username = input.readRequired("Username");
            String password = input.readRequired("Password");
            Person user = system.login(username, password);
            if (user != null) {
                System.out.println("Welcome, " + user.getName() + "!");
                createMenu(system, input, user).run();
                return;
            }
            System.out.println("Wrong username or password. (" + (3 - attempt) + " tries left)");
        }
        System.out.println("Too many failed attempts.");
    }

    // picks the right menu for the type of user; every menu is used the same way through run()
    private static Menu createMenu(CareerSystem system, InputHelper input, Person user) {
        if (user instanceof Student) {
            return new StudentMenu(system, input, (Student) user);
        } else if (user instanceof Mentor) {
            return new MentorMenu(system, input, (Mentor) user);
        } else if (user instanceof Coordinator) {
            return new CoordinatorMenu(system, input, (Coordinator) user);
        } else {
            return new AdminMenu(system, input, (Admin) user);
        }
    }
}
