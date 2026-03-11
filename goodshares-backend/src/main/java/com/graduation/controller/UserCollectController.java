package com.graduation.controller;

import com.github.pagehelper.PageInfo;
import com.graduation.service.ICollectionService;
import com.graduation.vo.CollectionItemVo;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/collections")
public class UserCollectController {

    @Resource
    private ICollectionService collectionService;

    @GetMapping("")
    public PageInfo<CollectionItemVo> list(@AuthenticationPrincipal UserDetails user,
                                           @RequestParam(required = false, defaultValue = "1") Integer pageNum,
                                           @RequestParam(required = false, defaultValue = "8") Integer pageSize) {
        return collectionService.getCollections(user.getUsername(), pageNum, pageSize);
    }

    @PostMapping("/{questionId}")
    public Integer collect(@AuthenticationPrincipal UserDetails user, @PathVariable Integer questionId) {
        return collectionService.collectQuestion(user.getUsername(), questionId);
    }

    @DeleteMapping("/{questionId}")
    public Integer uncollect(@AuthenticationPrincipal UserDetails user, @PathVariable Integer questionId) {
        return collectionService.uncollectQuestion(user.getUsername(), questionId);
    }
}
