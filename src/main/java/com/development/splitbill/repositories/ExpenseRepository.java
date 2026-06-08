package com.development.splitbill.repositories;

import com.development.splitbill.entities.Expense;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, String> {

    @EntityGraph(attributePaths = {"splits", "splits.participant", "paidBy"})
    List<Expense> findByBillGroupId(String groupId);
}
