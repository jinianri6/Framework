package com.lite.common.utils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 树形结构构建工具 —— O(N) 复杂度，单次遍历
 */
public class TreeUtils {

    /**
     * 将扁平列表构建为树形结构
     *
     * @param list         扁平数据列表
     * @param idGetter     获取节点 ID 的函数
     * @param parentGetter 获取父节点 ID 的函数
     * @param childrenSetter 设置子节点列表的函数
     * @param rootParentId 根节点的 parentId 值（通常为 0 或 null）
     * @param <T>   节点类型
     * @param <ID>  ID 类型
     */
    public static <T, ID> List<T> buildTree(List<T> list,
                                            Function<T, ID> idGetter,
                                            Function<T, ID> parentGetter,
                                            ChildrenSetter<T> childrenSetter,
                                            ID rootParentId,
                                            Comparator<T> comparator) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        Map<ID, List<T>> parentMap = list.stream()
                .collect(Collectors.groupingBy(parentGetter));

        List<T> roots = new ArrayList<>();
        for (T node : list) {
            ID nodeId = idGetter.apply(node);
            List<T> children = parentMap.get(nodeId);
            if (children != null) {
                if (comparator != null) {
                    children.sort(comparator);
                }
                childrenSetter.accept(node, children);
            }
        }
        // 收集根节点
        for (T node : list) {
            ID parentId = parentGetter.apply(node);
            if (rootParentId == null ? parentId == null : rootParentId.equals(parentId)) {
                roots.add(node);
            }
        }
        if (comparator != null) {
            roots.sort(comparator);
        }
        return roots;
    }

    @FunctionalInterface
    public interface ChildrenSetter<T> {
        void accept(T parent, List<T> children);
    }
}
