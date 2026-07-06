package org.dromara.report.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户报表收藏对象 report_user_favorite
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Data
@TableName("report_user_favorite")
public class ReportUserFavorite implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long userId;

    private Long reportId;

    private LocalDateTime createTime;

}
