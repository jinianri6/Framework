package com.lite.system.domain.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

/**
 * 树形下拉选择 VO（用于角色分配权限时的菜单树选择器）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TreeSelectVO {

    /** 节点 ID */
    private Long id;

    /** 节点标签 */
    private String label;

    /** 子节点 */
    private List<TreeSelectVO> children;

    public TreeSelectVO(Long id, String label) {
        this.id = id;
        this.label = label;
    }
}
