package com.dtp.documentManagement.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import com.dtp.documentManagement.entities.Claim;
import com.dtp.documentManagement.entities.Document;

import java.util.List;

@Repository
public interface ClaimRepository extends PagingAndSortingRepository<Claim,Long> {
    Page<Claim> findAllByCreator_UserIdOrderByClaimIdDesc(Long userId,Pageable pageable);

    @Query("SELECT c FROM Claim c " +
            "ORDER BY " +
            "c.claimId DESC")
    Page<Claim> findAllWithPagination(Pageable pageable);

    @Query("SELECT c FROM Claim c " +
            "WHERE (:sortCriteria = 1 AND c.status = 'Pending') OR " +
            "(:sortCriteria = 2 AND c.status = 'UnderReview') OR " +
            "(:sortCriteria = 3 AND c.status = 'Resolved')" +
            "ORDER BY " +
            "c.creationDate DESC")
    Page<Claim> findAllWithSorting(int sortCriteria, Pageable pageable);
    @Query("SELECT c FROM Claim c " +
            "WHERE (((:sortCriteria = 1 AND c.status = 'Pending') OR " +
            "(:sortCriteria = 2 AND c.status = 'UnderReview') OR"  +
            "(:sortCriteria = 3 AND c.status = 'Resolved')) AND c.creator.project.projectId = :projectId )" +
            "ORDER BY " +
            "c.creationDate DESC")
    Page<Claim> findAllWithSortingAndProjectId(Long projectId,int sortCriteria, Pageable pageable);
}
