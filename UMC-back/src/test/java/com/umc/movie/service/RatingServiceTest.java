package com.umc.movie.service;

import com.umc.movie.dto.CreateRatingRequest;
import com.umc.movie.dto.UpdateRatingRequest;
import com.umc.movie.entity.Member;
import com.umc.movie.entity.Rating;
import com.umc.movie.exception.ApiException;
import com.umc.movie.repository.MemberRepository;
import com.umc.movie.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private RatingService ratingService;

    private Member member;
    private Member otherMember;

    @BeforeEach
    void setUp() {
        member = Member.builder()
                .email("challenger@umc.com")
                .password("encoded-password")
                .nickname("영화조아")
                .build();
        otherMember = Member.builder()
                .email("other@umc.com")
                .password("encoded-password")
                .nickname("다른회원")
                .build();
        ReflectionTestUtils.setField(member, "memberId", 1L);
        ReflectionTestUtils.setField(otherMember, "memberId", 2L);
    }

    @Test
    void 같은_영화에_평점을_중복_등록하면_RATING409_1이_발생한다() {
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(ratingRepository.existsByMember_MemberIdAndMovieId(1L, 550L)).willReturn(true);

        assertThatThrownBy(() -> ratingService.create(
                1L, new CreateRatingRequest(550L, 5, "좋아요")))
                .isInstanceOf(ApiException.class)
                .satisfies(exception -> {
                    ApiException apiException = (ApiException) exception;
                    assertThat(apiException.getCode()).isEqualTo("RATING409_1");
                    assertThat(apiException.getStatus().value()).isEqualTo(409);
                });
    }

    @Test
    void 다른_회원의_평점을_수정하면_RATING403_1이_발생한다() {
        Rating otherRating = Rating.builder()
                .member(otherMember)
                .movieId(550L)
                .score(3)
                .comment("보통")
                .build();
        given(ratingRepository.findById(10L)).willReturn(Optional.of(otherRating));

        assertThatThrownBy(() -> ratingService.update(
                1L, 10L, new UpdateRatingRequest(5, "수정")))
                .isInstanceOf(ApiException.class)
                .satisfies(exception -> {
                    ApiException apiException = (ApiException) exception;
                    assertThat(apiException.getCode()).isEqualTo("RATING403_1");
                    assertThat(apiException.getStatus().value()).isEqualTo(403);
                });
    }
}
