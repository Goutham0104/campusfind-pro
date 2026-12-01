package com.campusfind.dto;

import java.util.Map;

public class DashboardStatsDto {
    private long totalItems;
    private long totalLost;
    private long totalFound;
    private long totalRecovered;
    private long pendingClaims;
    private long totalUsers;
    private Map<String, Long> categoryDistribution;

    public DashboardStatsDto() {}

    public DashboardStatsDto(long totalItems, long totalLost, long totalFound, long totalRecovered, long pendingClaims, long totalUsers, Map<String, Long> categoryDistribution) {
        this.totalItems = totalItems;
        this.totalLost = totalLost;
        this.totalFound = totalFound;
        this.totalRecovered = totalRecovered;
        this.pendingClaims = pendingClaims;
        this.totalUsers = totalUsers;
        this.categoryDistribution = categoryDistribution;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private long totalItems;
        private long totalLost;
        private long totalFound;
        private long totalRecovered;
        private long pendingClaims;
        private long totalUsers;
        private Map<String, Long> categoryDistribution;

        public Builder totalItems(long totalItems) { this.totalItems = totalItems; return this; }
        public Builder totalLost(long totalLost) { this.totalLost = totalLost; return this; }
        public Builder totalFound(long totalFound) { this.totalFound = totalFound; return this; }
        public Builder totalRecovered(long totalRecovered) { this.totalRecovered = totalRecovered; return this; }
        public Builder pendingClaims(long pendingClaims) { this.pendingClaims = pendingClaims; return this; }
        public Builder totalUsers(long totalUsers) { this.totalUsers = totalUsers; return this; }
        public Builder categoryDistribution(Map<String, Long> categoryDistribution) { this.categoryDistribution = categoryDistribution; return this; }

        public DashboardStatsDto build() {
            return new DashboardStatsDto(totalItems, totalLost, totalFound, totalRecovered, pendingClaims, totalUsers, categoryDistribution);
        }
    }

    public long getTotalItems() { return totalItems; }
    public void setTotalItems(long totalItems) { this.totalItems = totalItems; }
    public long getTotalLost() { return totalLost; }
    public void setTotalLost(long totalLost) { this.totalLost = totalLost; }
    public long getTotalFound() { return totalFound; }
    public void setTotalFound(long totalFound) { this.totalFound = totalFound; }
    public long getTotalRecovered() { return totalRecovered; }
    public void setTotalRecovered(long totalRecovered) { this.totalRecovered = totalRecovered; }
    public long getPendingClaims() { return pendingClaims; }
    public void setPendingClaims(long pendingClaims) { this.pendingClaims = pendingClaims; }
    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
    public Map<String, Long> getCategoryDistribution() { return categoryDistribution; }
    public void setCategoryDistribution(Map<String, Long> categoryDistribution) { this.categoryDistribution = categoryDistribution; }
}
