package com.graduation.service;

import com.github.pagehelper.PageInfo;
import com.graduation.vo.CollectionItemVo;

public interface ICollectionService {

    PageInfo<CollectionItemVo> getCollections(String username, Integer pageNum, Integer pageSize);

    Integer collectQuestion(String username, Integer questionId);

    Integer uncollectQuestion(String username, Integer questionId);
}
