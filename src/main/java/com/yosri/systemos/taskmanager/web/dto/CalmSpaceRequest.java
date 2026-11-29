package com.systemos.web.dto;

import com.systemos.domain.CalmMood;

public record CalmSpaceRequest(CalmMood mood, String morningAnchor, String eveningRelease,
                               String triggerMoment, String physicalSensation, String reframedThought,
                               String copingTools, String affirmation, Boolean kindToSelf, Boolean reachedOut) {}
