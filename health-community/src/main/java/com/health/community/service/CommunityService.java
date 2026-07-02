package com.health.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.health.common.constant.RedisConstant;
import com.health.common.dto.PageResult;
import com.health.common.entity.Community;
import com.health.common.entity.HealthArticle;
import com.health.common.exception.BusinessException;
import com.health.common.utils.RedisUtil;
import com.health.community.mapper.CommunityMapper;
import com.health.community.mapper.HealthArticleMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class CommunityService {

    private static final Logger log = LoggerFactory.getLogger(CommunityService.class);

    private final CommunityMapper communityMapper;
    private final HealthArticleMapper articleMapper;
    private final RedisUtil redisUtil;

    public CommunityService(CommunityMapper communityMapper, HealthArticleMapper articleMapper, RedisUtil redisUtil) {
        this.communityMapper = communityMapper;
        this.articleMapper = articleMapper;
        this.redisUtil = redisUtil;
    }

    // === 社区管理 ===
    public PageResult<Community> page(Integer current, Integer size, String name) {
        Page<Community> page = new Page<>(current, size);
        LambdaQueryWrapper<Community> wrapper = new LambdaQueryWrapper<>();
        if (name != null) wrapper.like(Community::getName, name);
        wrapper.orderByDesc(Community::getCreateTime);
        Page<Community> result = communityMapper.selectPage(page, wrapper);
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    public Community getById(Long id) {
        String cacheKey = RedisConstant.COMMUNITY_PREFIX + id;
        Community cached = redisUtil.get(cacheKey, Community.class);
        if (cached != null) return cached;

        Community community = communityMapper.selectById(id);
        if (community != null) {
            redisUtil.set(cacheKey, community, RedisConstant.DEFAULT_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }
        return community;
    }

    public Community add(Community community) {
        communityMapper.insert(community);
        return community;
    }

    public Community update(Community community) {
        if (communityMapper.selectById(community.getId()) == null) {
            throw new BusinessException("社区不存在");
        }
        communityMapper.updateById(community);
        redisUtil.delete(RedisConstant.COMMUNITY_PREFIX + community.getId());
        return community;
    }

    public void delete(Long id) {
        communityMapper.deleteById(id);
        redisUtil.delete(RedisConstant.COMMUNITY_PREFIX + id);
    }

    // === 健康科普文章 ===
    public PageResult<HealthArticle> articlePage(Integer current, Integer size, String category) {
        Page<HealthArticle> page = new Page<>(current, size);
        LambdaQueryWrapper<HealthArticle> wrapper = new LambdaQueryWrapper<>();
        if (category != null) wrapper.eq(HealthArticle::getCategory, category);
        wrapper.eq(HealthArticle::getStatus, 1);
        wrapper.orderByDesc(HealthArticle::getCreateTime);
        Page<HealthArticle> result = articleMapper.selectPage(page, wrapper);
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    public HealthArticle articleGetById(Long id) {
        HealthArticle article = articleMapper.selectById(id);
        if (article != null && article.getStatus() == 1) {
            article.setViewCount(article.getViewCount() + 1);
            articleMapper.updateById(article);
        }
        return article;
    }

    public HealthArticle articleAdd(HealthArticle article) {
        article.setViewCount(0);
        article.setLikeCount(0);
        articleMapper.insert(article);
        return article;
    }

    public HealthArticle articleUpdate(HealthArticle article) {
        if (articleMapper.selectById(article.getId()) == null) {
            throw new BusinessException("文章不存在");
        }
        articleMapper.updateById(article);
        return article;
    }

    public void articleDelete(Long id) {
        articleMapper.deleteById(id);
    }

    // === 系统公告 ===
    public List<HealthArticle> noticeList() {
        return articleMapper.selectList(new LambdaQueryWrapper<HealthArticle>()
                .eq(HealthArticle::getCategory, "notice")
                .eq(HealthArticle::getStatus, 1)
                .orderByDesc(HealthArticle::getCreateTime));
    }
}
