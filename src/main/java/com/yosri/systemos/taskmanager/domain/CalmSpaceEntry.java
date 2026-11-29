package com.systemos.domain;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "calm_space_entry", indexes = @Index(name = "idx_calm_space_entry_rev", columnList = "rev"))
public class CalmSpaceEntry extends SyncedEntity {
    @Id
    @Column(name = "day", nullable = false)
    private LocalDate day;

    @Enumerated(EnumType.STRING)
    private CalmMood mood;

    @Column(name = "morning_anchor") private String morningAnchor;
    @Column(name = "evening_release") private String eveningRelease;
    @Column(name = "trigger_moment", columnDefinition = "text") private String triggerMoment;
    @Column(name = "physical_sensation", columnDefinition = "text") private String physicalSensation;
    @Column(name = "reframed_thought", columnDefinition = "text") private String reframedThought;
    @Column(name = "coping_tools", columnDefinition = "text") private String copingTools;
    @Column(name = "affirmation", columnDefinition = "text") private String affirmation;
    @Column(name = "kind_to_self") private Boolean kindToSelf;
    @Column(name = "reached_out") private Boolean reachedOut;

    protected CalmSpaceEntry() {}

    public CalmSpaceEntry(LocalDate day) { this.day = day; }

    public LocalDate getDay() { return day; }
    public CalmMood getMood() { return mood; }
    public String getMorningAnchor() { return morningAnchor; }
    public String getEveningRelease() { return eveningRelease; }
    public String getTriggerMoment() { return triggerMoment; }
    public String getPhysicalSensation() { return physicalSensation; }
    public String getReframedThought() { return reframedThought; }
    public String getCopingTools() { return copingTools; }
    public String getAffirmation() { return affirmation; }
    public Boolean getKindToSelf() { return kindToSelf; }
    public Boolean getReachedOut() { return reachedOut; }

    public void update(CalmMood mood, String morningAnchor, String eveningRelease, String triggerMoment,
                       String physicalSensation, String reframedThought, String copingTools,
                       String affirmation, Boolean kindToSelf, Boolean reachedOut) {
        this.mood = mood;
        this.morningAnchor = morningAnchor;
        this.eveningRelease = eveningRelease;
        this.triggerMoment = triggerMoment;
        this.physicalSensation = physicalSensation;
        this.reframedThought = reframedThought;
        this.copingTools = copingTools;
        this.affirmation = affirmation;
        this.kindToSelf = kindToSelf;
        this.reachedOut = reachedOut;
    }
}
