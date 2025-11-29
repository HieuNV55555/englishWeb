package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.StudentProgress;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the StudentProgress entity.
 */
@Repository
public interface StudentProgressRepository extends JpaRepository<StudentProgress, Long> {
    @Query("select studentProgress from StudentProgress studentProgress where studentProgress.user.login = ?#{authentication.name}")
    List<StudentProgress> findByUserIsCurrentUser();

    default Optional<StudentProgress> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<StudentProgress> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<StudentProgress> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select studentProgress from StudentProgress studentProgress left join fetch studentProgress.user",
        countQuery = "select count(studentProgress) from StudentProgress studentProgress"
    )
    Page<StudentProgress> findAllWithToOneRelationships(Pageable pageable);

    @Query("select studentProgress from StudentProgress studentProgress left join fetch studentProgress.user")
    List<StudentProgress> findAllWithToOneRelationships();

    @Query("select studentProgress from StudentProgress studentProgress left join fetch studentProgress.user where studentProgress.id =:id")
    Optional<StudentProgress> findOneWithToOneRelationships(@Param("id") Long id);
}
