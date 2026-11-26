# FinCore – Service Discovery

## 1. What is Service Discovery?

Service Discovery is a mechanism in microservices architecture that allows one microservice to dynamically find and communicate with another microservice without hardcoding its IP address or port number.

In a distributed system, services can run on different servers, and their IP addresses or ports may change.

Instead of manually maintaining service addresses, we use a Service Registry that stores information about available services.

**Example:**

Suppose FinCore has:

- Wallet Service – Port 8082
- Transaction Service – Port 8083
- Customer Service – Port 8084

When Transaction Service needs to communicate with Wallet Service, it can discover Wallet Service through the service registry.

**Benefits:**
- Eliminates hardcoded service addresses.
- Supports dynamic service discovery.
- Makes service communication easier.
- Supports multiple instances of a service.
- Helps applications adapt to changing service locations.

## 2. What is Eureka Server?

Eureka Server is a service registry provided by Netflix Eureka and integrated with Spring Cloud.

It acts as a central directory that maintains information about registered microservices.

It stores details such as:

- Service name
- IP address
- Port number
- Instance information
- Availability information

Whenever a microservice starts, it can register itself with Eureka Server.

Other microservices can query Eureka to discover available instances.

**Example in FinCore:**

Our Eureka Server runs on port 8761.

```text
Eureka Server
    |
    |--- WALLET-SERVICE
    |
    |--- TRANSACTION-SERVICE
    |
    |--- CUSTOMER-SERVICE
```

**Configuration:**

```java
@EnableEurekaServer
@SpringBootApplication
public class DiscoveryServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(
            DiscoveryServerApplication.class, args
        );
    }
}
```

## 3. What is Eureka Client?

Eureka Client is a component that allows a Spring Boot microservice to communicate with Eureka Server.

It enables a service to:

- Register itself with Eureka Server.
- Send periodic heartbeats.
- Discover other registered services.
- Obtain available service-instance information.

**Example in FinCore:**

Wallet Service and Transaction Service act as Eureka Clients.

Their configuration:

```properties
spring.application.name=wallet-service

server.port=8082

eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
```

Here, `spring.application.name` identifies the service in the Eureka registry.

## 4. What is Service Registration?

Service Registration is the process through which a microservice registers its details with Eureka Server when it starts.

The service provides information such as:

- Application name
- Hostname or IP address
- Port number
- Instance metadata

**Example:**

When Wallet Service starts, it registers itself with Eureka Server.

```text
Wallet Service
      |
      | Registration Request
      v
Eureka Server
      |
      v
WALLET-SERVICE registered
```

Now other services can discover Wallet Service using its registered application name.

## 5. What is a Heartbeat?

A heartbeat is a periodic signal sent by a registered microservice to Eureka Server to indicate that the service is still active.

Eureka Clients periodically send heartbeats to maintain their registration.

If a service stops sending heartbeats for a configured period, Eureka can eventually consider that instance unavailable and remove its registration.

**Example:**

```text
Wallet Service
      |
      | Heartbeat
      v
Eureka Server
      |
      | Heartbeat
      v
Eureka Server
```

**Why is it important?**

- Helps monitor service availability.
- Helps identify unresponsive service instances.
- Keeps the service registry updated.
- Supports service discovery in distributed systems.

Note: Eureka uses leases and configurable expiration behaviour. It does not instantly detect every service failure.

## 6. Why Do We Need Service Discovery?

In microservices architecture, multiple services communicate with each other, and their network locations can change.

Without service discovery, we may need to hardcode IP addresses and port numbers.

This creates maintenance and communication problems when services move or scale.

**Example without Service Discovery:**

```java
String walletServiceUrl =
    "http://192.168.1.10:8082/api/wallets";
```

If Wallet Service changes its IP address, Transaction Service must be updated.

**Example with Service Discovery:**

Transaction Service can discover Wallet Service using its registered service name.

```text
Transaction Service
        |
        v
   Eureka Server
        |
        v
   Wallet Service
```

**Major Benefits:**

1. Dynamic service discovery.
2. No need to hardcode service IP addresses.
3. Supports multiple service instances.
4. Helps implement load balancing.
5. Makes distributed applications easier to maintain.
6. Supports independent service deployment and scaling.

## Conclusion

Service Discovery is an important concept in microservices architecture because it allows services to locate and communicate with each other dynamically.

In our FinCore project, we use Netflix Eureka as the Service Registry.

- Discovery Server maintains registered services.
- Eureka Clients register themselves.
- Service Registration adds service information to the registry.
- Heartbeats indicate that registered instances are still active.
- Service Discovery allows one microservice to locate another.

This provides the foundation for communication between FinCore microservices.