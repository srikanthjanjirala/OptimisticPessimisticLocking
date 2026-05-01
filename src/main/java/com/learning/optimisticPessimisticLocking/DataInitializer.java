package com.learning.optimisticPessimisticLocking;

import com.learning.optimisticPessimisticLocking.Entity.Product;
import com.learning.optimisticPessimisticLocking.Entity.Product;
import com.learning.optimisticPessimisticLocking.Entity.Seat;
import com.learning.optimisticPessimisticLocking.Repository.ProductRepository;
import com.learning.optimisticPessimisticLocking.Repository.SeatRepository;
import com.learning.optimisticPessimisticLocking.Service.MovieTicketBookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Override
    public void run(String... args) throws Exception {
        if (productRepository.count() == 0) {
            Product p1 = new Product();
            p1.setName("Laptop");
            p1.setStock(100);
            p1.setPrice(new BigDecimal("999.99"));

            Product p2 = new Product();
            p2.setName("Phone");
            p2.setStock(50);
            p2.setPrice(new BigDecimal("499.99"));

            Product p3 = new Product();
            p3.setName("Tablet");
            p3.setStock(30);
            p3.setPrice(new BigDecimal("299.99"));

            Product p4 = new Product();
            p4.setName("Monitor");
            p4.setStock(20);
            p4.setPrice(new BigDecimal("399.99"));

            productRepository.saveAll(List.of(p1, p2, p3, p4));
            System.out.println("✅ Sample data loaded successfully!");
        } else {
            System.out.println("ℹ️ Data already exists, skipping initialization.");
        }

        if (seatRepository.count() == 0) {
            Seat s1 = new Seat();
            s1.setMovieName("Inception");
            s1.setBooked(false);

            Seat s2 = new Seat();
            s2.setMovieName("Titanic");
            s2.setBooked(false);

            Seat s3 = new Seat();
            s3.setMovieName("Avenger: Endgame");
            s3.setBooked(false);

            Seat s4 = new Seat();
            s4.setMovieName("Interstellar");
            s4.setBooked(false);

            Seat s5 = new Seat();
            s5.setMovieName("The dark knight");
            s5.setBooked(false);

            seatRepository.saveAll(List.of(s1,s2,s3,s4,s5));
            System.out.println("✅ Sample seats loaded successfully!");
        } else {
            System.out.println("ℹ️ Seats already exist, skipping initialization.");
        }
    }
}
