package com.infy.project.smart_retail.service;

import com.infy.project.smart_retail.dto.IssueDTO;
import com.infy.project.smart_retail.entity.User;
import com.infy.project.smart_retail.entity.issue.Issue;
import com.infy.project.smart_retail.enums.IssueStatuses;
import com.infy.project.smart_retail.enums.Roles;
import com.infy.project.smart_retail.exception.IssueException;
import com.infy.project.smart_retail.repository.IssueRepository;
import com.infy.project.smart_retail.repository.UserRepository;
import com.infy.project.smart_retail.utility.Extractor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
    public IssueService(IssueRepository issueRepository, ModelMapper modelMapper, Extractor extractor,UserRepository userRepository) {
        this.issueRepository = issueRepository;
        this.modelMapper = modelMapper;
        this.extractor = extractor;
        this.userRepository = userRepository;
    }

    //get all issues
    public List<IssueDTO> getIssues(){
        List<Issue> issues = this.issueRepository.findAll();
        return issues.stream().map(i -> this.modelMapper.map(i, IssueDTO.class)).toList();
    }

    //create an issue
    public List<IssueDTO> getIssuesByUserIdAndRole(Roles role){
        Integer userId = this.extractor.getUserId();
        List<Issue> issues = this.issueRepository.findIssueByUser_UserIdAndRole(userId, role);
        return issues.stream().map(i -> this.modelMapper.map(i, IssueDTO.class)).toList();
    }

    // update for an issue
    public void updateIssueById(Integer issueId, IssueStatuses status){
        Optional<Issue> optional = this.issueRepository.findById(issueId);
        Issue issue = optional.orElseThrow(() -> new IssueException("error.issue.not_found", "ISSUE_NOT_FOUND", HttpStatus.NOT_FOUND));
        issue.setStatus(status);
        this.issueRepository.save(issue);
    }

    //create an issue used by store manager and warehose operator
   // @Override
    public IssueDTO createIssue(IssueDTO issueDTO,Roles role)
    {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

      String userName = auth.getName();



      //String roleStr=auth.getAuthorities().stream().findFirst().orElseThrow(()->new IssueException("role not found","role not found",HttpStatus.UNAUTHORIZED))
      //        .getAuthority().replace("ROLE_","");

      User user = userRepository.findById(Integer.parseInt(userName))
              .orElseThrow(()->new IssueException("User not found","User not found",HttpStatus.NOT_FOUND));

      //Roles currentRole = Roles.valueOf(roleStr);

      Issue issue = modelMapper.map(issueDTO,Issue.class);

System.out.println("username"+user.getUsername());
issue.setReporter(user.getUserName());
      issue.setStatus(IssueStatuses.OPEN);
      issue.setDate(LocalDate.now());
      issue.setUser(user);
      issue.setRole(role);


      Issue saved = issueRepository.save(issue);

      return modelMapper.map(saved, IssueDTO.class);

    }


}
