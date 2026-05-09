package com.example.documentnlp.repository;

import com.example.documentnlp.dto.DocumentSummaryResponse;
import com.example.documentnlp.entity.DocumentEntity;
import com.example.documentnlp.entity.DocumentType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DocumentRepository extends JpaRepository<DocumentEntity, Long> {

    @Query("""
            select new com.example.documentnlp.dto.DocumentSummaryResponse(
                d.id,
                d.fileName,
                d.documentType,
                d.status,
                d.createdAt,
                count(e)
            )
            from DocumentEntity d
            left join d.extractedEntities e
            group by d.id, d.fileName, d.documentType, d.status, d.createdAt
            order by d.createdAt desc
            """)
    List<DocumentSummaryResponse> findDocumentSummaries();

    List<DocumentEntity> findByDocumentType(DocumentType documentType);

    @Query("""
            select d
            from DocumentEntity d
            where lower(d.fileName) like lower(concat('%', :fileName, '%'))
            order by d.createdAt desc
            """)
    List<DocumentEntity> searchByFileName(@Param("fileName") String fileName);

    @Query("""
            select new com.example.documentnlp.dto.DocumentSummaryResponse(
                d.id,
                d.fileName,
                d.documentType,
                d.status,
                d.createdAt,
                count(e)
            )
            from DocumentEntity d
            left join d.extractedEntities e
            where lower(d.fileName) like lower(concat('%', :fileName, '%'))
            group by d.id, d.fileName, d.documentType, d.status, d.createdAt
            order by d.createdAt desc
            """)
    List<DocumentSummaryResponse> searchSummariesByFileName(@Param("fileName") String fileName);

    @EntityGraph(attributePaths = "extractedEntities")
    @Query("""
            select distinct d
            from DocumentEntity d
            order by d.createdAt desc
            """)
    List<DocumentEntity> findAllWithExtractedEntities();

    @EntityGraph(attributePaths = "extractedEntities")
    @Query("""
            select d
            from DocumentEntity d
            where d.id = :id
            """)
    Optional<DocumentEntity> findByIdWithExtractedEntities(@Param("id") Long id);

    @Query("""
            select distinct d
            from DocumentEntity d
            left join fetch d.extractedEntities
            where d.documentType = :documentType
            order by d.createdAt desc
            """)
    List<DocumentEntity> findByDocumentTypeWithJoinFetch(@Param("documentType") DocumentType documentType);
}
