package com.infy.project.smart_retail.controller;

import com.infy.project.smart_retail.dto.APIResponse;
import com.infy.project.smart_retail.dto.IssueDTO;
import com.infy.project.smart_retail.dto.storedto.ShelfDTO;
import com.infy.project.smart_retail.entity.issue.Issue;
import com.infy.project.smart_retail.enums.IssueStatuses;
import com.infy.project.smart_retail.enums.Statuses;
import com.infy.project.smart_retail.exception.IssueException;
import com.infy.project.smart_retail.service.IssueService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/issue")
@Validated
public class IssueController {
    //se
    private static final Logger logger = LoggerFactory.getLogger(IssueController.class);
   private final IssueService issueService;

   public IssueController(IssueService issueService){
       this.issueService = issueService;
   }

   @GetMapping("/getIssue")
    public ResponseEntity<APIResponse> getIssues() throws IssueException{
        logger.info("get issues");
       List<IssueDTO> list = this.issueService.getIssues();
       return new ResponseEntity<>(APIResponse.success("ISSUE_LIST_RETRIEVAL_SUCCESS",list ), HttpStatus.OK);
   }

   @PutMapping("/update/{issueId}/{status}")
    public ResponseEntity<APIResponse> updateStatus(@PathVariable Integer issueId,
           @Validated @PathVariable("status") IssueStatuses status
           ) throws IssueException
   {
       logger.info("update issue status");

       this.issueService.updateIssueById(issueId,status);

       return  new ResponseEntity<>(APIResponse.successMessage("ISSUE_STATUS_UPDATED_SUCCESS"," issue status updated"),HttpStatus.OK);

   }






}
