package org.example;

import org.neo4j.driver.*;
import org.neo4j.driver.Record;

import java.util.List;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
/*
    private String menuString = """
                1. Add person
                2. List all people
                3. Search person
                4. Create friendship
                5. View friends of a person
                6. Delete friendship
                7. City-based recommendations
                8. Recommendations by [your custom property]
                9. Statistics
                0. Exit
            """;
    public static void main(String... args) {
        while (true){

        }
    }

    private Driver connectToNeo4j() throws  Exception{

        // URI examples: "neo4j://localhost", "neo4j+s://xxx.databases.neo4j.io"
        final String dbUri = "neo4j://localhost";
        final String dbUser = "neo4j";
        final String dbPassword = "password123";

        try (var driver = GraphDatabase.driver(dbUri, AuthTokens.basic(dbUser, dbPassword))) {
            driver.verifyConnectivity();
            System.out.println("Connection established.");
            return driver;
        }
    }
*/
    private static final String DB_URI = "neo4j://localhost";
    private static final String DB_USER = "neo4j";
    private static final String DB_PASSWORD = "password123";
    private static final Scanner scanner = new Scanner(System.in);




    public static void main(String... args) {
        try (Driver driver = GraphDatabase.driver(DB_URI, AuthTokens.basic(DB_USER, DB_PASSWORD))) {
            driver.verifyConnectivity();
            System.out.println("Connected to Neo4j.");
            setUpDB(driver);
            while (true) {
                printMenu();
                String choice = scanner.nextLine();
                switch (choice) {
                    case "1" -> addPerson(driver);
                    case "2" -> listPeople(driver);
                    case "3" -> searchPerson(driver);
                    case "4" -> createFriendship(driver);
                    case "5" -> viewFriends(driver);
                    case "6" -> deleteFriendship(driver);
                    case "7" -> cityRecommendations(driver);
                    case "8" -> hobbyRecommendations(driver);
                    case "9" -> statistics(driver);
                    case "0" -> {
                        System.out.println("Exiting...");
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("""
                \n--- Mini Social Network ---
                1. Add person
                2. List all people
                3. Search person
                4. Create friendship
                5. View friends of a person
                6. Delete friendship
                7. City-based recommendations
                8. Recommendations by hobby
                9. Statistics
                0. Exit
                Choose an option:""");
    }

    private static void setUpDB(Driver driver){
        try (Session session = driver.session()) {
            session.writeTransaction(tx ->
                tx.run("CREATE CONSTRAINT FOR (p:Person) REQUIRE p.name IS UNIQUE").consume()
            );
            System.out.println("Database constraints created.");
        } catch (Exception e) {
            System.out.println("Error creating database constraints: " + e.getMessage());
        }
    }
    private static void addPerson(Driver driver) {
        System.out.print("Enter name: ");
        String name = scanner.nextLine();
        System.out.print("Enter city: ");
        String city = scanner.nextLine();
        System.out.print("Enter hobby: ");
        String hobby = scanner.nextLine();
        try (Session session = driver.session()) {
            var result = session.writeTransaction(tx -> {
                var transaction = tx.run(
                        "CREATE (p:Person {name: $name, city: $city, hobby: $hobby})",
                        Values.parameters("name", name, "city", city, "hobby", hobby)
                ).list();
                return transaction;
            });
            System.out.println("Person added successfully.");
        } catch (Exception e){
            System.out.println("Failed to add person! " + e.getMessage());
        }
    }

    private static void listPeople(Driver driver) {
        try (Session session = driver.session()) {
            List<Record> people = session.readTransaction(tx -> tx.run(
                    "MATCH (p:Person) RETURN p.name AS name, p.city AS city, p.hobby AS hobby"
            ).list());
            if (people.isEmpty()) {
                System.out.println("No people found.");
            } else {
                System.out.println("People:");
                for (Record r : people) {
                    System.out.printf("- %s (City: %s, Hobby: %s)%n", r.get("name").asString(), r.get("city").asString(), r.get("hobby").asString());
                }
            }
        }
    }

    private static void searchPerson(Driver driver) {
        System.out.print("Enter name to search: ");
        String name = scanner.nextLine();
        try (Session session = driver.session()) {
            Record person = session.readTransaction(tx ->{
                var run = tx.run(
                        "MATCH (p:Person {name: $name}) RETURN p.name AS name, p.city AS city, p.hobby AS hobby",
                        Values.parameters("name", name)
                );
                if(run.hasNext()) return run.next();
                else return null;
            });
            if (person == null) {
                System.out.println("Person not found.");
            } else {
                System.out.printf("Found: %s (City: %s, Hobby: %s)%n", person.get("name").asString(), person.get("city").asString(), person.get("hobby").asString());
            }
        }
    }

    private static void createFriendship(Driver driver) {
        System.out.print("Enter first person's name: ");
        String name1 = scanner.nextLine();
        System.out.print("Enter second person's name: ");
        String name2 = scanner.nextLine();
        try (Session session = driver.session()) {
            session.writeTransaction(tx -> {
                var transaction = tx.run(
                        "MATCH (a:Person {name: $name1}), (b:Person {name: $name2}) " +
                                "MERGE (a)-[:FRIEND]->(b) MERGE (b)-[:FRIEND]->(a)",
                        Values.parameters("name1", name1, "name2", name2)
                );
                return  transaction.consume();
            });
            System.out.println("Friendship created.");
        } catch (Exception e){
            System.out.println("Failed to create friendship!.");
        }
    }

    private static void viewFriends(Driver driver) {
        System.out.print("Enter person's name: ");
        String name = scanner.nextLine();
        try (Session session = driver.session()) {
            List<Record> friends = session.readTransaction(tx -> tx.run(
                    "MATCH (p:Person {name: $name})-[:FRIEND]->(f:Person) RETURN f.name AS name, f.city AS city, f.hobby AS hobby",
                    Values.parameters("name", name)
            ).list());
            if (friends.isEmpty()) {
                System.out.println("No friends found.");
            } else {
                System.out.println("Friends:");
                for (Record r : friends) {
                    System.out.printf("- %s (City: %s, Hobby: %s)%n", r.get("name").asString(), r.get("city").asString(), r.get("hobby").asString());
                }
            }
        }
    }

    private static void deleteFriendship(Driver driver) {
        System.out.print("Enter first person's name: ");
        String name1 = scanner.nextLine();
        System.out.print("Enter second person's name: ");
        String name2 = scanner.nextLine();
        try (Session session = driver.session()) {
            session.writeTransaction(tx -> tx.run(
                    "MATCH (a:Person {name: $name1})-[r:FRIEND]-(b:Person {name: $name2}) DELETE r",
                    Values.parameters("name1", name1, "name2", name2)
            ));
            System.out.println("Friendship deleted.");
        }
    }

    private static void cityRecommendations(Driver driver) {
        System.out.print("Enter person's name: ");
        String name = scanner.nextLine();
        try (Session session = driver.session()) {
            List<Record> recs = session.readTransaction(tx -> tx.run(
                    "MATCH (p:Person {name: $name}) " +
                            "MATCH (other:Person) WHERE other.city = p.city AND other.name <> p.name " +
                            "AND NOT (p)-[:FRIEND]-(other) " +
                            "RETURN other.name AS name, other.hobby AS hobby",
                    Values.parameters("name", name)
            ).list());
            if (recs.isEmpty()) {
                System.out.println("No city-based recommendations.");
            } else {
                System.out.println("Recommended people in the same city:");
                for (Record r : recs) {
                    System.out.printf("- %s (Hobby: %s)%n", r.get("name").asString(), r.get("hobby").asString());
                }
            }
        }
    }

    private static void hobbyRecommendations(Driver driver) {
        System.out.print("Enter person's name: ");
        String name = scanner.nextLine();
        try (Session session = driver.session()) {
            List<Record> recs = session.readTransaction(tx -> tx.run(
                    "MATCH (p:Person {name: $name}) " +
                            "MATCH (other:Person) WHERE other.hobby = p.hobby AND other.name <> p.name " +
                            "AND NOT (p)-[:FRIEND]-(other) " +
                            "RETURN other.name AS name, other.city AS city",
                    Values.parameters("name", name)
            ).list());
            if (recs.isEmpty()) {
                System.out.println("No hobby-based recommendations.");
            } else {
                System.out.println("Recommended people with the same hobby:");
                for (Record r : recs) {
                    System.out.printf("- %s (City: %s)%n", r.get("name").asString(), r.get("city").asString());
                }
            }
        }
    }

    private static void statistics(Driver driver) {
        try (Session session = driver.session()) {
            Record stats = session.readTransaction(tx -> tx.run(
                    "MATCH (p:Person) RETURN count(p) AS people"
            ).single());
            Record friendships = session.readTransaction(tx -> tx.run(
                    "MATCH (:Person)-[f:FRIEND]->(:Person) RETURN count(f)/2 AS friendships"
            ).single());
            System.out.printf("Total people: %d%n", stats.get("people").asInt());
            System.out.printf("Total friendships: %d%n", friendships.get("friendships").asInt());
        }
    }
}