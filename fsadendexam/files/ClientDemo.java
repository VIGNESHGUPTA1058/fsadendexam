package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

import java.time.LocalDate;
import java.util.List;

public class ClientDemo {

    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration configuration = new Configuration().configure();
            StandardServiceRegistryBuilder registryBuilder = new StandardServiceRegistryBuilder()
                    .applySettings(configuration.getProperties());
            return configuration.buildSessionFactory(registryBuilder.build());
        } catch (Exception ex) {
            System.err.println("SessionFactory creation failed: " + ex.getMessage());
            throw new ExceptionInInitializerError(ex);
        }
    }

   
    public static void insertTicket(Ticket ticket) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.save(ticket);
            tx.commit();
            System.out.println("Inserted: " + ticket);
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            System.err.println("Insert failed: " + e.getMessage());
        }
    }

    public static void updateTicketByHQL(int ticketId, String newName, String newStatus) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            String hql = "UPDATE Ticket SET name = :name, status = :status WHERE id = :id";
            Query<?> query = session.createQuery(hql);
            query.setParameter("name", newName);
            query.setParameter("status", newStatus);
            query.setParameter("id", ticketId);

            int rowsAffected = query.executeUpdate();
            tx.commit();
            System.out.println("Updated " + rowsAffected + " record(s): ID=" + ticketId
                    + ", Name='" + newName + "', Status='" + newStatus + "'");
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            System.err.println("Update failed: " + e.getMessage());
        }
    }

    public static void fetchAllTickets() {
        try (Session session = sessionFactory.openSession()) {
            List<Ticket> tickets = session.createQuery("FROM Ticket ORDER BY id", Ticket.class).list();

            System.out.println("\n========== All Tickets ==========");
            if (tickets.isEmpty()) {
                System.out.println("(no records found)");
            } else {
                tickets.forEach(t -> System.out.println("  " + t));
            }
            System.out.println("=================================\n");
        }
    }

    public static void main(String[] args) {

        System.out.println("\n===== PART I: Insert Records =====\n");

        Ticket t1 = new Ticket(
                "Network Outage",
                LocalDate.of(2024, 1, 10),
                "Open",
                "Infrastructure",
                "High",
                "Alice Johnson"
        );

        Ticket t2 = new Ticket(
                "Login Error",
                LocalDate.of(2024, 2, 15),
                "In Progress",
                "Application",
                "Medium",
                "Bob Smith"
        );

        Ticket t3 = new Ticket(
                "Printer Not Working",
                LocalDate.of(2024, 3, 22),
                "Resolved",
                "Hardware",
                "Low",
                "Carol White"
        );

        insertTicket(t1);
        insertTicket(t2);
        insertTicket(t3);

        System.out.println("\n--- Records after INSERT ---");
        fetchAllTickets();

        System.out.println("===== PART II: Update Name and Status via HQL =====\n");
        updateTicketByHQL(t1.getId(), "Critical Network Outage", "Resolved");
        updateTicketByHQL(t2.getId(), "Authentication Failure", "Closed");

        System.out.println("\n--- Records after UPDATE ---");
        fetchAllTickets();

        sessionFactory.close();
        System.out.println("Session factory closed. Demo complete.");
    }
}
