package com.zunair.fyp_supervisor_allocation.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "supervisor_preferences",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"group_id", "preference_rank"}
        ),
        @UniqueConstraint(
            columnNames = {"group_id", "supervisor_id"}
        )
    }
)
public class SupervisorPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "preference_id")
    private Integer preferenceId;

    @ManyToOne
    @JoinColumn(name = "group_id", nullable = false)
    private FypGroup fypGroup;

    @ManyToOne
    @JoinColumn(name = "supervisor_id", nullable = false)
    private Supervisor supervisor;

    @Column(name = "preference_rank", nullable = false)
    private Integer preferenceRank;

    public Integer getPreferenceId() {
        return preferenceId;
    }

    public void setPreferenceId(Integer preferenceId) {
        this.preferenceId = preferenceId;
    }

    public FypGroup getFypGroup() {
        return fypGroup;
    }

    public void setFypGroup(FypGroup fypGroup) {
        this.fypGroup = fypGroup;
    }

    public Supervisor getSupervisor() {
        return supervisor;
    }

    public void setSupervisor(Supervisor supervisor) {
        this.supervisor = supervisor;
    }

    public Integer getPreferenceRank() {
        return preferenceRank;
    }

    public void setPreferenceRank(Integer preferenceRank) {
        this.preferenceRank = preferenceRank;
    }
}
