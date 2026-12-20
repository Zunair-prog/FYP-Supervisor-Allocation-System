package com.zunair.fyp_supervisor_allocation.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "fyp_groups")
public class FypGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "group_id")
    private Integer groupId;

    @Column(name = "group_name", nullable = false, length = 100)
    private String groupName;

    @ManyToOne
    @JoinColumn(name = "leader_id", nullable = false)
    private User leader;

    @Column(name = "project_title", length = 200)
    private String projectTitle;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(length = 20)
    private String status = "PENDING";

    // Assigned supervisor
    @ManyToOne
    @JoinColumn(name = "assigned_supervisor_id")
    private Supervisor assignedSupervisor;

    // Current supervisor preference rank
    @Column(name = "current_preference_rank")
    private Integer currentPreferenceRank = 1;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public User getLeader() {
        return leader;
    }

    public void setLeader(User leader) {
        this.leader = leader;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Supervisor getAssignedSupervisor() {
        return assignedSupervisor;
    }

    public void setAssignedSupervisor(Supervisor assignedSupervisor) {
        this.assignedSupervisor = assignedSupervisor;
    }

    public Integer getCurrentPreferenceRank() {
        return currentPreferenceRank;
    }

    public void setCurrentPreferenceRank(Integer currentPreferenceRank) {
        this.currentPreferenceRank = currentPreferenceRank;
    }
}