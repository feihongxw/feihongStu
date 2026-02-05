package com.rj.stu.stuManagement.UploadFile;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import javax.persistence.criteria.Predicate;
import java.util.List;

@Repository
public interface FileRepository extends JpaRepository<FileEntity, Long> , JpaSpecificationExecutor<FileEntity> {
    List<FileEntity> findByOwnerId(int ownerId);

    List<FileEntity> findByOwnerIdIsNull();       // 查询ownerId为null的记录

    //自定义sql
    @Query("SELECT f FROM FileEntity f WHERE f.ownerId = :ownerId OR f.ownerId IS NULL ORDER BY  CASE WHEN f.ownerId IS NULL THEN 1 ELSE 0 END,f.ownerId desc")
    List<FileEntity> findByOwnerIdOrOwnerIdIsNull(@Param("ownerId") Integer ownerId);

    // 使用Specification的动态查询
    default List<FileEntity> findByOwnerIdOrNull(Integer ownerId) {
        return findAll((root, query, criteriaBuilder) -> {
            if (ownerId == null) {
                return criteriaBuilder.isNull(root.get("ownerId"));
            } else {
                return criteriaBuilder.or(
                        criteriaBuilder.equal(root.get("ownerId"), ownerId),
                        criteriaBuilder.isNull(root.get("ownerId"))
                );
            }
        });
    }

    default List<FileEntity> findByOwnerIdOrNullWithOrder(Integer ownerId) {
        return findAll((root, query, criteriaBuilder) -> {
            // 1. 构建查询条件（ownerId匹配 OR ownerId IS NULL）
            Predicate predicate;
            if (ownerId == null) {
                predicate = criteriaBuilder.isNull(root.get("ownerId"));  // 只查NULL记录
            } else {
                predicate = criteriaBuilder.or(
                        criteriaBuilder.equal(root.get("ownerId"), ownerId),  // ownerId匹配
                        criteriaBuilder.isNull(root.get("ownerId"))           // 或NULL
                );
            }

            // 2. 排序逻辑：
            //   非NULL（0）排前面，NULL（1）排后面（因此用ASC）

            query.orderBy(
                    criteriaBuilder.asc(  // NULL记录排后面（0在前，1在后）
                            criteriaBuilder.selectCase()
                                    .when(criteriaBuilder.isNull(root.get("ownerId")), 1)
                                    .otherwise(0)
                    ), criteriaBuilder.desc(root.get("fileId"))//fileId为FileEntity里对应的值，要一致
            );

            return predicate;
        });
    }
    @Modifying
    @Query("DELETE FROM FileEntity f WHERE f.ownerId = :ownerId")
    void deleteByOwnerId(@Param("ownerId")Integer ownerId);
    Optional<FileEntity> findByFileNameAndMd5Hash(String fileName, String md5Hash);
}