package com.oldfriends.Repository;

import com.oldfriends.Entity.Friendship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    // 查询用户的好友列表（status=1 表示已确认）
    List<Friendship> findByUserIdAndStatus(Long userId, Integer status);

    // 查询别人发给我的好友申请（status=0 表示待确认）
    List<Friendship> findByFriendIdAndStatus(Long friendId, Integer status);

    // 查询两个用户的关系
    Optional<Friendship> findByUserIdAndFriendId(Long userId, Long friendId);
}
