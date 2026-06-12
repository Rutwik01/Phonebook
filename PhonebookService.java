// package phonebook;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core service layer -- all business logic lives here.
 * Keeps the in-memory list in sync with persistent storage after every mutation.
 */
public class PhonebookService {

    private final List<Contact> contacts;
    private final JsonStorage storage;

    public PhonebookService(JsonStorage storage) {
        this.storage = storage;
        List<Contact> loaded;
        try {
            loaded = storage.load();
        } catch (IOException e) {
            System.err.println("[WARN] Could not load contacts file: " + e.getMessage());
            loaded = new ArrayList<>();
        }
        this.contacts = loaded;
    }

    // ---- Add ----------------------------------------------------------------

    public Contact addContact(String name, String phone, String email, String address)
            throws ValidationException {
        validateName(name);
        validatePhone(phone);
        checkDuplicatePhone(phone, null);

        String id = generateId();
        Contact c = new Contact(id, name.trim(), phone.trim(),
                email   != null ? email.trim()   : "",
                address != null ? address.trim() : "");
        contacts.add(c);
        persist();
        return c;
    }

    // ---- Update -------------------------------------------------------------

    public Contact updateContact(String id, String name, String phone,
                                  String email, String address)
            throws ValidationException, NotFoundException {
        Contact c = findById(id);

        if (name != null && !name.trim().isEmpty()) {
            validateName(name);
            c.setName(name.trim());
        }
        if (phone != null && !phone.trim().isEmpty()) {
            validatePhone(phone);
            checkDuplicatePhone(phone, id);
            c.setPhone(phone.trim());
        }
        if (email   != null) c.setEmail(email.trim());
        if (address != null) c.setAddress(address.trim());

        persist();
        return c;
    }

    // ---- Delete -------------------------------------------------------------

    public void deleteContact(String id) throws NotFoundException {
        Contact c = findById(id);
        contacts.remove(c);
        persist();
    }

    // ---- View / Search ------------------------------------------------------

    public List<Contact> getAllContacts() {
        List<Contact> sorted = new ArrayList<>(contacts);
        sorted.sort(Comparator.comparing(Contact::getName, String.CASE_INSENSITIVE_ORDER));
        return Collections.unmodifiableList(sorted);
    }

    public List<Contact> search(String query) {
        if (query == null || query.trim().isEmpty()) return getAllContacts();
        String q = query.toLowerCase().trim();
        List<Contact> results = contacts.stream()
            .filter(c -> c.getName().toLowerCase().contains(q)
                      || c.getPhone().contains(q)
                      || c.getEmail().toLowerCase().contains(q)
                      || c.getAddress().toLowerCase().contains(q))
            .sorted(Comparator.comparing(Contact::getName, String.CASE_INSENSITIVE_ORDER))
            .collect(Collectors.toList());
        return results;
    }

    public Contact getById(String id) throws NotFoundException {
        return findById(id);
    }

    public int count() { return contacts.size(); }

    // ---- Internal Helpers ---------------------------------------------------

    private Contact findById(String id) throws NotFoundException {
        for (Contact c : contacts) {
            if (c.getId().equals(id)) return c;
        }
        throw new NotFoundException("No contact found with ID: " + id);
    }

    private void checkDuplicatePhone(String phone, String excludeId) throws ValidationException {
        for (Contact c : contacts) {
            if (excludeId != null && c.getId().equals(excludeId)) continue;
            if (c.getPhone().equals(phone.trim())) {
                throw new ValidationException("Phone number already exists: " + phone);
            }
        }
    }

    private void validateName(String name) throws ValidationException {
        if (name == null || name.trim().isEmpty())
            throw new ValidationException("Name cannot be empty.");
        if (name.trim().length() > 100)
            throw new ValidationException("Name too long (max 100 chars).");
    }

    private void validatePhone(String phone) throws ValidationException {
        if (phone == null || phone.trim().isEmpty())
            throw new ValidationException("Phone number cannot be empty.");
        String digits = phone.replaceAll("[\\s\\-+()]", "");
        if (!digits.matches("\\d{7,15}"))
            throw new ValidationException("Invalid phone. Use 7-15 digits (spaces/dashes/+ allowed).");
    }

    private String generateId() {
        String id;
        do {
            id = "C" + String.format("%04d", (int)(Math.random() * 9000) + 1000);
        } while (findByIdSilent(id));
        return id;
    }

    private boolean findByIdSilent(String id) {
        for (Contact c : contacts) {
            if (c.getId().equals(id)) return true;
        }
        return false;
    }

    private void persist() {
        try {
            storage.save(contacts);
        } catch (IOException e) {
            System.err.println("[WARN] Failed to persist contacts: " + e.getMessage());
        }
    }

    // ---- Custom Exceptions --------------------------------------------------

    public static class ValidationException extends Exception {
        public ValidationException(String msg) { super(msg); }
    }

    public static class NotFoundException extends Exception {
        public NotFoundException(String msg) { super(msg); }
    }
}