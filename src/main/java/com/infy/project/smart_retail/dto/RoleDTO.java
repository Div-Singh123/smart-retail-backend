package com.infy.project.smart_retail.dto;

import com.infy.project.smart_retail.enums.Roles;
import com.infy.project.smart_retail.enums.Statuses;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleDTO {
    @NotNull(message = "User ID is required")
    private Integer userId;

    @NotNull(message = "Role is required")
    private Roles role;

    private Statuses status;
}

