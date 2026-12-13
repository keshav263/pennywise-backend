# pennywise-backend

Spring Boot REST API behind Pennywise, a personal expense tracker. It keeps accounts, income, expenses, budgets and recurring transactions for each user. It can also import a bank statement and ask the Google Gemini API to sort its rows into categories. The mobile client lives in the pennywise-app repository.

## Status

This is a personal project. It is not deployed as a public service. The statement import has not been measured against a labelled set of statements, so treat its categories as a first pass that needs checking.

## Features

- **Accounts:** register, log in, verify email, reset a forgotten password, and request account deletion. Login returns a JWT that is valid for 30 days.
- **Accounts and transfers:** each user can have several accounts. Recording an income or expense updates that account balance, and transfers move money between two accounts.
- **Income and expenses:** create, update, delete and list transactions, including lists for a date range. Totals are available per account.
- **Categories:** user-defined categories for income and expenses.
- **Budgets:** per-user budgets.
- **Recurring transactions:** income or expenses that repeat, with an optional end date. A scheduled job runs at midnight in the Asia/Kolkata time zone and records the transactions that are due that day.
- **Statement import (smart upload):** upload a .xls, .xlsx or .csv bank statement of up to 5 MB. The service converts the sheet to CSV and sends it to the Gemini model gemini-1.5-flash-002. It then saves the categories, incomes and expenses the model returns, and updates account balances from them.

## Stack

- Java 21 and Spring Boot 3.3.2
- Spring Web, Spring Security with JWT (jjwt), Spring Data JPA with Hibernate
- MySQL
- Spring Mail over Gmail SMTP, for verification and password emails
- Apache POI, to read spreadsheets during statement import
- AWS SDK for S3 and the Google Cloud Storage client, both included for file storage

## API

All routes are under /api/v1.

- /auth: register, login, verify-email, send-verify-email, forgot-password, reset-password, request-delete, delete-account
- /user: get-details, update-details
- /user/accounts and /user/accounts/transfers
- /user/budgets
- /category
- /expense and /income: create, update, delete, and range queries such as get-all-expenses-in-range
- /recurring-expense
- /smart-upload/upload
- /demo

## Configuration

The app reads these environment variables at startup:

- DB_URL: the JDBC URL of the MySQL database, for example jdbc:mysql://localhost:3306/pennywise
- DB_USERNAME and DB_PASSWORD: database login
- MAIL_USERNAME and MAIL_PASSWORD: the Gmail address and an app password, used for SMTP
- JWT_SECRET: a base64-encoded HMAC key that signs login tokens. Generate a new one for each deployment, for example with the command below.
- GEMINI_API_KEY: a Google Gemini API key, used by statement import
- AWS_ACCESS_KEY_ID and AWS_SECRET_ACCESS_KEY: AWS credentials with access to the S3 bucket

The S3 bucket name and region are set in application.yml under aws.s3. Change them to your own values.

## Running it

You need Java 21, MySQL, and the included Maven wrapper.

~~~
openssl rand -base64 32    # generate a value for JWT_SECRET
export DB_URL=jdbc:mysql://localhost:3306/pennywise
export DB_USERNAME=your_user
export DB_PASSWORD=your_password
export MAIL_USERNAME=you@gmail.com
export MAIL_PASSWORD=your_app_password
export JWT_SECRET=your_generated_value
export GEMINI_API_KEY=your_gemini_key
export AWS_ACCESS_KEY_ID=your_key_id
export AWS_SECRET_ACCESS_KEY=your_secret
./mvnw spring-boot:run
~~~

Hibernate is set to ddl-auto=update, so the tables are created or updated when the app starts.

## Notes

- Login tokens are signed with JWT_SECRET. Changing that value signs out every user.
- Statement import sends the statement contents to Google Gemini. Do not upload statements you are not comfortable sending to that service.
- application.yml sets Spring Security logging to DEBUG. Lower that before running the app anywhere shared.
