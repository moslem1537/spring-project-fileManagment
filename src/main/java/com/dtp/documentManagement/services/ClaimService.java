package com.dtp.documentManagement.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.dtp.documentManagement.dto.AddClaimRequest;
import com.dtp.documentManagement.dto.Response;
import com.dtp.documentManagement.entities.Claim;
import com.dtp.documentManagement.entities.Document;

import javax.servlet.http.HttpServletRequest;

public interface ClaimService {

    Response retrieveClaims();

    Page<Claim> retrieveClaimsPagination(int page);

    Page<Claim> retrieveClaimsByAdmin(Long adminId,int page);
    //Response retrieveClaimsByAdminPagination(Long adminId);

    Response retrieveClaim(Long claimId);

    Response addClaim(AddClaimRequest request);

    Response editClaimState(Long claimId, String newClaimState);

    Page<Claim> getFilteredClaims(int sortCriteria, Pageable pageable);

    Page<Claim> getFilteredClaimsByProject(HttpServletRequest httpServletRequest, int sortCriteria, Pageable pageable);
}
