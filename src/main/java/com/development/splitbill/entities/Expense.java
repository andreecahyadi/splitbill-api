package com.development.splitbill.entities;

import com.development.splitbill.utils.enums.ExpenseCategory;
import com.development.splitbill.utils.enums.SplitType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@Entity
@Table(name = "SB_EXPENSE")
@NoArgsConstructor
@AllArgsConstructor
public class Expense {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID")
    private String id;

    @ManyToOne
    @JoinColumn(name = "GROUP_ID")
    private BillGroup billGroup;

    @ManyToOne
    @JoinColumn(name = "PARTICIPANT_ID")
    private Participant paidBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "CATEGORY")
    private ExpenseCategory category;

    @Column(name = "AMOUNT", precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "SPLIT_TYPE")
    private SplitType splitType;

    @Column(name = "DESCRIPTION")
    private String description;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "expense", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ExpenseSplit> splits;

    @PrePersist
    protected void onCreate(){
        createdAt = LocalDateTime.now();
    }
}
