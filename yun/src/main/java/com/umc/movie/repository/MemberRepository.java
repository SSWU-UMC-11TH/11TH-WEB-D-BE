package com.umc.movie.repository;

import com.umc.movie.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    boolean existsByNickname(String nickname);
    boolean existsByEmail(String email);

    Optional<Member> findByEmail(String email);

    // 7주차: 본인을 제외한 닉네임 중복 확인
    boolean existsByNicknameAndMemberIdNot(String nickname, Long memberId);
}