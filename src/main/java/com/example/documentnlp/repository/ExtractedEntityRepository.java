package com.example.documentnlp.repository;

import com.example.documentnlp.entity.ExtractedEntity;
import com.example.documentnlp.entity.ExtractedEntityType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExtractedEntityRepository extends JpaRepository<ExtractedEntity, Long> {

    List<ExtractedEntity> findByEntityType(ExtractedEntityType entityType);
}
