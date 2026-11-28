package com.pulsefit.subscription.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "membership_plans")
public class MembershipPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String planCode; // e.g., PLAN-BRONZE, PLAN-SILVER, PLAN-GOLD

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false)
    private int durationDays; // e.g. 30, 90, 365

    @Column(nullable = false)
    private String tier; // SINGLE_CENTER, MULTI_CENTER_REGIONAL, ALL_ACCESS_NATIONAL

    @Column(nullable = false)
    private String allowedFacilityIds; // Comma separated, or "*" for all facilities

    public MembershipPlan() {}

    public MembershipPlan(String planCode, String name, String description, Double price, int durationDays, String tier, String allowedFacilityIds) {
        this.planCode = planCode;
        this.name = name;
        this.description = description;
        this.price = price;
        this.durationDays = durationDays;
        this.tier = tier;
        this.allowedFacilityIds = allowedFacilityIds;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPlanCode() { return planCode; }
    public void setPlanCode(String planCode) { this.planCode = planCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int durationDays) { this.durationDays = durationDays; }

    public String getTier() { return tier; }
    public void setTier(String tier) { this.tier = tier; }

    public String getAllowedFacilityIds() { return allowedFacilityIds; }
    public void setAllowedFacilityIds(String allowedFacilityIds) { this.allowedFacilityIds = allowedFacilityIds; }
}
