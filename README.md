# About project
A scalable framework to process payments in asynchronous way for a platform based on customer subscriptions.
This subscriptions are charged periodically.

## Functional Requirements

### 1. Create an API to register users and create a subscription. A user can have only one active subscription at a time.
The subscription contains:

```json
{
  "id": "uuid",
  "user_id": "uuid",
  "plan": "PREMIUM",
  "start_date": "2025-03-10",
  "expiration_date": "2025-04-10",
  "status": "ACTIVE"
}

```

### 2. Subscription Cancelation

* Create an endpoint to cancel a user's subscription.
* If canceled before expiration, the user can continue using the service until the end of the cycle.

### 3. Automatic Subscription Renewal

Implement a scheduler that automatically renews subscriptions on the due date.

### 4. Automatic Subscription Cancellation

If renewal fails (e.g., payment error), the subscription must be suspended after three attempts.

## Non functional requirements

* The system must be able to handle 10 million requests per day.
* Uses of Spring Boot to structure the application.
* Persistence with PostgreSQL.
* Use Flyway for database migrations.
* Use RabbitMQ for asynchronous events.
* Use of Redis as Cache.
* Implementation of automated tests with JUnit + Mockito.
* Deploy in Docker and Kubernetes.
* Well-structured code: good practices, SOLID, design patterns.
* Concurrency handling: avoid problems during subscription renewal.
* Efficient use of database, cache, and concurrency.


# Problems addressed by this architecture

## Bulk Expiration and Intelligent Retries

To many subscription expires in same day, if we try to process all of them at once, we will have a huge spike in database load and payment gateway load (facing rate limits). If a payment fails, we should retry it, but not immediately: we should wait some time before retrying, and we should increase the delay between retries.

We will have two schedulers running every N minutes:

* The first: find subscriptions that expire in data specified on POST request and create a payment transaction marked as new. This is done in a single query to the database, avoiding the use of a loop for each subscription.

* The second: periodiacally read new payment transactions and add them to the queue in RabbitMQ for processing.

## About queues

* subscription.cancel: When a subscription is cancelled. Example: user cancels, payment fails after max retries.

* payment.processing.overflow: When a payment transaction reaches the maximum number of retries. This can lead to cancel subscription or mark it as overdue.

* subscription.renewal.start: A new subscription payment transaction is created.


# References

## Plans Specifications

* **BASIC** -   $ 19.90/month
* **PREMIUM** - $ 39.90/month
* **FAMILY** -  $ 59.90/month

* **BASIC_ANNUAL** -   $ 167,90/year
* **PREMIUM_ANNUAL** - $ 335,90/year
* **FAMILY_ANNUAL** -  $ 499,90/year



# Design Decisions

When pyment gateway fails, we should retry it, but not immediately: we should wait some time before retrying, and we should increase the delay between retries. (Exponential Backoff)

