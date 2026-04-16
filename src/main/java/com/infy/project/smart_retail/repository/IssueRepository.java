package com.infy.project.smart_retail.repository;


import com.infy.project.smart_retail.entity.issue.Issue;
import com.infy.project.smart_retail.enums.Roles;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IssueRepository extends JpaRepository<Issue, Integer> {

List<Issue> findIssueByUser_UserIdAndRole(Integer userId, Roles role);

}
