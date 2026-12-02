package com.umc.movie.controller;

import com.umc.movie.dto.ApiResponse;
import com.umc.movie.dto.CreateRatingRequest;
import com.umc.movie.dto.RatingResponse;
import com.umc.movie.dto.UpdateRatingRequest;
import com.umc.movie.config.SwaggerConfig;
import com.umc.movie.interceptor.AuthInterceptor;
import com.umc.movie.service.RatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "평점", description = "영화 평점 등록, 조회, 수정, 삭제 API")
public class RatingController {

    private final RatingService ratingService;

    // 5주차: 회원별 평점 조회 (기존 기능 유지)
    @GetMapping("/members/{memberId}/ratings")
    @Operation(summary = "회원별 평점 조회", description = "특정 회원이 작성한 평점 목록을 최신순으로 조회하는 공개 API입니다.")
    public List<RatingResponse> getMemberRatings(
            @PathVariable Long memberId
    ) {
        return ratingService.getRatingsByMember(memberId);
    }

    // 7주차 실습 5: JWT 기반 평점 등록
    @PostMapping("/ratings")
    @Operation(summary = "평점 등록", description = "로그인한 회원이 영화에 평점과 후기를 등록합니다.")
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    public ResponseEntity<ApiResponse<RatingResponse>> create(
            @RequestAttribute(AuthInterceptor.MEMBER_ID) Long memberId,
            @RequestBody @Valid CreateRatingRequest request
    ) {
        RatingResponse response = ratingService.create(memberId, request);

        return ResponseEntity.status(201)
                .body(ApiResponse.created("평점을 등록했습니다.", response));
    }

    // 7주차 실습 5: JWT 기반 평점 수정
    @PatchMapping("/ratings/{ratingId}")
    @Operation(summary = "평점 수정", description = "로그인한 회원이 본인의 평점과 후기를 수정합니다.")
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    public ResponseEntity<ApiResponse<RatingResponse>> update(
            @RequestAttribute(AuthInterceptor.MEMBER_ID) Long memberId,
            @PathVariable Long ratingId,
            @RequestBody @Valid UpdateRatingRequest request
    ) {
        RatingResponse response = ratingService.update(
                memberId, ratingId, request
        );

        return ResponseEntity.ok(
                ApiResponse.ok("평점을 수정했습니다.", response)
        );
    }

    // 7주차 실습 5: JWT 기반 평점 삭제
    @DeleteMapping("/ratings/{ratingId}")
    @Operation(summary = "평점 삭제", description = "로그인한 회원이 본인의 평점을 삭제합니다.")
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    public ResponseEntity<ApiResponse<Void>> delete(
            @RequestAttribute(AuthInterceptor.MEMBER_ID) Long memberId,
            @PathVariable Long ratingId
    ) {
        ratingService.delete(memberId, ratingId);

        return ResponseEntity.ok(
                ApiResponse.ok("평점을 삭제했습니다.", null)
        );
    }
}
