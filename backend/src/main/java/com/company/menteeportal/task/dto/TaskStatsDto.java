package com.company.menteeportal.task.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskStatsDto {
    private long total;
    private long completed;
    private long inProgress;
    private long pending;
    private long blocked;
    private double completionRate;
}
