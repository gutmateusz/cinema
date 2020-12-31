## Tech stack:
    Java, 
    Spring Boot,
    Spring Security, JWT, 
    Spring Data,
    MySQL, 
    Hazelcast,
    Spring Batch,
    AWS,
    JUnit, Mockito,
    Swagger


## Communication:
For communication purposes REST API is used in JSON format. API uses 4 methods of HTTP protocol: POST, PUT, GET and DELETE.

## Detailed application description:
1. The application serves two kinds of users, such as a customer and an employee. The Employee - a new person who has joined to the application. The role of the employee can be changed to the role like Seller, Manager and Admin.
2. An employee can manage of movies and repertoires in the project. The application contains full support for each activities of them. 
3. Using Spring Batch an employee has a possibility to add many movies in the same time.
4. Application has been designed for management of cinemas, therefore each cinema has its own cinema halls. Application supports the management of them as well.
5. Customer can also receive discount to decrease price of the ticket. It is possible to buy ticket in many currencies like PLN, USD, EUR, GBP and CHF. A price depends on value of currency published by NBP.
6. The core of the application is ticket management. Customer can buy ticket remotely or online.
7. Application also generates reports of tickets for customers in different format like a pdf, xls, json.
8. In addition the Application gives statistics used to check efficiency of resources.
9. The Application is supported by Cache mechanism using HazelCast.
10. The application is secured by Spring Security with JWT.
11. The application has been integration and unit tested.
