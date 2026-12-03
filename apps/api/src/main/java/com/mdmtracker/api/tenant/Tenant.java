package com.mdmtracker.api.tenant;

import com.mdmtracker.api.common.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "tenant")
public class Tenant extends BaseEntity {

    private String name;
    private String region;
    private Integer quota;

    protected Tenant() {
    }

    public Tenant(String name) {
        this.name = name;
    }

    public void updateSettings(String name, String region, Integer quota) {
        this.name = name;
        this.region = region;
        this.quota = quota;
    }

    public String getName() { return name; }
    public String getRegion() { return region; }
    public Integer getQuota() { return quota; }
}
