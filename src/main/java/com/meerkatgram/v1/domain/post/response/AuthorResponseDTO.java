package com.meerkatgram.v1.domain.post.response;

import com.meerkatgram.v1.domain.post.entity.Author;

public record AuthorResponseDTO(
    Long id,
    String nickname,
    String profile
) {
    public static AuthorResponseDTO from(Author author){
        // author가 null일경우 참조에러가 발생 가능
        if(author == null){
            return null;
        }

        return new AuthorResponseDTO(author.getId(), author.getNickname(), author.getProfile());
    }
}
