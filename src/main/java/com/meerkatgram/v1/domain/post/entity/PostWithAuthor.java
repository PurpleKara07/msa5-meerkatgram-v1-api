package com.meerkatgram.v1.domain.post.entity;

import lombok.Getter;

// 게시글과 작성자 정보를 함께 담는 entity
@Getter
public class PostWithAuthor extends Post{
    private Author author;
}
