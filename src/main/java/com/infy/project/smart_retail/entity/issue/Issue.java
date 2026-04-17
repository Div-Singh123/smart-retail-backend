package com.infy.project.smart_retail.entity.issue;

import com.infy.project.smart_retail.entity.Role;
import com.infy.project.smart_retail.entity.User;
import com.infy.project.smart_retail.enums.IssueStatuses;
import com.infy.project.smart_retail.enums.Roles;
import com.infy.project.smart_retail.enums.Severities;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.util.List;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name ="issue")
public class Issue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="issue_id")
    private Integer issueId;
    private String description;

    private String reporter;

    @Enumerated(EnumType.STRING)
    private Severities severity;

    @Enumerated(EnumType.STRING)
    private IssueStatuses status;
    //private IssueCategories issueCategory;

    private LocalDate date;

    @Enumerated(EnumType.STRING)
    private Roles role;

    @ManyToOne
    @JoinColumn(name="user_id")
    private User user;


}
