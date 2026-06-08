package com.development.splitbill.repositories;

import com.development.splitbill.entities.ExpenseSplit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseSplitRepository extends JpaRepository<ExpenseSplit, String> {
    List<ExpenseSplit> findByExpenseId(String expenseId);
    List<ExpenseSplit> findByExpenseIdIn(List<String> expenseIds);
}
