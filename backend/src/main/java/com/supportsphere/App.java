package com.supportsphere;

import com.supportsphere.model.Agent;
import com.supportsphere.model.CaseStatus;
import com.supportsphere.model.Customer;
import com.supportsphere.model.Priority;
import com.supportsphere.model.Role;
import com.supportsphere.model.SupportCase;
import com.supportsphere.model.User;
import com.supportsphere.model.UserFactory;
import com.supportsphere.repository.InMemoryRepository;
import com.supportsphere.service.AssignmentStrategy;
import com.supportsphere.service.CaseFilters;
import com.supportsphere.service.CaseService;
import com.supportsphere.service.CaseStats;
import com.supportsphere.service.LeastLoadedStrategy;
import com.supportsphere.service.NotificationService;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class App {
    public static void main(String[] args) {
        var users = new InMemoryRepository<User>();
        var caseRepo = new InMemoryRepository<SupportCase>();
        var service = new CaseService(caseRepo);
        var notifier = new NotificationService();

        var riya = (Customer) users.save(UserFactory.create(Role.CUSTOMER, "Riya", "riya@example.com"));
        var arjun = (Customer) users.save(UserFactory.create(Role.CUSTOMER, "Arjun", "arjun@example.com"));
        var meera = (Agent) users.save(UserFactory.create(Role.AGENT, "Meera", "meera@support.com"));
        var kabir = (Agent) users.save(UserFactory.create(Role.AGENT, "Kabir", "kabir@support.com"));
        List<Agent> agents = List.of(meera, kabir);

        var login = service.createCase(riya, "Cannot log in", "Reset email never arrives", Priority.HIGH);
        var payment = service.createCase(arjun, "Payment failed", "Card charged, no order", Priority.URGENT);
        var email = service.createCase(riya, "Change my email", "Need to update account email");
        service.createCase(arjun, "Refund status", "Where is my refund?", Priority.LOW);

        System.out.println("Unassigned, most urgent first:");
        service.unassignedQueue().forEach(c -> System.out.println("  " + c));

        System.out.println("Auto-assign (least loaded):");
        AssignmentStrategy strategy = new LeastLoadedStrategy();
        for (var c : List.of(payment, login, email)) {
            Agent picked = service.autoAssign(c.getId(), agents, strategy);
            System.out.println("  #" + c.getId() + " -> " + picked.getName());
        }
        service.changeStatus(payment.getId(), CaseStatus.RESOLVED);

        System.out.println("High or urgent, mentioning 'log':");
        service.find(CaseFilters.atLeast(Priority.HIGH).and(CaseFilters.mentions("log")))
                .forEach(c -> System.out.println("  " + c));

        String missing = service.findCase(99L).map(SupportCase::getTitle).orElse("not found");
        System.out.println("Case 99: " + missing);

        CaseStats stats = service.stats();
        String report = """
                ---- SupportSphere report ----
                Total cases : %d
                By status   : %s
                Resolved    : %.1f%%
                Overdue     : %d
                """.formatted(stats.total(), stats.byStatus(), stats.resolvedPercent(), stats.overdue());
        System.out.print(report);

        System.out.println("Summaries:");
        service.summaries().forEach(s -> System.out.println("  " + s));

        System.out.println("History:");
        service.history().stream().map(CaseService::describe).forEach(line -> System.out.println("  " + line));

        System.out.println("Login case due by: " + login.getDueBy());

        CompletableFuture<String> mail = notifier.notifyCustomer(payment, "Your case is resolved");
        System.out.println("Sending email in the background...");
        System.out.println(mail.join());
        notifier.shutdown();
    }
}