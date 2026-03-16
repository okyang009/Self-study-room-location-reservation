package com.studyroom.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("seat")
public class Seat implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String seatCode; // 座位编号，例如：A1, A2...

    private Integer rowNum; // 在平面图中的行坐标

    private Integer colNum; // 在平面图中的列坐标

    private Integer status; // 0: 可用, 1: 维修中, 2: 已停用

    @TableField("is_deleted")
    private Integer isDeleted; // 0: 未删除, 1: 已删除
} 