package com.infy.project.smart_retail.service;

import com.infy.project.smart_retail.entity.issue.Issue;
import com.infy.project.smart_retail.enums.IssueStatuses;
import com.infy.project.smart_retail.enums.Roles;
import com.infy.project.smart_retail.exception.IssueException;
import com.infy.project.smart_retail.repository.IssueRepository;
import com.infy.project.smart_retail.utility.Extractor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


//add pagination later
@Service
public class IssueService {
    private final IssueRepository issueRepository;
    private final ModelMapper modelMapper;
    private final Extractor extractor;
    public IssueService(IssueRepository issueRepository, ModelMapper modelMapper, Extractor extractor) {
        this.issueRepository = issueRepository;
        this.modelMapper = modelMapper;
        this.extractor = extractor;
    }

    List<IssueDTO> getIssues(){
        List<Issue> issues = this.issueRepository.findAll();
        return issues.stream().map(i -> this.modelMapper.map(i, IssueDTO.class)).toList();
    }

    //create an issue
    List<IssueDTO> getIssuesByUserIdAndRole(Roles role){
        Integer userId = this.extractor.getUserId();
        List<Issue> issues = this.issueRepository.findIssueByUser_UserIdAndRole(userId, role);
        return issues.stream().map(i -> this.modelMapper.map(i, IssueDTO.class)).toList();
    }

    // update for an issue
    void updateIssueById(Integer issueId, IssueStatuses status){
        Optional<Issue> optional = this.issueRepository.findById(issueId);
        Issue issue = optional.orElseThrow(() -> new IssueException("error.issue.not_found", "ISSUE_NOT_FOUND", HttpStatus.NOT_FOUND));
        issue.setStatus(status);
    }
}
