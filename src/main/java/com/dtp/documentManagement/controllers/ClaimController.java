package com.dtp.documentManagement.controllers;

import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dtp.documentManagement.dto.AddClaimRequest;
import com.dtp.documentManagement.dto.Response;
import com.dtp.documentManagement.entities.Claim;
import com.dtp.documentManagement.entities.Document;
import com.dtp.documentManagement.services.ClaimService;

import javax.servlet.http.HttpServletRequest;

@RestController
@Api(tags = "Claim management")
@RequestMapping("/claim")
public class ClaimController {

    @Autowired
    ClaimService claimService;

    @GetMapping("/retrieveAllClaims")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Response retrieveAllClaims(){
        return claimService.retrieveClaims();
    }

    @GetMapping("/retrieveAllClaims/{page}")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Page<Claim> retrieveAllClaims(@PathVariable("page") int page){
        return claimService.retrieveClaimsPagination(page);
    }
    @GetMapping("/retrieveClaimsByAdmin/{adminId}/{page}")
    @PreAuthorize("hasRole('Admin')")
    public Page<Claim> retrieveClaimsByAdmin(@PathVariable("adminId") Long adminId,@PathVariable("page") int page){
        return claimService.retrieveClaimsByAdmin(adminId,page);
    }
    @GetMapping("/retrieveClaim/{claimId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Response retrieveClaim(@PathVariable("claimId") Long claimId){
        return claimService.retrieveClaim(claimId);
    }

    @PostMapping("/addClaim")
    @PreAuthorize("hasRole('Admin')")
    public Response addClaim(@RequestBody AddClaimRequest request){
        return claimService.addClaim(request);
    }

    @PutMapping("/editClaimState/{claimId}/{claimState}")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Response editClaimState(@PathVariable("claimId") Long claimId, @PathVariable("claimState") String newClaimState){
        return claimService.editClaimState(claimId,newClaimState);
    }

    @GetMapping("/filteredClaims/{sortCriteria}/{page}")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Page<Claim> getFilteredClaims(@PathVariable("sortCriteria") int sortCriteria, @PathVariable("page") int page) {
        Pageable pageable = PageRequest.of(page, 5);
        return claimService.getFilteredClaims(sortCriteria, pageable);
    }

    @GetMapping("/getFilteredClaimsByProject/{sortCriteria}/{page}")
    @PreAuthorize("hasRole('Admin')")
    public Page<Claim> getFilteredClaimsByProject(HttpServletRequest httpServletRequest, @PathVariable("sortCriteria") int sortCriteria, @PathVariable("page") int page) {
        Pageable pageable = PageRequest.of(page, 5);
        return claimService.getFilteredClaimsByProject(httpServletRequest,sortCriteria, pageable);
    }
}
