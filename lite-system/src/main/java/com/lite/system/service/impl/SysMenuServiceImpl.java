package com.lite.system.service.impl;

import com.lite.system.domain.SysMenu;
import com.lite.system.mapper.SysMenuMapper;
import com.lite.system.service.ISysMenuService;
import com.lite.system.domain.vo.RouterVO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 菜单 Service 实现
 */
@Service
public class SysMenuServiceImpl implements ISysMenuService {

    private final SysMenuMapper menuMapper;

    public SysMenuServiceImpl(SysMenuMapper menuMapper) {
        this.menuMapper = menuMapper;
    }

    @Override
    public List<SysMenu> selectMenuTreeByUserId(Long userId) {
        List<SysMenu> menus = menuMapper.selectMenuTreeByUserId(userId);
        return buildMenuTree(menus);
    }

    /**
     * 构建菜单树
     */
    private List<SysMenu> buildMenuTree(List<SysMenu> menus) {
        Map<Long, List<SysMenu>> parentMap = menus.stream()
                .collect(Collectors.groupingBy(SysMenu::getParentId));

        List<SysMenu> roots = parentMap.getOrDefault(0L, new ArrayList<>());

        for (SysMenu menu : menus) {
            List<SysMenu> children = parentMap.get(menu.getMenuId());
            if (children != null) {
                children.sort(Comparator.comparingInt(SysMenu::getOrderNum));
                menu.setChildren(children);
            }
        }
        roots.sort(Comparator.comparingInt(SysMenu::getOrderNum));
        return roots;
    }

    @Override
    public List<RouterVO> buildRouters(List<SysMenu> menus) {
        List<RouterVO> routers = new ArrayList<>();
        for (SysMenu menu : menus) {
            RouterVO router = new RouterVO();
            router.setName(menu.getPath().substring(0, 1).toUpperCase() + menu.getPath().substring(1));
            router.setPath(menu.getPath());
            router.setHidden("1".equals(menu.getVisible()));
            router.setComponent(menu.getComponent());

            RouterVO.MetaVO meta = new RouterVO.MetaVO();
            meta.setTitle(menu.getMenuName());
            meta.setIcon(menu.getIcon());
            meta.setNoCache("1".equals(menu.getIsCache()));
            router.setMeta(meta);

            List<SysMenu> children = menu.getChildren();
            if (children != null && !children.isEmpty()) {
                router.setRedirect("noRedirect");
                router.setChildren(buildRouters(children));
            }
            routers.add(router);
        }
        return routers;
    }
}
