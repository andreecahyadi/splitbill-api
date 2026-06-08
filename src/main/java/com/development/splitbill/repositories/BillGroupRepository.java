package com.development.splitbill.repositories;

import com.development.splitbill.entities.BillGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BillGroupRepository extends JpaRepository<BillGroup, String> {
}
