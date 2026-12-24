package com.supportsphere;

import com.supportsphere.exception.CaseNotFoundException;
import com.supportsphere.exception.ExportException;
import com.supportsphere.exception.InvalidStatusChangeException;
import com.supportsphere.model.Admin;
import com.supportsphere.model.Agent;
import com.supportsphere.model.Article;
import com.supportsphere.model.CaseStatus;
import com.supportsphere.model.Customer;
import com.supportsphere.model.Identifiable;
import com.supportsphere.model.Priority;
import com.supportsphere.model.SupportCase;
import com.supportsphere.model.User;
import com.supportsphere.repository.InMemoryRepository;
import com.supportsphere.repository.Repository;
import com.supportsphere.service.CaseExporter;
import com.supportsphere.service.CaseService;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class App {
    private static final String LINE = "-".repeat(40);

    public static void main(String[] args) {
        Repository<User> users = new InMemoryRepository<>();
        Repository<SupportCase> caseRepo = new InMemoryRepository<>();
        CaseService service = new CaseService(caseRepo);

        Customer riya = (Customer) users.save(new Customer("Riya", "riya@example.com"));
        Customer arjun = (Customer) users.save(new Customer("Arjun", "arjun@example.com"));
        Agent meera = (Agent) users.save(new Agent("Meera", "meera@support.com"));
        Admin admin = (Admin) users.save(new Admin("Admin", "admin@support.com"));

        SupportCase login = service.createCase(riya, "Cannot log in", "Reset email never arrives", Priority.HIGH);
        SupportCase payment = service.createCase(arjun, "Payment failed", "Card charged, no order", Priority.URGENT);
        SupportCase email = service.createCase(riya, "Change my email", "Need to update account email");
        login.addTag("login");
        login.addTag("Email");
        login.addTag("login");

        System.out.println(LINE + "\nUnassigned queue (most urgent first):");
        Queue<SupportCase> queue = service.unassignedQueue();
        while (!queue.isEmpty()) {
            System.out.println("  " + queue.poll());
        }

        service.assign(payment.getId(), meera);
        service.comment(payment.getId(), meera, "Refund started, 3-5 days.");
        service.changeStatus(payment.getId(), CaseStatus.RESOLVED);

        System.out.println(LINE + "\nRiya sees:");
        printAll(service.visibleTo(riya));
        System.out.println("Meera sees:");
        printAll(service.visibleTo(meera));
        System.out.println("Tags on #" + login.getId() + ": " + login.getTags());
        System.out.println("Comments on #" + payment.getId() + ": " + payment.getComments());

        System.out.println(LINE);
        try {
            service.changeStatus(email.getId(), CaseStatus.RESOLVED);
        } catch (InvalidStatusChangeException e) {
            System.out.println("Blocked: " + e.getMessage());
        }
        try {
            service.getCase(99L);
        } catch (CaseNotFoundException e) {
            System.out.println("Blocked: " + e.getMessage());
        }

        Map<CaseStatus, Integer> counts = service.countByStatus();
        int total = caseRepo.count();
        double resolvedPercent = (double) counts.get(CaseStatus.RESOLVED) / total * 100;
        System.out.println(LINE + "\nBy status: " + counts);
        System.out.printf("Resolved: %.1f%%%n", resolvedPercent);

        Article article = new Article("Reset your password", "Settings > Security > Reset", meera);
        article.approve(admin);
        System.out.println("Article approved? " + article.isApproved());

        try {
            new CaseExporter().exportCsv(caseRepo.findAll(), Path.of("target", "cases.csv"));
            System.out.println("Exported target/cases.csv");
        } catch (ExportException e) {
            System.out.println("Export failed: " + e.getMessage());
        } finally {
            System.out.println("Export step finished");
        }
    }

    private static void printAll(List<? extends Identifiable> items) {
        for (Identifiable item : items) {
            System.out.println("  " + item);
        }
    }
}