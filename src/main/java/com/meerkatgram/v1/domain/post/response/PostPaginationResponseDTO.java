package com.meerkatgram.v1.domain.post.response;

import com.meerkatgram.v1.domain.post.entity.Post;

import java.util.List;

public record PostPaginationResponseDTO(
    List<PostListItemResponseDTO> posts,
    int page,
    boolean hasNext
) {
    // 정적 팩토리 메서드
    public static PostPaginationResponseDTO from(List<Post> posts, int page, boolean hasNext){
        return new PostPaginationResponseDTO(
            //  List<Post> / stream() : 데이타 타입이 바뀜 : 1회성 /  원본은 남겨두고 복사
            posts.stream().map(PostListItemResponseDTO::from).toList(),
            page,
            hasNext
        );
    }
}