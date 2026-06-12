// package phonebook;

import java.util.List;
import java.util.Scanner;

/**
 * CLI layer -- purely handles user I/O.
 * Compatible with Java 8+. ASCII-only output (works on all terminals/encodings).
 */
public class PhonebookCLI {

    private final PhonebookService service;
    private final Scanner scanner;

    public PhonebookCLI(PhonebookService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    // ---- Entry Point --------------------------------------------------------

    public static void main(String[] args) {
        JsonStorage storage = new JsonStorage("contacts.json");
        PhonebookService service = new PhonebookService(storage);
        new PhonebookCLI(service).run();
    }

    // ---- Main Loop ----------------------------------------------------------

    public void run() {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Enter choice").trim();
            System.out.println();
            switch (choice) {
                case "1": handleAdd();       break;
                case "2": handleUpdate();    break;
                case "3": handleDelete();    break;
                case "4": handleViewAll();   break;
                case "5": handleSearch();    break;
                case "6": handleViewById();  break;
                case "0": running = false; goodbye(); break;
                default:  warn("Invalid option. Please enter 0-6."); break;
            }
        }
        scanner.close();
    }

    // ---- Handlers -----------------------------------------------------------

    private void handleAdd() {
        header("ADD CONTACT");
        String name    = prompt("Name          (required)");
        String phone   = prompt("Phone         (required)");
        String email   = prompt("Email         (optional, press Enter to skip)");
        String address = prompt("Address       (optional, press Enter to skip)");
        try {
            Contact c = service.addContact(name, phone, email, address);
            success("Contact added successfully!");
            System.out.println(c);
            System.out.println();
        } catch (PhonebookService.ValidationException e) {
            warn("Validation error: " + e.getMessage());
        }
    }

    private void handleUpdate() {
        header("UPDATE CONTACT");
        handleViewAll();
        if (service.count() == 0) return;

        String id = prompt("Enter Contact ID to update");
        try {
            Contact existing = service.getById(id);
            System.out.println("\nCurrent details:");
            System.out.println(existing);
            System.out.println("\nEnter new values (press Enter to keep existing):");

            String name    = prompt("New Name    [" + existing.getName()    + "]");
            String phone   = prompt("New Phone   [" + existing.getPhone()   + "]");
            String email   = prompt("New Email   [" + existing.getEmail()   + "]");
            String address = prompt("New Address [" + existing.getAddress() + "]");

            Contact updated = service.updateContact(
                id,
                name.trim().isEmpty()    ? null : name,
                phone.trim().isEmpty()   ? null : phone,
                email.trim().isEmpty()   ? null : email,
                address.trim().isEmpty() ? null : address
            );
            success("Contact updated successfully!");
            System.out.println(updated);
            System.out.println();
        } catch (PhonebookService.NotFoundException e) {
            warn("Not found: " + e.getMessage());
        } catch (PhonebookService.ValidationException e) {
            warn("Validation error: " + e.getMessage());
        }
    }

    private void handleDelete() {
        header("DELETE CONTACT");
        handleViewAll();
        if (service.count() == 0) return;

        String id = prompt("Enter Contact ID to delete");
        try {
            Contact c = service.getById(id);
            System.out.println("\nAbout to delete:");
            System.out.println(c);
            String confirm = prompt("Are you sure? (yes/no)");
            if (confirm.equalsIgnoreCase("yes") || confirm.equalsIgnoreCase("y")) {
                service.deleteContact(id);
                success("Contact deleted.");
            } else {
                info("Deletion cancelled.");
            }
        } catch (PhonebookService.NotFoundException e) {
            warn("Not found: " + e.getMessage());
        }
    }

    private void handleViewAll() {
        header("ALL CONTACTS  (" + service.count() + " total)");
        List<Contact> all = service.getAllContacts();
        if (all.isEmpty()) {
            info("No contacts found. Add one first!");
            return;
        }
        for (Contact c : all) {
            System.out.println(c);
            System.out.println();
        }
    }

    private void handleSearch() {
        header("SEARCH CONTACTS");
        String query = prompt("Search (name / phone / email / address)");
        List<Contact> results = service.search(query);
        if (results.isEmpty()) {
            info("No contacts matched \"" + query + "\".");
        } else {
            System.out.println("\nFound " + results.size() + " result(s):\n");
            for (Contact c : results) {
                System.out.println(c);
                System.out.println();
            }
        }
    }

    private void handleViewById() {
        header("VIEW CONTACT BY ID");
        String id = prompt("Enter Contact ID");
        try {
            System.out.println(service.getById(id));
            System.out.println();
        } catch (PhonebookService.NotFoundException e) {
            warn("Not found: " + e.getMessage());
        }
    }

    // ---- UI Helpers ---------------------------------------------------------

    private void printBanner() {
        System.out.println("=========================================");
        System.out.println("               PHONEBOOK                 ");
        System.out.println("=========================================");
        System.out.println();
    }

    private void printMenu() {
        System.out.println("+--------------------------+");
        System.out.println("|        MAIN MENU         |");
        System.out.println("----------------------------");
        System.out.println("|  1. Add Contact          |");
        System.out.println("|  2. Update Contact       |");
        System.out.println("|  3. Delete Contact       |");
        System.out.println("|  4. View All Contacts    |");
        System.out.println("|  5. Search Contacts      |");
        System.out.println("|  6. View Contact by ID   |");
        System.out.println("|  0. Exit                 |");
        System.out.println("----------------------------");
    }

    private String prompt(String label) {
        System.out.print("  > " + label + ": ");
        return scanner.hasNextLine() ? scanner.nextLine() : "";
    }

    private void header(String title)  { System.out.println("=====  " + title + "  ====="); }
    private void success(String msg)   { System.out.println("  [OK] " + msg + "\n"); }
    private void warn(String msg)      { System.out.println("  [!!] " + msg + "\n"); }
    private void info(String msg)      { System.out.println("  [i]  " + msg + "\n"); }
    private void goodbye()             { System.out.println("\nGoodbye! Contacts saved to contacts.json\n"); }
}