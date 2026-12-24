package com.prepdeploy.config;

import com.prepdeploy.entity.LearningResource;
import com.prepdeploy.repository.LearningResourceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class LearningDataSeeder implements CommandLineRunner {

    private final LearningResourceRepository repo;

    public LearningDataSeeder(LearningResourceRepository repo) { this.repo = repo; }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return; // seed only once

        repo.saveAll(List.of(
                new LearningResource("Java OOP Revision Notes", "Java", "OOP", "NOTES", "Beginner", 30,
                        "Class, object, inheritance, polymorphism, abstraction, encapsulation",
                        "OOP 4 pillars: Encapsulation = data hiding with private fields + getters/setters. "
                                + "Inheritance = extends, code reuse. Polymorphism = method overloading/overriding. "
                                + "Abstraction = abstract class/interface, hide implementation.",
                        "https://www.geeksforgeeks.org/object-oriented-programming-oops-concept-in-java/"),
                new LearningResource("Java Collections Quick Revision", "Java", "Collections", "NOTES", "Intermediate", 40,
                        "List, Set, Map differences and when to use each",
                        "ArrayList = ordered, duplicates ok. HashSet = unique elements. "
                                + "HashMap = key-value, O(1) average lookup. LinkedList = fast insert/delete.",
                        "https://www.geeksforgeeks.org/collections-in-java-2/"),
                new LearningResource("Spring Boot REST API Notes", "Spring Boot", "REST API", "TUTORIAL", "Intermediate", 60,
                        "Controller, Service, Repository layers",
                        "@RestController handles HTTP requests. @Service = business logic. "
                                + "@Repository = database access with JpaRepository. "
                                + "GET=read, POST=create, PUT=update, DELETE=remove.",
                        "https://spring.io/guides/gs/rest-service"),
                new LearningResource("Spring Data JPA Basics", "Spring Boot", "JPA", "TUTORIAL", "Intermediate", 50,
                        "Entity, repository, derived query methods",
                        "@Entity maps class to table. JpaRepository gives CRUD free. "
                                + "Derived queries: findByTechnologyIgnoreCase() auto-generates SQL.",
                        "https://spring.io/guides/gs/accessing-data-jpa"),
                new LearningResource("SQL Joins Revision", "SQL", "Joins", "NOTES", "Beginner", 35,
                        "INNER, LEFT, RIGHT, FULL joins with examples",
                        "INNER JOIN = matching rows only. LEFT JOIN = all left rows + matching right. "
                                + "Use ON condition to connect tables with foreign key.",
                        "https://www.w3schools.com/sql/sql_join.asp"),
                new LearningResource("Microservices Basics", "Microservices", "Basics", "ARTICLE", "Intermediate", 45,
                        "Monolith vs microservices, API gateway, service discovery",
                        "Microservices = small independent services, each with own DB, "
                                + "communicate via REST. API Gateway = single entry point.",
                        "https://microservices.io/patterns/microservices.html"),
                new LearningResource("React Hooks Revision", "React", "Hooks", "NOTES", "Beginner", 40,
                        "useState, useEffect basics",
                        "useState = component state. useEffect = side effects like API calls, "
                                + "runs after render; dependency array controls when it re-runs.",
                        "https://react.dev/reference/react/hooks")
        ));
    }
}