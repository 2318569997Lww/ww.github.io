package com.oldfriends.Repository;

import com.oldfriends.Entity.MomentComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MomentCommentRepository extends JpaRepository<MomentComment, Long> {

    List<MomentComment> findByMomentIdOrderByCreatedAtAsc(Long momentId);
}
