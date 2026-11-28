package com.pulsefit.cli;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Scanner;

/**
 * Interactive Console Client for PulseFit Microservices Platform.
 * Allows professors / reviewers to enter manual inputs and inspect live output responses
 * passing through the API Gateway (port 8080) to downstream microservices.
 */
public class PulseFitInteractiveCLI {

    private static final String GATEWAY_URL = "http://localhost:8080";
    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private static final Scanner scanner = new Scanner(System.in);
    private static String jwtToken = "";
    private static String currentRole = "";
    private static String loggedInUser = "";

    public static void main(String[] args) {
        printBanner();

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("👉 Select Option (0-16): ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleLogin();
                    break;
                case "2":
                    handleRegister();
                    break;
                case "3":
                    handleCreateMember();
                    break;
                case "4":
                    handleListMembers();
                    break;
                case "5":
                    handleUpdateMember();
                    break;
                case "6":
                    handleDeleteMember();
                    break;
                case "7":
                    handleCreatePlan();
                    break;
                case "8":
                    handleListPlans();
                    break;
                case "9":
                    handleUpdatePlan();
                    break;
                case "10":
                    handleDeletePlan();
                    break;
                case "11":
                    handleAssignPlan();
                    break;
                case "12":
                    handleRenewSubscription();
                    break;
                case "13":
                    handleTurnstileCheckIn();
                    break;
                case "14":
                    handleTurnstileCheckOut();
                    break;
                case "15":
                    handleFacilityAnalytics();
                    break;
                case "16":
                    handleViewAttendanceLogs();
                    break;
                case "0":
                    running = false;
                    System.out.println("\n👋 Exiting PulseFit Interactive Console. Good luck with your review!");
                    break;
                default:
                    System.out.println("❌ Invalid choice. Please enter a number between 0 and 16.");
            }

            if (running) {
                System.out.println("\nPress [ENTER] to return to the main menu...");
                scanner.nextLine();
            }
        }
    }

    private static void printBanner() {
        System.out.println("================================================================================");
        System.out.println("     PULSEFIT MULTI-FACILITY HEALTH CLUBS - INTERACTIVE CLIENT                 ");
        System.out.println("          Enterprise Membership & Attendance Management Platform                ");
        System.out.println("   All requests route via API Gateway (http://localhost:8080) with dynamic load-balancing");
        System.out.println("================================================================================");
    }

    private static void printMenu() {
        System.out.println("\n----------------------------- MAIN ACTION MENU ---------------------------------");
        System.out.println("🔐 AUTHENTICATION SERVICE (:8081):");
        System.out.println("  [1] Manual User Login (Get JWT Token)");
        System.out.println("  [2] Register New User Account");
        System.out.println("\n👤 MEMBER SERVICE (:8082 - 100% CRUD):");
        System.out.println("  [3] Create Member Profile [C] (POST /members)");
        System.out.println("  [4] List All Registered Members [R] (GET /members)");
        System.out.println("  [5] Update Member Profile [U] (PUT /members/{id})");
        System.out.println("  [6] Delete Member Record [D] (DELETE /members/{id})");
        System.out.println("\n💳 SUBSCRIPTION SERVICE (:8083 - 100% CRUD):");
        System.out.println("  [7] Create Membership Plan [C] (POST /subscriptions/plans)");
        System.out.println("  [8] View All Membership Plans [R] (GET /subscriptions/plans)");
        System.out.println("  [9] Update Membership Plan [U] (PUT /subscriptions/plans/{id})");
        System.out.println(" [10] Delete Membership Plan [D] (DELETE /subscriptions/plans/{id})");
        System.out.println(" [11] Assign Membership Plan to Member (POST /subscriptions/assign)");
        System.out.println(" [12] Renew Member Subscription (POST /subscriptions/{id}/renew)");
        System.out.println("\n🚪 ATTENDANCE & TURNSTILE GATE SERVICE (:8084):");
        System.out.println(" [13] Simulate Turnstile Badge Swipe (Check-In - Inter-Service Feign RPC)");
        System.out.println(" [14] Member Check-Out (POST /attendance/check-out)");
        System.out.println(" [15] View Facility Footfall & Access Analytics (GET /attendance/analytics/facility/{id})");
        System.out.println(" [16] View Recent Attendance Audit Records (GET /attendance/all)");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("  [0] Exit");
        System.out.println("--------------------------------------------------------------------------------");
        if (jwtToken.isEmpty()) {
            System.out.println("🔒 Security Status: [NOT AUTHENTICATED] (Tip: Run option 1 first)");
        } else {
            System.out.println("🔓 Security Status: [AUTHENTICATED] User: " + loggedInUser + " | Role: " + currentRole);
        }
        System.out.println("--------------------------------------------------------------------------------");
    }

    // =========================================================================
    // 1. MANUAL USER LOGIN
    // =========================================================================
    private static void handleLogin() {
        System.out.println("\n>>> [1] USER LOGIN (AUTH SERVICE)");
        System.out.print("Enter Username (e.g. admin or staff_downtown): ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter Password (e.g. admin123 or staff123): ");
        String password = scanner.nextLine().trim();

        String payload = String.format("{\"username\":\"%s\",\"password\":\"%s\"}", username, password);
        executePost("/auth/login", payload, false);
    }

    // =========================================================================
    // 2. REGISTER NEW USER
    // =========================================================================
    private static void handleRegister() {
        System.out.println("\n>>> [2] REGISTER NEW USER (AUTH SERVICE)");
        System.out.print("Enter Desired Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter Email Address: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine().trim();
        System.out.print("Enter Role (ROLE_ADMIN / ROLE_STAFF / ROLE_MEMBER) [Default: ROLE_MEMBER]: ");
        String role = scanner.nextLine().trim();
        if (role.isEmpty()) role = "ROLE_MEMBER";
        System.out.print("Enter Facility ID (e.g. FAC-DOWNTOWN or FAC-UPTOWN) [Optional]: ");
        String facility = scanner.nextLine().trim();

        String payload = String.format("{\"username\":\"%s\",\"email\":\"%s\",\"password\":\"%s\",\"role\":\"%s\",\"facilityId\":\"%s\"}",
                username, email, password, role, facility);
        executePost("/auth/register", payload, false);
    }

    // =========================================================================
    // 3. CREATE MEMBER PROFILE
    // =========================================================================
    private static void handleCreateMember() {
        System.out.println("\n>>> [3] CREATE MEMBER PROFILE (MEMBER SERVICE)");
        System.out.print("Enter Member Code (e.g. PF-2001 or leave blank for auto): ");
        String code = scanner.nextLine().trim();
        System.out.print("Enter Full Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Enter Home Facility ID (e.g. FAC-DOWNTOWN, FAC-UPTOWN, FAC-SUBURB): ");
        String facility = scanner.nextLine().trim();
        System.out.print("Medical Fitness Clearance Granted? (yes/no) [Default: yes]: ");
        String clearanceInput = scanner.nextLine().trim();
        boolean clearance = !clearanceInput.equalsIgnoreCase("no");
        System.out.print("Member Status (ACTIVE / INACTIVE / SUSPENDED) [Default: ACTIVE]: ");
        String status = scanner.nextLine().trim();
        if (status.isEmpty()) status = "ACTIVE";

        String payload = String.format("{\"memberCode\":\"%s\",\"fullName\":\"%s\",\"email\":\"%s\",\"phone\":\"%s\",\"homeFacilityId\":\"%s\",\"medicalClearance\":%b,\"status\":\"%s\"}",
                code, name, email, phone, facility, clearance, status);
        executePost("/members", payload, true);
    }

    // =========================================================================
    // 4. LIST ALL MEMBERS
    // =========================================================================
    private static void handleListMembers() {
        System.out.println("\n>>> [4] QUERY ALL REGISTERED MEMBERS (MEMBER SERVICE)");
        executeGet("/members", true);
    }

    // =========================================================================
    // 5. CREATE MEMBERSHIP PLAN
    // =========================================================================
    private static void handleCreatePlan() {
        System.out.println("\n>>> [5] CREATE NEW MEMBERSHIP PLAN (SUBSCRIPTION SERVICE)");
        System.out.print("Enter Plan Code (e.g. PLAN-PLATINUM, PLAN-WEEKEND): ");
        String code = scanner.nextLine().trim();
        System.out.print("Enter Plan Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Description: ");
        String desc = scanner.nextLine().trim();
        System.out.print("Enter Price in USD (e.g. 119.99): ");
        String price = scanner.nextLine().trim();
        System.out.print("Enter Duration in Days (e.g. 30, 90, 365): ");
        String days = scanner.nextLine().trim();
        System.out.print("Enter Tier (SINGLE_CENTER / MULTI_CENTER_REGIONAL / ALL_ACCESS_NATIONAL): ");
        String tier = scanner.nextLine().trim();
        System.out.print("Enter Allowed Facilities (comma-separated, e.g. 'FAC-DOWNTOWN,FAC-UPTOWN' or '*' for All): ");
        String facilities = scanner.nextLine().trim();

        String payload = String.format("{\"planCode\":\"%s\",\"name\":\"%s\",\"description\":\"%s\",\"price\":%s,\"durationDays\":%s,\"tier\":\"%s\",\"allowedFacilityIds\":\"%s\"}",
                code, name, desc, price, days, tier, facilities);
        executePost("/subscriptions/plans", payload, true);
    }

    // =========================================================================
    // 6. LIST ALL PLANS
    // =========================================================================
    private static void handleListPlans() {
        System.out.println("\n>>> [6] QUERY ALL MEMBERSHIP PLANS (SUBSCRIPTION SERVICE)");
        executeGet("/subscriptions/plans", true);
    }

    // =========================================================================
    // 7. ASSIGN PLAN TO MEMBER
    // =========================================================================
    private static void handleAssignPlan() {
        System.out.println("\n>>> [7] ASSIGN MEMBERSHIP PLAN (SUBSCRIPTION SERVICE)");
        System.out.println("Note: This triggers Feign Client call to Member Service to verify member validity!");
        System.out.print("Enter Member Database ID (e.g. 1, 2, 3): ");
        String memberId = scanner.nextLine().trim();
        System.out.print("Enter Plan Database ID (e.g. 1 for Bronze, 2 for Silver, 3 for Gold): ");
        String planId = scanner.nextLine().trim();
        System.out.print("Enable Auto-Renew? (yes/no) [Default: yes]: ");
        String autoInput = scanner.nextLine().trim();
        boolean autoRenew = !autoInput.equalsIgnoreCase("no");

        String payload = String.format("{\"memberId\":%s,\"planId\":%s,\"autoRenew\":%b}", memberId, planId, autoRenew);
        executePost("/subscriptions/assign", payload, true);
    }

    // =========================================================================
    // 8. RENEW SUBSCRIPTION
    // =========================================================================
    private static void handleRenewSubscription() {
        System.out.println("\n>>> [8] RENEW MEMBERSHIP SUBSCRIPTION (SUBSCRIPTION SERVICE)");
        System.out.print("Enter Subscription ID to renew (e.g. 1 or 2): ");
        String subId = scanner.nextLine().trim();

        executePost("/subscriptions/" + subId + "/renew", "{}", true);
    }

    // =========================================================================
    // 9. TURNSTILE SWIPE (CHECK-IN)
    // =========================================================================
    private static void handleTurnstileCheckIn() {
        System.out.println("\n>>> [9] SIMULATE PHYSICAL TURNSTILE SWIPE (ATTENDANCE SERVICE)");
        System.out.println("⚡ This executes full inter-service Feign chain: Attendance -> Member -> Subscription!");
        System.out.print("Enter Member Badge Code (e.g. PF-1001, PF-1002, PF-1003): ");
        String code = scanner.nextLine().trim();
        System.out.print("Enter Gym Facility ID (FAC-DOWNTOWN / FAC-UPTOWN / FAC-SUBURB): ");
        String facility = scanner.nextLine().trim();
        System.out.print("Enter Turnstile Gate ID (e.g. TURNSTILE-01, TURNSTILE-02) [Default: TURNSTILE-01]: ");
        String turnstile = scanner.nextLine().trim();
        if (turnstile.isEmpty()) turnstile = "TURNSTILE-01";

        String payload = String.format("{\"memberCode\":\"%s\",\"facilityId\":\"%s\",\"turnstileId\":\"%s\"}",
                code, facility, turnstile);
        executePost("/attendance/check-in", payload, true);
    }

    // =========================================================================
    // 10. TURNSTILE CHECK-OUT
    // =========================================================================
    private static void handleTurnstileCheckOut() {
        System.out.println("\n>>> [10] RECORD MEMBER CHECK-OUT (ATTENDANCE SERVICE)");
        System.out.print("Enter Member Badge Code (e.g. PF-1001): ");
        String code = scanner.nextLine().trim();
        System.out.print("Enter Gym Facility ID (e.g. FAC-DOWNTOWN or FAC-UPTOWN): ");
        String facility = scanner.nextLine().trim();

        String payload = String.format("{\"memberCode\":\"%s\",\"facilityId\":\"%s\"}", code, facility);
        executePost("/attendance/check-out", payload, true);
    }

    // =========================================================================
    // 11. FACILITY ANALYTICS
    // =========================================================================
    private static void handleFacilityAnalytics() {
        System.out.println("\n>>> [11] QUERY FACILITY FOOTFALL ANALYTICS (ATTENDANCE SERVICE)");
        System.out.print("Enter Gym Facility ID (FAC-DOWNTOWN / FAC-UPTOWN / FAC-SUBURB): ");
        String facility = scanner.nextLine().trim();

        executeGet("/attendance/analytics/facility/" + facility, true);
    }

    // =========================================================================
    // 12. VIEW ATTENDANCE AUDIT LOGS
    // =========================================================================
    private static void handleViewAttendanceLogs() {
        System.out.println("\n>>> [12] VIEW RECENT ATTENDANCE AUDIT LOGS (ATTENDANCE SERVICE)");
        executeGet("/attendance/all", true);
    }

    // =========================================================================
    // HTTP CLIENT HELPERS WITH LIVE INPUT & OUTPUT LOGGING
    // =========================================================================

    // =========================================================================
    // 5. UPDATE MEMBER PROFILE (PUT /members/{id})
    // =========================================================================
    private static void handleUpdateMember() {
        System.out.println("\n>>> [5] UPDATE MEMBER PROFILE (MEMBER SERVICE - PUT /members/{id})");
        System.out.print("Enter Member Database ID to Update (e.g. 1, 2, 3): ");
        String id = scanner.nextLine().trim();
        if (id.isEmpty()) return;

        System.out.print("Enter Updated Full Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Updated Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter Updated Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Enter Home Facility ID (e.g. FAC-UPTOWN): ");
        String facility = scanner.nextLine().trim();
        System.out.print("Enter Status (ACTIVE / INACTIVE / SUSPENDED): ");
        String status = scanner.nextLine().trim();
        if (status.isEmpty()) status = "ACTIVE";
        System.out.print("Medical Clearance Granted? (yes/no): ");
        boolean clearance = scanner.nextLine().trim().equalsIgnoreCase("yes");

        String payload = String.format("{\"fullName\":\"%s\",\"email\":\"%s\",\"phone\":\"%s\",\"homeFacilityId\":\"%s\",\"status\":\"%s\",\"medicalClearance\":%b}",
                name, email, phone, facility, status, clearance);

        executePut("/members/" + id, payload, true);
    }

    // =========================================================================
    // 6. DELETE MEMBER PROFILE (DELETE /members/{id})
    // =========================================================================
    private static void handleDeleteMember() {
        System.out.println("\n>>> [6] DELETE MEMBER (MEMBER SERVICE - DELETE /members/{id})");
        System.out.print("Enter Member Database ID to Delete: ");
        String id = scanner.nextLine().trim();
        if (id.isEmpty()) return;

        System.out.print("Are you sure you want to delete member #" + id + "? (yes/no): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("yes")) {
            executeDelete("/members/" + id, true);
        } else {
            System.out.println("Deletion canceled.");
        }
    }

    // =========================================================================
    // 9. UPDATE MEMBERSHIP PLAN (PUT /subscriptions/plans/{id})
    // =========================================================================
    private static void handleUpdatePlan() {
        System.out.println("\n>>> [9] UPDATE MEMBERSHIP PLAN (SUBSCRIPTION SERVICE - PUT /subscriptions/plans/{id})");
        System.out.print("Enter Plan Database ID to Update (e.g. 1, 2, 3): ");
        String id = scanner.nextLine().trim();
        if (id.isEmpty()) return;

        System.out.print("Enter Updated Plan Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Updated Price (e.g. 49.99): ");
        String price = scanner.nextLine().trim();
        System.out.print("Enter Updated Duration Days (e.g. 60): ");
        String days = scanner.nextLine().trim();
        System.out.print("Enter Tier (SINGLE_CENTER / MULTI_CENTER_REGIONAL / ALL_ACCESS_NATIONAL): ");
        String tier = scanner.nextLine().trim();
        System.out.print("Enter Allowed Facilities (e.g. FAC-DOWNTOWN or *): ");
        String facilities = scanner.nextLine().trim();

        String payload = String.format("{\"name\":\"%s\",\"price\":%s,\"durationDays\":%s,\"tier\":\"%s\",\"allowedFacilityIds\":\"%s\"}",
                name, price.isEmpty() ? "39.99" : price, days.isEmpty() ? "30" : days, tier.isEmpty() ? "SINGLE_CENTER" : tier, facilities.isEmpty() ? "*" : facilities);

        executePut("/subscriptions/plans/" + id, payload, true);
    }

    // =========================================================================
    // 10. DELETE MEMBERSHIP PLAN (DELETE /subscriptions/plans/{id})
    // =========================================================================
    private static void handleDeletePlan() {
        System.out.println("\n>>> [10] DELETE MEMBERSHIP PLAN (SUBSCRIPTION SERVICE - DELETE /subscriptions/plans/{id})");
        System.out.print("Enter Plan Database ID to Delete: ");
        String id = scanner.nextLine().trim();
        if (id.isEmpty()) return;

        System.out.print("Are you sure you want to delete plan #" + id + "? (yes/no): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("yes")) {
            executeDelete("/subscriptions/plans/" + id, true);
        } else {
            System.out.println("Deletion canceled.");
        }
    }

    private static void executePut(String path, String jsonPayload, boolean authRequired) {
        String url = GATEWAY_URL + path;
        System.out.println("\n=========================== REQUEST DISPATCH ===========================");
        System.out.println("PUT " + url);
        System.out.println("Payload: " + jsonPayload);
        System.out.println("Headers: Content-Type: application/json | " + (authRequired && !jwtToken.isEmpty() ? "Authorization: Bearer <JWT>" : "None"));
        System.out.println("========================================================================");

        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(jsonPayload));

            if (authRequired && !jwtToken.isEmpty()) {
                builder.header("Authorization", "Bearer " + jwtToken);
            }

            long startTime = System.currentTimeMillis();
            HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            long duration = System.currentTimeMillis() - startTime;

            System.out.println("\n========================== RESPONSE RECEIVED ===========================");
            System.out.println("HTTP Status Code: " + response.statusCode() + " | Round-trip Time: " + duration + " ms");
            System.out.println("Response Body:\n" + prettyPrintJson(response.body()));
            System.out.println("========================================================================");

        } catch (IOException | InterruptedException e) {
            System.err.println("❌ Connection Error: Unable to reach API Gateway at " + GATEWAY_URL + ". Is it running?");
            System.err.println("Details: " + e.getMessage());
        }
    }

    private static void executeDelete(String path, boolean authRequired) {
        String url = GATEWAY_URL + path;
        System.out.println("\n=========================== REQUEST DISPATCH ===========================");
        System.out.println("DELETE " + url);
        System.out.println("Headers: " + (authRequired && !jwtToken.isEmpty() ? "Authorization: Bearer <JWT>" : "None"));
        System.out.println("========================================================================");

        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .DELETE();

            if (authRequired && !jwtToken.isEmpty()) {
                builder.header("Authorization", "Bearer " + jwtToken);
            }

            long startTime = System.currentTimeMillis();
            HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            long duration = System.currentTimeMillis() - startTime;

            System.out.println("\n========================== RESPONSE RECEIVED ===========================");
            System.out.println("HTTP Status Code: " + response.statusCode() + " | Round-trip Time: " + duration + " ms");
            System.out.println("Response Body:\n" + prettyPrintJson(response.body()));
            System.out.println("========================================================================");

        } catch (IOException | InterruptedException e) {
            System.err.println("❌ Connection Error: Unable to reach API Gateway at " + GATEWAY_URL + ". Is it running?");
            System.err.println("Details: " + e.getMessage());
        }
    }
    private static void executePost(String path, String jsonPayload, boolean authRequired) {
        String url = GATEWAY_URL + path;
        System.out.println("\n=========================== REQUEST DISPATCH ===========================");
        System.out.println("POST " + url);
        System.out.println("Headers: Content-Type: application/json" + (authRequired && !jwtToken.isEmpty() ? ", Authorization: Bearer <JWT>" : ""));
        System.out.println("Body Payload Sent:\n" + prettyPrintJson(jsonPayload));
        System.out.println("========================================================================");

        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload));

            if (authRequired && !jwtToken.isEmpty()) {
                builder.header("Authorization", "Bearer " + jwtToken);
            }

            long startTime = System.currentTimeMillis();
            HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            long duration = System.currentTimeMillis() - startTime;

            System.out.println("\n========================== RESPONSE RECEIVED ===========================");
            System.out.println("HTTP Status Code: " + response.statusCode() + " | Round-trip Time: " + duration + " ms");
            System.out.println("Response Body:\n" + prettyPrintJson(response.body()));
            System.out.println("========================================================================");

            // Extract JWT if this was login/register
            if (path.contains("/auth/") && response.statusCode() >= 200 && response.statusCode() < 300) {
                extractTokenFromResponse(response.body());
            }

            // Visual feedback for turnstile decisions
            if (path.contains("/attendance/check-in")) {
                if (response.body().contains("\"accessGranted\":true")) {
                    System.out.println("\n🟢 [DECISION: ACCESS GRANTED] Turnstile Gate Unlocked!");
                } else {
                    System.out.println("\n🔴 [DECISION: ACCESS DENIED] Gate Locked. Access Rejected by Policy!");
                }
            }

        } catch (IOException | InterruptedException e) {
            System.err.println("❌ Connection Error: Unable to reach API Gateway at " + GATEWAY_URL + ". Is it running?");
            System.err.println("Details: " + e.getMessage());
        }
    }

    private static void executeGet(String path, boolean authRequired) {
        String url = GATEWAY_URL + path;
        System.out.println("\n=========================== REQUEST DISPATCH ===========================");
        System.out.println("GET " + url);
        System.out.println("Headers: " + (authRequired && !jwtToken.isEmpty() ? "Authorization: Bearer <JWT>" : "None"));
        System.out.println("========================================================================");

        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET();

            if (authRequired && !jwtToken.isEmpty()) {
                builder.header("Authorization", "Bearer " + jwtToken);
            }

            long startTime = System.currentTimeMillis();
            HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            long duration = System.currentTimeMillis() - startTime;

            System.out.println("\n========================== RESPONSE RECEIVED ===========================");
            System.out.println("HTTP Status Code: " + response.statusCode() + " | Round-trip Time: " + duration + " ms");
            System.out.println("Response Body:\n" + prettyPrintJson(response.body()));
            System.out.println("========================================================================");

        } catch (IOException | InterruptedException e) {
            System.err.println("❌ Connection Error: Unable to reach API Gateway at " + GATEWAY_URL + ". Is it running?");
            System.err.println("Details: " + e.getMessage());
        }
    }

    private static void extractTokenFromResponse(String body) {
        int tokenIdx = body.indexOf("\"token\":");
        if (tokenIdx != -1) {
            int start = body.indexOf("\"", tokenIdx + 8) + 1;
            int end = body.indexOf("\"", start);
            if (start > 0 && end > start) {
                jwtToken = body.substring(start, end);
            }
        }

        int userIdx = body.indexOf("\"username\":");
        if (userIdx != -1) {
            int start = body.indexOf("\"", userIdx + 11) + 1;
            int end = body.indexOf("\"", start);
            if (start > 0 && end > start) {
                loggedInUser = body.substring(start, end);
            }
        }

        int roleIdx = body.indexOf("\"role\":");
        if (roleIdx != -1) {
            int start = body.indexOf("\"", roleIdx + 7) + 1;
            int end = body.indexOf("\"", start);
            if (start > 0 && end > start) {
                currentRole = body.substring(start, end);
            }
        }

        if (!jwtToken.isEmpty()) {
            System.out.println("\n🎉 Token acquired successfully! Stored in CLI session for subsequent calls.");
        }
    }

    private static String prettyPrintJson(String json) {
        if (json == null || json.isBlank()) return json;
        StringBuilder sb = new StringBuilder();
        int indent = 0;
        boolean inQuotes = false;
        for (char c : json.toCharArray()) {
            if (c == '\"') {
                inQuotes = !inQuotes;
                sb.append(c);
            } else if (!inQuotes) {
                switch (c) {
                    case '{':
                    case '[':
                        sb.append(c).append("\n").append("  ".repeat(++indent));
                        break;
                    case '}':
                    case ']':
                        sb.append("\n").append("  ".repeat(--indent)).append(c);
                        break;
                    case ',':
                        sb.append(c).append("\n").append("  ".repeat(indent));
                        break;
                    case ':':
                        sb.append(": ");
                        break;
                    default:
                        sb.append(c);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
