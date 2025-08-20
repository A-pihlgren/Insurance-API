     # Insurance Policy Manager

     A Spring Boot REST API for managing insurance policies and calculating premiums.

     ## Features

     - Create insurance contracts with initial policies
     - Add new policies to existing insurance (policy timeline)
     - Calculate monthly premiums based on address and postal code
     - Query policies by personal number and date

     ## API Endpoints

     - `POST /insurances` - Create new insurance with initial policy
     - `POST /insurances/{id}/policies` - Add policy to existing insurance
     - `GET /insurances?personalNumber={number}` - Get all insurances for a person
     - `GET /policies?personalNumber={number}&date={date}` - Get active policies on date
     - `GET /insurances/{id}/policies?date={date}` - Get active policy for insurance on date

     ## Tech Stack

     - Spring Boot 3.5
     - Kotlin
     - Spring Data JPA
     - H2 Database
     - Liquibase
     - Maven
