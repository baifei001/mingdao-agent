package com.mingdao.agent.core.field;

import com.mingdao.agent.common.enums.ErrorCode;
import com.mingdao.agent.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 明道云38种字段类型注册中心实现
 */
@Slf4j
@Component
public class FieldTypeRegistryImpl implements FieldTypeRegistry {

    private final Map<Integer, FieldType> byId = new ConcurrentHashMap<>();
    private final Map<String, FieldType> byName = new ConcurrentHashMap<>();

    /**
     * 初始化所有38种明道云字段类型
     * 参考 hap-auto-maker 项目的字段类型定义
     */
    @jakarta.annotation.PostConstruct
    public void init() {
        // 单行文本
        register(new FieldType(1, "单行文本", FieldType.FieldTypeCategory.TEXT, "单行文本输入", Map.of("maxLength", 500)));
        // 多行文本
        register(new FieldType(2, "多行文本", FieldType.FieldTypeCategory.TEXT, "多行文本输入", Map.of("maxLength", 2000)));
        // 数字
        register(new FieldType(3, "数字", FieldType.FieldTypeCategory.NUMBER, "数字类型", Map.of("decimal", 2)));
        // 货币
        register(new FieldType(4, "货币", FieldType.FieldTypeCategory.NUMBER, "货币金额", Map.of("currency", "CNY")));
        // 电话
        register(new FieldType(5, "电话", FieldType.FieldTypeCategory.TEXT, "电话号码", Map.of()));
        // 邮件
        register(new FieldType(6, "邮件", FieldType.FieldTypeCategory.TEXT, "电子邮件地址", Map.of()));
        // 日期
        register(new FieldType(7, "日期", FieldType.FieldTypeCategory.DATE, "日期选择", Map.of("format", "yyyy-MM-dd")));
        // 时间
        register(new FieldType(8, "时间", FieldType.FieldTypeCategory.DATE, "时间选择", Map.of("format", "HH:mm")));
        // 日期时间
        register(new FieldType(9, "日期时间", FieldType.FieldTypeCategory.DATE, "日期时间选择", Map.of("format", "yyyy-MM-dd HH:mm")));
        // 单选
        register(new FieldType(10, "单选", FieldType.FieldTypeCategory.SELECT, "单选下拉", Map.of()));
        // 多选
        register(new FieldType(11, "多选", FieldType.FieldTypeCategory.SELECT, "多选下拉", Map.of()));
        // 下拉框
        register(new FieldType(12, "下拉框", FieldType.FieldTypeCategory.SELECT, "下拉选择", Map.of()));
        // 级联选择
        register(new FieldType(13, "级联选择", FieldType.FieldTypeCategory.SELECT, "级联选择器", Map.of()));
        // 单选按钮
        register(new FieldType(14, "单选按钮", FieldType.FieldTypeCategory.SELECT, "单选按钮组", Map.of()));
        // 复选框
        register(new FieldType(15, "复选框", FieldType.FieldTypeCategory.SELECT, "复选框组", Map.of()));
        // 地址
        register(new FieldType(16, "地址", FieldType.FieldTypeCategory.TEXT, "地址信息", Map.of()));
        // 关联表
        register(new FieldType(17, "关联表", FieldType.FieldTypeCategory.RELATION, "关联其他工作表", Map.of()));
        // 成员
        register(new FieldType(18, "成员", FieldType.FieldTypeCategory.OTHER, "成员选择", Map.of()));
        // 附件
        register(new FieldType(19, "附件", FieldType.FieldTypeCategory.ATTACHMENT, "文件附件", Map.of()));
        // 关联汇总
        register(new FieldType(20, "关联汇总", FieldType.FieldTypeCategory.FORMULA, "关联表数据汇总", Map.of()));
        // 公式
        register(new FieldType(21, "公式", FieldType.FieldTypeCategory.FORMULA, "计算公式", Map.of()));
        // 自增ID
        register(new FieldType(22, "自增ID", FieldType.FieldTypeCategory.SYSTEM, "自动编号", Map.of()));
        // 创建人
        register(new FieldType(23, "创建人", FieldType.FieldTypeCategory.SYSTEM, "记录创建人", Map.of()));
        // 创建时间
        register(new FieldType(24, "创建时间", FieldType.FieldTypeCategory.SYSTEM, "记录创建时间", Map.of()));
        // 修改人
        register(new FieldType(25, "修改人", FieldType.FieldTypeCategory.SYSTEM, "最后修改人", Map.of()));
        // 修改时间
        register(new FieldType(26, "修改时间", FieldType.FieldTypeCategory.SYSTEM, "最后修改时间", Map.of()));
        // 子表
        register(new FieldType(27, "子表", FieldType.FieldTypeCategory.OTHER, "子表单", Map.of()));
        // 身份证号
        register(new FieldType(28, "身份证号", FieldType.FieldTypeCategory.TEXT, "身份证号码", Map.of()));
        // 手机号
        register(new FieldType(29, "手机号", FieldType.FieldTypeCategory.TEXT, "手机号码", Map.of()));
        // 评分
        register(new FieldType(30, "评分", FieldType.FieldTypeCategory.NUMBER, "评分组件", Map.of("max", 5)));
        // 证件号
        register(new FieldType(31, "证件号", FieldType.FieldTypeCategory.TEXT, "各类证件号码", Map.of()));
        // 网页地址
        register(new FieldType(32, "网页地址", FieldType.FieldTypeCategory.TEXT, "URL链接", Map.of()));
        // 邮箱地址
        register(new FieldType(33, "邮箱地址", FieldType.FieldTypeCategory.TEXT, "邮箱地址", Map.of()));
        // 金额
        register(new FieldType(34, "金额", FieldType.FieldTypeCategory.NUMBER, "金额数字", Map.of("currency", "CNY")));
        // 文本组合
        register(new FieldType(35, "文本组合", FieldType.FieldTypeCategory.TEXT, "组合文本显示", Map.of()));
        // 当前用户
        register(new FieldType(36, "当前用户", FieldType.FieldTypeCategory.SYSTEM, "当前操作用户", Map.of()));
        // 选人组件
        register(new FieldType(37, "选人组件", FieldType.FieldTypeCategory.OTHER, "人员选择", Map.of()));
        // 邮寄地址
        register(new FieldType(38, "邮寄地址", FieldType.FieldTypeCategory.TEXT, "邮寄地址信息", Map.of()));

        log.info("已注册 {} 种明道云字段类型", byId.size());
    }

    @Override
    public void register(FieldType fieldType) {
        byId.put(fieldType.id(), fieldType);
        byName.put(fieldType.name(), fieldType);
    }

    @Override
    public Optional<FieldType> findById(int id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public Optional<FieldType> findByName(String name) {
        return Optional.ofNullable(byName.get(name));
    }

    @Override
    public List<FieldType> getAll() {
        return new ArrayList<>(byId.values());
    }

    @Override
    public Object convertDefinition(Object sourceDef, int sourceTypeId, int targetTypeId) {
        // 同类型直接返回
        if (sourceTypeId == targetTypeId) {
            return sourceDef;
        }
        // 跨类型转换逻辑（简化版，保留原始字段定义结构）
        log.warn("字段类型转换: {} -> {}，保留原始定义", sourceTypeId, targetTypeId);
        return sourceDef;
    }

    @Override
    public boolean isCompatible(int sourceTypeId, int targetTypeId) {
        if (sourceTypeId == targetTypeId) {
            return true;
        }
        Optional<FieldType> source = findById(sourceTypeId);
        Optional<FieldType> target = findById(targetTypeId);
        if (source.isEmpty() || target.isEmpty()) {
            return false;
        }
        // 同类别字段互相兼容
        return source.get().category() == target.get().category();
    }
}
