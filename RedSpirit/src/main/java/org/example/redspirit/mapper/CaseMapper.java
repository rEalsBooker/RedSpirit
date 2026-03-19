// File: src/main/java/org/example/redspirit/mapper/CaseMapper.java
package org.example.redspirit.mapper;

import org.apache.ibatis.annotations.*;
import org.example.redspirit.entity.RedCase;

import java.util.List;

/**
 * 案例Mapper接口
 * 负责红色案例相关的数据库操作
 */
@Mapper
public interface CaseMapper {

    /**
     * 根据ID查询案例
     * 
     * @param cid 案例ID
     * @return 案例对象
     */
    @Select("SELECT c.*, u.username as author_name FROM t_case c " +
            "LEFT JOIN t_user u ON c.author_id = u.uid WHERE c.cid = #{cid}")
    RedCase findById(@Param("cid") Integer cid);

    /**
     * 查询最新已通过的案例（首页展示）
     * 
     * @param limit 限制数量
     * @return 案例列表
     */
    @Select("SELECT c.*, u.username as author_name FROM t_case c " +
            "LEFT JOIN t_user u ON c.author_id = u.uid " +
            "WHERE c.status = 1 ORDER BY c.create_time DESC LIMIT #{limit}")
    List<RedCase> findLatest(@Param("limit") int limit);

    /**
     * 按分类查询已通过的案例
     * 
     * @param category 分类名称
     * @return 案例列表
     */
    @Select("SELECT c.*, u.username as author_name FROM t_case c " +
            "LEFT JOIN t_user u ON c.author_id = u.uid " +
            "WHERE c.status = 1 AND c.category = #{category} ORDER BY c.create_time DESC")
    List<RedCase> findByCategory(@Param("category") String category);

    /**
     * 查询所有已通过的案例
     * 
     * @return 案例列表
     */
    @Select("SELECT c.*, u.username as author_name FROM t_case c " +
            "LEFT JOIN t_user u ON c.author_id = u.uid " +
            "WHERE c.status = 1 ORDER BY c.create_time DESC")
    List<RedCase> findAllApproved();

    /**
     * 按关键词模糊搜索案例（标题和内容）
     * 
     * @param keyword 关键词
     * @return 案例列表
     */
    @Select("SELECT c.*, u.username as author_name FROM t_case c " +
            "LEFT JOIN t_user u ON c.author_id = u.uid " +
            "WHERE c.status = 1 AND (c.title LIKE CONCAT('%',#{keyword},'%') " +
            "OR c.content LIKE CONCAT('%',#{keyword},'%')) ORDER BY c.create_time DESC")
    List<RedCase> searchByKeyword(@Param("keyword") String keyword);

    /**
     * 插入新案例（投稿）
     * 
     * @param redCase 案例对象
     * @return 影响行数
     */
    @Insert("INSERT INTO t_case (title, category, content, img_path, video_path, status, author_id) " +
            "VALUES (#{title}, #{category}, #{content}, #{imgPath}, #{videoPath}, #{status}, #{authorId})")
    @Options(useGeneratedKeys = true, keyProperty = "cid")
    int insert(RedCase redCase);

    /**
     * 更新案例信息
     * 
     * @param redCase 案例对象
     * @return 影响行数
     */
    @Update("UPDATE t_case SET title=#{title}, category=#{category}, content=#{content}, " +
            "img_path=#{imgPath}, video_path=#{videoPath} WHERE cid=#{cid}")
    int update(RedCase redCase);

    /**
     * 更新案例状态（审核操作）
     * 
     * @param cid    案例ID
     * @param status 状态
     * @return 影响行数
     */
    @Update("UPDATE t_case SET status=#{status} WHERE cid=#{cid}")
    int updateStatus(@Param("cid") Integer cid, @Param("status") Integer status);

    /**
     * 删除案例
     * 
     * @param cid 案例ID
     * @return 影响行数
     */
    @Delete("DELETE FROM t_case WHERE cid = #{cid}")
    int deleteById(@Param("cid") Integer cid);

    /**
     * 查询用户的投稿记录
     * 
     * @param authorId 作者ID
     * @return 案例列表
     */
    @Select("SELECT * FROM t_case WHERE author_id = #{authorId} ORDER BY create_time DESC")
    List<RedCase> findByAuthorId(@Param("authorId") Integer authorId);

    /**
     * 查询待审核的案例（管理员）
     * 
     * @return 案例列表
     */
    @Select("SELECT c.*, u.username as author_name FROM t_case c " +
            "LEFT JOIN t_user u ON c.author_id = u.uid " +
            "WHERE c.status = 0 ORDER BY c.create_time DESC")
    List<RedCase> findPending();

    /**
     * 查询所有案例（管理员）
     * 
     * @return 案例列表
     */
    @Select("SELECT c.*, u.username as author_name FROM t_case c " +
            "LEFT JOIN t_user u ON c.author_id = u.uid ORDER BY c.create_time DESC")
    List<RedCase> findAll();

    /**
     * 按状态查询案例
     * 
     * @param status 状态
     * @return 案例列表
     */
    @Select("SELECT c.*, u.username as author_name FROM t_case c " +
            "LEFT JOIN t_user u ON c.author_id = u.uid " +
            "WHERE c.status = #{status} ORDER BY c.create_time DESC")
    List<RedCase> findByStatus(@Param("status") Integer status);

    /**
     * 获取所有待审核案例（含作者用户名）
     */
    @Select("SELECT c.*, u.username AS authorName FROM t_case c " +
            "LEFT JOIN t_user u ON c.author_id = u.uid " +
            "WHERE c.status = 0 ORDER BY c.create_time DESC")
    List<RedCase> getPendingCases();

    /**
     * 获取所有案例（管理员后台用）
     */
    @Select("SELECT c.*, u.username AS authorName FROM t_case c " +
            "LEFT JOIN t_user u ON c.author_id = u.uid " +
            "ORDER BY c.create_time DESC")
    List<RedCase> getAllAdminCases();

    /**
     * 修改案例（管理员编辑内容）
     */
    @Update("UPDATE t_case SET title=#{title}, category=#{category}, content=#{content}, " +
            "img_path=#{imgPath}, video_path=#{videoPath} WHERE cid=#{cid}")
    int updateByAdmin(RedCase redCase);


}

