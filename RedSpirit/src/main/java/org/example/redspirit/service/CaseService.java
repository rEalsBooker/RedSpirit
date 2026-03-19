// File: src/main/java/org/example/redspirit/service/CaseService.java
package org.example.redspirit.service;

import org.example.redspirit.entity.RedCase;

import java.util.List;

/**
 * 案例服务接口
 */
public interface CaseService {

    /**
     * 根据ID查询案例
     * 
     * @param cid 案例ID
     * @return 案例对象
     */
    RedCase findById(Integer cid);

    /**
     * 获取最新已通过的案例（首页展示）
     * 
     * @param limit 限制数量
     * @return 案例列表
     */
    List<RedCase> getLatestCases(int limit);

    /**
     * 获取所有已通过的案例
     * 
     * @return 案例列表
     */
    List<RedCase> getAllApprovedCases();

    /**
     * 按分类获取案例
     * 
     * @param category 分类
     * @return 案例列表
     */
    List<RedCase> getCasesByCategory(String category);

    /**
     * 关键词搜索案例
     * 
     * @param keyword 关键词
     * @return 案例列表
     */
    List<RedCase> searchCases(String keyword);

    /**
     * 提交新案例（投稿）
     * 
     * @param redCase 案例对象
     * @return 是否成功
     */
    boolean submitCase(RedCase redCase);

    /**
     * 更新案例
     * 
     * @param redCase 案例对象
     * @return 是否成功
     */
    boolean updateCase(RedCase redCase);

    /**
     * 删除案例
     * 
     * @param cid 案例ID
     * @return 是否成功
     */
    boolean deleteCase(Integer cid);

    /**
     * 审核案例（通过/驳回）
     * 
     * @param cid    案例ID
     * @param status 状态（1-通过，2-驳回）
     * @return 是否成功
     */
    boolean reviewCase(Integer cid, Integer status);

    /**
     * 获取用户的投稿记录
     * 
     * @param authorId 作者ID
     * @return 案例列表
     */
    List<RedCase> getCasesByAuthor(Integer authorId);

    /**
     * 获取待审核的案例
     * 
     * @return 案例列表
     */
    List<RedCase> getPendingCases();

    /**
     * 获取所有案例（管理员）
     * 
     * @return 案例列表
     */
    List<RedCase> getAllCases();

    /**
     * 按状态获取案例
     * 
     * @param status 状态
     * @return 案例列表
     */
    List<RedCase> getCasesByStatus(Integer status);

    List<RedCase> getAllAdminCases();
    boolean updateByAdmin(RedCase redCase);
}
