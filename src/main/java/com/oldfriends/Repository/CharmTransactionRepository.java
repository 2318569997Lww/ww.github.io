package com.oldfriends.Repository;

import com.oldfriends.Entity.CharmTransaction;
import com.oldfriends.Entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CharmTransactionRepository extends JpaRepository<CharmTransaction, Long> {
    // 根据用户ID查询流水，按时间倒序
    // 根据用户ID查询流水，按时间倒序
    List<CharmTransaction> findByUserIdOrderByCreatedAtDesc(Long userId);

    // 根据用户ID和类型查询
    List<CharmTransaction> findByUserIdAndTypeOrderByCreatedAtDesc(Long userId, String type);
}
