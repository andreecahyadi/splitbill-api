package com.development.splitbill.repositories;

import com.development.splitbill.entities.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, String> {
    List<Participant> findByBillGroup_Id(String groupId);
}
