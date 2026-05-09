package com.workshop.constant;

/**
 * 权限常量定义
 * 集中管理所有权限代码，便于维护和扩展
 */
public class PermissionConstants {

    // ==================== 用户管理权限 ====================
    /** 查看用户列表 */
    public static final String USER_VIEW = "user:view";
    /** 创建用户 */
    public static final String USER_CREATE = "user:create";
    /** 更新用户 */
    public static final String USER_UPDATE = "user:update";
    /** 删除用户 */
    public static final String USER_DELETE = "user:delete";

    // ==================== 设备管理权限 ====================
    /** 查看设备列表 */
    public static final String EQUIPMENT_VIEW = "equipment:view";
    /** 创建设备 */
    public static final String EQUIPMENT_CREATE = "equipment:create";
    /** 更新设备 */
    public static final String EQUIPMENT_UPDATE = "equipment:update";
    /** 删除设备 */
    public static final String EQUIPMENT_DELETE = "equipment:delete";
    /** 变更设备状态 */
    public static final String EQUIPMENT_STATUS = "equipment:status";

    // ==================== 工单管理权限 ====================
    /** 查看工单列表 */
    public static final String WORKORDER_VIEW = "workorder:view";
    /** 创建工单 */
    public static final String WORKORDER_CREATE = "workorder:create";
    /** 派发工单 */
    public static final String WORKORDER_DISPATCH = "workorder:dispatch";
    /** 开始工单 */
    public static final String WORKORDER_START = "workorder:start";
    /** 完成工单 */
    public static final String WORKORDER_COMPLETE = "workorder:complete";
    /** 取消工单 */
    public static final String WORKORDER_CANCEL = "workorder:cancel";

    // ==================== 报表权限 ====================
    /** 查看报表 */
    public static final String REPORT_VIEW = "report:view";

    // ==================== 仪表盘权限 ====================
    /** 查看仪表盘 */
    public static final String DASHBOARD_VIEW = "dashboard:view";

    private PermissionConstants() {
        // 私有构造函数，防止实例化
    }
}
