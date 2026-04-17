package com.infy.project.smart_retail.service;

import com.infy.project.smart_retail.dto.IssueDTO;
import com.infy.project.smart_retail.entity.User;
import com.infy.project.smart_retail.entity.issue.Issue;
import com.infy.project.smart_retail.enums.IssueStatuses;
import com.infy.project.smart_retail.enums.Roles;
import com.infy.project.smart_retail.enums.Statuses;
import com.infy.project.smart_retail.exception.IssueException;
import com.infy.project.smart_retail.exception.UserException;
import com.infy.project.smart_retail.repository.IssueRepository;
import com.infy.project.smart_retail.repository.UserRepository;
import com.infy.project.smart_retail.utility.Extractor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


//add pagination later
@Service
public class IssueService {
    private final IssueRepository issueRepository;
    private final ModelMapper modelMapper;
    private final Extractor extractor;
    private final UserRepository userRepository;
    public IssueService(IssueRepository issueRepository, ModelMapper modelMapper, Extractor extractor, UserRepository userRepository) {
        this.issueRepository = issueRepository;
        this.modelMapper = modelMapper;
        this.extractor = extractor;
        this.userRepository = userRepository;
    }

    List<IssueDTO> getIssues(){
        List<Issue> issues = this.issueRepository.findAll();
        return issues.stream().map(i -> this.modelMapper.map(i, IssueDTO.class)).toList();
    }

    //get issues for a person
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

    //create an issue
    void createIssue(IssueDTO dto){
        // set the date
        // set the status to open
        Integer userId = this.extractor.getUserId();
        Optional<User> optional = this.userRepository.findById(userId);
        User user = optional.orElseThrow(() -> new UserException("error.user.not_found", "USER_NOT_FOUND", HttpStatus.NOT_FOUND));
        dto.setStatus(IssueStatuses.OPEN);
        dto.setDate(LocalDate.now());

    }
}
