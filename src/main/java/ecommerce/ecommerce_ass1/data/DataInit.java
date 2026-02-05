package ecommerce.ecommerce_ass1.data;

import ecommerce.ecommerce_ass1.model.entity.CategoryEntity;
import ecommerce.ecommerce_ass1.model.entity.ProductEntity;
import ecommerce.ecommerce_ass1.model.entity.RoleEntity;
import ecommerce.ecommerce_ass1.model.entity.UserEntity;
import ecommerce.ecommerce_ass1.repository.CategoryRepository;
import ecommerce.ecommerce_ass1.repository.ProductRepository;
import ecommerce.ecommerce_ass1.repository.RoleRepository;
import ecommerce.ecommerce_ass1.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

    @Component
    @RequiredArgsConstructor
    public class DataInit implements CommandLineRunner {

        private final RoleRepository roleRepository;
        private final UserRepository userRepository;
        private final CategoryRepository categoryRepository;
        private final ProductRepository productRepository;
        private final PasswordEncoder passwordEncoder;

        @Override
        public void run(String... args) throws Exception {
            if (roleRepository.count() > 0) {
                return;
            }

        // Create Roles
        RoleEntity adminRole = RoleEntity.builder()
                .roleName("ADMIN")
                .build();

        RoleEntity guestRole = RoleEntity.builder()
                .roleName("GUEST")
                .build();

            roleRepository.saveAll(List.of(adminRole, guestRole));

        // Create Users
        UserEntity user1 = UserEntity.builder()
                .email("admin@bookstore.com")
                .password(passwordEncoder.encode("admin123"))
                .phone("0123456789")
                .firstName("Nguyen")
                .lastName("Admin")
                .birthday(LocalDate.of(1990, 1, 1))
                .gender(true)
                .status(true)
                .role(adminRole)
                .build();

        UserEntity user2 = UserEntity.builder()
                .email("john.doe@example.com")
                .password(passwordEncoder.encode("password123"))
                .phone("0987654321")
                .firstName("John")
                .lastName("Doe")
                .birthday(LocalDate.of(1995, 5, 15))
                .gender(true)
                .status(true)
                .role(guestRole)
                .build();

        UserEntity user3 = UserEntity.builder()
                .email("jane.smith@example.com")
                .password(passwordEncoder.encode("password123"))
                .phone("0912345678")
                .firstName("Jane")
                .lastName("Smith")
                .birthday(LocalDate.of(1992, 8, 20))
                .gender(false)
                .status(true)
                .role(guestRole)
                .build();

        UserEntity user4 = UserEntity.builder()
                .email("bob.wilson@example.com")
                .password(passwordEncoder.encode("password123"))
                .phone("0934567890")
                .firstName("Bob")
                .lastName("Wilson")
                .birthday(LocalDate.of(1988, 12, 10))
                .gender(true)
                .status(true)
                .role(guestRole)
                .build();

            userRepository.saveAll(List.of(user1, user2, user3, user4));

        // Create Categories (Book Genres)
        CategoryEntity fiction = CategoryEntity.builder()
                .categoryName("Fiction")
                .build();

        CategoryEntity nonFiction = CategoryEntity.builder()
                .categoryName("Non-Fiction")
                .build();

        CategoryEntity science = CategoryEntity.builder()
                .categoryName("Science")
                .build();

        CategoryEntity history = CategoryEntity.builder()
                .categoryName("History")
                .build();

        categoryRepository.saveAll(List.of(fiction, nonFiction, science, history));

        // Create Products (Books)
        ProductEntity book1 = ProductEntity.builder()
                .productName("The Great Gatsby")
                .description("F. Scott Fitzgerald's classic novel about the American Dream")
                .price(new BigDecimal("15.99"))
                .stockQuantity(100L)
                .category(fiction)
                .build();

        ProductEntity book2 = ProductEntity.builder()
                .productName("1984")
                .description("George Orwell's dystopian masterpiece")
                .price(new BigDecimal("14.99"))
                .stockQuantity(150L)
                .category(fiction)
                .build();

        ProductEntity book3 = ProductEntity.builder()
                .productName("To Kill a Mockingbird")
                .description("Harper Lee's powerful story of racial injustice")
                .price(new BigDecimal("16.99"))
                .stockQuantity(120L)
                .category(fiction)
                .build();

        ProductEntity book4 = ProductEntity.builder()
                .productName("Sapiens")
                .description("Yuval Noah Harari's brief history of humankind")
                .price(new BigDecimal("22.99"))
                .stockQuantity(80L)
                .category(nonFiction)
                .build();

        ProductEntity book5 = ProductEntity.builder()
                .productName("Educated")
                .description("Tara Westover's memoir about education and family")
                .price(new BigDecimal("18.99"))
                .stockQuantity(90L)
                .category(nonFiction)
                .build();

        ProductEntity book6 = ProductEntity.builder()
                .productName("A Brief History of Time")
                .description("Stephen Hawking's exploration of the universe")
                .price(new BigDecimal("19.99"))
                .stockQuantity(70L)
                .category(science)
                .build();

        ProductEntity book7 = ProductEntity.builder()
                .productName("The Origin of Species")
                .description("Charles Darwin's groundbreaking work on evolution")
                .price(new BigDecimal("17.99"))
                .stockQuantity(60L)
                .category(science)
                .build();

        ProductEntity book8 = ProductEntity.builder()
                .productName("Guns, Germs, and Steel")
                .description("Jared Diamond's study of human societies")
                .price(new BigDecimal("20.99"))
                .stockQuantity(75L)
                .category(history)
                .build();

        ProductEntity book9 = ProductEntity.builder()
                .productName("The Diary of a Young Girl")
                .description("Anne Frank's powerful Holocaust memoir")
                .price(new BigDecimal("13.99"))
                .stockQuantity(110L)
                .category(history)
                .build();

        ProductEntity book10 = ProductEntity.builder()
                .productName("Pride and Prejudice")
                .description("Jane Austen's timeless romance classic")
                .price(new BigDecimal("12.99"))
                .stockQuantity(130L)
                .category(fiction)
                .build();

        productRepository.saveAll(List.of(book1, book2, book3, book4, book5, book6, book7, book8, book9, book10));

        System.out.println("Book store sample data initialized successfully!");
    }
}
