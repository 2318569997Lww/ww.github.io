package com.oldfriends.Repository;

import com.oldfriends.Entity.SmsCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface SmsCodeRepository extends JpaRepository<SmsCode, Long> {

    Optional<SmsCode> findTopByPhoneAndUsedOrderByIdDesc(String phone, Integer used);

    @Modifying
    @Transactional
    @Query("UPDATE SmsCode s SET s.used = 1 WHERE s.phone = :phone AND s.code = :code")
    void markAsUsed(@Param("phone") String phone, @Param("code") String code);
}
