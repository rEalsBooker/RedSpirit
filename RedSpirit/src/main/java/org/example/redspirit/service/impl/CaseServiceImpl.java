// File: src/main/java/org/example/redspirit/service/impl/CaseServiceImpl.java
package org.example.redspirit.service.impl;

import org.example.redspirit.entity.RedCase;
import org.example.redspirit.mapper.CaseMapper;
import org.example.redspirit.service.CaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 案例服务实现类
 */
@Service
public class CaseServiceImpl implements CaseService {

    @Autowired
    private CaseMapper caseMapper;

    @Override
    public RedCase findById(Integer cid) {
        return caseMapper.findById(cid);
    }

    @Override
    public List<RedCase> getLatestCases(int limit) {
        return caseMapper.findLatest(limit);
    }

    @Override
    public List<RedCase> getAllApprovedCases() {
        return caseMapper.findAllApproved();
    }

    @Override
    public List<RedCase> getCasesByCategory(String category) {
        return caseMapper.findByCategory(category);
    }

    @Override
    public List<RedCase> searchCases(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllApprovedCases();
        }
        return caseMapper.searchByKeyword(keyword.trim());
    }

    @Override
    public boolean submitCase(RedCase redCase) {
        // 新投稿默认为待审核状态
        redCase.setStatus(0);
        return caseMapper.insert(redCase) > 0;
    }

    @Override
    public boolean updateCase(RedCase redCase) {
        return caseMapper.update(redCase) > 0;
    }

    @Override
    public boolean deleteCase(Integer cid) {
        return caseMapper.deleteById(cid) > 0;
    }

    @Override
    public boolean reviewCase(Integer cid, Integer status) {
        // status: 1-通过, 2-驳回
        if (status != 1 && status != 2) {
            return false;
        }
        return caseMapper.updateStatus(cid, status) > 0;
    }

    @Override
    public List<RedCase> getCasesByAuthor(Integer authorId) {
        return caseMapper.findByAuthorId(authorId);
    }

    @Override
    public List<RedCase> getPendingCases() {
        return caseMapper.findPending();
    }

    @Override
    public List<RedCase> getAllCases() {
        return caseMapper.findAll();
    }

    @Override
    public List<RedCase> getCasesByStatus(Integer status) {
        return caseMapper.findByStatus(status);
    }

    @Override
    public List<RedCase> getAllAdminCases() {
        return caseMapper.getAllAdminCases();
    }

    @Override
    public boolean updateByAdmin(RedCase redCase) {
        return caseMapper.updateByAdmin(redCase) > 0;
    }

}
