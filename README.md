# A69 TicketIST Project Read Me

## Team

| Number | Name              | User                             | E-mail                                    |
| -------|-------------------|----------------------------------| ------------------------------------      |
|  99318  | Rita Pessoa       | <https://github.com/RDOP0808>    | <mailto:rita.pessoa@tecnico.ulisboa.pt>   |
| 103164  | Rafael Chuva      | <https://github.com/RafaelRain18>     | <mailto:rafael.chuva@tecnico.ulisboa.pt>           |

![Rita](img/rita.jpg) ![Rafael](img/rafael.png)

## Contents

This repository contains documentation and source code for the *Network and Computer Security (SIRS)* project.

The [REPORT](REPORT.md) document provides a detailed overview of the key technical decisions and various components of the implemented project.
It offers insights into the rationale behind these choices, the project's architecture, and the impact of these decisions on the overall functionality and performance of the system.

This document presents installation and demonstration instructions.

## Installation

To see the project in action, follow the steps below.

### Prerequisites

- Ensure you have Java 11 and Maven 3.9.5 installed on your system.
- A PostgreSQL 16.1 database is required for storing application data.

Clone the repository:

```sh
$ git clone https://github.com/tecnico-sec/A69-TicketIST.git
```

### Database Setup

1. Create a new database in PostgreSQL:

```sh
$ psql -U postgres
```

```sql	
postgres=# CREATE DATABASE ticket_ist_db;
```

2. Create the necessary tables:

```sh
$ psql -U postgres -d ticket_ist_db -a -f src/main/resources/sql/create_tables.sh
```

3. Configure the database connection in the application.properties file located in the src/main/resources directory. Set the following properties:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ticket_ist_db
spring.datasource.username=postgres
spring.datasource.password=postgres
```

4. Populate the database with initial event data by running the SQL script provided:

```sh
$ psql -U postgres -d ticket_ist_db -a -f src/main/resources/sql/populate_db.sh
```

5. Before each time the server is ran, ensure that the database is empty by running the following SQL commands:

```sql
DELETE FROM TICKETS;  -- Delete all tickets
DELETE FROM USERS;    -- Now, delete all users
```

**NOTE** This is just a temporary fix due to time constraints.

### Running the Application

#### Backend Setup

1. Navigate to the project's backend directory:

```sh
$ cd A69-TicketIST/backend
```

2. Build the project:

```sh
$ mvn clean install
```

3. Run the application:

```sh
$ mvn spring-boot:run
```

This will start the backend server on `http://localhost:8080`.

#### Frontend Setup

1. Navigate to the project's frontend directory:

```sh
$ cd A69-TicketIST/frontend
```

2. Install the necessary dependencies:

```sh
$ npm install
```

3. Run the application:

```sh
$ npm start
```

This will start the frontend server on `http://localhost:8081`.

## Environmental Variables

The following environment variables are used in the scripts:

- `KEYSTORE_PASSWORD` - password for the keystore

### Setting the Environment Variables

1. Edit the `.env.example` file in the root directory of the project and save it as `.env`.
2. Add your keystore password to the `KEYSTORE_PASSWORD` variable.

## Demonstration

This section demonstrates the features and workflow of the project, including setting up, creating tickets, purchasing tickets, and validating them.

### Step-by-Step Usage Instructions

#### 1. Registering a Validator

1. Open the application in a web browser (http://localhost:8081).

2. Click on the "Register" button.

3. Fill in the registration form with the required information in order to create the Validator. Example:
- username: `validator`
- name: `Validator Name`
- phone: `123456789`
- password: `validator`

4. Click on the "Register" button.

5. Once registered, manually update this user in the database to become a validator. Example:

```sql
UPDATE users 
SET is_validator = true 
WHERE username = 'validator';
```

**NOTE** This step is necessary because the application does not currently support the registration of validators directly from the frontend.

#### 2. Creating Tickets

1. Go to the "Login" page and click on "Login as Validator".

2. Enter the username and password of the Validator created in the previous step.

3. Click on "Insert New Ticket" and fill in the required information to create a new ticket and click on "Create Ticket". Example:
- event id: `1`
- seat number: `1`
- price: `100`

4. Repeat this step to create as many tickets as needed.

5. Once the tickets are created, click on "Logout" in the "Insert New Ticket" page, in order to log out of the validator account to clear session information.

#### 3. Buying Tickets

1. Register a new user by clicking on the "Register" button and filling in the required information. Example:
- username: `user`
- name: `User Name`
- phone: `987654321`
- password: `user`

2. Click on the "Register" button.

3. Once registered, log in with the new user credentials.

4. In the "My Page" section, click on "Buy Tickets" to see the available tickets.

5. Purchase the desired tickets by clicking on the "Buy Tickets" button.

6. Once the tickets are purchased, they will be displayed in the "My Tickets" section.

7. After purchasing, log out to ensure session data is cleared.

#### 4. Validating Tickets

1. Log in as a Validator.

2. In the "Validate Tickets" section, enter the ticket ID.

3. The user will see a 6-character code and the validator's phone number. The user must send this code to the validator via sms (outside of the scope of our project).

4. The validator retrieves the ticket using the ID, verifies the code sent from the ticket owner's phone number, and marks the ticket as used if the codes match.

5. Repeat this step for all tickets that need to be validated.

6. Log out to clear session data.

## Additional Information

### Links to Used Tools and Libraries

- [Java 11.0.16.1](https://openjdk.java.net/)
- [Maven 3.9.5](https://maven.apache.org/)
- [PostgreSQL 16.1](https://www.postgresql.org/)
- ...


### License

This project is licensed under the MIT License - see the [LICENSE.txt](LICENSE.txt) for details.

----
END OF README
