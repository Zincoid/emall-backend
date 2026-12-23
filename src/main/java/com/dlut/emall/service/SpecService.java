package com.dlut.emall.service;

import com.dlut.emall.common.pojo.result.Result;

public interface SpecService {
    Result getSpec(Long itemId);

    Result addSpec(Long itemId, String name);

    Result deleteSpec(Long specId);
}
