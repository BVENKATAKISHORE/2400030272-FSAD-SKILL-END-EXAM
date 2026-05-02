package com.klef.fsad.exam;

import java.time.LocalDate;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

public class ClientDemo {

    private static SessionFactory buildSessionFactory() {
        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .configure("hibernate.cfg.xml")
                .build();
        return new MetadataSources(registry).buildMetadata().buildSessionFactory();
    }

    private static Integer insertVehicle(SessionFactory sessionFactory) {
        Vehicle vehicle = new Vehicle(
                "Electric Scooter",
                "Compact city vehicle",
                LocalDate.of(2026, 5, 2),
                "AVAILABLE",
                "KLEF Motors",
                85000.00
        );

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            Integer generatedId = (Integer) session.save(vehicle);
            transaction.commit();
            System.out.println("Inserted vehicle: " + vehicle);
            return generatedId;
        }
    }

    private static void updateVehicle(SessionFactory sessionFactory, Integer vehicleId) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            Vehicle vehicle = session.get(Vehicle.class, vehicleId);

            if (vehicle == null) {
                System.out.println("No vehicle found for ID: " + vehicleId);
                transaction.rollback();
                return;
            }

            vehicle.setName("Updated Electric Scooter");
            vehicle.setStatus("SOLD");
            vehicle.setDescription("Updated description after sale");

            session.update(vehicle);
            transaction.commit();
            System.out.println("Updated vehicle: " + vehicle);
        }
    }

    public static void main(String[] args) {
        SessionFactory sessionFactory = buildSessionFactory();

        try {
            Integer vehicleId = insertVehicle(sessionFactory);
            updateVehicle(sessionFactory, vehicleId);
        } finally {
            sessionFactory.close();
        }
    }
}