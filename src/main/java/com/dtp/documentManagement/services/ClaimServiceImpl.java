package com.dtp.documentManagement.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.dtp.documentManagement.dto.AddClaimRequest;
import com.dtp.documentManagement.dto.Response;
import com.dtp.documentManagement.entities.Admin;
import com.dtp.documentManagement.entities.Claim;
import com.dtp.documentManagement.entities.Document;
import com.dtp.documentManagement.entities.StatusClaim;
import com.dtp.documentManagement.repositories.ClaimRepository;
import com.dtp.documentManagement.repositories.UserRepository;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

@Service
public class ClaimServiceImpl implements ClaimService{


    @Autowired
    ClaimRepository claimRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    ProjectService projectService;

    private static final int SIZE = 5;


    @Override
    public Response retrieveClaims(){
        return new Response(200,"Claims retrieved Successfully",claimRepository.findAll());
    }

    @Override
    public Page<Claim> retrieveClaimsPagination(int page) {
            /*//Pageable pageable = PageRequest.of(page, size);
        return claimRepository.findAll(PageRequest.of(page, SIZE));*/
        return claimRepository.findAllWithPagination(PageRequest.of(page, SIZE));
    }

    @Override
    public Page<Claim> retrieveClaimsByAdmin(Long adminId,int page) {
        return claimRepository.findAllByCreator_UserIdOrderByClaimIdDesc(adminId,PageRequest.of(page, SIZE));
    }

    /*@Override
    public Response retrieveClaimsByAdminPagination(Long adminId) {
        return new Response(200,"Claims By Admin retrieved Successfully",claimRepository.findAllByCreator_UserIdOrderByClaimIdDesc(adminId));
    }*/

    @Override
    public Response retrieveClaim(Long claimId){
        Claim claim = claimRepository.findById(claimId).orElse(null);
        if(claim != null) {
            return new Response(200,"Claims retrieved Successfully",claim);
        }
        return new Response(404,"Claim not exist");
    }

    @Override
    public Response addClaim(AddClaimRequest request) {
        try {
            Claim claim = new Claim();
            claim.setSubject(request.getSubject());
            claim.setContent(request.getContent());
            claim.setCreationDate(new Date());
            claim.setStatus(StatusClaim.Pending);
            Admin admin = (Admin) userRepository.findById(request.getAdminId()).orElse(null);
            claim.setCreator(admin);
            claimRepository.save(claim);
            return new Response(200,"Claim added successfully");
        }catch (Exception e){
            return new Response(400,"Something went wrong");
        }
    }

    @Override
    public Response editClaimState(Long claimId, String ClaimState) {
        Claim claim = claimRepository.findById(claimId).orElse(null);
        if(claim != null) {
            if (ClaimState.equals("Pending")) {
                claim.setStatus(StatusClaim.Pending);
                claimRepository.save(claim);
                return new Response(200,"Claim updated successfully");
            }
            if (ClaimState.equals("UnderReview")) {
                claim.setStatus(StatusClaim.UnderReview);
                claimRepository.save(claim);
                return new Response(200,"Claim updated successfully");
            }
            if (ClaimState.equals("Resolved")) {
                claim.setStatus(StatusClaim.Resolved);
                claimRepository.save(claim);
                return new Response(200,"Claim updated successfully");
            }
        }
        return new Response(404,"Claim not exist");
    }

    @Override
    public Page<Claim> getFilteredClaims(int sortCriteria, Pageable pageable) {
        return claimRepository.findAllWithSorting(sortCriteria, pageable);
    }

    @Override
    public Page<Claim> getFilteredClaimsByProject(HttpServletRequest httpServletRequest, int sortCriteria, Pageable pageable) {
        Long projectId = projectService.retrieveProjectIdByAdmin(httpServletRequest);
        return claimRepository.findAllWithSortingAndProjectId(projectId,sortCriteria, pageable);

    }


}
