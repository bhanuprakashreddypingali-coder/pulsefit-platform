# System Architecture Dossier: PulseFit Multi-Facility Fitness Platform
**System:** PulseFit Multi-Facility Fitness Membership & Attendance Tracking Platform  
**Organization:** PulseFit Health Clubs  

---

## 1. Executive Summary & Problem Statement

PulseFit Health Clubs is a multi-facility fitness organization operating modern workout clubs across different geographical zones (Downtown, Uptown, Suburbs). The business previously suffered from:
1. Turnstile bottleneck latency during peak morning/evening workout hours.
2. Fragmented user records where membership plans, renewals, and facility access permissions were tightly coupled.
3. Lack of automated renewal and expiration checks, causing unauthorized facility access.

### The Solution:
A resilient, cloud-native microservices architecture designed under modern distributed systems design patterns:
- **Netflix Eureka** Service Discovery: Decouples network topologies and eliminates hardcoded IP addresses.
- **Spring Cloud Gateway**: Centralized edge router handling client requests, load balancing, CORS, and stateless JWT security.
- **Independent Microservices**:
  - `auth-service` (Port 8085): User identity, credentials, BCrypt hashing, and JWT token issuance.
  - `member-service` (Port 8082): User profile lifecycle, medical clearance flags, and home gym tracking.
  - `subscription-service` (Port 8083): Tiered membership plans, multi-facility permissions, and automated renewal cycles.
  - `attendance-service` (Port 8084): Real-time turnstile access validation engine, check-in/out audit logging, and footfall analytics.

---

## 2. Microservice Decomposition Matrix

| Service Name | Port | Database | Primary Responsibility | Inter-Service Dependencies |
| :--- | :--- | :--- | :--- | :--- |
| **`eureka-server`** | `8762` | Memory | Service Registry & Heartbeat Tracking | None (Root Registry) |
| **`api-gateway`** | `8080` | None | Edge Routing, Load Balancing, Global JWT Filter | Eureka Server |
| **`auth-service`** | `8085` | MySQL (`pulsefit_auth_db`) | RBAC, User Registration, Password Encryption, JWT | Eureka Server |
| **`member-service`** | `8082` | MySQL (`pulsefit_member_db`) | Member Profiles, Medical Clearance, Status | Eureka Server |
| **`subscription-service`** | `8083` | MySQL (`pulsefit_sub_db`) | Membership Plans, Tier Quotas, Expiration & Renewals | Eureka Server, `member-service` |
| **`attendance-service`** | `8084` | MySQL (`pulsefit_attendance_db`)| Turnstile Verification, Audit Logging, Footfall Analytics | Eureka Server, `member-service`, `subscription-service` |

---

## 3. High-Level System Architecture

```mermaid
flowchart TD
    Client["Client / PulseFit Web Portal\n(Browser / Turnstile Hardware)"]
    
    subgraph EdgeLayer ["Edge & Discovery Layer"]
        Gateway["API Gateway (:8080)\nSpring Cloud Gateway + Global JWT Filter"]
        Eureka["Eureka Discovery Server (:8762)\nDynamic Service Registry"]
    end
    
    subgraph ServicesLayer ["Isolated Business Microservices Layer"]
        Auth["Auth Service (:8085)\n/auth/**"]
        Member["Member Service (:8082)\n/members/**"]
        Sub["Subscription Service (:8083)\n/subscriptions/**"]
        Att["Attendance Service (:8084)\n/attendance/**"]
    end

    Client -->|HTTP / REST + JWT| Gateway
    Gateway --> Eureka
    Gateway -->|Route /auth/**| Auth
    Gateway -->|Route /members/**| Member
    Gateway -->|Route /subscriptions/**| Sub
    Gateway -->|Route /attendance/**| Att

    Auth -. Registers with .-> Eureka
    Member -. Registers with .-> Eureka
    Sub -. Registers with .-> Eureka
    Att -. Registers with .-> Eureka

    %% Inter-service Feign Calls
    Sub -->|OpenFeign RPC| Member
    Att -->|OpenFeign RPC| Member
    Att -->|OpenFeign RPC| Sub
```

---

## 4. Inter-Service Communication Sequence (Turnstile Swipe Workflow)

```mermaid
sequenceDiagram
    autonumber
    actor Member as Member at Turnstile
    participant Turnstile as Turnstile Scanner
    participant Gateway as API Gateway (:8080)
    participant AttSvc as Attendance Service (:8084)
    participant MemSvc as Member Service (:8082)
    participant SubSvc as Subscription Service (:8083)

    Member->>Turnstile: Badge Tap (Code: PF-1001, Facility: FAC-UPTOWN)
    Turnstile->>Gateway: POST /attendance/check-in
    Gateway->>Gateway: Validate Bearer JWT Token
    Gateway->>AttSvc: Route request to lb://attendance-service
    
    rect rgb(240, 248, 255)
        Note over AttSvc,MemSvc: Phase 1: Member Validation
        AttSvc->>MemSvc: Feign: GET /members/code/PF-1001
        MemSvc-->>AttSvc: Returns MemberDto (Status: ACTIVE, MedicalClearance: TRUE)
    end

    rect rgb(245, 255, 245)
        Note over AttSvc,SubSvc: Phase 2: Subscription & Tier Access Validation
        AttSvc->>SubSvc: Feign: GET /subscriptions/member-code/PF-1001/active
        SubSvc-->>AttSvc: Returns ActiveSubscriptionDto (Plan: Gold, Allowed: "*", Active: TRUE)
    end

    rect rgb(255, 250, 240)
        Note over AttSvc: Phase 3: Rule Evaluation & Audit Logging
        AttSvc->>AttSvc: Check: Is facility in AllowedFacilityIds? (YES)
        AttSvc->>AttSvc: Save AttendanceRecord (Status: GRANTED)
    end

    AttSvc-->>Gateway: CheckInResponse (accessGranted: true, Gate: UNLOCKED)
    Gateway-->>Turnstile: HTTP 200 OK
    Turnstile-->>Member: Green Light & Physical Turnstile Unlocks!
```

---

## 5. Security Architecture (JWT Stateless Authentication)

- **Authentication Flow:**
  1. Client sends POST `/auth/login` with username & password.
  2. `auth-service` validates BCrypt hash and signs an HMAC-SHA256 JWT containing username, role, and expiration timestamp.
  3. Client includes token in subsequent calls: `Authorization: Bearer <token>`.
  4. `api-gateway` intercepts every request via `JwtAuthenticationFilter`:
     - Open routes (`/auth/**`, `/eureka/**`) bypass verification.
     - Secured routes undergo cryptographic signature and expiration verification at the gateway edge.
     - Upon successful verification, Gateway injects `X-User-Name` and `X-User-Role` headers before dispatching downstream.

---

## 6. Viva Voce Cheat Sheet: Top 15 Review Questions & Model Answers

### Q1: What is the main difference between Monolithic and Microservices Architecture?
> **Answer:** In a monolith, all components (auth, billing, members, visits) run inside a single codebase, shared database, and unified runtime process. In microservices, each domain (Member, Subscription, Attendance) is independently developed, deployed, scaled, and maintains its own database (Database-per-Service pattern), communicating over lightweight REST/RPC protocols.

### Q2: Why did you use Eureka Service Discovery?
> **Answer:** In a cloud environment, microservice instances can dynamically scale up, crash, or change IP addresses and ports. Eureka acts as a centralized phonebook. Every service registers its IP and port on startup and sends heartbeats every 30 seconds. The API Gateway and other services query Eureka to find live instances dynamically without hardcoding URLs.

### Q3: What is the role of the API Gateway in your project?
> **Answer:** Spring Cloud Gateway serves as the single reverse-proxy entry point. It decouples client applications from internal microservices, handles client-side load balancing (`lb://`), routes requests via path predicates, enforces CORS headers, and terminates authentication via a Global JWT Filter.

### Q4: How do the microservices communicate with each other?
> **Answer:** We used **Spring Cloud OpenFeign**, a declarative REST client. By defining an interface annotated with `@FeignClient(name = "member-service")`, Spring dynamically handles service lookup via Eureka, client-side load balancing, and serialization/deserialization of JSON payloads.

### Q5: Explain the Database-per-Service pattern implemented in PulseFit.
> **Answer:** Each microservice (`auth-service`, `member-service`, `subscription-service`, `attendance-service`) connects to its own independent database schema (`authdb`, `memberdb`, `subscriptiondb`, `attendancedb`). No service accesses another service's tables directly; data is exchanged exclusively through clean REST APIs.

### Q6: How does the system handle high turnstile volume without delays?
> **Answer:** The `attendance-service` executes fast in-memory lookups, isolates attendance records from heavy subscription billing tables, and can be horizontally scaled behind the API Gateway LoadBalancer to handle concurrent swipes at peak hours.

### Q7: What happens when an inactive member or a member with an expired plan swipes at the turnstile?
> **Answer:** The `attendance-service` queries the `subscription-service`. If the subscription status is `EXPIRED` or the date is passed, or if the plan tier does not permit entry to that facility (e.g. Bronze plan trying to enter an Uptown facility), the turnstile engine returns `accessGranted: false` with status `DENIED` and logs the reason (`FACILITY_NOT_PERMITTED` or `NO_ACTIVE_SUBSCRIPTION`) into the audit log.

### Q8: How is password security implemented?
> **Answer:** In `auth-service`, raw passwords are never stored. We use Spring Security's `BCryptPasswordEncoder` with salted cryptographic hashing to prevent rainbow table attacks.

### Q9: Why is JWT preferred over session cookies in microservices?
> **Answer:** JWT is **stateless**. The token contains all claims and the cryptographic signature. Any microservice or gateway can verify the token without querying a central session cache (like Redis), allowing seamless horizontal scalability across multiple server instances.

### Q10: How does subscription renewal work?
> **Answer:** When `POST /subscriptions/{id}/renew` is invoked, the service looks up the plan's duration (e.g., +30 days, +90 days), extends the subscription `endDate`, increments the `renewalCount`, and updates the status to `ACTIVE`.

### Q11: What is Spring Cloud LoadBalancer?
> **Answer:** It is a client-side load balancing library replacing Netflix Ribbon. When multiple instances of a service are registered in Eureka, Spring Cloud LoadBalancer distributes incoming requests across instances using Round Robin or Random algorithms.

### Q12: How are CORS issues avoided when the frontend talks to microservices?
> **Answer:** The frontend exclusively communicates with the API Gateway on port 8080. The Gateway configures a reactive `CorsWebFilter` with allowed origins, headers, and methods, forwarding requests internally so the browser never experiences cross-origin blocking.

### Q13: What happens if Member Service goes down?
> **Answer:** The Feign Client in `attendance-service` throws a communication error. The `AttendanceService` catches the exception, logs an audit entry with `status: DENIED` and reason `MEMBER_SERVICE_UNAVAILABLE`, ensuring that turnstile gates fail-safe (closed) rather than letting unverified persons in.

### Q14: How does the attendance service support facility footfall analytics?
> **Answer:** Endpoint `GET /attendance/analytics/facility/{facilityId}` aggregates check-ins, calculates total footfall, active gym-goers currently inside (checked in without check-out), access approval rate percentage, and a breakdown of denial reasons.

### Q15: How can this platform be deployed in production?
> **Answer:** We have provided `docker-compose.yml` to package each microservice into an OCI container image and orchestrate them on a shared bridge network. In a cloud production environment, these containers can be deployed onto a Kubernetes (EKS/GKE/AKS) cluster with horizontal pod autoscalers (HPA).
