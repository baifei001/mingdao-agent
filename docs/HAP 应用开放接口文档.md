# HAP 应用开放接口文档

## 概述

应用开放接口文档提供了一个简单的方法来实现实现应用数据和任何外部数据的集成。API 严格遵循 REST 语义，使用 JSON 编码对象，并依赖标准 HTTP 代码来指示操作结果。

## 请求格式

- 对于 `GET` 请求，所有参数通过拼接在 URL 之后传递。
- 对于 `POST` / `PUT` / `PATCH` / `DELETE` 请求，请求的主体必须是 JSON 格式，而且 HTTP header 的 Content-Type 需要设置为 application/json。

## 响应格式

- 所有响应的 HTTP 状态码都是 200。
- 响应的 Content-Type 为 application/json。
- 响应的 body 是 JSON 格式。

## 字段类型对照表

| Type            | Code     | 描述              | 允许API 创建 | 允许API 查询 | 支持的筛选运算符                                             |
| :-------------- | :------- | :---------------- | :----------- | :----------- | :----------------------------------------------------------- |
| Text            | 2        | 文本              | ✓            | ✓            | `eq`、`ne`、`contains`、`concurrent`、`notcontains`、`startswith`、`notstartswith`、`endswith`、`notendswith`、`isempty`、`isnotempty` |
| PhoneNumber     | 3        | 手机              | -            | ✓            | `eq`、`ne`、`contains`、`concurrent`、`notcontains`、`startswith`、`notstartswith`、`endswith`、`notendswith`、`isempty`、`isnotempty` |
| LandlinePhone   | 4        | 座机              | -            | ✓            | `eq`、`ne`、`contains`、`concurrent`、`notcontains`、`startswith`、`notstartswith`、`endswith`、`notendswith`、`isempty`、`isnotempty` |
| Email           | 5        | 邮箱              | -            | ✓            | `eq`、`ne`、`contains`、`concurrent`、`notcontains`、`startswith`、`notstartswith`、`endswith`、`notendswith`、`isempty`、`isnotempty` |
| Number          | 6        | 数值              | ✓            | ✓            | `eq`、`ne`、`gt`、`lt`、`ge`、`le`、`between`、`notbetween`、`isempty`、`isnotempty` |
| Certificate     | 7        | 证件              | -            | ✓            | `eq`、`ne`、`contains`、`concurrent`、`notcontains`、`startswith`、`notstartswith`、`endswith`、`notendswith`、`isempty`、`isnotempty` |
| Currency        | 8        | 金额              | -            | ✓            | `eq`、`ne`、`gt`、`lt`、`ge`、`le`、`between`、`notbetween`、`isempty`、`isnotempty` |
| SingleSelect    | 9        | 单选              | ✓            | ✓            | `eq`、`ne`、`in`、`notin`、`isempty`、`isnotempty`           |
| MultipleSelect  | 10       | 多选              | ✓            | ✓            | `eq`、`ne`、`in`、`notin`、`concurrent`、`isempty`、`isnotempty` |
| Dropdown        | 11       | 下拉              | -            | ✓            | `eq`、`ne`、`in`、`notin`、`isempty`、`isnotempty`           |
| Attachment      | 14       | 附件              | ✓            | ✓            | `isempty`、`isnotempty`                                      |
| Date            | 15       | 日期              | ✓            | ✓            | `between`、`notbetween`                                      |
| DateTime        | 16       | 时间              | ✓            | ✓            | `between`、`notbetween`                                      |
| Region          | 19/23/24 | 地区              | -            | ✓            | `eq`、`ne`、`between`、`notbetween`、`in`、`isempty`、`isnotempty` |
| DynamicLink     | 21       | 自由链接          | -            | ✓            | `isempty`、`isnotempty`                                      |
| Divider         | 22       | 分段              | -            | -            | -                                                            |
| AmountInWords   | 25       | 大写金额          | -            | ✓            | `eq`、`ne`、`gt`、`lt`、`ge`、`le`、`between`、`notbetween`、`isempty`、`isnotempty` |
| Collaborator    | 26       | 成员              | ✓            | ✓            | `eq`、`ne`、`in`、`notin`、`concurrent`、`isempty`、`isnotempty` |
| Department      | 27       | 部门              | -            | ✓            | `eq`、`ne`、`between`、`notbetween`、`in`、`notin`、`concurrent`、`isempty`、`isnotempty` |
| Rating          | 28       | 等级              | -            | ✓            | `eq`、`ne`、`gt`、`lt`、`ge`、`le`、`between`、`notbetween`、`isempty`、`isnotempty` |
| Relation        | 29       | 关联记录          | ✓            | ✓            | `eq`、`ne`、`in`、`notin`、`concurrent`、`isempty`、`isnotempty` |
| Lookup          | 30       | 他表字段          | -            | ✓            | -                                                            |
| Formula         | 31       | 公式              | -            | ✓            | `eq`、`ne`、`gt`、`lt`、`ge`、`le`、`between`、`notbetween`、`isempty`、`isnotempty` |
| Concatenate     | 32       | 文本拼接          | -            | ✓            | `eq`、`ne`、`contains`、`concurrent`、`notcontains`、`startswith`、`notstartswith`、`endswith`、`notendswith`、`isempty`、`isnotempty` |
| AutoNumber      | 33       | 自动编号          | -            | ✓            | `eq`、`ne`、`contains`、`concurrent`、`notcontains`、`startswith`、`notstartswith`、`endswith`、`notendswith`、`isempty`、`isnotempty` |
| SubTable        | 34       | 子表              | -            | ✓            | `isempty`、`isnotempty`                                      |
| CascadingSelect | 35       | 级联选择          | -            | ✓            | `eq`、`ne`、`between`、`notbetween`、`isempty`、`isnotempty` |
| Checkbox        | 36       | 检查框            | -            | ✓            | `isempty`、`isnotempty`                                      |
| Rollup          | 37       | 汇总              | -            | ✓            | `eq`、`ne`、`gt`、`lt`、`ge`、`le`、`between`、`notbetween`、`isempty`、`isnotempty` |
| DateFormula     | 38       | 公式（日期）      | -            | ✓            | -                                                            |
| CodeScan        | 39       | 扫码              | -            | ✓            | -                                                            |
| Location        | 40       | 定位              | -            | ✓            | `isempty`、`isnotempty`                                      |
| RichText        | 41       | 富文本            | -            | ✓            | `isempty`、`isnotempty`                                      |
| Signature       | 42       | 签名              | -            | ✓            | `isempty`、`isnotempty`                                      |
| OCR             | 43       | 文字识别          | -            | ✓            | -                                                            |
| Role            | 44       | 角色              | -            | ✓            | -                                                            |
| Embed           | 45       | 嵌入              | -            | -            | -                                                            |
| Time            | 46       | 时间              | ✓            | ✓            | `between`、`notbetween`                                      |
| Barcode         | 47       | 条码              | -            | ✓            | -                                                            |
| OrgRole         | 48       | 组织角色          | -            | ✓            | `eq`、`ne`、`in`、`notin`、`concurrent`、`isempty`、`isnotempty` |
| Button          | 49       | API查询(按钮)     | -            | -            | -                                                            |
| APIQuery        | 50       | API查询(下拉)     | -            | -            | -                                                            |
| QueryRecord     | 51       | 查询记录          | -            | -            | -                                                            |
| Section         | 52       | 标签页            | -            | -            | -                                                            |
| FunctionFormula | 53       | 函数公式          | -            | ✓            | -                                                            |
| CustomField     | 54       | 自定义字段        | -            | -            | -                                                            |
| Array           | 10000003 | 数组 (工作流)     | -            | -            | -                                                            |
| Object          | 10000006 | 对象 (工作流)     | -            | -            | -                                                            |
| SimpleArray     | 10000007 | 普通数组 (工作流) | -            | -            | -                                                            |
| ObjectArray     | 10000008 | 对象数组 (工作流) | -            | -            | -                                                            |

## API 使用指南

本文档主要说明工作表和行记录相关接口的推荐使用方式与调用规范，帮助你按场景完成结构设计、数据写入和结构变更。

**1. API 使用技巧**

1. 创建关联表/子表的流程
   - 先创建目标实体表，再给主表新增字段。
   - 关联字段与子表字段都依赖 `dataSource`，必须先有目标工作表。
2. 新增/更新行记录流程
   - 先获取工作表结构，确认字段 `id`、选项 `key`、关联字段类型。
   - 涉及关联字段时，先拿到目标记录 `rowId`，再写入主记录。
3. 附件字段值
   - 附件字段支持写入 URL 和 base64
4. 编辑选项集
   - 编辑选项集时，option 的 key 为空视为新增选项。

**2. 创建基础工作表**

适合先搭一张能跑起来的表，包含：

- 标题
- 数值
- 单选
- 多选
- 附件
- 日期
- 时间
- 日期时间
- 成员

使用接口： [新建工作表](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/worksheet/operation/createWorksheet)

示例：

```json
{
  "name": "合同管理",
  "alias": "contracts",
  "fields": [
    {
      "name": "合同名称",
      "alias": "title",
      "type": "Text",
      "isTitle": true,
      "required": true
    },
    {
      "name": "合同金额",
      "alias": "amount",
      "type": "Number",
      "precision": 2
    },
    {
      "name": "状态",
      "alias": "status_option",
      "type": "SingleSelect",
      "options": [
        { "value": "待处理", "index": 1 },
        { "value": "已完成", "index": 2 }
      ]
    },
    {
      "name": "标签",
      "alias": "tag_set",
      "type": "MultipleSelect",
      "options": [
        { "value": "重点", "index": 1 },
        { "value": "续签", "index": 2 },
        { "value": "归档", "index": 3 }
      ]
    },
    {
      "name": "附件资料",
      "alias": "attachment_docs",
      "type": "Attachment"
    },
    {
      "name": "签约日期",
      "alias": "biz_date",
      "type": "Date",
      "subType": "3"
    },
    {
      "name": "时间",
      "alias": "biz_time",
      "type": "Time",
      "subType": "6"
    },
    {
      "name": "更新时间",
      "alias": "biz_datetime",
      "type": "DateTime",
      "subType": "6"
    },
    {
      "name": "成员",
      "alias": "owner_user",
      "type": "Collaborator",
      "subType": "0"
    }
  ]
}
复制
```

**3. 更新工作表结构**

更新工作表之前，建议先获取结构，确认字段 `id`、字段类型和选项值。

先调用接口： [获取工作表结构信息](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/worksheet/operation/getWorksheetStructure)，再调用接口： [更新工作表结构](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/worksheet/operation/updateWorksheet)

然后再做结构修改。

**3.1 新增字段**

使用接口： [更新工作表结构](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/worksheet/operation/updateWorksheet)

```json
{
  "addFields": [
    {
      "name": "附件资料",
      "alias": "attachment_docs",
      "type": "Attachment"
    },
    {
      "name": "优先级",
      "alias": "priority_level",
      "type": "Rating",
      "max": 5
    }
  ]
}
复制
```

**3.2 编辑字段**

使用接口： [更新工作表结构](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/worksheet/operation/updateWorksheet)

```json
{
  "editFields": [
    {
      "id": "{field_id}",
      "name": "优先级（新版）"
    }
  ]
}
复制
```

**3.3 删除字段**

使用接口： [更新工作表结构](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/worksheet/operation/updateWorksheet)

```json
{
  "removeFields": [
    "{field_id}"
  ]
}
复制
```

**4. 给工作表补充关联字段**

如果业务里有“客户 -> 合同”“项目 -> 任务”这种关系，建议拆成两步：

1. 先创建被关联表
2. 再在主表新增关联字段

**3.1 先创建被关联表**

使用接口： [新建工作表](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/worksheet/operation/createWorksheet)

```json
{
  "name": "客户表",
  "alias": "customers",
  "fields": [
    {
      "name": "客户名称",
      "alias": "name",
      "type": "Text",
      "isTitle": true,
      "required": true
    }
  ]
}
复制
```

**3.2 在主表新增单条关联字段**

使用接口： [更新工作表结构](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/worksheet/operation/updateWorksheet)

```json
{
  "addFields": [
    {
      "name": "客户",
      "alias": "customer_ref",
      "type": "Relation",
      "dataSource": "{customer_worksheet_id}",
      "subType": "1"
    }
  ]
}
复制
```

**3.3 在主表新增多条关联字段**

如果一条记录要关联多条数据，把 `subType` 改成 `2`：

使用接口： [更新工作表结构](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/worksheet/operation/updateWorksheet)

```json
{
  "addFields": [
    {
      "name": "相关客户",
      "alias": "customer_refs",
      "type": "Relation",
      "dataSource": "{customer_worksheet_id}",
      "subType": "2"
    }
  ]
}
复制
```

**5. 给工作表补充子表字段**

子表和关联字段一样，都需要先有目标实体表（`dataSource`），再通过“更新工作表”新增。

推荐顺序：

1. 先创建子表源工作表
2. 再给主表新增子表字段

先调用接口： [新建工作表](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/worksheet/operation/createWorksheet)，再调用接口： [更新工作表结构](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/worksheet/operation/updateWorksheet)

示例：

```json
{
  "addFields": [
    {
      "name": "明细子表",
      "alias": "detail_items",
      "type": "SubTable",
      "dataSource": "{detail_worksheet_id}",
      "subType": "2"
    }
  ]
}
复制
```

**6. 新增和更新行记录**

新增或更新记录前，建议先获取工作表结构。

先调用接口： [获取工作表结构信息](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/worksheet/operation/getWorksheetStructure)

原因是：

- 你要确认字段别名
- 如果有选项字段，你需要先知道选项 key
- 如果有关联字段，你要先拿到被关联记录的 `rowId`

**6.1 新增基础行记录**

使用接口： [新建行记录](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/record/operation/createRecord)

示例：

```json
{
  "fields": [
    { "id": "title", "value": "合同 A" },
    { "id": "amount", "value": "5200.00" },
    { "id": "biz_date", "value": "2026-03-26" },
    { "id": "biz_datetime", "value": "2026-03-26 11:22:33" },
    { "id": "priority_level", "value": "2" }
  ]
}
复制
```

**6.2 新增带关联的行记录**

先调用接口： [获取行记录列表](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/record/operation/getRecordList)，再调用接口： [新建行记录](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/record/operation/createRecord)

如果一条记录要关联另一张表，推荐先查到目标记录，再写主记录。

写入单条关联时，可以直接传目标记录的 `rowId`：

```json
{
  "fields": [
    { "id": "title", "value": "合同 B" },
    { "id": "customer_ref", "value": "{customer_row_id}" }
  ]
}
复制
```

如果还要写负责人：

```json
{
  "fields": [
    { "id": "title", "value": "合同 C" },
    { "id": "owner_user", "value": "{user_account_id}" },
    { "id": "customer_ref", "value": "{customer_row_id}" }
  ]
}
复制
```

**6.3 更新行记录**

使用接口： [更新行记录](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/record/operation/updateRecord)

示例：

```json
{
  "fields": [
    { "id": "owner_user", "value": "{user_account_id}" },
    { "id": "customer_ref", "value": "{customer_row_id}" },
    { "id": "priority_level", "value": "5" }
  ]
}
复制
```

**6.4 更新附件字段**

使用接口： [更新行记录](https://apidoc.mingdao.com/application/zh-Hans/?ts=1778890569538&theme=light#tag/record/operation/updateRecord)

如果要追加附件，可以这样写（支持 URL / base64）：

```json
{
  "fields": [
    {
      "id": "attachment_docs",
      "type": "1",
      "value": [
        {
          "name": "file-url.png",
          "url": "https://example.com/file.png"
        },
        {
          "name": "file-base64.png",
          "url": "iVBORw0KGgoAAAANSUhEUgAAAAUA"
        }
      ]
    }
  ]
}
复制
```

## 筛选器使用指南

### 注意事项

1. **嵌套限制**: 最多支持两层嵌套（group -> group -> condition）
2. **children 类型一致性**: 一个`group`的`children`只能全是`group`或全是`condition`，不能混合
3. **logic 必需**: 当`type`为`group`时，`logic`字段必须指定为`AND`或`OR`
4. **为空运算符**: 使用`isempty`和`isnotempty`时不需要提供`value`字段
5. **数组值**: 某些运算符需要数组形式的值（如`between`、`in`、`contains`、`concurrent`、`belongsto`等）
6. **选项型字段**: 所有的选项型字段（单选、多选）需要把对应`option`的`key`值放到数组中作为`value`，使用数组值运算符
7. **关联记录**: 关联的记录的筛选需要先查询到对应的`record_id`，再以数组值规则进行筛选

### 筛选器结构

#### 基本语法

```typescript
Filter = {
  type: 'group' | 'condition';
  // 当 type 为 'group' 时的字段
  logic?: 'AND' | 'OR';
  children?: Filter[]; // 只能全是group或全是condition，不能混合使用。最多只能使用两层children
  // 当 type 为 'condition' 时的字段
  field?: string; // 字段ID或别名
  operator?: FilterOperator; // 运算符
  value?: any; // 值（字符串、数值、数组）
}
复制
```

### 支持的运算符

#### 比较运算符

| 运算符          | 描述         | 示例值                           |
| :-------------- | :----------- | :------------------------------- |
| `eq`            | 等于         | `"Beijing"` 或 `["<targetid>"]`  |
| `ne`            | 不等于       | `"London"` 或 `["<targetid>"]`   |
| `gt`            | 大于         | `20` 或 `"2025-02-06 00:00:00"`  |
| `ge`            | 大于等于     | `10`                             |
| `lt`            | 小于         | `20`                             |
| `le`            | 小于等于     | `100`                            |
| `in`            | 是其中一个   | `["value1", "value2"]`           |
| `notin`         | 不是任意一个 | `["value1", "value2"]`           |
| `contains`      | 包含         | `"Ch"` 或 `["销售部", "市场部"]` |
| `notcontains`   | 不包含       | `"Ch"` 或 `["销售部", "市场部"]` |
| `concurrent`    | 同时包含     | `["<id1>", "<id2>"]`             |
| `belongsto`     | 属于         | `["<departmentid>"]`             |
| `notbelongsto`  | 不属于       | `["<departmentid>"]`             |
| `startswith`    | 开头是       | `"张"`                           |
| `notstartswith` | 开头不是     | `"李"`                           |
| `endswith`      | 结尾是       | `"公司"`                         |
| `notendswith`   | 结尾不是     | `"有限公司"`                     |
| `between`       | 在范围内     | `["2025-01-01", "2025-01-31"]`   |
| `notbetween`    | 不在范围内   | `["10", "20"]`                   |

#### 为空运算符

| 运算符       | 描述   | 备注              |
| :----------- | :----- | :---------------- |
| `isempty`    | 为空   | 不需要 value 字段 |
| `isnotempty` | 不为空 | 不需要 value 字段 |

#### 特殊AccountID

| ID            | 说明     |
| :------------ | :------- |
| user-self     | 当前用户 |
| user-sub      | 下属     |
| user-workflow | 工作流   |
| user-api      | API      |

### 使用示例

#### 示例 1: 筛选条件

查询所有1月份入职的姓"张"的职员：

```json
{
  "type": "group",
  "logic": "AND",
  "children": [
    {
      "type": "condition",
      "field": "name",
      "operator": "startswith",
      "value": ["张"]
    },
    {
      "type": "condition",
      "field": "onboard_date",
      "operator": "between",
      "value": ["2025-01-01", "2025-01-31"]
    }
  ]
}
复制
```

#### 示例 2: 条件组

查询华北区市场部和销售部所有1月份入职的姓"张"的职员：

```json
{
  "type": "group",
  "logic": "AND",
  "children": [
    {
      "type": "group", 
      "logic": "AND",
      "children": [
        {
          "type": "condition",
          "field": "name",
          "operator": "startswith",
          "value": ["张"]
        },
        {
          "type": "condition",
          "field": "onboard_date",
          "operator": "between",
          "value": ["2025-01-01", "2025-01-31"]
        }
      ]
    },
    {
      "type": "group",
      "logic": "OR",
      "children": [
        {
          "type": "condition",
          "field": "department_name",
          "operator": "contains",
          "value": ["销售部", "市场部"]
        },
        {
          "type": "condition",
          "field": "department_id",
          "operator": "belongsto",
          "value": ["华北区ID"]
        }
      ]
    }
  ]
}
```

## 错误码说明

| 错误码 | 说明                   |
| :----- | :--------------------- |
| 0      | 失败                   |
| 1      | 成功                   |
| 51     | 请求限流               |
| 10000  | 拒绝访问ip受限         |
| 10001  | 参数错误               |
| 10002  | 参数值错误             |
| 10005  | 数据操作无权限         |
| 10006  | 数据已存在             |
| 10007  | 数据不存在或已经删除   |
| 10101  | 令牌不存在             |
| 10102  | 签名不合法             |
| 10105  | 用户访问令牌失效       |
| 10106  | 用户访问组织令牌受限   |
| 100005 | 字段值重复             |
| 100006 | 选项数量已达上限       |
| 100007 | 附件数量已达上限       |
| 430013 | 应用未找到工作表       |
| 430014 | 工作表字段权限不足     |
| 430017 | 应用附件上传量不足     |
| 430018 | 草稿箱记录数量已达上限 |
| 430019 | 必填字段值为空         |
| 430020 | 子表数据错误           |
| 430021 | 数据不满足业务规则     |
| 430022 | 工作表不存在           |
| 90000  | 请求次数超出限制       |
| 99999  | 数据操作异常           |

### OAuth 相关错误码

| 分类               | error_code | error_msg                        | 说明                                                         |
| :----------------- | :--------- | :------------------------------- | :----------------------------------------------------------- |
| Token 与授权状态类 | 600100     | access token 无效或已过期        | token 不存在、过期、签名非法                                 |
| Token 与授权状态类 | 600101     | 授权已失效，请重新授权           | 授权被终止 / scope 变更后未重新授权                          |
| Token 与授权状态类 | 600102     | refresh token 无效或已失效       | refresh token 已失效、被吊销、不可再使用                     |
| Token 与授权状态类 | 600103     | refresh token 不可再换取新 token | 授权已终止或应用状态不可用                                   |
| Token 与授权状态类 | 600104     | 授权不存在                       | 使用了不存在的授权关系                                       |
| 应用状态相关       | 600300     | 集成应用已被停用                 | 应用处于 Disable 状态                                        |
| 应用状态相关       | 600302     | 集成应用不可用                   | 泛化兜底（状态异常）                                         |
| Scope / 权限相关   | 600311     | 请求的权限范围非法               | 请求了未配置或不存在的 scope                                 |
| Scope / 权限相关   | 600312     | 权限已变更，请重新授权           | 应用 scope 发生变化                                          |
| 用户权限不足       | 600320     | 当前用户无权限执行该操作         | Token 有能力，但“这个用户”无权操作该资源；例如用户不在该组织 / 项目 / 空间、用户角色不允许该操作、数据行 / 字段级权限不足 |
| 授权流程相关       | 600000     | 授权请求参数错误                 | authorize / token 请求参数不合法                             |
| 授权流程相关       | 600001     | redirect_uri 不匹配              | 回调地址与配置不一致                                         |
| 授权流程相关       | 600002     | 授权码无效或已使用               | code 不存在、过期或已消费                                    |
| 授权流程相关       | 600003     | 授权请求已被取消                 | 用户在授权页取消                                             |
| 授权流程相关       | 600004     | 授权状态校验失败                 | state 校验失败                                               |
| 应用凭证相关       | 600112     | 凭证无效                         | client_id 或者 client_secret 错误                            |
| 应用凭证相关       | 600113     | client IP 不在白名单             | 命中 IP 白名单限制                                           |

## 应用

## 获取应用信息

获取应用信息，包含应用下分组、工作表、自定义页面信息

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功          |
| ------------------------------------------------------------ | ---------------------------- |
| error_code                                                   | integer错误代码              |
| error_msg                                                    | string错误消息               |
| data                                                         | object (appInfo)应用详细信息 |
| organizationIdstring组织 idappIdstring应用IDnamestring应用名称iconUrlstring图标地址colorstring颜色descstring应用说明remarkstring应用描述sectionsArray of objects (appSection)分组信息Array idrequiredstring应用分组idnamerequiredstring分组名称itemsrequiredArray of objects (appItem)分组下应用项信息Array idrequiredstring应用项idnamerequiredstring应用项名称typerequiredinteger应用项类型，0:工作表、1:自定义页面、2：子分组iconUrlrequiredstring应用项图标地址statusrequiredinteger状态aliasrequiredstring别名notesrequiredstring开发者备注childSectionsrequiredArray of objects or null子分组信息Array idrequiredstring子分组idnamerequiredstring子分组名称itemsrequiredArray of objects (appItem) |                              |

get/v3/app

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"organizationId": "28447959-cf7f-4ae9-XXXXXXXXXXXXXXX",
"appId": "b55d6ceb-b69a-44f0-a011-XXXXXXXXXXXXXXX",
"name": "客户关系管理",
"iconUrl": "https://fp1.example.cn/customIcon/sys_13_1_shop.svg",
"color": "#3054EB",
"desc": "",
"sections": [
{
"id": "676910ae3e6f2583f5d3edd5",
"name": "驾驶舱",
"items": [
{}],
"childSections": [ ]}]},
"success": true}
```

## 创建应用项分组

批量创建应用项分组，用于对应用下的工作表和自定义页面进行归组展示

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/jsonrequired

| parentId                                                 | string上级分组 id，可选；不传或传空字符串表示根目录 |
| -------------------------------------------------------- | --------------------------------------------------- |
| sectionsrequired                                         | Array of objects待创建的分组列表                    |
| Array iconstring分组图标，可选namerequiredstring分组名称 |                                                     |

### Responses

##### Response Schema: application/json

| success                                          | boolean是否调用成功                                      |
| ------------------------------------------------ | -------------------------------------------------------- |
| error_code                                       | integer错误代码                                          |
| error_msg                                        | string错误消息                                           |
| data                                             | object (batchCreateSectionsResult)批量创建应用项分组结果 |
| sectionIdsArray of strings成功创建的分组 id 列表 |                                                          |

post/v3/app/sections/batchCreate

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"parentId": "",
"sections": [
{
"icon": "8_4_folder",
"name": "测试新增的分组"}]}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"success": true,
"error_code": 1,
"data": {
"sectionIds": [
"676910ae3e6f2583f5d3edd5"]}}
```

## 工作表

## 获取工作表列表

获取应用下的所有工作表或者指定的工作表列表

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/jsonrequired

| responseFormat | stringDefault: "json"Enum: "json" "md"json：返回 JSON，md：返回 md 文本(更省 token)。默认为 json |
| -------------- | ------------------------------------------------------------ |
| worksheets     | Array of strings指定返回工作表 id，填入后返回数据中只包含这些工作表信息 |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功              |
| ------------------------------------------------------------ | -------------------------------- |
| error_code                                                   | integer错误代码                  |
| error_msg                                                    | string错误消息                   |
| data                                                         | Array of objects (worksheetList) |
| Array idstring工作表IDnamestring工作表名称remarkstring工作表备注 |                                  |

post/v3/app/worksheets/list

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"responseFormat": "json",
"worksheets": [
"string"]}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"success": true,
"error_code": 0,
"error_msg": "string",
"data": [
{
"id": "string",
"name": "string",
"remark": "string"}]}
```

## 新建工作表

创建工作表，目前支持字段类型有Text|Number|SingleSelect|MultipleSelect|Date|DateTime|Collaborator|Relation|Attachment

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/json

| namerequired                                                 | string工作表名称               |
| ------------------------------------------------------------ | ------------------------------ |
| alias                                                        | string工作表别名               |
| remark                                                       | string工作表描述               |
| sectionId                                                    | string分组 id                  |
| fieldsrequired                                               | Array of objects工作表字段信息 |
| Array namerequiredstring字段名称aliasstring字段别名remarkstring字段描述typerequiredstring字段类型isTitleboolean是否是标题字段requiredrequiredboolean是否必填isHiddenboolean是否隐藏isReadOnlyboolean是否只读isHiddenOnCreateboolean是否新增记录时隐藏isUniqueboolean是否唯一precisionintegertype=Number时，表示保留小数位（0-14）subTypestringtype=Collaborator时，表示成员数量，填入规则 0：单选,1：多选 type=Relation时，表示关联记录数量，填入规则 1：单条 2：多条 type=Time时，表示时间1：时.分 ，6：时.分.秒 type=Date\|DateTime时，表示日期：5：年 4：年月 3：年月日 2：年月日时 1：年月日时分 6：年月日时分秒optionsArray of objectstype=SingleSelect\|MultipleSelect时传入， 11:单选,10:多选时填入Array valuerequiredstring选项名称indexrequiredinteger选项排序maxintegertype=Rating时传入，表示等级最大值，填入规则（0-10）dataSourcestringtype=Relation时传入关联表 id，表示关联表 idrelationobjecttype=Relation时传入，关联字段字段 配置项showFieldsArray of strings展示字段bidirectionalboolean是否为双向关联 true：双向，false：单向 |                                |

### Responses

##### Response Schema: application/json

| success                   | boolean是否调用成功                  |
| ------------------------- | ------------------------------------ |
| error_code                | integer错误代码                      |
| error_msg                 | string错误消息                       |
| data                      | object (worksheetInfo)工作表创建结果 |
| worksheetIdstring工作表ID |                                      |

post/v3/app/worksheets

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"name": "测试新建工作表",
"sectionId": "",
"fields": [
{
"name": "文本",
"alias": "",
"type": "2",
"required": true,
"isTitle": true},
{
"name": "数值",
"alias": "",
"type": "6",
"precision": 2,
"required": true},
{
"name": "单选",
"alias": "",
"type": "11",
"options": [
{
"value": "选项名称1",
"index": 1},
{
"value": "选项名称2",
"index": 2}],
"required": true}]}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"worksheetId": "worksheet123"},
"success": true}
```

## 获取工作表结构信息

获取工作表配置及其字段信息

##### path Parameters

| worksheet_idrequired | string工作表ID |
| -------------------- | -------------- |
|                      |                |

##### query Parameters

| responseFormat | stringDefault: "json"Enum: "json" "md"json：返回 JSON，md：返回 md 文本(更省 token, 仅返回部分重要字段)。默认为 json |
| -------------- | ------------------------------------------------------------ |
|                |                                                              |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功                       |
| ------------------------------------------------------------ | ----------------------------------------- |
| error_code                                                   | integer错误代码                           |
| error_msg                                                    | string错误消息                            |
| data                                                         | object (worksheetStructure)工作表结构信息 |
| worksheetIdstring工作表IDnamestring工作表名称aliasstring工作表别名descstring说明remarkstring描述fieldsArray of objects (worksheetField)字段列表Array idrequiredstring字段IDnamerequiredstring字段名称aliasstring字段别名remarkstring开发者备注descstring字段说明typerequiredstring字段类型requiredboolean默认值isHiddenboolean是否隐藏isReadOnlyboolean是否只读isHiddenOnCreateboolean or null是否新增记录时隐藏isUniqueboolean是否唯一isTitleboolean1：标题,0：非标题precisionintegertype=Number\|Currency时，表示保留小数位（0-14）subTypeintegertype=Collaborator时，表示成员数量，0：单选，1：多选type=Relation时，表示关联记录数量，1：单条，2：多条type=Time时，表示时间格式，1：时.分，6：时.分.秒type=Date\|DateTime时，表示日期格式，5：年，4：年月，3：年月日，2：年月日时，1：年月日时分，6：年月日relationobjecttype=Relation时传入，关联字段字段 配置项showFieldsArray of strings关联表展示字段bidirectionalboolean是否为双向关联 true：双向，false：单向optionsArray of objectstype=SingleSelect｜MultipleSelect时，表示选项信息Array keyrequiredstringvaluerequiredstringindexrequiredstringisDeletedrequiredstring是否删除maxintegertype=Rating时，表示等级最大值（0-10）dataSourcestringtype=Relation时，表示关联表IDsourceFieldstringtype=Relation时，表示关联字段ID，用于创建双向关联viewsArray of objects (worksheetView)视图列表Array idrequiredstring视图 IDnamerequiredstring视图 名称typerequiredstring视图类型 |                                           |

get/v3/app/worksheets/{worksheet_id}

### Response samples

- 200

Content type

application/json

Example

成功示例异常示例成功示例

Expand allCollapse all

```
{
"data": {
"worksheetId": "65dda1a5a608a40050774c72",
"name": "会员信息",
"alias": "",
"desc": "",
"remark": "",
"fields": [
{
"id": "632444f6182c34e9180b0676",
"name": "名称",
"alias": "",
"desc": "",
"type": "2",
"required": false,
"isHidden": false,
"isReadOnly": false,
"isHiddenOnCreate": false,
"isUnique": false,
"isTitle": true,
"remark": ""}],
"views": [
{
"id": "65dda1a5a608a40050774c8f",
"name": "全部",
"type": "0"}]},
"success": true}
```

## 更新工作表结构

更新工作表结构，包括新增、编辑、删除字段

##### path Parameters

| worksheet_idrequired | string工作表ID |
| -------------------- | -------------- |
|                      |                |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/jsonrequired

| name                                                         | string工作表名称                             |
| ------------------------------------------------------------ | -------------------------------------------- |
| alias                                                        | string工作表别名                             |
| remark                                                       | string工作表描述                             |
| sectionId                                                    | string分组ID                                 |
| addFields                                                    | Array of objects (fieldDefinition)新增的字段 |
| Array namerequiredstring字段名称typerequiredinteger字段类型aliasstring字段别名remarkstring字段描述descstring字段说明requiredbooleanDefault: false是否必填isTitlebooleanDefault: false是否为标题字段isHiddenbooleanDefault: false是否隐藏isReadOnlybooleanDefault: false是否只读isHiddenOnCreatebooleanDefault: false是否新增记录时隐藏isUniquebooleanDefault: false是否唯一precisioninteger [ 0 .. 14 ]保留小数位（0-14），字段类型为Number时传入subTypestring子类型配置：type=Collaborator时：成员数量，0：单选，1：多选type=Relation时：关联记录数量，1：单条，2：多条type=Time时：时间格式，1：时.分，6：时.分.秒type=Date\|DateTime时：日期格式，5：年，4：年月，3：年月日，2：年月日时，1：年月日时分，6：年月日时分秒optionsArray of objects选项信息，type=SingleSelect/MultipleSelect时填入Array valuerequiredstring选项名称indexrequiredinteger选项排序relationobjecttype=Relation时传入，关联字段字段 配置项showFieldsArray of strings关联表展示字段bidirectionalboolean是否为双向关联 true：双向，false：单向maxinteger [ 0 .. 10 ]等级最大值（0-10），type=Rating时传入dataSourcestring关联表ID，type=Relation时传入sourceFieldstring关联字段 ID ，适用于与dataSource表中已存在的单向关联字段创建双向关联。当 type=Relation 且dataSource不为空时传入，创建新关联时不需要传入 |                                              |
| editFields                                                   | Array of objects编辑的字段                   |
| Array idrequiredstring字段ID/别名namestring字段名称typeinteger字段类型aliasstring字段别名remarkstring字段描述descstring字段说明requiredbooleanDefault: false是否必填isTitlebooleanDefault: false是否为标题字段isHiddenbooleanDefault: false是否隐藏isReadOnlybooleanDefault: false是否只读isHiddenOnCreatebooleanDefault: false是否新增记录时隐藏isUniquebooleanDefault: false是否唯一precisioninteger [ 0 .. 14 ]保留小数位（0-14），type=Number时传入subTypestringtype=Collaborator时：成员数量，0：单选，1：多选type=Relation时：关联记录数量，1：单条，2：多条type=Time时：时间格式，1：时.分，6：时.分.秒type=Date\|DateTime时：日期格式，5：年，4：年月，3：年月日，2：年月日时，1：年月日时分，6：年月日时分秒optionsArray of objects选项信息，type=SingleSelect/MultipleSelect时填入Array valuerequiredstring选项名称indexrequiredinteger选项排序relationobjecttype=Relation时传入，关联字段字段 配置项showFieldsArray of strings关联表展示字段maxinteger [ 0 .. 10 ]等级最大值（0-10），type=Rating时传入dataSourcestring关联表ID，type=Relation时传入sourceFieldstring关联字段 ID ，适用于与dataSource表中已存在的单向关联字段创建双向关联。当 type=Relation 且dataSource不为空时传入，创建新关联时不需要传入 |                                              |
| removeFields                                                 | Array of strings删除的字段ID列表             |

### Responses

##### Response Schema: application/json

| success    | boolean是否调用成功 |
| ---------- | ------------------- |
| error_code | integer错误代码     |
| error_msg  | string错误消息      |
| data       | object空数据对象    |

post/v3/app/worksheets/{worksheet_id}

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"name": "string",
"alias": "string",
"remark": "string",
"sectionId": "string",
"addFields": [
{
"name": "string",
"type": 0,
"alias": "string",
"remark": "string",
"desc": "string",
"required": false,
"isTitle": false,
"isHidden": false,
"isReadOnly": false,
"isHiddenOnCreate": false,
"isUnique": false,
"precision": 14,
"subType": "string",
"options": [
{
"value": "string",
"index": 0}],
"relation": {
"showFields": [
"string"],
"bidirectional": true},
"max": 10,
"dataSource": "string",
"sourceField": "string"}],
"editFields": [
{
"id": "string",
"name": "string",
"type": 0,
"alias": "string",
"remark": "string",
"desc": "string",
"required": false,
"isTitle": false,
"isHidden": false,
"isReadOnly": false,
"isHiddenOnCreate": false,
"isUnique": false,
"precision": 14,
"subType": "string",
"options": [
{
"value": "string",
"index": 0}],
"relation": {
"showFields": [
"string"]},
"max": 10,
"dataSource": "string",
"sourceField": "string"}],
"removeFields": [
"string"]}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"success": true,
"error_code": 0,
"error_msg": "string",
"data": { }}
```

## 删除工作表

删除工作表

##### path Parameters

| worksheet_idrequired | string工作表ID |
| -------------------- | -------------- |
|                      |                |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success    | boolean是否调用成功 |
| ---------- | ------------------- |
| error_code | integer错误代码     |
| error_msg  | string错误消息      |
| data       | object空数据对象    |

delete/v3/app/worksheets/{worksheet_id}

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"success": true,
"error_code": 0,
"error_msg": "string",
"data": { }}
```

## 工作表行记录

## 新建行记录

新建行记录

##### path Parameters

| worksheet_idrequired | string工作表ID |
| -------------------- | -------------- |
|                      |                |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/json

| fieldsrequired                                               | Array of objects (field)字段数据   |
| ------------------------------------------------------------ | ---------------------------------- |
| Array idrequiredstring字段 idvaluerequiredany字段值type=Attachment时示例传参：`[{"name":"文件名称，带后缀","url":" url/base64"}]`updateTypestringDefault: "0"Enum: "0" "1" "2"字段值更新类型（新增时不用传），默认为 0• 0=覆盖• 1=新增• 2=减少（Attachment 附件类型时，value 里直接传文件 ID，不存在则移除失败）适用字段类型：Attachment 附件｜MultipleSelect 多选｜Collaborator 成员｜Department 部门｜Relation 关联｜SubTable 子表｜OrgRole 组织角色allowNewOptionsbooleanDefault: false当选择值不在选项范围内时，是否允许新增选项• true：允许增加选项• false：不增加选项适用字段类型：SingleSelect 单选｜MultipleSelect 多选 |                                    |
| triggerWorkflow                                              | booleanDefault: true是否触发工作流 |

### Responses

##### Response Schema: application/json

| success           | boolean是否调用成功                     |
| ----------------- | --------------------------------------- |
| error_code        | integer错误代码                         |
| error_msg         | string错误消息                          |
| data              | object (recordIdResponse)记录ID返回结果 |
| idstring行记录 ID |                                         |

post/v3/app/worksheets/{worksheet_id}/rows

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"triggerWorkflow": true,
"fields": [
{
"id": "6847f2a1e66b4b2aa67b1467",
"value": "HHHH"}]}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"id": "67890abcdef"},
"success": true}
```

## 获取行记录列表

获取工作表记录列表，包含记录创建者、拥有者信息，各字段对应的值

##### path Parameters

| worksheet_idrequired | string工作表ID |
| -------------------- | -------------- |
|                      |                |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/json

| responseFormat                                               | stringDefault: "json"Enum: "json" "md"json：返回 JSON，md：返回 md 文本(更省 token)。默认为 json |
| ------------------------------------------------------------ | ------------------------------------------------------------ |
| pageSizerequired                                             | integer [ 1 .. 1000 ]每页数量，最大为 1000                   |
| pageIndexrequired                                            | integer >= 1页码                                             |
| viewId                                                       | string视图 id                                                |
| fields                                                       | Array of strings要返回的字段列表，填入后，返回数据中只包含这些字段信息 |
| filter                                                       | object (filter-2)筛选器配置                                  |
| typerequiredstringEnum: "group" "condition"筛选类型，当type为condition时，field/operator/value为必填；当type为group时，logic为必填logicstringEnum: "AND" "OR"逻辑操作符，不区分大小写fieldstring字段ID或别名（当type为condition时必填）operatorstring运算符（当type为condition时必填）valueany条件值（当type为condition时必填）childrenArray of objects子筛选条件（当type为group时使用）Array typerequiredstringEnum: "group" "condition"筛选类型，当type为condition时，field/operator/value为必填；当type为group时，logic为必填logicstringEnum: "AND" "OR"逻辑操作符，不区分大小写fieldstring字段ID或别名（当type为condition时必填）operatorstring运算符（当type为condition时必填）valueany条件值（当type为condition时必填）childrenobject (filter-2) Recursive筛选器配置 |                                                              |
| sorts                                                        | Array of objects (sortField)排序字段列表                     |
| Array fieldrequiredstring字段ID或别名isAscboolean是否升序，默认为降序 |                                                              |
| search                                                       | string关键字模糊搜索                                         |
| tableView                                                    | boolean是否用表格视图格式返回记录数据                        |
| useFieldIdAsKey                                              | boolean返回数据时字段名称是否使用ID，默认使用别名            |
| includeTotalCount                                            | booleanDefault: false是否返回总记录行数                      |
| includeSystemFields                                          | booleanDefault: false是否返回系统字段                        |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功                       |
| ------------------------------------------------------------ | ----------------------------------------- |
| error_code                                                   | integer错误代码                           |
| error_msg                                                    | string错误消息                            |
| data                                                         | object (recordListResult)记录列表查询结果 |
| rowsArray of objects (recordDetail)记录列表Array idstring行记录 ID{field}string动态字段值，键为字段ID或别名_createdAtstring创建时间_createdByobject (user)用户信息idrequiredstring人员 idnamerequiredstring名称avatarrequiredstring头像地址isPortalrequiredboolean是否为门户用户statusrequiredinteger状态accountIdstring人员 id (兼容字段)fullnamestring名称 (兼容字段)_updatedAtstring更新时间_updatedByobject (user)用户信息idrequiredstring人员 idnamerequiredstring名称avatarrequiredstring头像地址isPortalrequiredboolean是否为门户用户statusrequiredinteger状态accountIdstring人员 id (兼容字段)fullnamestring名称 (兼容字段)_ownerobject (user)用户信息idrequiredstring人员 idnamerequiredstring名称avatarrequiredstring头像地址isPortalrequiredboolean是否为门户用户statusrequiredinteger状态accountIdstring人员 id (兼容字段)fullnamestring名称 (兼容字段)totalinteger总记录数 |                                           |

post/v3/app/worksheets/{worksheet_id}/rows/list

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"pageSize": 20,
"pageIndex": 1,
"viewId": "view_123",
"fields": [
"field1",
"field2"],
"filter": {
"type": "group",
"logic": "OR",
"children": [
{
"type": "group",
"logic": "AND",
"children": [
{},
{}]}]},
"sorts": {
"type": "array",
"description": "排序字段",
"items": {
"type": "object",
"properties": {
"field": {
"type": "string",
"description": "字段ID或别名"},
"isAsc": {
"type": "boolean",
"description": "是否升序，默认为降序"}},
"required": [
"field"]}},
"example": {
"pageSize": 20,
"pageIndex": 1,
"viewId": "view_123",
"fields": [
"field1",
"field2"],
"filter": {
"type": "group",
"logic": "OR",
"children": [
{
"type": "group",
"logic": "AND",
"children": []}]},
"sorts": [
{
"field": "createdAt",
"isAsc": true}]}}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"rows": [
{
"id": "row123",
"fields": [
{}],
"_createdBy": {
"accountId": "user123",
"fullname": "张三"},
"_owner": {
"accountId": "user123",
"fullname": "张三"},
"_createdAt": "2024-03-25 15:52:58",
"_updatedAt": "2024-03-25 15:52:58",
"_updatedBy": {
"accountId": "user123",
"fullname": "张三"}}],
"total": 100,
"pageIndex": 1,
"pageSize": 20},
"success": true}
```

## 批量新增行记录

批量新建行记录

##### path Parameters

| worksheet_idrequired | string工作表ID |
| -------------------- | -------------- |
|                      |                |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/json

| rowsrequired                                                 | Array of objects批量创建的记录数据 |
| ------------------------------------------------------------ | ---------------------------------- |
| Array fieldsrequiredArray of objects字段列表Array idrequiredstring字段ID/别名valuerequiredstring字段值type=Attachment时示例传参：[{"name":"文件名称，带后缀","url":" url/base64"}]typeintegertype=SingleSelect/MultipleSelect 时， 1=不增量选项，2=允许增加选项，默认为1type=Attachment时 0=覆盖，1=新增，默认为 0 |                                    |
| triggerWorkflow                                              | booleanDefault: true是否触发工作流 |

### Responses

##### Response Schema: application/json

| success                                    | boolean是否调用成功                        |
| ------------------------------------------ | ------------------------------------------ |
| error_code                                 | integer错误代码                            |
| error_msg                                  | string错误消息                             |
| data                                       | object (batchCreateResult)批量创建记录结果 |
| rowIdsArray of strings成功创建的记录ID列表 |                                            |

post/v3/app/worksheets/{worksheet_id}/rows/batch

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"rows": [
{
"fields": [
{
"id": "field1",
"value": "值1"},
{
"id": "field2",
"value": "值2"}]},
{
"fields": [
{
"id": "field1",
"value": "值3"},
{
"id": "field2",
"value": "值4"}]}],
"triggerWorkflow": true}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"rowIds": [
"row1",
"row2"]},
"success": true}
```

## 批量更新行记录详情

批量更新行记录

##### path Parameters

| worksheet_idrequired | string工作表ID |
| -------------------- | -------------- |
|                      |                |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/json

| rowIdsrequired                                               | Array of strings要更新的记录ID列表                         |
| ------------------------------------------------------------ | ---------------------------------------------------------- |
| fieldsrequired                                               | Array of objects要更新的字段列表，会应用到所有指定的记录上 |
| Array idrequiredstring字段 idvaluerequiredany字段值type=Attachment时示例传参：`[{"name":"文件名称，带后缀","url":" url/base64"}]`typeintegertype=SingleSelect/MultipleSelect 时， 1=不增量选项，2=允许增加选项，默认为1type=Attachment时 0=覆盖，1=新增，默认为 0 |                                                            |
| triggerWorkflow                                              | booleanDefault: true是否触发工作流                         |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功                        |
| ------------------------------------------------------------ | ------------------------------------------ |
| error_code                                                   | integer错误代码                            |
| error_msg                                                    | string错误消息                             |
| data                                                         | object (batchUpdateResult)批量更新记录结果 |
| failedRowIdsArray of strings失败的记录ID列表successfulRowIdsArray of strings成功更新的记录ID列表 |                                            |

patch/v3/app/worksheets/{worksheet_id}/rows/batch

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"rowIds": [
"row1",
"row2"],
"fields": [
{
"id": "field1",
"value": "新值1"},
{
"id": "field2",
"value": "新值2"}],
"triggerWorkflow": true}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"failedRowIds": [ ],
"successfulRowIds": [
"row1",
"row2"]},
"success": true}
```

## 批量删除行记录

批量删除行记录

##### path Parameters

| worksheet_idrequired | string工作表ID |
| -------------------- | -------------- |
|                      |                |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/json

| rowIdsrequired  | Array of strings要删除的记录ID列表                           |
| --------------- | ------------------------------------------------------------ |
| triggerWorkflow | booleanDefault: true是否触发工作流                           |
| permanent       | booleanDefault: false是否彻底删除 (true：彻底删除，false：逻辑删除，默认为false)，彻底删除后数据不进入回收站，且不可恢复，请谨慎操作！ |

### Responses

##### Response Schema: application/json

| success    | boolean是否调用成功                                  |
| ---------- | ---------------------------------------------------- |
| error_code | integer错误代码                                      |
| error_msg  | string错误消息                                       |
| data       | object (batchDeleteResult)批量删除记录结果（空对象） |

delete/v3/app/worksheets/{worksheet_id}/rows/batch

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"rowIds": [
"row1",
"row2",
"row3"],
"triggerWorkflow": true,
"permanent": false}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": { },
"success": true}
```

## 获取行记录详情

获取记录详情信息，包括创建者、拥有者、字段信息、根据字段数据类型生成示例值

##### path Parameters

| worksheet_idrequired | string工作表ID |
| -------------------- | -------------- |
| row_idrequired       | string行记录ID |

##### query Parameters

| includeSystemFields | booleanDefault: falseExample: includeSystemFields=false是否获取系统字段 |
| ------------------- | ------------------------------------------------------------ |
| responseFormat      | stringDefault: "json"Enum: "json" "md"Example: responseFormat=json响应格式：json - 返回 JSON，md - 返回 Markdown 文本(更省 token，返回工作表结构+记录详情) |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功                 |
| ------------------------------------------------------------ | ----------------------------------- |
| error_code                                                   | integer错误代码                     |
| error_msg                                                    | string错误消息                      |
| data                                                         | object (recordDetail)行记录详情信息 |
| idstring行记录 ID{field}string动态字段值，键为字段ID或别名_createdAtstring创建时间_createdByobject (user)用户信息idrequiredstring人员 idnamerequiredstring名称avatarrequiredstring头像地址isPortalrequiredboolean是否为门户用户statusrequiredinteger状态accountIdstring人员 id (兼容字段)fullnamestring名称 (兼容字段)_updatedAtstring更新时间_updatedByobject (user)用户信息idrequiredstring人员 idnamerequiredstring名称avatarrequiredstring头像地址isPortalrequiredboolean是否为门户用户statusrequiredinteger状态accountIdstring人员 id (兼容字段)fullnamestring名称 (兼容字段)_ownerobject (user)用户信息idrequiredstring人员 idnamerequiredstring名称avatarrequiredstring头像地址isPortalrequiredboolean是否为门户用户statusrequiredinteger状态accountIdstring人员 id (兼容字段)fullnamestring名称 (兼容字段) |                                     |

get/v3/app/worksheets/{worksheet_id}/rows/{row_id}

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"id": "67890abcdef12345",
"6847f2a1e66b4b2aa67b1467": "示例值",
"_createdAt": "2024-03-25 15:52:58",
"_createdBy": {
"accountId": "user123",
"fullname": "张三",
"avatar": "https://example.com/avatar.jpg",
"status": "1"},
"_updatedAt": "2024-03-25 15:52:58",
"_updatedBy": {
"accountId": "user123",
"fullname": "张三",
"avatar": "https://example.com/avatar.jpg",
"status": "1"},
"_owner": {
"accountId": "user123",
"fullname": "张三",
"avatar": "https://example.com/avatar.jpg",
"status": "1"}},
"success": true}
```

## 更新行记录

更新行记录

##### path Parameters

| worksheet_idrequired | string工作表ID |
| -------------------- | -------------- |
| row_idrequired       | string行记录ID |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/json

| fieldsrequired                                               | Array of objects (field)字段列表   |
| ------------------------------------------------------------ | ---------------------------------- |
| Array idrequiredstring字段 idvaluerequiredany字段值type=Attachment时示例传参：`[{"name":"文件名称，带后缀","url":" url/base64"}]`updateTypestringDefault: "0"Enum: "0" "1" "2"字段值更新类型（新增时不用传），默认为 0• 0=覆盖• 1=新增• 2=减少（Attachment 附件类型时，value 里直接传文件 ID，不存在则移除失败）适用字段类型：Attachment 附件｜MultipleSelect 多选｜Collaborator 成员｜Department 部门｜Relation 关联｜SubTable 子表｜OrgRole 组织角色allowNewOptionsbooleanDefault: false当选择值不在选项范围内时，是否允许新增选项• true：允许增加选项• false：不增加选项适用字段类型：SingleSelect 单选｜MultipleSelect 多选 |                                    |
| triggerWorkflow                                              | booleanDefault: true是否触发工作流 |

### Responses

##### Response Schema: application/json

| success          | boolean是否调用成功 |
| ---------------- | ------------------- |
| error_code       | integer错误代码     |
| error_msg        | string错误消息      |
| data             | object              |
| idstring行记录ID |                     |

patch/v3/app/worksheets/{worksheet_id}/rows/{row_id}

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"fields": [
{
"id": "6847f2a1e66b4b2aa67b1467",
"value": "更新后的值"}],
"triggerWorkflow": true}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"success": true,
"data": {
"id": "89d4fd5b-91d8-4b0d-babc-263cefed16c7"}}
```

## 删除行记录

删除行记录

##### path Parameters

| worksheet_idrequired | string工作表ID |
| -------------------- | -------------- |
| row_idrequired       | string行记录ID |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/json

| triggerWorkflow | booleanDefault: true是否触发工作流                           |
| --------------- | ------------------------------------------------------------ |
| permanent       | boolean是否彻底删除 (true：彻底删除，false：逻辑删除，默认为false)，彻底删除后数据不进入回收站，且不可恢复，请谨慎操作！ |

### Responses

##### Response Schema: application/json

| success    | boolean是否调用成功 |
| ---------- | ------------------- |
| error_code | integer错误代码     |
| error_msg  | string错误消息      |
| data       | object              |

delete/v3/app/worksheets/{worksheet_id}/rows/{row_id}

### Request samples

- Payload

Content type

application/json

```
{
"triggerWorkflow": false,
"permanent": true}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"success": true,
"data": { }}
```

## 获取行记录讨论

获取行记录讨论

##### path Parameters

| worksheet_idrequired | string工作表ID |
| -------------------- | -------------- |
| row_idrequired       | string行记录ID |

##### query Parameters

| pageIndex           | integer >= 1Default: 1页码                                   |
| ------------------- | ------------------------------------------------------------ |
| pageSize            | integer [ 1 .. 100 ]Default: 20每页大小                      |
| search              | string搜索关键词                                             |
| onlyWithAttachments | booleanDefault: false是否只返回包含附件的讨论                |
| responseFormat      | stringDefault: "json"Enum: "json" "md"Example: responseFormat=json响应格式：json - 返回 JSON，md - 返回 Markdown 文本(更省 token，仅返回部分重要字段) |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功                           |
| ------------------------------------------------------------ | --------------------------------------------- |
| error_code                                                   | integer错误代码                               |
| error_msg                                                    | string错误消息                                |
| data                                                         | object (discussionListResult)讨论列表查询结果 |
| discussionsArray of objects (discussionItem)讨论列表Array idrequiredstring讨论 idmessagerequiredstring讨论内容_createdAtrequiredstring创建时间_createdByrequiredobject (user)用户信息idrequiredstring人员 idnamerequiredstring名称avatarrequiredstring头像地址isPortalrequiredboolean是否为门户用户statusrequiredinteger状态accountIdstring人员 id (兼容字段)fullnamestring名称 (兼容字段)replyToAuthorrequiredobject (user)用户信息idrequiredstring人员 idnamerequiredstring名称avatarrequiredstring头像地址isPortalrequiredboolean是否为门户用户statusrequiredinteger状态accountIdstring人员 id (兼容字段)fullnamestring名称 (兼容字段)replyToIdrequiredArray of strings被回复的讨论 id 列表mentionsrequiredArray of objects (user)提及的用户列表Array idrequiredstring人员 idnamerequiredstring名称avatarrequiredstring头像地址isPortalrequiredboolean是否为门户用户statusrequiredinteger状态accountIdstring人员 id (兼容字段)fullnamestring名称 (兼容字段)attachmentsrequiredArray of objects附件信息Array originalFilenamestring文件名称extrequiredstring文件类型filesizerequiredstring文件大小downloadUrlrequiredstring下载地址 |                                               |

get/v3/app/worksheets/{worksheet_id}/rows/{row_id}/discussions

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"discussions": [
{
"id": "187f3fd4-411d-42fe-8bd0-2af79d35807b",
"message": "？",
"_createdAt": "2025-07-15 22:28:21",
"_createdBy": {
"id": "e2453de8-1a6a-4d4f-ba36-87fdff880a20",
"name": "卜佳菲",
"avatar": "https://dn-mdpic.example.com/UserAvatar/fUdk9QeS4D2QcJ3edmfrdP6ydYadd4fy8ZdDaJbNdr8Sdq151MbW7oeZ8ld7194Z.png?imageView2/1/w/48/h/48/q/90",
"isPortal": false,
"status": 1},
"replyToAuthor": {
"id": "e2453de8-1a6a-4d4f-ba36-87fdff880a20",
"name": "卜佳菲",
"avatar": "https://dn-mdpic.example.com/UserAvatar/fUdk9QeS4D2QcJ3edmfrdP6ydYadd4fy8ZdDaJbNdr8Sdq151MbW7oeZ8ld7194Z.png?imageView2/1/w/48/h/48/q/90",
"isPortal": false,
"status": 1},
"replyId": "fbf1ff76-5a4a-49b5-b51f-e879d058142d",
"projectId": "fe288386-3d26-4eab-b5d2-51eeab82a7f9",
"replyToId": [ ],
"mentions": [ ],
"attachments": [
{}]}]},
"success": true}
```

## 获取行记录日志

获取行记录的操作日志信息

##### path Parameters

| worksheet_idrequired | string工作表ID |
| -------------------- | -------------- |
| row_idrequired       | string行记录ID |

##### query Parameters

| operatorIds | Array of strings操作者ID数组                           |
| ----------- | ------------------------------------------------------ |
| field       | string字段ID/别名                                      |
| pageSize    | integerDefault: 20每页数量                             |
| pageIndex   | integerDefault: 1页码                                  |
| startDate   | string <date-time>开始日期 (格式：yyyy-MM-dd HH:mm:ss) |
| endDate     | string <date-time>结束日期 (格式：yyyy-MM-dd HH:mm:ss) |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功 |
| ------------------------------------------------------------ | ------------------- |
| error_code                                                   | integer错误代码     |
| error_msg                                                    | string错误消息      |
| data                                                         | object              |
| logsrequiredArray of objects (recordLog)操作日志列表Array operatorobject (user)用户信息idrequiredstring人员 idnamerequiredstring名称avatarrequiredstring头像地址isPortalrequiredboolean是否为门户用户statusrequiredinteger状态accountIdstring人员 id (兼容字段)fullnamestring名称 (兼容字段)contentobject操作内容worksheetIdstring工作表IDobjectIdstring操作对象IDuniqueIdstring操作唯一标识objectTypestring日志对象类型 1:工作表 2:行记录 3:视图 4:按钮 5:业务规则 99:其他typeinteger日志操作类型 1:手动 2:工作流 3:按钮requestTypestring请求类型_createdAtstring创建时间logDataArray of objects操作日志数据lastMarkstring最后一次更新的时间戳flagboolean是否有更多数据 |                     |

get/v3/app/worksheets/{worksheet_id}/rows/{row_id}/logs

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"success": true,
"error_code": 0,
"error_msg": "string",
"data": {
"logs": [
{
"operator": {
"id": "string",
"name": "string",
"avatar": "string",
"isPortal": true,
"status": 0,
"accountId": "string",
"fullname": "string"},
"content": {
"worksheetId": "string",
"objectId": "string",
"uniqueId": "string",
"objectType": "string",
"type": 0,
"requestType": "string",
"_createdAt": "string",
"logData": []}}],
"lastMark": "string",
"flag": true}}
```

## 获取行记录透视数据

获取工作表记录透视表汇总数据，适用于数据分析统计场景，与统计中透视表功能一致

##### path Parameters

| worksheet_idrequired | string工作表ID |
| -------------------- | -------------- |
|                      |                |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/jsonrequired

| pageSize                                                     | integer <= 1000Default: 100每页数量，最大为1000     |
| ------------------------------------------------------------ | --------------------------------------------------- |
| pageIndex                                                    | integer >= 1Default: 1页码                          |
| viewId                                                       | string视图ID                                        |
| columns                                                      | Array of objects (pivotDimension)列（维度）字段列表 |
| Array fieldrequiredstring字段IDdisplayNamestring显示名称granularityinteger日期、地区统计维度 字段类型是日期或者地区时，通过此参数设置统计归组粒度日期时间：1-日，2-周，3-月地区：1-省，2-省/市，3-省/市/县（区）includeEmptybooleanDefault: false是否统计空值，默认为false不统计 |                                                     |
| rows                                                         | Array of objects (pivotDimension)行（维度）字段列表 |
| Array fieldrequiredstring字段IDdisplayNamestring显示名称granularityinteger日期、地区统计维度 字段类型是日期或者地区时，通过此参数设置统计归组粒度日期时间：1-日，2-周，3-月地区：1-省，2-省/市，3-省/市/县（区）includeEmptybooleanDefault: false是否统计空值，默认为false不统计 |                                                     |
| valuesrequired                                               | Array of objects (pivotValue)值字段列表             |
| Array fieldrequiredstring字段ID，仅统计记录行数时，使用record_count作为字段IDdisplayNamestring显示名称aggregationrequiredstringEnum: "COUNT" "DISTINCTCOUNT" "SUM" "MIN" "MAX" "AVG"聚合方式（不区分大小写）COUNT：计数DISTINCTCOUNT：去重计数SUM：求和MIN：最小值MAX：最大值AVG：平均值includeEmptybooleanDefault: false是否统计空值，默认为false不统计，空值将显示为0 |                                                     |
| filter                                                       | object (filter-2)筛选器配置                         |
| typerequiredstringEnum: "group" "condition"筛选类型，当type为condition时，field/operator/value为必填；当type为group时，logic为必填logicstringEnum: "AND" "OR"逻辑操作符，不区分大小写fieldstring字段ID或别名（当type为condition时必填）operatorstring运算符（当type为condition时必填）valueany条件值（当type为condition时必填）childrenArray of objects子筛选条件（当type为group时使用）Array typerequiredstringEnum: "group" "condition"筛选类型，当type为condition时，field/operator/value为必填；当type为group时，logic为必填logicstringEnum: "AND" "OR"逻辑操作符，不区分大小写fieldstring字段ID或别名（当type为condition时必填）operatorstring运算符（当type为condition时必填）valueany条件值（当type为condition时必填）childrenobject (filter-2) Recursive筛选器配置 |                                                     |
| sorts                                                        | Array of objects排序字段                            |
| Array fieldrequiredstring字段IDisAscrequiredboolean是否升序，默认为降序 |                                                     |
| includeSummary                                               | booleanDefault: false返回值是否包含所有行汇总值     |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功 |
| ------------------------------------------------------------ | ------------------- |
| error_code                                                   | integer错误代码     |
| error_msg                                                    | string错误消息      |
| data                                                         | object              |
| metarequiredobject (pivotMeta)透视表元数据columnsArray of objects (pivotDimension)列（维度）字段列表Array fieldrequiredstring字段IDdisplayNamestring显示名称granularityinteger日期、地区统计维度 字段类型是日期或者地区时，通过此参数设置统计归组粒度日期时间：1-日，2-周，3-月地区：1-省，2-省/市，3-省/市/县（区）includeEmptybooleanDefault: false是否统计空值，默认为false不统计rowsArray of objects (pivotDimension)行（维度）字段列表Array fieldrequiredstring字段IDdisplayNamestring显示名称granularityinteger日期、地区统计维度 字段类型是日期或者地区时，通过此参数设置统计归组粒度日期时间：1-日，2-周，3-月地区：1-省，2-省/市，3-省/市/县（区）includeEmptybooleanDefault: false是否统计空值，默认为false不统计valuesrequiredArray of objects (pivotValue)值字段列表Array fieldrequiredstring字段ID，仅统计记录行数时，使用record_count作为字段IDdisplayNamestring显示名称aggregationrequiredstringEnum: "COUNT" "DISTINCTCOUNT" "SUM" "MIN" "MAX" "AVG"聚合方式（不区分大小写）COUNT：计数DISTINCTCOUNT：去重计数SUM：求和MIN：最小值MAX：最大值AVG：平均值includeEmptybooleanDefault: false是否统计空值，默认为false不统计，空值将显示为0pivotrequiredArray of objects (pivotData)透视表数据Array columnsobject列数据，字段ID对应的值property name*additional propertystringrowsobject行数据，字段ID对应的值property name*additional propertystringvaluesobject值数据，字段ID对应的计算值property name*additional propertynumbersummaryobject汇总值，字段ID对应的汇总值property name*additional propertynumbertotalPagesrequiredinteger总页数currentPagerequiredinteger当前页码 |                     |

post/v3/app/worksheets/{worksheet_id}/rows/pivot

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"pageSize": 100,
"pageIndex": 1,
"viewId": "string",
"columns": [
{
"field": "string",
"displayName": "string",
"granularity": 0,
"includeEmpty": false}],
"rows": [
{
"field": "string",
"displayName": "string",
"granularity": 0,
"includeEmpty": false}],
"values": [
{
"field": "string",
"displayName": "string",
"aggregation": "COUNT",
"includeEmpty": false}],
"filter": {
"type": "group",
"logic": "AND",
"field": "string",
"operator": "string",
"value": null,
"children": [
{
"type": "group",
"logic": "AND",
"field": "string",
"operator": "string",
"value": null,
"children": { }}]},
"sorts": [
{
"field": "string",
"isAsc": true}],
"includeSummary": false}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"success": true,
"error_code": 0,
"error_msg": "string",
"data": {
"meta": {
"columns": [
{
"field": "string",
"displayName": "string",
"granularity": 0,
"includeEmpty": false}],
"rows": [
{
"field": "string",
"displayName": "string",
"granularity": 0,
"includeEmpty": false}],
"values": [
{
"field": "string",
"displayName": "string",
"aggregation": "COUNT",
"includeEmpty": false}]},
"pivot": [
{
"columns": {
"property1": "string",
"property2": "string"},
"rows": {
"property1": "string",
"property2": "string"},
"values": {
"property1": 0,
"property2": 0}}],
"summary": {
"property1": 0,
"property2": 0},
"totalPages": 0,
"currentPage": 0}}
```

## 获取关联记录

获取关联记录列表，包括关联记录来源工作表信息，行记录信息，行记录详细信息，创建者信息

##### path Parameters

| worksheet_idrequired | string工作表ID   |
| -------------------- | ---------------- |
| row_idrequired       | string行记录ID   |
| fieldrequired        | string关联字段ID |

##### query Parameters

| pageSize             | integerDefault: 20每页数量            |
| -------------------- | ------------------------------------- |
| pageIndex            | integerDefault: 1页码                 |
| isReturnSystemFields | booleanDefault: false是否获取系统字段 |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功 |
| ------------------------------------------------------------ | ------------------- |
| error_code                                                   | integer错误代码     |
| error_msg                                                    | string错误消息      |
| data                                                         | object              |
| rowsrequiredArray of objects (relationRecord)关联记录列表Array idstring行记录ID_createAtstring <date-time>创建时间 (格式：yyyy-MM-dd HH:mm:ss)_updatedAtstring <date-time>更新时间 (格式：yyyy-MM-dd HH:mm:ss)_ownerobject (user)用户信息idrequiredstring人员 idnamerequiredstring名称avatarrequiredstring头像地址isPortalrequiredboolean是否为门户用户statusrequiredinteger状态accountIdstring人员 id (兼容字段)fullnamestring名称 (兼容字段)property name*additional propertyany动态字段，字段ID/别名对应的值totalrequiredinteger总条数 |                     |

get/v3/app/worksheets/{worksheet_id}/rows/{row_id}/relations/{field}

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"success": true,
"error_code": 0,
"error_msg": "string",
"data": {
"rows": [
{
"id": "string",
"_createAt": "2019-08-24T14:15:22Z",
"_updatedAt": "2019-08-24T14:15:22Z",
"_owner": {
"id": "string",
"name": "string",
"avatar": "string",
"isPortal": true,
"status": 0,
"accountId": "string",
"fullname": "string"},
"property1": null,
"property2": null}],
"total": 0}}
```

## 获取记录分享链接

获取记录分享链接

##### path Parameters

| worksheet_idrequired | string工作表ID |
| -------------------- | -------------- |
| row_idrequired       | string行记录ID |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/jsonrequired

| visibleFields | Array of strings可见字段ID集合                      |
| ------------- | --------------------------------------------------- |
| expiredIn     | integer >= 0过期时间，单位秒，不传或传0表示永久有效 |
| password      | string访问密码，为空表示不需要密码                  |

### Responses

##### Response Schema: application/json

| success                       | boolean是否调用成功 |
| ----------------------------- | ------------------- |
| error_code                    | integer错误代码     |
| error_msg                     | string错误消息      |
| data                          | object              |
| urlrequiredstring分享链接地址 |                     |

post/v3/app/worksheets/{worksheet_id}/rows/{row_id}/share-link

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"visibleFields": [
"string"],
"expiredIn": 0,
"password": "string"}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"success": true,
"error_code": 0,
"error_msg": "string",
"data": {
"url": "string"}}
```

## 工作流

## 获取流程列表

获取应用下工作流列表

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功                         |
| ------------------------------------------------------------ | ------------------------------------------- |
| error_code                                                   | integer错误代码                             |
| error_msg                                                    | string错误消息                              |
| data                                                         | object (workflowListResult)流程列表查询结果 |
| processesArray of objects (workflowListItem)流程列表Array idrequiredstring流程 idaliasrequiredstring流程别名namerequiredstring流程名称typerequiredinteger流程类型，6:webhook，10:pbpdescriptionrequiredstring流程描述statusrequiredinteger流程状态_createdAtstring创建时间_updatedAtstring更新时间_ownerobject (user)用户信息idrequiredstring人员 idnamerequiredstring名称avatarrequiredstring头像地址isPortalrequiredboolean是否为门户用户statusrequiredinteger状态accountIdstring人员 id (兼容字段)fullnamestring名称 (兼容字段) |                                             |

get/v3/app/workflow/processes

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"processes": [
{
"id": "681b8934ec9191462c08417a",
"name": "新增线索",
"alias": "",
"type": 10,
"description": "新增线索流程",
"status": 0,
"_createdAt": "2025-02-17 17:53:44",
"_updatedAt": "2025-06-17 17:53:44",
"_owner": {
"accountId": "e2453de8-1a6a-4d4f-ba36-87fdff880a20",
"fullname": "卜佳菲",
"avatar": "https://p1.example.cn/UserAvatar/fe9c4374-68f1-4f64-88ea-47050dff28bd.jpg?imageView2/1/w/100/h/100/q/90",
"status": "1"}}]},
"success": true}
```

## 获取流程详情

获取流程详情，包含流程请求参数，响应参数

##### path Parameters

| process_idrequired | string流程ID |
| ------------------ | ------------ |
|                    |              |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功                |
| ------------------------------------------------------------ | ---------------------------------- |
| error_code                                                   | integer错误代码                    |
| error_msg                                                    | string错误消息                     |
| data                                                         | object (processDetail)流程详情信息 |
| idstring流程IDnamestring流程名称descriptionstring流程描述inputParametersArray of objects (inputParameter)输入参数列表Array idstring字段IDnamestring字段名称aliasrequiredstring别名typerequiredinteger字段类型descriptionrequiredstring描述requiredrequiredboolean是否必填optionsArray of objects选项集,字段类型为选项时，返回选项名称数组Array keyrequiredstring选项键valuerequiredstring选项值itemsArray of objects (inputParameter)如果参数是对象数组，这是对象数组的子字段结构outputParametersArray of objects (outputParameter)输出参数列表Array idstring字段IDnamestring字段名称aliasrequiredstring别名typerequiredinteger字段类型descriptionrequiredstring描述itemsArray of objects (outputParameter)如果参数是对象数组，这是子字段结构 |                                    |

get/v3/app/workflow/processes/{process_id}

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"id": "681b8934ec9191462c08417a",
"name": "新增线索",
"description": "新增线索的描述",
"inputParameters": [
{
"field": "681b8190ec9191462c08283b",
"fieldname": "名称",
"alias": "",
"description": "",
"type": 2,
"required": false},
{
"field": "681b8190ec9191462c08111",
"fieldname": "渠道",
"description": "",
"alias": "",
"type": 9,
"options": [
{},
{}],
"required": false}],
"outputParameters": [
{
"field": "681b8190ec9191462c082222",
"fieldname": "id",
"alias": "",
"description": "",
"type": 2}]},
"success": true}
```

## 触发流程

触发流程

##### path Parameters

| process_idrequired | string流程ID |
| ------------------ | ------------ |
|                    |              |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/json

| property name*additional property | any  |
| --------------------------------- | ---- |
|                                   |      |

### Responses

##### Response Schema: application/json

| success                              | boolean是否调用成功                                          |
| ------------------------------------ | ------------------------------------------------------------ |
| error_code                           | integer错误代码                                              |
| error_msg                            | string错误消息                                               |
| data                                 | object动态输出字段，根据流程定义的outputParameters确定具体字段 |
| property name*additional propertyany |                                                              |

post/v3/app/workflow/hooks/{process_id}

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"text_field": "日报",
"number_field": 100,
"checkbox_field": 1,
"datetime_field": "2025-07-16 15:20",
"radio_field": "选项B",
"array_field": [
"item1",
"item2"],
"object_array_field": [
{
"key": "A",
"value": 1},
{
"key": "B",
"value": 2}],
"user_field": [
"user_001"],
"department_field": [
"dept_001"],
"role_field": [
"role_leader"],
"file_field": [
"https://example.com/input/file1.pdf"]}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": { },
"success": true}
```

## 根据表 id 行 id 获取审批流程执行列表

获取指定工作表行记录关联的审批流程执行列表，可分页；complete 可筛选未完成/全部

##### path Parameters

| worksheet_idrequired | string工作表 id |
| -------------------- | --------------- |
| row_idrequired       | string行记录 id |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/jsonoptional

| pageIndex | integer页码                                              |
| --------- | -------------------------------------------------------- |
| pageSize  | integer每页条数                                          |
| complete  | boolean是否仅返回已完成的执行；false=未完成，true=已完成 |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功                                          |
| ------------------------------------------------------------ | ------------------------------------------------------------ |
| error_code                                                   | integer错误代码                                              |
| error_msg                                                    | string错误消息                                               |
| data                                                         | object (approvalListResponse)审批执行列表数据，结构由接口实际返回为准 |
| worksheetIdstring工作表 IDrowIdstring行记录 IDtodoListArray of objects (approvalTodoItem)审批待办列表Array idstring审批流程 idprocessobject所属流程信息idstring流程 IDnamestring流程名称parentIdstring父流程 IDcountinteger数量appobject or null关联应用信息，可为 nullflowNodeobject当前流程节点信息idstring节点 IDnamestring节点名称，如：审批typeinteger节点类型appTypeinteger应用类型titlestring审批标题（通常为关联记录标题）controlsArray of any控件列表entityNamestring实体名称workIdstring工作项 IDcreateDatestring创建时间，格式：yyyy-MM-dd HH:mm:sscreateAccountobject (approvalAccount)accountIdstring账号 IDfullNamestring姓名fullnamestring姓名（兼容字段）avatarstring头像 URLstatusinteger状态isOwnerboolean or null是否拥有者currentWorkFlowNodesArray of objects当前流程节点列表Array property name*additional propertyanyflowNodeTypeinteger流程节点类型workItemobject or null工作项详情，可为 nullstatusinteger状态，如 1 表示待办completeDatestring or null完成时间，未完成时为 nullrevokeDatestring or null撤销时间，未撤销时为 nullcurrentWorkItemsArray of objects (approvalWorkItem)当前待办人/工作项列表Array workIdstring工作项 IDworkItemIdstring待办项 IDtypeinteger类型workItemAccountobject (approvalAccount)receiveTimestring or null接收时间viewTimestring or null查看时间operationTypeinteger or null操作类型，0 等operationTimestring or null操作时间dueTimestring or null截止时间executeTimestring or null执行时间updateTimestring or null更新时间opinionstring or null审批意见opinionTypeinteger or null意见类型allowRevokeboolean是否允许撤销revokeWorkIdstring or null撤销关联的 workIdallowUrgeboolean是否允许催办currentsArray of any当前处理人等信息 |                                                              |

post/v3/app/workflow/{worksheet_id}/rows/{row_id}/approval/list

### Request samples

- Payload

Content type

application/json

```
{
"pageIndex": 1,
"pageSize": 20,
"complete": false}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"success": true,
"data": {
"worksheetId": "68b93ba4062a934ee388cf02",
"rowId": "2ef442f5-ea33-4d43-af3d-b75e75818113",
"todoList": [ ]}}
```

## 获取审批流程执行详情

获取指定工作表行记录下某条审批流程执行的详细信息

##### path Parameters

| worksheet_idrequired | string工作表 id   |
| -------------------- | ----------------- |
| row_idrequired       | string行记录 id   |
| approval_idrequired  | string审批流程 id |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功                                 |
| ------------------------------------------------------------ | --------------------------------------------------- |
| error_code                                                   | integer错误代码                                     |
| error_msg                                                    | string错误消息                                      |
| data                                                         | object (approvalDetailResponse)审批流程执行详情数据 |
| companyIdstring组织idworksArray of objects (approvalDetailWork)流转节点实例Array instanceIdstring流程实例idworkIdstring工作IdworkItemsArray of objects (approvalDetailWorkItemDetail)工作项列表Array workIdstring工作项 IDworkItemIdstring待办项 IDtypeinteger类型workItemAccountobject (approvalAccount)receiveTimestring or null接收时间viewTimestring or null查看时间operationTypeinteger or null操作类型，0 等operationTimestring or null操作时间dueTimestring or null截止时间executeTimestring or null执行时间updateTimestring or null更新时间workItemLogobject or null最后一个日志countersignboolean or nullcountersignCompleteboolean or nullopinionstring or null审批意见opinionTypeinteger or null意见类型signatureobject or null签名logIdsArray of strings or null行编辑日志idprincipalobject or null委托人administratorobject or null管理员fileIdsArray of strings or null附件filesArray of objects or null (approvalDetailAttachment)附件列表flowNodeobject (approvalDetailFlowNode)namestring or null节点名称appIdstring or null应用 IDappTypeinteger or null应用类型selectNodeIdstring or null选中的节点IDselectNodeObjobject (approvalDetailSelectNodeObj)formulaMapobject文本拼接字段对应的控件名称和节点名称mapidstring or nulltypeinteger or null类型triggerIdstring or null触发方式 用于发起节点 1新增 2修改triggerFieldstring or null触发指定控件triggerFieldsArray of strings触发指定控件列表formPropertiesArray of objects or null (approvalDetailFormProperty)表单属性childboolean or null是否是子流程batchTypeinteger or null批量通过 默认是-2:审批意见必填 -1：审批表单内容有必填项，0:允许 1：签名passBatchTypeinteger or null批量通过 默认是-2:审批意见必填 -1：审批表单内容有必填项，0:允许 1：签名overruleBatchTypeinteger or null批量否决 默认是-2:审批意见必填 -1：审批表单内容有必填项，0:允许 1：签名allowTransferboolean or nullallowForwardboolean or nullallowSignboolean or nullauthobject (approvalDetailFlowNodeAuth)encryptboolean or null登录密码验证callBackTypeinteger or null-1: 无配置 0:重新执行 1:直接返回审批节点nextIdstring or null下一节点IDflowIdsArray of strings or null流程ID列表flowsArray of strings or null流程列表descstring or null节点说明aliasstring or null别名actionIdstring or null方式：查找节点：1： 搜索，2：关联他表字段subProcessIdstring or null执行子流程idbtnMapobject or null自定义按钮名称fieldRequiredboolean or null字段必填prveIdstring or nullresultTypeIdinteger or nullbatchApproveboolean or null是否勾选批量审批fastApproveboolean or nullallowUploadAttachmentboolean or nullignoreRequiredboolean or nullisCallBackboolean or nullsignatureTypeinteger or nullappobject (approvalDetailApp)iconColorstring图标颜色iconNamestring图标名称idstring or null应用 IDnamestring应用名称entityNamestring记录名describestring or null描述chargeIdstring or null工作表负责人typeinteger应用类型otherApkNamestring其他应用名称otherApkIdstring其他应用Idcountersignboolean or null是否是会签组countersignTypeinteger or null会签类型 1 全员通过 2单个通过signTypeinteger or null加签多人操作conditionobject or null会签通过的表达式，按比例通过property name*additional propertyanymultipleLevelTypeinteger是否是层级及类型multipleLevelinteger层级数 -1为最高级sortinteger顺序 默认值1assignedboolean是否已分配 默认值true,false 取消分配 未分配allowUrgeboolean允许触发者催办urgeTimestring or null最后一次催办时间debugEventDumpobject or null调试事件 原始值property name*additional propertyanyallowTaskRevokeBackNodeIdstring or null允许审批人撤回的节点idexplainstring or null审批填写说明explainMapobject or null多语言审批填写说明property name*additional propertyanycurrentWorkobject or null当前工作instanceIdstring流程实例idworkIdstring工作IdworkItemsArray of objects (approvalDetailWorkItemDetail)工作项列表Array workIdstring工作项 IDworkItemIdstring待办项 IDtypeinteger类型workItemAccountobject (approvalAccount)receiveTimestring or null接收时间viewTimestring or null查看时间operationTypeinteger or null操作类型，0 等operationTimestring or null操作时间dueTimestring or null截止时间executeTimestring or null执行时间updateTimestring or null更新时间workItemLogobject or null最后一个日志countersignboolean or nullcountersignCompleteboolean or nullopinionstring or null审批意见opinionTypeinteger or null意见类型signatureobject or null签名logIdsArray of strings or null行编辑日志idprincipalobject or null委托人administratorobject or null管理员fileIdsArray of strings or null附件filesArray of objects or null (approvalDetailAttachment)附件列表flowNodeobject (approvalDetailFlowNode)namestring or null节点名称appIdstring or null应用 IDappTypeinteger or null应用类型selectNodeIdstring or null选中的节点IDselectNodeObjobject (approvalDetailSelectNodeObj)nodeIdstring节点IDnodeNamestring节点名称appIdstring应用 IDappNamestring应用名称appTypeinteger应用类型appTypeNamestring应用名称nodeTypeIdinteger类型 0发起节点 1网关 2分支 3填写 4审批 5通知 6动作 7:查找 8：webhook,9:公式,10:短信,11:邮件,12:延时,13:获取批量数据,14:代码块countersignboolean是否是会签组actionIdstring方式：查找节点：1： 搜索，2：关联他表字段formulaMapobject文本拼接字段对应的控件名称和节点名称mapproperty name*additional propertyanyidstring or nulltypeinteger or null类型triggerIdstring or null触发方式 用于发起节点 1新增 2修改triggerFieldstring or null触发指定控件triggerFieldsArray of strings触发指定控件列表formPropertiesArray of objects or null (approvalDetailFormProperty)表单属性Array idstring字段IDtypeinteger字段类型namestring字段名称propertyinteger字段属性 1只读 2编辑 3必填 4隐藏showCardinteger是否显示在待处理卡片上showTypestring关联字段用到的subFormPropertiesArray of strings子表的字段配置sectionIdstringworkflowboolean子表权限是否使用工作流配置的allowAddstring1:子表允许新增allowCancelstring1:子表允许删除allowEditstring1:子表允许编辑allowExportstringisdecryptstringdetailTablebooleanshowControlsArray of stringsdatamaskstringchildboolean or null是否是子流程batchTypeinteger or null批量通过 默认是-2:审批意见必填 -1：审批表单内容有必填项，0:允许 1：签名passBatchTypeinteger or null批量通过 默认是-2:审批意见必填 -1：审批表单内容有必填项，0:允许 1：签名overruleBatchTypeinteger or null批量否决 默认是-2:审批意见必填 -1：审批表单内容有必填项，0:允许 1：签名allowTransferboolean or nullallowForwardboolean or nullallowSignboolean or nullauthobject (approvalDetailFlowNodeAuth)passTypeListArray of integers审批通过需要的操作：100：审批意见 1: 签名 2:实名 3:实名+实人overruleTypeListArray of integers审批否决需要的操作：100：审批意见 1: 签名 2:实名 3:实名+实人encryptboolean or null登录密码验证callBackTypeinteger or null-1: 无配置 0:重新执行 1:直接返回审批节点nextIdstring or null下一节点IDflowIdsArray of strings or null流程ID列表flowsArray of strings or null流程列表descstring or null节点说明aliasstring or null别名actionIdstring or null方式：查找节点：1： 搜索，2：关联他表字段subProcessIdstring or null执行子流程idbtnMapobject or null自定义按钮名称property name*additional propertystringfieldRequiredboolean or null字段必填prveIdstring or nullresultTypeIdinteger or nullbatchApproveboolean or null是否勾选批量审批fastApproveboolean or nullallowUploadAttachmentboolean or nullignoreRequiredboolean or nullisCallBackboolean or nullsignatureTypeinteger or nullappobject (approvalDetailApp)iconColorstring图标颜色iconNamestring图标名称idstring or null应用 IDnamestring应用名称entityNamestring记录名describestring or null描述chargeIdstring or null工作表负责人typeinteger应用类型otherApkNamestring其他应用名称otherApkIdstring其他应用Idcountersignboolean or null是否是会签组countersignTypeinteger or null会签类型 1 全员通过 2单个通过signTypeinteger or null加签多人操作conditionobject or null会签通过的表达式，按比例通过property name*additional propertyanymultipleLevelTypeinteger是否是层级及类型multipleLevelinteger层级数 -1为最高级sortinteger顺序 默认值1assignedboolean是否已分配 默认值true,false 取消分配 未分配allowUrgeboolean允许触发者催办urgeTimestring or null最后一次催办时间debugEventDumpobject or null调试事件 原始值property name*additional propertyanyallowTaskRevokeBackNodeIdstring or null允许审批人撤回的节点idexplainstring or null审批填写说明explainMapobject or null多语言审批填写说明property name*additional propertyanycurrentWorkItemobject or null当前工作详情workIdstring工作项 IDworkItemIdstring待办项 IDtypeinteger类型workItemAccountobject (approvalAccount)accountIdstring账号 IDfullNamestring姓名fullnamestring姓名（兼容字段）avatarstring头像 URLstatusinteger状态isOwnerboolean or null是否拥有者receiveTimestring or null接收时间viewTimestring or null查看时间operationTypeinteger or null操作类型，0 等operationTimestring or null操作时间dueTimestring or null截止时间executeTimestring or null执行时间updateTimestring or null更新时间workItemLogobject or null最后一个日志contentstring or nullcreateDatestring创建时间，格式：yyyy-MM-dd HH:mm:ssactionintegeractionTargetstring or nullactionTargetNamestring or nullfieldsArray of objects or null (approvalDetailWorkItemLogField)Array idstringnamestringfromValuestringtoValuestringcountersignboolean or nullcountersignCompleteboolean or nullopinionstring or null审批意见opinionTypeinteger or null意见类型signatureobject or null签名bucketintegerkeystringserverstringauthTypeintegerlogIdsArray of strings or null行编辑日志idprincipalobject or null委托人accountIdstring账号 IDfullNamestring姓名fullnamestring姓名（兼容字段）avatarstring头像 URLstatusinteger状态isOwnerboolean or null是否拥有者administratorobject or null管理员accountIdstring账号 IDfullNamestring姓名fullnamestring姓名（兼容字段）avatarstring头像 URLstatusinteger状态isOwnerboolean or null是否拥有者fileIdsArray of strings or null附件filesArray of objects or null (approvalDetailAttachment)附件列表Array attachmentTypeintegerfromTypeintegerfileIDstringsourceIDstringcommentIDstringdocVersionIDstringaccountIdstringcreateUserNamestringcreateUserAvatarstringoriginalFilenamestringextstringfilesizeintegerappIDstringcreateTimestringupdateTimestringallowDownstringfileRealPathstringthumbnailNamestringthumbnailPathstringmiddleNamestringmiddlePathstringlargeThumbnailNamestringlargeThumbnailPathstringfilenamestringfilepathstringprivateDownloadUrlstringviewUrlstringpreviewUrlstringdownloadUrlstringoperationTypeListArray of integers or null可操作动作 3撤回 4通过 5拒绝 6转审 7加签 9提交 10转交 12打印operationUserRangeobject or null允许操作的类型对应可选的用户范围property name*additional propertyArray of stringsopinionTemplateobject or null通过否决的意见模版inputTypeinteger输入方式 1:自由输入 2:仅支持指定的模版opinionsobject意见列表property name*additional propertyArray of objects (approvalDetailOpinionTemplateOption)Array selectedbooleanvaluestringtitlestring or null标题processNamestring流程名字processIdstring流程idparentIdstring编辑版流程idisApprovalboolean是否是审批流flowNodeobject (approvalDetailFlowNode)namestring or null节点名称appIdstring or null应用 IDappTypeinteger or null应用类型selectNodeIdstring or null选中的节点IDselectNodeObjobject (approvalDetailSelectNodeObj)nodeIdstring节点IDnodeNamestring节点名称appIdstring应用 IDappNamestring应用名称appTypeinteger应用类型appTypeNamestring应用名称nodeTypeIdinteger类型 0发起节点 1网关 2分支 3填写 4审批 5通知 6动作 7:查找 8：webhook,9:公式,10:短信,11:邮件,12:延时,13:获取批量数据,14:代码块countersignboolean是否是会签组actionIdstring方式：查找节点：1： 搜索，2：关联他表字段formulaMapobject文本拼接字段对应的控件名称和节点名称mapproperty name*additional propertyanyidstring or nulltypeinteger or null类型triggerIdstring or null触发方式 用于发起节点 1新增 2修改triggerFieldstring or null触发指定控件triggerFieldsArray of strings触发指定控件列表formPropertiesArray of objects or null (approvalDetailFormProperty)表单属性Array idstring字段IDtypeinteger字段类型namestring字段名称propertyinteger字段属性 1只读 2编辑 3必填 4隐藏showCardinteger是否显示在待处理卡片上showTypestring关联字段用到的subFormPropertiesArray of strings子表的字段配置sectionIdstringworkflowboolean子表权限是否使用工作流配置的allowAddstring1:子表允许新增allowCancelstring1:子表允许删除allowEditstring1:子表允许编辑allowExportstringisdecryptstringdetailTablebooleanshowControlsArray of stringsdatamaskstringchildboolean or null是否是子流程batchTypeinteger or null批量通过 默认是-2:审批意见必填 -1：审批表单内容有必填项，0:允许 1：签名passBatchTypeinteger or null批量通过 默认是-2:审批意见必填 -1：审批表单内容有必填项，0:允许 1：签名overruleBatchTypeinteger or null批量否决 默认是-2:审批意见必填 -1：审批表单内容有必填项，0:允许 1：签名allowTransferboolean or nullallowForwardboolean or nullallowSignboolean or nullauthobject (approvalDetailFlowNodeAuth)passTypeListArray of integers审批通过需要的操作：100：审批意见 1: 签名 2:实名 3:实名+实人overruleTypeListArray of integers审批否决需要的操作：100：审批意见 1: 签名 2:实名 3:实名+实人encryptboolean or null登录密码验证callBackTypeinteger or null-1: 无配置 0:重新执行 1:直接返回审批节点nextIdstring or null下一节点IDflowIdsArray of strings or null流程ID列表flowsArray of strings or null流程列表descstring or null节点说明aliasstring or null别名actionIdstring or null方式：查找节点：1： 搜索，2：关联他表字段subProcessIdstring or null执行子流程idbtnMapobject or null自定义按钮名称property name*additional propertystringfieldRequiredboolean or null字段必填prveIdstring or nullresultTypeIdinteger or nullbatchApproveboolean or null是否勾选批量审批fastApproveboolean or nullallowUploadAttachmentboolean or nullignoreRequiredboolean or nullisCallBackboolean or nullsignatureTypeinteger or nullbackFlowNodesArray of objects (approvalDetailFlowNode)回退节点列表Array namestring or null节点名称appIdstring or null应用 IDappTypeinteger or null应用类型selectNodeIdstring or null选中的节点IDselectNodeObjobject (approvalDetailSelectNodeObj)nodeIdstring节点IDnodeNamestring节点名称appIdstring应用 IDappNamestring应用名称appTypeinteger应用类型appTypeNamestring应用名称nodeTypeIdinteger类型 0发起节点 1网关 2分支 3填写 4审批 5通知 6动作 7:查找 8：webhook,9:公式,10:短信,11:邮件,12:延时,13:获取批量数据,14:代码块countersignboolean是否是会签组actionIdstring方式：查找节点：1： 搜索，2：关联他表字段formulaMapobject文本拼接字段对应的控件名称和节点名称mapproperty name*additional propertyanyidstring or nulltypeinteger or null类型triggerIdstring or null触发方式 用于发起节点 1新增 2修改triggerFieldstring or null触发指定控件triggerFieldsArray of strings触发指定控件列表formPropertiesArray of objects or null (approvalDetailFormProperty)表单属性Array idstring字段IDtypeinteger字段类型namestring字段名称propertyinteger字段属性 1只读 2编辑 3必填 4隐藏showCardinteger是否显示在待处理卡片上showTypestring关联字段用到的subFormPropertiesArray of strings子表的字段配置sectionIdstringworkflowboolean子表权限是否使用工作流配置的allowAddstring1:子表允许新增allowCancelstring1:子表允许删除allowEditstring1:子表允许编辑allowExportstringisdecryptstringdetailTablebooleanshowControlsArray of stringsdatamaskstringchildboolean or null是否是子流程batchTypeinteger or null批量通过 默认是-2:审批意见必填 -1：审批表单内容有必填项，0:允许 1：签名passBatchTypeinteger or null批量通过 默认是-2:审批意见必填 -1：审批表单内容有必填项，0:允许 1：签名overruleBatchTypeinteger or null批量否决 默认是-2:审批意见必填 -1：审批表单内容有必填项，0:允许 1：签名allowTransferboolean or nullallowForwardboolean or nullallowSignboolean or nullauthobject (approvalDetailFlowNodeAuth)passTypeListArray of integers审批通过需要的操作：100：审批意见 1: 签名 2:实名 3:实名+实人overruleTypeListArray of integers审批否决需要的操作：100：审批意见 1: 签名 2:实名 3:实名+实人encryptboolean or null登录密码验证callBackTypeinteger or null-1: 无配置 0:重新执行 1:直接返回审批节点nextIdstring or null下一节点IDflowIdsArray of strings or null流程ID列表flowsArray of strings or null流程列表descstring or null节点说明aliasstring or null别名actionIdstring or null方式：查找节点：1： 搜索，2：关联他表字段subProcessIdstring or null执行子流程idbtnMapobject or null自定义按钮名称property name*additional propertystringfieldRequiredboolean or null字段必填prveIdstring or nullresultTypeIdinteger or nullbatchApproveboolean or null是否勾选批量审批fastApproveboolean or nullallowUploadAttachmentboolean or nullignoreRequiredboolean or nullisCallBackboolean or nullsignatureTypeinteger or nullcallBackNodeTypeinteger or null0:以上所有 1:仅开始 2：仅上一个 3：指定节点instanceTypeinteger申请表单状态 -1删除，0撤回，1正常，2草稿btnMapobject or null按钮对应的名称property name*additional propertyanystatusinteger状态 1进行中，2完成，3中止，4失败currentWorkIdsArray of strings当前步骤ID列表signOperationTypeinteger or null加签操作类型 0出选择 1审批前加签 2审批后加签allowTaskRevokeBackNodeIdstring or null允许审批人撤回的节点idprintListArray of objects (approvalDetailApp)打印模版列表Array iconColorstring图标颜色iconNamestring图标名称idstring or null应用 IDnamestring应用名称entityNamestring记录名describestring or null描述chargeIdstring or null工作表负责人typeinteger应用类型otherApkNamestring其他应用名称otherApkIdstring其他应用IddisabledPrintboolean是否关闭系统打印recordTitlestring or null待办标题ownerAccountobject or null数据拥有者accountIdstring账号 IDfullNamestring姓名fullnamestring姓名（兼容字段）avatarstring头像 URLstatusinteger状态isOwnerboolean or null是否拥有者createAccountobject or null数据创建者，实际流程触发者信息accountIdstring账号 IDfullNamestring姓名fullnamestring姓名（兼容字段）avatarstring头像 URLstatusinteger状态isOwnerboolean or null是否拥有者createDatestring or null数据创建时间appobject or null应用信息idstring应用Idnamestring应用名称describestring应用描述iconstring图标iconColorstring图标颜色iconUrlstring图标地址 |                                                     |

get/v3/app/workflow/{worksheet_id}/rows/{row_id}/approval/{approval_id}

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"success": true,
"data": {
"companyId": "78e6b44e-10ab-443c-9030-de66e0067f30",
"works": [
{
"instanceId": "69bce862a937e243ac9e9c38",
"workId": "69bce862a937e243ac9e9c40",
"workItems": [
{}],
"flowNode": {
"name": "流程发起节点",
"appId": "",
"appType": 9,
"selectNodeId": "",
"selectNodeObj": {},
"formulaMap": { },
"id": "643766f9818a042e6c0f18a4",
"type": 0,
"triggerId": "64376661818a042e6c0f1587",
"triggerField": "",
"triggerFields": [ ],
"child": false,
"batchType": -1,
"passBatchType": -1,
"overruleBatchType": -1,
"auth": {},
"encrypt": false,
"callBackType": -1,
"nextId": "",
"flowIds": [ ],
"flows": [ ]},
"app": {
"iconColor": "",
"iconName": "",
"id": null,
"name": "",
"entityName": "",
"describe": null,
"chargeId": null,
"type": 0,
"otherApkName": "",
"otherApkId": ""},
"countersign": null,
"countersignType": null,
"signType": null,
"condition": null,
"multipleLevelType": 0,
"multipleLevel": -1,
"sort": 1,
"assigned": true,
"allowUrge": false,
"urgeTime": null,
"debugEventDump": null,
"allowTaskRevokeBackNodeId": null,
"explain": null,
"explainMap": null},
{
"instanceId": "69bce862a937e243ac9e9c38",
"workId": "69bce862a937e243ac9e9c44",
"workItems": [
{}],
"flowNode": {
"name": "审批1",
"appId": "",
"appType": 9,
"selectNodeId": "",
"selectNodeObj": {},
"formulaMap": { },
"id": "64376702818a042e6c0f18ff",
"type": 4,
"triggerField": "",
"triggerFields": [ ],
"formProperties": [ ],
"child": false,
"batchType": -1,
"passBatchType": -1,
"overruleBatchType": -1,
"auth": {},
"encrypt": false,
"callBackType": -1,
"nextId": "",
"flowIds": [ ],
"flows": [ ]},
"app": {
"iconColor": "",
"iconName": "",
"id": null,
"name": "",
"entityName": "",
"describe": null,
"chargeId": null,
"type": 0,
"otherApkName": "",
"otherApkId": ""},
"countersign": false,
"countersignType": null,
"signType": null,
"condition": null,
"multipleLevelType": 0,
"multipleLevel": -1,
"sort": 1,
"assigned": true,
"allowUrge": false,
"urgeTime": null,
"debugEventDump": null,
"allowTaskRevokeBackNodeId": null,
"explain": null,
"explainMap": null}],
"currentWork": null,
"currentWorkItem": {
"workId": "69bce862a937e243ac9e9c44",
"workItemId": "69bce862a937e243ac9e9c45",
"type": 4,
"workItemAccount": {
"accountId": "d0e9f1d7-ed3d-4284-8d12-77c74313f208",
"fullName": "大强",
"avatar": "https://dn-mdpic.mingdao.com/UserAvatar/default9.png",
"status": 1,
"isOwner": null,
"fullname": "大强"},
"receiveTime": "2026-03-20 14:25:38",
"viewTime": "2026-03-20 14:25:56",
"operationType": 0,
"operationTime": null,
"dueTime": null,
"executeTime": null,
"updateTime": null,
"workItemLog": {
"content": "已查看",
"createDate": "2026-03-20 14:25:56",
"action": 3,
"actionTarget": null,
"actionTargetName": null,
"fields": [
{}]},
"countersign": false,
"countersignComplete": false,
"opinion": "同意",
"opinionType": 0,
"signature": {
"bucket": 1,
"key": "signature/demo.png",
"server": "https://file.example.com",
"authType": 0},
"logIds": [
"log_1"],
"principal": null,
"administrator": null,
"fileIds": [
"file_1"],
"files": [
{
"attachmentType": 1,
"fromType": 0,
"fileID": "file_1",
"sourceID": "source_1",
"commentID": "",
"docVersionID": "",
"accountId": "d0e9f1d7-ed3d-4284-8d12-77c74313f208",
"createUserName": "大强",
"createUserAvatar": "https://dn-mdpic.mingdao.com/UserAvatar/default9.png",
"originalFilename": "approval.pdf",
"ext": "pdf",
"filesize": 1024,
"appID": "app_1",
"createTime": "2026-03-20 14:25:56",
"updateTime": "2026-03-20 14:25:56",
"allowDown": "1",
"fileRealPath": "/files/approval.pdf",
"thumbnailName": "",
"thumbnailPath": "",
"middleName": "",
"middlePath": "",
"largeThumbnailName": "",
"largeThumbnailPath": "",
"filename": "approval.pdf",
"filepath": "/files/approval.pdf",
"privateDownloadUrl": "https://file.example.com/private/approval.pdf",
"viewUrl": "https://file.example.com/view/approval.pdf",
"previewUrl": "https://file.example.com/preview/approval.pdf",
"downloadUrl": "https://file.example.com/download/approval.pdf"}]},
"operationTypeList": [
[
4,
5,
12]],
"operationUserRange": {
"4": [
"user",
"department"]},
"opinionTemplate": {
"inputType": 1,
"opinions": {
"pass": [
{}]}},
"title": "2",
"ownerAccount": {
"accountId": "owner_1",
"fullName": "拥有者",
"avatar": "https://dn-mdpic.mingdao.com/UserAvatar/default1.png",
"status": 1,
"isOwner": true,
"fullname": "拥有者"},
"createAccount": {
"accountId": "creator_1",
"fullName": "创建者",
"avatar": "https://dn-mdpic.mingdao.com/UserAvatar/default2.png",
"status": 1,
"isOwner": false,
"fullname": "创建者"},
"createDate": "2026-03-20 14:20:00",
"processName": "发起审批",
"processId": "6437681a818a042e6c0f20a5",
"parentId": "643766f9818a042e6c0f18a7",
"isApproval": true,
"flowNode": {
"name": "审批节点",
"desc": "当前审批节点",
"alias": "approve_node",
"appId": "",
"appType": 1,
"selectNodeId": "",
"selectNodeObj": {
"nodeId": "",
"nodeName": "",
"appId": "",
"appName": "",
"appType": -1,
"appTypeName": "",
"nodeTypeId": -1,
"countersign": false,
"actionId": ""},
"formulaMap": { },
"id": "node_1",
"type": -1,
"isCallBack": false,
"signatureType": 0,
"allowTransfer": false,
"allowForward": false,
"allowSign": false,
"auth": {
"passTypeList": [ ],
"overruleTypeList": [ ]},
"encrypt": false,
"allowUploadAttachment": true,
"ignoreRequired": false},
"backFlowNodes": [ ],
"callBackNodeType": null,
"app": {
"id": "apk_1",
"name": "审批应用",
"describe": "用于合同审批",
"icon": "worksheet",
"iconColor": "#4CAF50",
"iconUrl": "https://dn-mdpic.mingdao.com/icon.png"},
"instanceType": 1,
"btnMap": null,
"status": 1,
"currentWorkIds": [
"69bce862a937e243ac9e9c44"],
"signOperationType": null,
"allowTaskRevokeBackNodeId": null,
"printList": [ ],
"disabledPrint": false,
"recordTitle": null}}
```

## 知识库

## 获取应用下知识库列表

获取当前应用下的知识库列表

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/jsonoptional

| knowledgeIds | Array of strings指定返回知识库列表：空数组表示返回全部；非空则仅返回指定 ID 的知识库；不传默认为空数组 |
| ------------ | ------------------------------------------------------------ |
|              |                                                              |

### Responses

##### Response Schema: application/json

| error_code                                                   | integer错误代码（成功时通常为 0） |
| ------------------------------------------------------------ | --------------------------------- |
| error_msg                                                    | string错误消息                    |
| data                                                         | Array of objects                  |
| Array idstring知识库 idnamestring知识库名称remarkstring描述modelstring绑定的嵌入模型 |                                   |

post/v3/app/knowledge/list

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"knowledgeIds": [ ]}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"error_code": 0,
"error_msg": "",
"data": [
{
"id": "kb_001",
"name": "示例知识库",
"remark": "用于产品说明文档的知识库",
"model": "text-embedding-3-large"}]}
```

## 知识库检索

在指定知识库中按查询文本进行检索，支持向量/全文/混合模式

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/jsonrequired

| knowledgeIdsrequired                                         | Array of strings指定检索的知识库 ID 列表；空数组表示全部；非空则仅检索指定知识库 |
| ------------------------------------------------------------ | ------------------------------------------------------------ |
| queryrequired                                                | string查询文本                                               |
| searchModerequired                                           | stringEnum: "vector" "keyword" "hybrid"检索模式：vector=向量检索，keyword=全文检索，hybrid=混合检索 |
| topK                                                         | integer返回命中上限（默认 10，>=1）                          |
| minRelevance                                                 | number仅 vector 生效；低于阈值的不返回（范围 0~1）           |
| rrfK                                                         | integer仅 hybrid 生效；RRF 参数 k（默认 60）                 |
| filter                                                       | object                                                       |
| worksheetIdsArray of strings工作表范围typesArray of stringsItems Enum: "record" "record_attachment" "discussion_attachment" "discussion"内容范围：record 记录 / record_attachment 记录附件 / discussion_attachment 讨论附件 / discussion 讨论；不传则检索所有 |                                                              |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否成功               |
| ------------------------------------------------------------ | ----------------------------- |
| error_code                                                   | integer业务错误码；0 表示成功 |
| data                                                         | object                        |
| chunksArray of objectsArray scorenumber排序得分knowledgeIdstring命中结果所属的知识库 idknowledgeNamestring命中结果所属的知识库名称chunkIdstring内容块唯一 IDcontentstring命中的文本内容typestringEnum: "record" "record_attachment" "discussion_attachment" "discussion"内容类型rowIdstring记录 ID（命中记录或其附件时返回）appIdstring应用 IDworksheetIdstring工作表 IDworksheetNamestring工作表名称fieldstring字段 ID（仅命中附件块时返回）fieldNamestring字段名称（仅命中附件块时返回）updatedAtstring更新时间recordTitlestring记录标题attachmentIdstring附件 ID（仅命中附件块时返回）attachmentNamestring附件名称（命中附件时返回）matchstringEnum: "raw" "enhanced"命中类型：raw=原块命中，enhanced=增强块命中 |                               |

post/v3/app/knowledge/search

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"knowledgeIds": [
"string"],
"query": "如何恢复删除的工作表？",
"searchMode": "hybrid",
"topK": 10,
"minRelevance": 0.5,
"rrfK": 60,
"filter": {
"worksheetIds": [
"string"],
"types": [
"record"]}}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"success": true,
"error_code": 0,
"data": {
"chunks": [
{
"score": 0,
"knowledgeId": "string",
"knowledgeName": "string",
"chunkId": "string",
"content": "string",
"type": "record",
"rowId": "string",
"appId": "string",
"worksheetId": "string",
"worksheetName": "string",
"field": "string",
"fieldName": "string",
"updatedAt": "string",
"recordTitle": "string",
"attachmentId": "string",
"attachmentName": "string",
"match": "raw"}]}}
```

## 选项集

## 获取选项集列表

获取应用下选项集列表

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功                            |
| ------------------------------------------------------------ | ---------------------------------------------- |
| error_code                                                   | integer错误代码                                |
| error_msg                                                    | string错误消息                                 |
| data                                                         | object (optionSetListResult)选项集列表查询结果 |
| optionsetsArray of objects (optionSetListItem)选项集列表Array idrequiredstring选项集IDnamerequiredstring选项集名称accountIdrequiredstring账户IDworksheetIdsrequiredArray of strings引用选项集的工作表列表optionsrequiredArray of objects选项列表Array keyrequiredstring选项idvaluerequiredstring选项值，不允许重复indexrequiredinteger选项排序值: 必须为整数，越小越靠前isDeletedrequiredboolean该选项是否已被删除colorrequiredstring颜色值scorerequiredinteger选项分值enableColorrequiredboolean启用彩色enableScorerequiredboolean启用分值 |                                                |

get/v3/app/optionsets

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"optionsets": [
{
"id": "optionset123",
"name": "状态选项集",
"accountId": "account123",
"worksheetIds": [
"worksheet123",
"worksheet456"],
"options": [
{},
{}],
"enableColor": true,
"enableScore": true}]},
"success": true}
```

## 创建选项集

创建选项集信息 数据包括：选项集名称、选项集信息（选项值、排序、颜色、分值）

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/json

| namerequired                                                 | string选项集名称       |
| ------------------------------------------------------------ | ---------------------- |
| optionsrequired                                              | Array of objects选项集 |
| Array valuerequiredstring选项值，不允许重复indexrequiredinteger选项排序值: 必须为整数，越小越靠前colorrequiredstring颜色值: colorful为true时生效，参考值scorerequirednumber分值，enableScore为true时生效，允许小数和正负值 |                        |
| enableColorrequired                                          | boolean启用彩色        |
| enableScorerequired                                          | boolean启用分值        |

### Responses

##### Response Schema: application/json

| success                    | boolean是否调用成功                  |
| -------------------------- | ------------------------------------ |
| error_code                 | integer错误代码                      |
| error_msg                  | string错误消息                       |
| data                       | object (optionSetInfo)选项集创建结果 |
| optionsetIdstring选项集 ID |                                      |

post/v3/app/optionsets

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"name": "状态选项集",
"options": [
{
"value": "进行中",
"index": 1,
"color": "#2196F3",
"score": 50},
{
"value": "已完成",
"index": 2,
"color": "#4CAF50",
"score": 100}],
"enableColor": true,
"enableScore": true}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"optionsetId": "option_set_123"},
"success": true}
```

## 编辑选项集

编辑选项集

##### path Parameters

| optionset_idrequired | string选项集ID |
| -------------------- | -------------- |
|                      |                |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/json

| namerequired                                                 | string选项集名称       |
| ------------------------------------------------------------ | ---------------------- |
| optionsrequired                                              | Array of objects选项集 |
| Array keyrequiredstring选项的Keyvaluerequiredstring选项值，不允许重复indexrequiredinteger选项排序值: 必须为整数，越小越靠前colorrequiredstring颜色值: colorful为true时生效，参考值scorenumber分值，enableScore为true时生效，允许小数和正负值 |                        |
| enableColorrequired                                          | boolean启用彩色        |
| enableScorerequired                                          | boolean启用分值        |

### Responses

##### Response Schema: application/json

| success    | boolean是否调用成功 |
| ---------- | ------------------- |
| error_code | integer错误代码     |
| error_msg  | string错误消息      |
| data       | object              |

put/v3/app/optionsets/{optionset_id}

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"name": "更新后的选项集",
"options": [
{
"key": "key1",
"value": "更新选项1",
"index": 1,
"color": "#FF5722",
"score": 60}],
"enableColor": true,
"enableScore": true}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": { },
"success": true}
```

## 停用选项集

停用选项集

##### path Parameters

| optionset_idrequired | string选项集ID |
| -------------------- | -------------- |
|                      |                |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success    | boolean是否调用成功 |
| ---------- | ------------------- |
| error_code | integer错误代码     |
| error_msg  | string错误消息      |
| data       | object              |

delete/v3/app/optionsets/{optionset_id}

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": { },
"success": true}
```

## 角色

## 获取角色列表

获取应用下角色列表

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功                     |
| ------------------------------------------------------------ | --------------------------------------- |
| error_code                                                   | integer错误代码                         |
| error_msg                                                    | string错误消息                          |
| data                                                         | object (roleListResult)角色列表查询结果 |
| rolesArray of objects (roleListItem)角色列表Array idrequiredstring角色Idnamerequiredstring角色名称roleTyperequiredstring角色类型descriptionrequiredstring角色描述accountsrequiredArray of objects (user)用户列表Array idrequiredstring人员 idnamerequiredstring名称avatarrequiredstring头像地址isPortalrequiredboolean是否为门户用户statusrequiredinteger状态accountIdstring人员 id (兼容字段)fullnamestring名称 (兼容字段)departmentTreesArray of objects部门树列表Array idrequiredstring部门 idnamerequiredstring部门名称departmentsrequiredArray of objects部门列表Array idrequiredstring部门 idnamerequiredstring部门名称jobsrequiredArray of objects职位列表Array idrequiredstring职位 idnamerequiredstring职位名称orgRoleIdsrequiredArray of strings组织角色ID列表 |                                         |

get/v3/app/roles

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"roles": [
{
"id": "角色Id",
"name": "角色名称",
"roleType": "角色类型",
"description": "角色描述",
"accounts": [
{}],
"departments": [
{}],
"jobs": [
{}],
"orgRoleIds": [
"组织角色ID"]}]},
"success": true}
```

## 创建角色

创建角色 信息包含：角色名称、描述、权限信息

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/json

| namerequired                                                 | string角色名称                                               |
| ------------------------------------------------------------ | ------------------------------------------------------------ |
| descriptionrequired                                          | string角色描述                                               |
| hideAppForMembers                                            | string是否对成员隐藏应用,true：隐藏，false：不隐藏           |
| typerequired                                                 | string角色类型 0：自定义角色                                 |
| permissionScoperequired                                      | string分发所有应用项: 80：可查看、编辑、删除所有记录 60：可查看所有记录，但只能编辑、删除自己拥有的记录 30：可查看加入的，只能编辑、删除自己拥有的记录 20：对所有记录只有查看权限 0：分发有权限应用项 |
| globalPermissions                                            | object (globalPermissions)全局权限配置                       |
| addRecordrequiredboolean添加记录权限，true 有权限，false 无权限sharerequiredboolean视图和记录的公开分享权限，true 有权限，false 无权限importrequiredboolean导入权限，true 有权限，false 无权限exportrequiredboolean导出权限，true 有权限，false 无权限discussrequiredboolean讨论权限，true 有权限，false 无权限systemPrintrequiredboolean系统打印，true 有权限，false 无权限attachmentDownloadrequiredboolean附件下载，true 有权限，false 无权限logrequiredboolean日志，true 有权限，false 无权限 |                                                              |
| worksheetPermissions                                         | Array of objects工作表权限明细，仅在permissionScope为0时生效 |
| Array idstring工作表IdrecordDataScoperequiredobject行记录的数据权限范围readrequiredinteger查看权限范围 0：未授权 20：仅我拥有的 30：我的及下属的 100：全部的editrequiredinteger编辑权限范围 0：未授权 20：仅我拥有的 30：我的及下属的 100：全部的deleterequiredinteger删除权限范围 0：未授权 20：仅我拥有的 30：我的及下属的 100：全部的worksheetActionsrequiredobject工作表动作权限shareViewrequiredboolean公开分享视图权限importrequiredboolean工作表导入权限exportrequiredboolean工作表导出权限discussrequiredboolean工作表讨论权限batchOperationrequiredboolean工作表批量操作权限paymentActionsrequiredobject支付权限payrequiredboolean工作表中付款权限recordActionsrequiredobject行记录动作权限addrequiredboolean添加记录权限sharerequiredboolean公开分享记录权限discussrequiredboolean记录讨论权限systemPrintrequiredboolean记录系统打印权限attachmentDownloadrequiredboolean记录附件下载权限logrequiredboolean记录日志权限recordPermissionInViewsrequiredArray of objects在视图下的行记录权限Array viewIdrequiredstring视图IDreadrequiredboolean查看行记录权限editrequiredboolean编辑行记录权限deleterequiredboolean删除行记录权限fieldPermissionsrequiredArray of objects字段权限Array idrequiredstring字段IDaddrequiredboolean新增字段权限readrequiredboolean查看字段权限editrequiredboolean编辑字段权限decryptboolean解密字段权限 |                                                              |
| pagePermissions                                              | Array of objects自定义页面权限明细，仅在permissionScope为0时生效 |
| Array idrequiredstring自定义页面IDenablerequiredboolean是否可以查看自定义页面 |                                                              |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功       |
| ------------------------------------------------------------ | ------------------------- |
| error_code                                                   | integer错误代码           |
| error_msg                                                    | string错误消息            |
| data                                                         | object (roleInfo)角色信息 |
| idstring角色 idnamestring角色名称roleTypeinteger角色类型descstring描述usersArray of strings用户信息departmentsArray of strings部门departmentTreesArray of strings部门树projectOrganizesArray of strings组织角色jobsArray of strings职位 |                           |

post/v3/app/roles

### Request samples

- Payload

Content type

application/json

Example

permissionScope=30 示例permissionScope=0 示例permissionScope=30 示例

```
{
"name": "测试角色1",
"description": "测试创建角色",
"hideAppForMembers": "false",
"type": "0",
"permissionScope": "30"}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"id": "6825715d-92cc-4e15-83ce-8e39d1a667bc",
"name": "新角色40",
"roleType": 0,
"desc": "",
"users": [ ],
"departments": [ ],
"departmentTrees": [ ],
"projectOrganizes": [ ],
"jobs": [ ]},
"success": true}
```

## 获取角色详情

获取角色详情

##### path Parameters

| role_idrequired | string角色ID |
| --------------- | ------------ |
|                 |              |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功             |
| ------------------------------------------------------------ | ------------------------------- |
| error_code                                                   | integer错误代码                 |
| error_msg                                                    | string错误消息                  |
| data                                                         | object (roleDetail)角色详情信息 |
| idstring角色 idnamestring角色名称descriptionstring角色描述permissionScopestring分发所有应用项, 80：可查看、编辑、删除所有记录; 60：可查看所有记录，但只能编辑、删除自己拥有的记录; 30：可查看加入的，只能编辑、删除自己拥有的记录; 20：对所有记录只有查看权限; 0：分发有权限应用项typestring角色类型 0：自定义角色hideAppForMembersstring是否对成员隐藏应用,true：隐藏，false：不隐藏globalPermissionsobject (globalPermissions)全局权限配置addRecordrequiredboolean添加记录权限，true 有权限，false 无权限sharerequiredboolean视图和记录的公开分享权限，true 有权限，false 无权限importrequiredboolean导入权限，true 有权限，false 无权限exportrequiredboolean导出权限，true 有权限，false 无权限discussrequiredboolean讨论权限，true 有权限，false 无权限systemPrintrequiredboolean系统打印，true 有权限，false 无权限attachmentDownloadrequiredboolean附件下载，true 有权限，false 无权限logrequiredboolean日志，true 有权限，false 无权限worksheetPermissionsArray of objects工作表权限明细，仅在permissionScope为0时生效Array idstring工作表IdrecordDataScoperequiredobject行记录的数据权限范围readrequiredinteger查看权限范围 0：未授权 20：仅我拥有的 30：我的及下属的 100：全部的editrequiredinteger编辑权限范围 0：未授权 20：仅我拥有的 30：我的及下属的 100：全部的deleterequiredinteger删除权限范围 0：未授权 20：仅我拥有的 30：我的及下属的 100：全部的worksheetActionsrequiredobject工作表动作权限shareViewrequiredboolean公开分享视图权限importrequiredboolean工作表导入权限exportrequiredboolean工作表导出权限discussrequiredboolean工作表讨论权限batchOperationrequiredboolean工作表批量操作权限paymentActionsrequiredobject支付权限payrequiredboolean工作表中付款权限recordActionsrequiredobject行记录动作权限addrequiredboolean添加记录权限sharerequiredboolean公开分享记录权限discussrequiredboolean记录讨论权限systemPrintrequiredboolean记录系统打印权限attachmentDownloadrequiredboolean记录附件下载权限logrequiredboolean记录日志权限recordPermissionInViewsrequiredArray of objects在视图下的行记录权限Array viewIdrequiredstring视图IDreadrequiredboolean查看行记录权限editrequiredboolean编辑行记录权限deleterequiredboolean删除行记录权限fieldPermissionsrequiredArray of objects字段权限Array idrequiredstring字段IDaddrequiredboolean新增字段权限readrequiredboolean查看字段权限editrequiredboolean编辑字段权限decryptboolean解密字段权限pagePermissionsArray of objects自定义页面权限明细，仅在permissionScope为0时生效Array idrequiredstring自定义页面IDenablerequiredboolean是否可以查看自定义页面 |                                 |

get/v3/app/roles/{role_id}

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"id": "role123",
"name": "管理员",
"description": "系统管理员角色",
"permissionScope": "80",
"type": "0",
"hideAppForMembers": "false",
"globalPermissions": {
"addRecord": true,
"share": true,
"import": true,
"export": true,
"discuss": true,
"systemPrint": true,
"attachmentDownload": true,
"log": true},
"worksheetPermissions": [
{
"id": "worksheet123",
"recordDataScope": {
"read": 100,
"edit": 100,
"delete": 100},
"worksheetActions": {
"shareView": true,
"import": true,
"export": true,
"discuss": true,
"batchOperation": true}}],
"pagePermissions": [
{
"id": "page123",
"enable": true}]},
"success": true}
```

## 删除角色

删除角色

##### path Parameters

| role_idrequired | string角色ID |
| --------------- | ------------ |
|                 |              |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success    | boolean是否调用成功 |
| ---------- | ------------------- |
| error_code | integer错误代码     |
| error_msg  | string错误消息      |
| data       | object空对象        |

delete/v3/app/roles/{role_id}

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"success": true,
"data": { }}
```

## 添加角色成员

添加角色成员信息 数据包括：添加用户、职位、部门

##### path Parameters

| role_idrequired | string角色ID |
| --------------- | ------------ |
|                 |              |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/json

| userIds            | Array of strings用户ID合集                 |
| ------------------ | ------------------------------------------ |
| departmentIds      | Array of strings部门ID合集                 |
| departmentTreeIds  | Array of strings部门树ID合集（包含子部门） |
| jobIds             | Array of strings职位ID合集                 |
| projectOrganizeIds | Array of strings组织角色ID合集             |

### Responses

##### Response Schema: application/json

| success    | boolean是否调用成功            |
| ---------- | ------------------------------ |
| error_code | integer错误代码                |
| error_msg  | string错误消息                 |
| data       | object (addMemberResult)空对象 |

post/v3/app/roles/{role_id}/members

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"userIds": [
"user123",
"user456"],
"departmentIds": [
"dept123"],
"departmentTreeIds": [
"deptTree123"],
"jobIds": [
"job123",
"job456"],
"projectOrganizeIds": [
"org123"]}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"addedCount": 5,
"successUsers": [
"user123",
"user456"],
"successDepartments": [
"dept123"],
"failedItems": [ ]},
"success": true}
```

## 移除角色成员

移出角色下成员

##### path Parameters

| role_idrequired | string角色ID |
| --------------- | ------------ |
|                 |              |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

##### Request Body schema: application/jsonrequired

| userIds           | Array of strings用户ID列表     |
| ----------------- | ------------------------------ |
| departmentIds     | Array of strings部门ID列表     |
| departmentTreeIds | Array of strings部门树ID列表   |
| jobIds            | Array of strings职位ID列表     |
| orgRoleIds        | Array of strings组织角色ID列表 |

### Responses

##### Response Schema: application/json

| success    | boolean是否调用成功 |
| ---------- | ------------------- |
| error_code | integer错误代码     |
| error_msg  | string错误消息      |
| data       | object空数据对象    |

delete/v3/app/roles/{role_id}/members

### Request samples

- Payload

Content type

application/json

Expand allCollapse all

```
{
"userIds": [
"string"],
"departmentIds": [
"string"],
"departmentTreeIds": [
"string"],
"jobIds": [
"string"],
"orgRoleIds": [
"string"]}
```

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"success": true,
"error_code": 0,
"error_msg": "string",
"data": { }}
```

## 成员退出所有角色

将指定成员退出应用下所有角色

##### path Parameters

| user_idrequired | string用户ID |
| --------------- | ------------ |
|                 |              |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success    | boolean是否调用成功 |
| ---------- | ------------------- |
| error_code | integer错误代码     |
| error_msg  | string错误消息      |
| data       | object空数据对象    |

delete/v3/app/roles/users/{user_id}

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"success": true,
"error_code": 0,
"error_msg": "string",
"data": { }}
```

## 公共查询

## 查找成员

根据输入的人员名称匹配用户，返回用户 ID、姓名、已脱敏的手机号和邮箱。

##### query Parameters

| name | string人员名称（精准匹配） |
| ---- | -------------------------- |
|      |                            |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功                     |
| ------------------------------------------------------------ | --------------------------------------- |
| error_code                                                   | integer错误代码                         |
| error_msg                                                    | string错误消息                          |
| data                                                         | object (memberSearchResult)成员查找结果 |
| usersrequiredArray of objects (memberInfo)用户列表Array accountIdrequiredstring用户IDfullnamestring姓名mobilestring带掩码的手机号emailstring邮箱，脱敏规则： 前缀长度 > 4：去掉前缀最后 4 位，余下部分 + **** + @域名。例：[abcdefg@example.com](mailto:abcdefg@example.com) → abc****@example.com 前缀长度 2～4：保留首字母 + *** + @域名。例：[ab@example.com](mailto:ab@example.com) → a***@example.comdepartmentsArray of objects (department_with_path)部门信息Array idrequiredstring部门idnamerequiredstring部门名称pathrequiredstring部门路径 "最高级部门名称/.../父部门名称"pathNodesArray of objects部门路径列表 |                                         |

get/v3/users/lookup

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"users": [
{
"accountId": "user_001",
"name": "Alice",
"mobile": "138****5678",
"email": "ali****@mail.com",
"departments": [
{}]}]},
"success": true}
```

## 查找部门

根据输入的部门名称匹配部门，返回部门 ID 和名称。

##### query Parameters

| name | string部门名称（精准匹配） |
| ---- | -------------------------- |
|      |                            |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功                         |
| ------------------------------------------------------------ | ------------------------------------------- |
| error_code                                                   | integer错误代码                             |
| error_msg                                                    | string错误消息                              |
| data                                                         | object (departmentSearchResult)部门查找结果 |
| departmentsrequiredArray of objects (departmentInfo)部门列表Array idrequiredstring部门IDnamerequiredstring部门名称pathstring部门路径，格式：“最高级部门名称/.../ 父部门名称”pathNodesArray of objects部门路径列表Array idrequiredstring部门idnamerequiredstring部门名称 |                                             |

get/v3/departments/lookup

### Response samples

- 200

Content type

application/json

Expand allCollapse all

```
{
"data": {
"departments": [
{
"id": "7fb381a3-d559-4b0c-a8fd-e1e8a6272442",
"name": "销售一部",
"path": "华东大区/上海分公司/销售部",
"pathNodes": [
{},
{},
{}]}]},
"success": true}
```

## 获取地区信息

获取地区信息，支持按ID查询或模糊搜索

##### query Parameters

| id     | string地区ID，不传则返回顶级地区列表 |
| ------ | ------------------------------------ |
| search | string模糊搜索内容，搜索地区名称     |

##### header Parameters

| HAP-Appkeyrequired | stringHAP应用密钥 |
| ------------------ | ----------------- |
| HAP-Signrequired   | stringHAP签名     |

### Responses

##### Response Schema: application/json

| success                                                      | boolean是否调用成功                       |
| ------------------------------------------------------------ | ----------------------------------------- |
| error_code                                                   | integer错误代码                           |
| error_msg                                                    | string错误消息                            |
| data                                                         | object (regionListResult)地区列表查询结果 |
| regionsArray of objects (regionInfo)地区列表Array idrequiredstring地区IDnamerequiredstring省、市、区/县名称pathrequiredstring地区路径lastrequiredboolean是否还有下级地区 |                                           |