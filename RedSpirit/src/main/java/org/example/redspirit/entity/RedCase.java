// File: src/main/java/org/example/redspirit/entity/RedCase.java
package org.example.redspirit.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 红色案例实体类
 * 对应数据库表 t_case
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RedCase {

    /**
     * 案例ID，主键
     */
    private Integer cid;

    /**
     * 案例标题
     */
    private String title;

    /**
     * 案例分类：医疗/教育/企业
     */
    private String category;

    /**
     * 详细事迹描述
     */
    private String content;

    /**
     * 封面图片存储路径
     */
    private String imgPath;

    /**
     * 视频存储路径
     */
    private String videoPath;

    /**
     * 状态：0-待审核, 1-已通过, 2-已驳回
     */
    private Integer status;

    /**
     * 发布人ID，关联t_user的uid
     */
    private Integer authorId;

    /**
     * 发布人用户名（非数据库字段，用于展示）
     */
    private String authorName;

    /**
     * 投稿时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
