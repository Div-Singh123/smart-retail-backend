package com.infy.project.smart_retail.dto;

import com.infy.project.smart_retail.enums.IssueStatuses;
import com.infy.project.smart_retail.enums.Roles;
import com.infy.project.smart_retail.enums.Severities;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@ToString
public class IssueDTO {

    private Integer issueId;

    @NotBlank(message = "")
    private String description;

    @NotBlank(message = "")
    private String reporter;

    @NotNull(message = "")
    private Severities severity;

    @NotNull(message = "")
    private IssueStatuses status;


    private LocalDate date;

    @NotNull(message = "")
    private Roles role;
}
