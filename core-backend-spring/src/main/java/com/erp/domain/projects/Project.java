package com.erp.domain.projects;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(name = "client_name", nullable = false)
    private String clientName;

    @Column(name = "contract_value_lyd", nullable = false, precision = 19, scale = 3)
    private BigDecimal contractValueLyd;

    @Column(nullable = false, length = 50)
    private String status;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected Project() {
    }

    public Project(String code, String name, String clientName, BigDecimal contractValueLyd, String status) {
        this.code = code;
        this.name = name;
        this.clientName = clientName;
        this.contractValueLyd = contractValueLyd;
        this.status = status != null ? status : "ACTIVE";
        this.createdAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getClientName() { return clientName; }
    public BigDecimal getContractValueLyd() { return contractValueLyd; }
    public String getStatus() { return status; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
