package com.meerkatgram.v1.domain.post.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record PostIndexRequestDTO(
    @Min(value = 0, message = "0이상 허용")
    @Max(value = 200000000, message = "허용범위 초과")
    Integer page,
    Integer limit
) {
    public PostIndexRequestDTO{
        page = (page != null) ? page : 0;
        limit = 6;
    }
}
