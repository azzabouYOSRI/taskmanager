package com.systemos.web.dto;

import java.util.List;

public record QuestPathResponse(String id, String title, String description, boolean active, long rev,
                                List<QuestPathStepResponse> steps) {}
