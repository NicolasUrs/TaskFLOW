package com.taskflow.model;

import java.time.LocalDateTime;

public class Appointment {
    private String id;
    private User user;
    private String service;
    private LocalDateTime dateTime;
    private String createdBy;

    private ServiceType serviceType;

    public Appointment() {}

    public Appointment(String id, User user, ServiceType serviceType, LocalDateTime dateTime) {
        this.id = id;
        this.user = user;
        this.serviceType = serviceType;
        this.dateTime = dateTime;

        if (serviceType != null)
            this.service = serviceType.getName();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getService() { return service; }

    public void setService(String service) {
        this.service = service;

        if (service != null)
            this.serviceType = new ServiceType(0, service, 0);
    }

    public ServiceType getServiceType() { return serviceType; }

    public void setServiceType(ServiceType serviceType) {
        this.serviceType = serviceType;
        if (serviceType != null)
            this.service = serviceType.getName();
    }

    @Override
    public String toString() {
        return "Appointment{id='" + id + '\'' +
                ", user=" + user +
                ", service='" + service + '\'' +
                ", serviceType=" + serviceType +
                ", dateTime=" + dateTime + "}";
    }
}