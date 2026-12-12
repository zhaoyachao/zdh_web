<!-- START doctoc generated TOC please keep comment here to allow auto update -->
<!-- DON'T EDIT THIS SECTION, INSTEAD RE-RUN doctoc TO UPDATE -->
**Table of Contents**  *generated with [DocToc](https://github.com/thlorenz/doctoc)*

  
# 版本更新说明
  + v1.0 支持常用数据jdbc,hive,kafka,http,flume,redis,es,kudu,mongodb,hbase,cassandra,hdfs(csv,json,orc,parquet,xml,excel...),本地上传数据(csv)
  + v1.0 调度支持任务依赖等
 
  + v1.1 支持clickhouse-jdbc
  
  + v1.2 支持外部jar etl任务(任务状态需要外部jar 自己跟踪)
  
  + v1.3 支持drools 数据清理
  
  + v1.4 支持greenplum-jdbc
  
  + v2.0 删除外部jar 任务使用ssh 任务代替,ssh任务功能新增
  + v2.0 drools 任务增加支持多源和sql任务
  + v2.0 clickhouse,hive spark数据源优化
  + v2.0 spark sftp数据框架改动,增加sftp excel 和多分隔符支持
  + v2.0 调度重试机制优化,增加节点失败重发功能(任务重启)
  + v2.0 增加调度单独告警机制
  + v2.0 server 模块高可用机制改动为负载高可用
  + v2.0 hbase,drools jar冲突bug 修复
  + v2.0 支持ssh 任务静态脚本,动态脚本
  + v2.0 kafka,flume实时数据源删除必须使用jdbc输出源限制
  + v2.0 修复spark 监控bug,移动spark监控到总监控

  + v2.1 zdh_web 添加redis cluster 支持
  + v2.1 增加jdbc支持presto,mariadb,memsql,华为dws,阿里AnalyticDB,kylin,gbase,kingbase,redshift
  
  + v2.2 调度机制增加ack,无感故障转移
  + v2.2 优化所有前端界面,增加状态高亮
  + v2.2 sql 编辑支持高亮显示
  + v2.2 手动执行调度改为异步执行
  + v2.2 任务日志获取方式改变（时间获取改为标识符+时间获取）
  
  + v3.0 前端界面状态可视化优化
  + v3.0 去除task_logs 任务日志表,增加task_log_instance 表作为替换(大变动2.0 版本和3.0 完全不兼容)
  + v3.0 修复favicon显示bug
  + v3.0 增加调度器端的故障转移
  + v3.0 监控界面增加手动重试功能
  + v3.0 拆分quartz_job_info 调度任务表,每次执行调度任务会生成一个当前状态的实例表(重试,故障转移,ack等都基于实例表完成逻辑操作)
  + v3.0 增加单任务并行处理机制接口(只留了实现接口,并未做具体实现,暂不支持单任务并行)
  + v3.0 zdh_web项目增加调度器id(主要用做故障转移,判断任务是否是故障转移触发)
  + v3.0 手动执行删除重置功能(会生成一个实例,所以去掉重置功能)
  + v3.0 手动执行,调度执行都会删除之前的实例依赖(手动执行后,必须手动设置正确的调度时间)
  + v3.0 增加数据采集后端任务杀死功能
  + v3.0 增加超时告警任务-只告警不杀死
  + v3.0 hbase 删除jersey相关jar,解决jar冲突
  + v3.0 批量删除增加确认删除弹框
  + v3.0 修改spark 任务job组说明格式
  
  + v3.1 任务依赖检查实现方式修改
  + v3.1 增加cron 表达式生成页面
  + v3.1 文件名增加动态设置(根据时间生成特定规则文件名)
  + v3.1 启动时基础参数校验
  + v3.1 quartz 任务优先级设定
  + v3.1 增加支持quartz时间触发(串行+并行方式都支持)
  + v3.1 新增dag 工具类(计划3.2版本支持dag调度)
  
  + v4.0 实现调度拖拉拽
  + v4.0 重新实现任务发现机制
  + v4.0 增加任务组,子任务概念实现组任务
  + v4.0 实现dag调度
  + v4.0 实现调度流程图
  + v4.0 重新实现任务类型(4.x之前版本不兼容)
  + v4.0 增加greenplum-spark连接器
  + v4.0 全新逻辑,值得一试
  
  + v4.1 修复4.0 调度重试bug
  + v4.1 修复4.0 调度界面bug
  + v4.1 重新实现时间选取机制,调度性能提高
  + v4.1 修改监控界面去除组任务监控按钮添加子任务监控界面
  
  + v4.2 修复4.1bug
  + v4.2 sql脚本增加中文说明
  
  + v4.3 增加部分子任务重试机制
  + v4.3 增加手动执行部分子任务机制
  + v4.3 增加子任务运行时依赖图展示
  + v4.3 任务状态增加跳过状态
  + v4.3 优化logback日志配置
  + v4.3 修复手动重试新版bug
  + v4.3 删除zookeeper工具包
  + v4.3 删除[重复执行]调度任务模式
  + v4.3 删除mq配置信息
  + v4.3 删除netty工具包
  
  + v4.4 优化前端界面,日志界面每次打开新标签页
  + v4.4 优化超时告警
  + v4.4 修复SSH未结束异常
  + v4.4 删除多余的debug
  + v4.4 调整quartz延迟启动60s->20s
  + v4.4 删除线程池(影响SSH任务-待优化)
  
  + v4.5 修复检查任务组时空类型异常
  
  + v4.6 优化日志记录界面,增加日志下载,优化日志展示风格
  + v4.6 补充tidb任务说明
  + v4.6 增加自定义时间参数(高级使用)
  + v4.6 优化调度拖拽逻辑,简化数据结构
  + v4.6 修改jinjava 版本为2.5.6
  + v4.6 增加调度任务禁用功能
  + v4.6 增加调度任务组模块
  + v4.6 增加权限管理功能,功能菜单权限
  + v4.6 增加外部jdbc任务依赖检查

  + v4.7 修复4.6jdbc依赖检查杀死问题
  + v4.7 修复执行器死亡检测不到问题
  + v4.7 修复监控主界面杀死任务组问题
  + v4.7 计划支持滚动升级(目前滚动升级只完成了一键部署和扩容功能,未实现动态管理web节点上下线)
  + v4.7 升级jsch 版本为0.1.55
  + v4.7 优化任务界面模糊查询
  + v4.7 优化日志界面时间
  + v4.7 优化shell脚本特殊符号
  
  + v4.7.1 新增一键部署及优化
  + v4.7.2 修复js中多余alert
  + v4.7.2 修复jdbc任务依赖时无效bug
  + v4.7.3 增加任务触发模式(上游成功触发?上游失败触发)
  + v4.7.3 task_log_instance 增加depend_level 字段(作用判断任务触发状态)
  + v4.7.3 优化任务组监控界面进度中文注释信息
  + v4.7.4 修复任务组杀死时部分任务依旧显示运行中bug
  + v4.7.5 增加采集任务指定集群执行(仅支持etl采集任务,对jdbc,shell,group等检查依赖任务无此功能,切换调度集群更方便如yarn)
  + v4.7.6 无大修改,优化logback 配置文件启用滚动日志
  + v4.7.7 优化jdbc任务禁用按钮
  + v4.7.7 增加jdbc依赖任务写入功能(之前版本只支持查询不支持写入-指标完成标识功能衍化)
  + v4.7.8 增加给作者提bug(联系作者)功能
  + v4.7.9 废弃JdbcJob,HdfsJob,以任务流依赖检查模块实现依赖检查
  + v4.7.9 废弃InstanceStatus,统一使用JobStatus 管理任务状态
  + v4.7.9 优化jinjava 参数,统一时间参数
  + v4.7.9 优化shell job 时间参数,增加实时日志展示
  + v4.7.10 优化数据表字段注释
  + v4.7.10 优化生成server端任务日志
  + v4.7.10 前端增加数据源可空功能
  + v4.7.10 新增数据源逻辑删除功能(数据源表结构变动)
  
  + v4.7.11 优化spark-jdbc性能增加提前过滤功能
  + v4.7.11 增加请求版本号url(http://xxx:port/version)
  + v4.7.11 调度界面优化-增加默认值,及不可为空校验
  + v4.7.11 增加hdfs调度组件解决检查hdfs文件是否存在
  + v4.7.11 优化通知界面,显示通知信息
  + v4.7.11 优化杀死任务时异常
  + v4.7.11 增加数据发布,申请,审批功能
  + v4.7.11 新增申请源ETL(使用他人发布的数据作为输入数据源)
  + v4.7.11 增加新的表结构apply_info,etl_apply_task_info
  + v4.7.11 优化串行作业组杀死功能,上游杀死,则对应下游任务直接杀死
  + v4.7.11 增加发布数据-增删改查功能
  + v4.7.11 增加quartz并发参数配置
  + v4.7.11 开启调度时超过最大调度时间弹框提示
  + v4.7.11 作业组为空时,优化作业组结束状态
  + v4.7.11 告警作业限制只检查最近2天内的失败作业
  + v4.7.11 优化shell脚本前端编辑器
  + v4.7.11 修复调度自定义表达式天级表达式
  + v4.7.11 修复空作业组杀死时状态未改变bug
  + v4.7.11 修复shell任务ping命令杀死异常
  + v4.7.11 手动执行任务,重试任务不限制调度日期检查
  + v4.7.11 db.sql脚本增加菜单表,权限表数据
  + v4.7.11 task_log_instance,task_group_log_instance 增加调度来源字段标识任务触发来源
  + v4.7.11 数据源逻辑删除修复更新时异常bug
  + v4.7.11 优化日志界面状态外观
  + v4.7.11 增加etl任务配置时,数据倾斜,分区,合并小文件,写入模式参数
  + v4.7.11 修复etl任务表达式列表多次增加问题(前端优化)
  + v4.7.11 修复shell任务调度死掉自动重试
  + v4.7.11 子任务界面显示job_id
  + v4.7.11 zdh_server增加hdfs输出数据源zk路径解析功能
  + v4.7.11 修改多源任务临时表实现
  + v4.7.11 修复多源任务前端bug(表头信息更新不成功)
  + v4.7.11 优化子任务界面状态显示
  + v4.7.11 优化权限界面统一返回值数据结构
  + v4.7.11 优化etl任务界面统一返回值数据结构
  + v4.7.11 优化告警模块-增加失败告警,完成通知,超时通知
  + v4.7.11 平台消息通知重构,统一增加消息管理模块
  + v4.7.11 修复shiro 获取用户信息异常
  + v4.7.11 统一返回数据结构,并重构controller层
  + v4.7.11 增加FLINK采集模块
  + v4.7.11 优化登陆模块-增加验证码shiro整合
  + v4.7.11 FLINK增加checkpoint机制
  + v4.7.11 重构html引入项目根目录
  + v4.7.11 升级springboot版本1.5.7至1.5.22
  + v4.7.11 重构登陆页面,注册页面
  + v4.7.11 增加账户禁用启用功能
  + v4.7.11 废弃旧版权限模块-改动为 用户->角色->资源 模型模式
  + v4.7.11 调度任务配置首页增加cron表达式生成链接
  + v4.7.11 首页去除角色显示,使用签名替换
  + v4.7.11 菜单管理-新增资源类型,支持接口权限
  + v4.7.11 重构审批流-支持多人审批,删除旧版数据审批模块
  + v4.7.11 修复shiro 查询用户信息时无效bug
  + v4.7.11 增加我发起的流程,流程进度信息
  + v4.7.11 数据申请使用审批流重构
  + v4.7.11 修复通知信息-重复显示问题(删除页面下拉面板)
  + v4.7.11 禁用shiro授权缓存
  + v4.7.11 更新发布数据时,通知下游具体修改内容
  + v4.7.11 修改菜单类型,增加内置页面类型
  + v4.7.11 统一controller层映射规则
  + v4.7.11 开启接口权限验证
  + v4.7.11 flink状态监控及更新
  + v4.7.11 修复server_ack机制
  + v4.7.11 修复重试-显示禁用任务bug
  + v4.7.11 web支持flink增加杀死,重试机制
  + v4.7.11 重试时,至少有一个子任务,否则无法重试
  + v4.7.11 flink端判定任务状态检查
  
  + v4.7.12 优化quartz 超大量任务引起的重复执行问题
  + v4.7.12 增加【jdbc引擎ETL】,使用presto,clickhouse等jdbc引擎ETL时,可单独使用zdh_web完成,不集成zdh_server
  + v4.7.12 历史【jdbc依赖】优化
  
  + v4.7.13 springboot jar 分离
  
  + v4.7.14 增加【datax引擎】,通过调度实现可视化配置
  + v4.7.14 调度页面告警用户账户由输入框改为多选下拉框(模糊匹配)
  + v4.7.14 优化任务组更新时间,任务更新时间
  + v4.7.14 优化mybatis-generator插件配置,启用自动生成
  + v4.7.14 修复数据源新增权限问题
  
  + v4.7.15 修复数据源字段获取权限,上传文件权限
  + v4.7.15 单独拆分数据质量检测模块,新增数据质量规则
  + v4.7.15 修复v4.7.12至4.7.14中发送任务模块到server(spark)失败bug
  + v4.7.15 优化加载通知有每10秒改为每60秒加载
  
  + v4.7.16 检查是否存在log4j2漏洞(无)
  + v4.7.16 优化调度新增页面,增加告警账号不可为空限制
  + v4.7.16 增加血源分析(目前只支持1层上下游关系-待优化)
  + v4.7.16 修复task_group_logs_delete权限
  + v4.7.16 新增权限dispatch_task_execute_time
  + v4.7.16 新增调度时间预查看
  + v4.7.16 增加数据源逻辑删除
  + v4.7.16 菜单资源页面,角色配置页面 增加树查询功能
  + v4.7.16 调度页面-复制功能bug修复
  + v4.7.16 数据源增加更新字段
  + v4.7.16 删除历史数据源逻辑层,使用Dao层代替
  + v4.7.16 修复ssh页面关闭无效bug
  + v4.7.16 单源ETL,多源ETL,SSH,SQL,FLINK_SQL,JDBC_SQL,申请源ETL 增加逻辑删除和更新时间
  
  + v4.7.17 接口无权限-增加ZDH告警
  + v4.7.17 修复every_day_notice接口,无数据异常bug
  + v4.7.17 修复操作日志写入字符个数
  + v4.7.17 增加批量任务生成工具
  + v4.7.17 优化ZDH目录生成,支持多层级目录生成
  + v4.7.17 新增工具箱目录,迁移Cron,操作日志,整库迁移到工具箱下
  + v4.7.17 取消所有dataSourcesService层,直接使用dao层代替
  + v4.7.17 优化通知信息,增加逻辑删除
  + v4.7.17 优化目录-增加提示语
  + v4.7.17 修复调度页面Shell显示bug
  + v4.7.17 替换全局editor为monaco editor(界面更加清晰美观)
  + v4.7.17 优化调度新增页面js(删除无用js)
  + v4.7.17 申请源ETL增加明细查询权限
  + v4.7.17 删除所有日志打印,统一使用logger管理
  + v4.7.17 增加ZDH项目下载地址
  
  + v4.7.18 替换编辑器为monaco editor
  + v4.7.18 修改fastjson:1.2.44升级为1.2.69
  + v4.7.18 修改shiro:1.4.0升级1.7.1
  + v4.7.18 mysql:8.0.11升级为8.0.13
  + v4.7.18 commons-io:2.6升级2.7
  + v4.7.18 httpclient:4.5.5升级4.5.13
  + v4.7.18 删除shiro自动session验证,采用zdh自带quartz任务重写session校验
  + v4.7.18 增加调度器管理-可对线上已开启的调度器-自动上线下线
  + v4.7.18 新增菜单时-增加图标查看网址
  + v4.7.18 修复flink任务杀死bug
  + v4.7.18 zdh_server更名为zdh_spark,zdh_flink更名为zdh_flinkx 项目管理工具使用maven代替gradle
  + v4.7.18 重构zdh_flinkx 项目架构
  + v4.7.18 调度任务-调度时间策略-使用quartz触发时间为默认策略
  + v4.7.18 实现自定义quartz instance_id 生成策略
  + v4.7.18 调度任务增加quartz miss策略
  + v4.7.18 调度任务修改quartz触发逻辑-修复quartz触发时间和quartz逻辑调度时间
  + v4.7.18 增加系统监控api
  + v4.7.18 优化审批流-动态使用审批节点
  + v4.7.18 增加枚举管理
  + v4.7.18 SSH,SFTP增加免密登录
  + v4.7.18 修复数据质量检测提示错误
  + v4.7.18 废弃js/jsplumb/index2.js
  + v4.7.18 增加tomcat线程配置参数
  + v4.7.18 修改mysql8默认密码验证为mysql_native_password模式
  + v4.7.18 修复用户中心接口地址请求,支持多项目名
  + v4.7.18 修复数据仓库信息更新时,发布状态异常bug
  + v4.7.18 优化资源配置页面,交互更加友好
  + v4.7.18 修复增加根项目名,部分页面无法获取数据bug
  + v4.7.18 数据源增加权限控制
  + v4.7.18 系统限流等动态参数配置
  
  + v5.0.0 增加数据资产导出功能
  + v5.0.0 增加调度器自动启动配置
  + v5.0.0 增加数据资产查询
  + v5.0.0 日志下载增加白名单
  + v5.0.0 实现非结构化数据录入-并自动生成对应关系
  + v5.0.0 实现非结构化数据录入数据源-只支持sftp,ftp,hdfs
  + v5.0.0 [zdh_spark]修复hbase写入动态更新进度bug
  + v5.0.0 [zdh_spark]修复hbase写入时,原始数据为空时无法写入bug
  + v5.0.0 [zdh_spark]优化kafka数据写入
  + v5.0.0 优化404页面,增加403无权限页面
  + v5.0.0 功能权限(角色,资源)-增加产品绑定
  + v5.0.0 [zdh_spark]升级hudi-spark版本0.5.1==>0.10.1
  + v5.0.0 重构zdh_spark 进度监控
  + v5.0.0 优化登录页面-验证码,及验证码无效提示
  + v5.0.0 优化列表页面无权限提示
  + v5.0.0 修复web端登录后,再次使用login页面无跳转首页bug
  + v5.0.0 删除自定义StringUtils使用common-lang3.StringUtils
  + v5.0.0 requestmapping注解中补全请求类型
  + v5.0.0 整合springdoc,当前不完善,因json解析冲突,会出现json错误日志(不影响系统)
  + v5.0.0 优化枚举,增加枚举类别显示
  + v5.0.0 增加系统监控任务列表,启用,禁用
  + v5.0.0 优化日志打印
  + v5.0.0 数据资产页面增加分页大小
  + v5.0.0 优化数据资产获取标签逻辑,改用通过获取枚举类别获取数据资产的标签
  + v5.0.0 迁移验证码接口到LoginController层
  + v5.0.0 操作日志增加耗时
  + v5.0.0 无权限增加操作日志
  + v5.0.0 日志打开时间条件查询,修复监控页面组日志日期无效bug
  + v5.0.0 审批页面-增加跳过流程,申请页面-增加跳过流程
  + v5.0.0 申请页面bug修复
  + v5.0.0 优化登录页面背景
  + v5.0.0 appication相关配置文件修改编码为utf-8
  + v5.0.0 增加spark数据源解析
  + v5.0.0 pom增加screw数据库文档生成插件
  + v5.0.0 增加系统访问限制(zdh_is_pass)
  + v5.0.0 优化系统参数配置,同步redis增加失效限制
  + v5.0.0 优化mybatis like 查询
  + v5.0.0 修复部分页面查询条件无效
  + v5.0.0 修复审批流配置-查询条件无效
  + v5.0.0 数据库timestamp类型改为datetime类型
  + v5.0.0 优化数据资产分页
  + v5.0.0 增加首页公告弹框,及展示类型(弹框,文字)
  + v5.0.0 增加ip黑名单限制访问
  + v5.0.0 操作日志增加ip记录
  + v5.0.0 增加系统名可修改
  + v5.0.0 优化首页主题,增加主题记住功能
  + v5.0.0 增加http,email任务调度功能
  + v5.0.0 修复资源更新父节点,层级未修改bug
  + v5.0.0 增加自助SQL查询服务
  + v5.0.0 开启druid监控
  + v5.0.0 优化controller层所有接口,增加请求类型
  + v5.0.0 删除jdbc任务输出源配置
  + v5.0.0 优化调度配置JDBC模块-替换编辑器组件
  + v5.0.0 优化重试任务组页面-增加图关系展示
  + v5.0.0 修复组日志查看时时间为空问题
  + v5.0.0 优化日志打印-增加用户名,拆分sql日志
  + v5.0.0 增加用户黑名单限制
  + v5.0.0 删除quartz模块切面
  + v5.0.0 优化调度重试界面,杀死任务增加默认重试
  + v5.0.0 重试最新执行,增加任务信息最新版
  
  + v5.0.1 [zdh_web] 修复greenplum链接时无法获取表名问题
  + v5.0.1 [zdh_web] 验证gbase链接时是否获取表名问题
  
  + v5.1.0 [zdh_web]增加标签模块(为用户画像,智能营销做基础)
  + v5.1.0 [zdh_web]优化数据源查询,区分下拉框和列表
  + v5.1.0 [zdh_web]新增权限用户信息表和用户表分离、
  + v5.1.0 [zdh_web]分离用户认证和权限校验
  + v5.1.0 [zdh_web]修复审批管理-审批人配置用户组刷新问题
  + v5.1.0 [zdh_web]审批人配置-用户id改为用户账户
  + v5.1.0 [zdh_web]生成审批流和获取审批信息改为通过账户获取
  + v5.1.0 [zdh_web]数据源用户组获取逻辑重构
  + v5.1.0 [zdh_web]用户验证后同步权限信息
  + v5.1.0 [zdh_web]权限管理-角色资源增加更新时间
  + v5.1.0 [zdh_web]增加权限接口-方便其他系统使用权限管理
  + v5.1.0 [zdh_web]获取账号逻辑变更,改为从权限系统获取
  + v5.1.0 [zdh_spark]修复配置文件名错误
  + v5.1.0 [zdh_web]优化调度ETL配置时禁用实时反显
  + v5.1.0 [zdh_web]更换登录和注册页背景图,删除多余图片
  + v5.1.0 [zdh_web]调度手动执行增加图展示
  + v5.1.0 [zdh_web]调度模块jdbc增加数据源选择
  + v5.1.0 [zdh_web]新增通用角色
  + v5.1.0 [zdh_web]新增流程审批api-方便其他系统使用流程管理
  + v5.1.0 [zdh_web]流程管理owner 由用户id改为用户名
  + v5.1.0 [zdh_web]新增人群规则模块[标签+人群文件]
  + v5.1.0 [zdh_web]删除检查任务依赖时,多余日志
  + v5.1.0 [zdh_web]新增分流模块[定义多种分流规则]
  + v5.1.0 [zdh_web]注册时自动关联权限模块,并使用默认基础角色
  + v5.1.0 [zdh_web]修复查询操作日志时,部分日志获取失败
  + v5.1.0 [zdh_web]通知模块增加不展示功能
  + v5.1.0 [zdh_web]认证模块增加加密方式-自定义加密
  + v5.1.0 [zdh_web]优化登录失败提示
  + v5.1.0 [zdh_web]审批流-新增外部系统处理标识
  + v5.1.0 [zdh_web]新增权限申请功能
  + v5.1.0 [zdh_web]修复数据权限-数据标识和数据组标识前端异常bug
  + v5.1.0 [zdh_web]优化角色编辑模块-角色code不可更改
  + v5.1.0 [zdh_web]策略组增加过滤分流组实现,禁用分流code,这样下游就不用关心分流code,只需按流程图走向进行处理即可
  + v5.1.0 [zdh_web]aop日志记录404跳转日志未打印日志修复
  + v5.1.0 [zdh_web]参数配置模块-优化owner,增加日志存储类型参数
  + v5.1.0 [zdh_web]新增redis_params配置文件,用于系统恢复系统级参数
  + v5.1.0 [zdh_web][zdh_spark]支持mongodb日志
  + v5.1.0 [zdh_web]操作日志增加分页
  + v5.1.0 [zdh_web]修复redis接口权限认证
  + v5.1.0 [zdh_web]优化owner为用户名
  + v5.1.0 [zdh_web]任务实例表增加索引
  + v5.1.0 [zdh_web]二次重构审批流-增加图形可视化配置,废弃【审批人配置】,新增【审批流配置】,新增默认审批人
  + v5.1.0 [zdh_web]审批人配置表增加产品代码,审批说明信息,产品和审批code不可更改
  + v5.1.0 [zdh_web]数据资产-新增通知下游功能(邮件通知)
  + v5.1.0 [zdh_web]修复403页面显示问题
  + v5.1.0 [zdh_web]数据标识 增加产品过滤功能
  + v5.1.0 [zdh_web]新增组增加产品标识
  + v5.1.0 [zdh_web]调度模块-http组件增加header,cookie参数
  + v5.1.0 [zdh_web]多源ETL增加雪花算法生成唯一ID
  + v5.1.0 [zdh_web]ssh类型任务,优化杀死算法
  + v5.1.0 [zdh_web]修复查询数据标识-增加产品代码限制
  + v5.1.0 [zdh_web]人群规则使用流程图可多父/多子节点实现
  + v5.1.0 [zdh_web]整合优先级队列
  + v5.1.0 [zdh_web]新增任务手动跳过功能
  + v5.1.0 [zdh_web]日志采集-flume【待优化】
  + v5.1.0 [zdh_web]接口文档生成功能
  + v5.1.0 [zdh_web]修复pom文件三方jdbc未打包问题
  + v5.1.0 [zdh_web]新增达梦jdbc驱动
  + v5.1.0 [zdh_web]新增接口文档说明smart-doc
  + v5.1.0 [zdh_web]修复v5.10调度任务选择spark集群无效bug
  + v5.1.0 [zdh_web]增加spark集群任务校验,是否超过最大任务量
  + v5.1.0 [zdh_web]修复aop记录返回类型
  
  
  + v5.1.1 [zdh_web]增加wemock实现,单独新增zdh_mock模块(基于netty的实现的http服务)
  + v5.1.1 [zdh_web]增加 资源信息根节点不可删除 校验
  + v5.1.1 [zdh_web]优化pom文件,删除非必须jar配置
  + v5.1.1 [zdh_web]优化日志查询开始时间
  + v5.1.1 [zdh_web]优化登录获取系统名接口,新增系统背景图配置
  + v5.1.1 [zdh_web]ak,sk增加时间校验
  + v5.1.1 [zdh_web]调度检查类增加接口CheckDepJobInterface,自定义调度类必须实现此接口
  + v5.1.1 [zdh_web]优化label项目
  + v5.1.1 [zdh_web]修复智能营销客群执行接口异常
  + v5.1.1 [zdh_web]智能营销增加推送类型,可选则数据库,消息队列2种交互方式
  + v5.1.1 [zdh_web]智能营销-标签参数配置增加参数类型
  + v5.1.1 [zdh_web]智能营销-策略增加是否base数据(做排除时必须指定一个base数据)
  + v5.1.1 [zdh_web]智能营销模块-优化策略
  + v5.1.1 [zdh_web]智能营销模块-新增过滤规则配置,优化策略组配置过滤规则反显
  + v5.1.1 [zdh_web]jsplumb插件优化,修复部分反显问题(涉及调度可视化,策略组可视化)
  + v5.1.1 [zdh_web]mybatis generator优化增加mapper继承(主要解决自定义sql覆盖问题,当前方案并非最优)
  + v5.1.1 [zdh_web]策略组,策略新增字段,优化divId
  + v5.1.1 [zdh_web]策略组增加执行记录
  + v5.1.1 [zdh_web]优化jdbc schema查询接口
  + v5.1.1 [zdh_web]优化日志格式,增加logId
  + v5.1.1 [zdh_web]修复分流字段错误
  + v5.1.1 [zdh_web]智能营销-实现过滤,分流功能
  + v5.1.1 [zdh_web]标签筛选实现相对时间
  + v5.1.1 [zdh_web]智能营销-标签增加数据源
  + v5.1.1 [zdh_web]智能营销-修复禁用反显问题
  + v5.1.1 [zdh_web]智能营销-人群文件实现增删改查,文件增加数据类型字段
  + v5.1.1 [zdh_web]智能营销-增加not_use可截断上游数据操作
  + v5.1.1 [zdh_web]新增selectInput组件
  + v5.1.1 [zdh_web]重新规划日志,增加request日志
  + v5.1.1 [zdh_web]优化数据源下拉框格式
  + v5.1.1 [zdh_web]datax_web升级版开发
  + v5.1.1 [zdh_web]修复历史datax任务节点死亡未自动重试bug
  + v5.1.1 [zdh_web]修复配置文件获取python_home参数自动获取到环境变量问题,修改参数python_home为python_engine(当前解决方案不太合理,使用者尽量避免使用python_engine做环境变量)
  + v5.1.1 [zdh_web]新增系统管理员邮件告警
  + v5.1.1 [zdh_web]优化权限管理-用户角色绑定关系-code代替id绑定(影响以下模块模块,角色管理,审批流,权限申请,查询个人资源权限)
  + v5.1.1 [zdh_web]触达配置-增加短信签名,模板,平台信息
  + v5.1.1 [zdh_web]智能营销-实现触达模块【开发中】
  + v5.1.1 [zdh_web]优化pom文件smart-doc插件配置
  + v5.1.1 [zdh_web]智能营销-人群文件上传优化
  + v5.1.1 [zdh_web]修复权限管理-用户配置产品线为空异常
  + v5.1.1 [zdh_web]单独增加用户组配置功能
  + v5.1.1 [zdh_web]支持hadoop权限可视化配置
  + v5.1.1 [zdh_web]支持hive权限可视化配置
  + v5.1.1 [zdh_web][zdh_mock]支持接口禁用,增加mock日志查询
  + v5.1.1 [zdh_web]增加限流控制(自定义redis实现),优化aop操作日志,增加ip解析
  + v5.1.1 [zdh_web]修复智能营销-禁用控制,标签任务禁用结果直接设置为空,非标签的其他流程处理任务禁用结果复用上游结果
  + v5.1.1 [zdh_web]优化标签配置格式,抽象出operate和value
  + v5.1.1 [zdh_web]修复etl调度状态初始化异常(百万分之一的概率触发)
  + v5.1.1 [zdh_web]etl调度增加最后一次结束判断
  + v5.1.1 [zdh_web]修复email,http任务机器挂掉导致未自动重试bug
  + v5.1.1 [zdh_web]优化用户账号session过期检查
  + v5.1.1 [zdh_web]调度支持指定调度器执行(需要优化,目前指定调度器执行,如果调度器死亡,则不会使用自动故障转移)
  + v5.1.1 [zdh_web]审批流增加代理人审批
  + v5.1.1 [zdh_web]优化quartz配置-采用配置文件替换代码格式
  + v5.1.1 [zdh_web]权限模块-资源管理增加title提示资源类型
  + v5.1.1 [zdh_web]增加mybatis自定义生成代码(非通用,只适合当前项目)
  + v5.1.1 [zdh_web]修复审批流更新时bug
  + v5.1.1 [zdh_web]优化日志滚动格式,改为只按小时滚动,sql日志增加uuid日志标识
  + v5.1.1 [zdh_web]新增过滤模块【过滤列表】
  + v5.1.1 [zdh_web]新增策略组模块
  + v5.1.1 [zdh_web]标签新增状态能力-为之后标签数据调度提供状态机
  + v5.1.1 [zdh_web]新增ID MAPPING配置能力
  + v5.1.1 [zdh_web]使用redisson模块实现限流功能
  
  + v5.1.2 [zdh_web]新增账号禁用
  + v5.1.2 [zdh_web]智能营销模块新增risk插件,用于实时风控
  + v5.1.2 [zdh_ship]修复经营策略执行图解析功能
  + v5.1.2 [zdh_web] 数据标识,产品标识,系统设置,血缘分析,审批管理controller层,统一返回数据结构【进行中】
  + v5.1.2 [zdh_web]修复etl获取数据schema时bug
  + v5.1.2 [zdh_web]优化代码生成工具,controller层统一返回数据结构
  + v5.1.2 [zdh_web]智能营销模块-策略重试功能(不重新生成任务)
  + v5.1.2 [zdh_web]修复idmaping编辑后展示问题
  + v5.1.2 [zdh_web]智能营销模块-杀死策略组实例
  + v5.1.2 [zdh_web]智能营销模块-成功策略新增重新执行功能
  + v5.1.2 [zdh_web]智能营销模块-跳过策略逻辑修改(修改逻辑,跳过策略状态会设置为初始化太,coustomer模块会根据is_disenable判断是否复用上游数据)
  + v5.1.2 [zdh_web]智能营销模块-增加实时日志
  + v5.1.2 [zdh_web]模块增加功能说明(每个列表右上方的小眼睛)
  + v5.1.2 [zdh_web]etl任务执行线程增加线程名称
  + v5.1.2 [zdh_web]智能营销模块-优化杀死逻辑,coustomer模块增加杀死功能
  + v5.1.2 [zdh_web]智能营销模块-新增手动确认插件
  + v5.1.2 [zdh_web]权限模块-产品增加权限校验,新增产品管理员,修复产品删除bug
  + v5.1.2 [zdh_web]权限模块-新增产品管理员申请,审批
  + v5.1.2 [zdh_web]修复注册失败bug,优化注册时默认增加角色,注册时增加全局检查账号是否存在
  + v5.1.2 [zdh_web]get相关请求增加去除缓存
  + v5.1.2 [zdh_web]审批模块优化,增加产品限制
  + v5.1.2 [zdh_web]权限模块-新增维度模型,用于实现数据权限(历史上使用数据标识模型实现数据权限)
  + v5.1.2 [zdh_web]智能营销模块-部分插件补充运算符
  + v5.1.2 [zdh_web]修复获取schema时获取失败bug
  + v5.1.2 [zdh_web]智能营销-标签管理标签参数验证
  + v5.1.2 [zdh_web]重新生成banner图标
  + v5.1.2 [zdh_web]智能营销-完善自动化调度
  + v5.1.2 [zdh_web]etl模块-调度优化状态机
  + v5.1.2 [zdh_web]目录修复展示bug
  + v5.1.2 [zdh_web]启动脚本增加多pfofiles选择
  + v5.1.2 [zdh_web]智能营销-实现数据下载
  + v5.1.2 [zdh_web]新增filter初始化参数
  + v5.1.2 [zdh_web]新增sentinel流量控制(结合zdh权限控制实现动态流控-未使用sentinel控制台,之后版本会考虑整合)
  + v5.1.2 [zdh_web]智能营销模块-增加数据权限控制(基于oa系统ABAC模式权限改造)
  
  + v5.1.3 [zdh_web]审批流模块接入数据权限控制
  + v5.1.3 [zdh_web]优化mybatis使用
  + v5.1.3 [zdh_web]etl,调度模块接入数据权限控制
  + v5.1.3 [zdh_web]优化数据insert/update逻辑,并修复数据库新增字段异常
  + v5.1.3 [zdh_web]数据权限控制-为什么需要选择归属产品和归属组,归属产品可以认为是公司所属平台分类,归属组是平台下业务线的分类
  + v5.1.3 [zdh_web]多数模块接入数据权限,简单做saas服务雏形,目前还不完善
  + v5.1.3 [zdh_web]优化shiro-redis集成,删除多余的引用包
  
  + v5.2.0 [zdh_web]策略组增加小流量支持
  + v5.2.0 [zdh_web]优化数据mapper层insert/update
  + v5.2.0 [zdh_web]修复审批流bug,新增产品线导致
  + v5.2.0 [zdh_web]新增多种角色控制
  + v5.2.0 [zdh_web]新注册用户增加默认角色
  + v5.2.0 [zdh_web]新增烽火台告警模块
  + v5.2.0 [zdh_web]优化pom引入版本变量
  + v5.2.0 [zdh_web]修复列表插件多选bug
  + v5.2.0 [zdh_web]智能营销模块-执行流程修复bug
  
  + v5.2.1 [zdh_web]优化代码controller层优化引用,增加变量作用域限制
  + v5.2.1 [zdh_web]优化代码basemapper层增加默认表名实现
  + v5.2.1 [zdh_web]数据权限-支持新增/更新/删除,查询在5.1.3版本以支持,查询权限支持缓存
  + v5.2.1 [zdh_web]智能营销-tn插件支持跳过功能
  + v5.2.1 [zdh_web]自动生成basemapper模板更新
  + v5.2.1 [zdh_web]智能营销-在线策略跳过功能-优化策略组状态(原来跳过更新策略组状态为新建,当前改为在线策略组原状态不变动)
  + v5.2.1 [zdh_web]依赖三方版本升级
  + v5.2.1 [zdh_web]智能营销-idmapping模块支持数据引擎
  
  + v5.2.2 [zdh_web]优化小流量管理
  + v5.2.2 [zdh_web]新增函数管理模块
  + v5.2.2 [zdh_web]优化代码
  + v5.2.2 [zdh_web]支持短链mock
  + v5.2.2 [zdh_web]智能营销模块流程执行引擎优化
  + v5.2.2 [zdh_web]智能营销-子任务日志状态显示优化
  
  + v5.2.3 [zdh_web]智能营销-标签管理-新增用户标签值修改
  + v5.2.3 [zdh_web]智能营销-新增根据数据状态流转功能
  + v5.2.3 [zdh_web]数据源管理-删除密码展示
  
  + v5.3.0 [zdh_web]权限模块-用户配置新增创建,更新时间
  + v5.3.0 [zdh_web]智能营销-在线策略组增加自动结束
  + v5.3.0 [zdh_web]智能营销-策略配置标签新增场景选择(离线策略支持实时标签)
  + v5.3.0 [zdh_web]智能营销-新增人群同步redis
  + v5.3.0 [zdh_web]新增参数版本-灰度上线时,解决参数多版本冲突
  + v5.3.0 [zdh_web]etl新增kettle类任务(新增kettle相关jar)
  + v5.3.0 [zdh_web]代码生成模板优化
  + v5.3.0 [zdh_web]调度任务禁用
  + v5.3.0 [zdh_web]统一参数获取工具类
  + v5.3.0 [zdh_web]新增策略版本日志
  
  + v5.3.1 [zdh_web]重构zdh_queue(为后期实时经营做基础)
  
  + v5.3.2 [zdh_web]所有模块优化代码
  + v5.3.2 [zdh_web]新增ZDH_RUN_MODE环境变量
  + v5.3.2 [zdh_web]营销模块调度执行完成状态未更新bug修复
  + v5.3.2 [zdh_web]营销模块新增自动同步小流量
  + v5.3.2 [zdh_web]使用mapstruct代替apache beanutils工具
  
  + v5.3.3 [zdh_web]优化营销展示提示
  + v5.3.3 [zdh_web]新增代码块demo
  + v5.3.3 [zdh_magic_mirror] 同步优化代码块执行逻辑,修复历史bug
  + v5.3.3 [zdh_magic_mirror] 修复内存泄漏bug
  
  + v5.3.4 [zdh_web]修复调度etl对象复制bug
  + v5.3.4 [zdh_web]etl任务,单源ETL,多源ETL更改枚举ETL,MORE_ETL
  + v5.3.4 [zdh_web]优化营销模块展示配置
  + v5.3.4 [zdh_magic_mirror]优化function模块
  + v5.3.4 [zdh_web]etl任务新增队列方式,优化excutor重试机制,增加有效时间内重试限制
  + v5.3.4 [zdh_web]优化移动端展示
  + v5.3.4 [zdh_web]权限管理-优化图标库展示
  + v5.3.4 [zdh_web]优化告警模块,新增语法例子
  + v5.3.4 [zdh_web]新增客户管理-客户画像
  + v5.3.4 [zdh_web]etl模块优化系统内置参数
  + v5.3.4 [zdh_web]新增系统内置参数说明页面
  
  + v5.3.5 [zdh_web]优化ip获取方式
  + v5.3.5 [zdh_web]新增项目管理模块,为后期数据分析做基础
  + v5.3.5 [zdh_web]优化营销模块,增加关联项目功能
  + v5.3.5 [zdh_web]营销模块统一参数,处理引擎同步修改
  + v5.3.5 [zdh_web]etl新增sql函数说明
  
  + v5.3.6 [zdh_web]优化质量管理
  + v5.3.6 [zdh_magic_mirror]营销模块支持minio
  + v5.3.6 [zdh_web]优化sftp路径,营销模块-人群文件优化上传方式
  
  + v5.4.0 [zdh_web]新增统一推送模块
  + v5.4.0 [zdh_web]优化权限列表
  + v5.4.0 [zdh_web]etl http模块新增结果值对比功能
  + v5.4.0 [zdh_web]补全增删改查-权限控制
  + v5.4.0 [zdh_web]etl调度新增结束执行级别
  
  + v5.4.1 [zdh_web]修复jdbc获取hive表名bug
  
  + v5.5.0 [zdh_web]版本升级springboot使用2.3.4版本
  + v5.5.0 [zdh_web]版本升级-kafka版本2.3.14.RELEASE
  + v5.5.0 [zdh_web]版本升级-freemarker版本2.3.30
  + v5.5.0 [zdh_web]版本升级-新增jedis包
  + v5.5.0 [zdh_web]版本升级-commons-beanutils版本1.9.4
  + v5.5.0 [zdh_web]版本升级-新增c3p0包
  + v5.5.0 [zdh_web]版本升级-新增mongo-java-driver包
  + v5.5.0 [zdh_web]营销模块-新增变量池插件
  
  + v5.5.1 [zdh_web]http模块支持代理
  
  + v5.5.4 [zdh_web]新增变量计算插件
  + v5.5.4 [zdh_web]修复变量池插件bug
  + v5.5.4 [zdh_web]修复数据权限模块bug
  + v5.5.4 [zdh_web]数据权限-增加细粒度控制
  + v5.5.4 [zdh_web]优化页面展示
  + v5.5.4 [zdh_web]营销模块-新增版本控制
  + v5.5.4 [zdh_web]启动项目-增加默认参数同步redis
  
  + v5.5.5 [zdh_web]营销模块-新增风控节点管理
  + v5.5.5 [zdh_web]营销模块- 变量池变量计算优化
  + v5.5.5 [zdh_web]优化代码
  + v5.5.5 [zdh_web]修复营销模块-tn为跟节点时失效bug
  + v5.5.5 [zdh_web]营销模块-tn支持时间参数
  + v5.5.5 [zdh_web]系统时间参数-新增秒级加减
  
  + v5.5.6 [zdh_web]优化调度-增加调度器选择列表
  + v5.5.6 [zdh_web]营销模块-优化变量,修复fastjson引起的时间类型转换bug
  + v5.5.6 [zdh_web]新增策略参数页面
  + v5.5.6 [zdh_web]营销模块-分流按量级优化逻辑
  + v5.5.6 [zdh_web]营销模块-增加统一渲染引擎参数
  
  + v5.6.0 [zdh_web]扩展为saas平台
  + v5.6.0 [zdh_web]调度告警账号按权限获取
  + v5.6.0 [zdh_web]修复权限模块-账号禁用bug
  + v5.6.0 [zdh_web]修复权限模块-菜单事件控制bug
  + v5.6.0 [zdh_web]重构权限-支持saas模式权限控制
  + v5.6.0 [zdh_web]质量检测模块-bug修复
  
  + v5.6.1 [zdh_web]fastjson替换为jackjson
  + v5.6.1 [zdh_web]参数管理-新增产品code,适配saas模式
  + v5.6.1 [zdh_web]修复调度etl, 重启清除历史执行bug
  + v5.6.1 [zdh_web]优化打包配置
  
  + v5.6.2 [zdh_web]优化调度-简化调度执行机制
  + v5.6.2 [zdh_web]优化代码-规范
  + v5.6.2 [zdh_web]废弃标识组模式权限,删除资源角色模型中角色id强依赖
  
  + v5.6.3 [zdh_web]fastjson统一下线
  + v5.6.3 [zdh_web]营销模块优化
  
  + v5.6.4 [zdh_web]新增权限前端使用标识,优化前端展示
  + v5.6.4 [zdh_web]营销模块-统一上下游数据结构,增加参数可传递功能
  
  + v5.6.5 [zdh_web]优化代码-线程池部分
  + v5.6.5 [zdh_web]营销模块-重构变量存储
  + v5.6.5 [zdh_web]营销模块-新增redis操作插件
  
  + v5.6.6 [zdh_web]营销模块-标签模块删除redis直连功能
  + v5.6.6 [zdh_web]营销模块-ship/variable模块增加签名认证
  
  + v5.6.7 [zdh_web]统一日志格式及实现
  + v5.6.7 [zdh_web]优化aop相关代码
  + v5.6.7 [zdh_web]营销模块重构代码
  + v5.6.7 [zdh_web]修复下载数据bom标识兼容性问题
  + v5.6.7 [zdh_web]修复历史白名单问题
  
  + v5.6.8 [zdh_web]优化数据库表索引
  + v5.6.8 [zdh_web]kettle增加任务名,修复旧版本kettle执行bug
  + v5.6.8 [zdh_web]启动服务增加JDK版本检查
  + v5.6.8 [zdh_web]日志打印优化参数格式
  + v5.6.8 [zdh_web]推送服务-增加通道池
  + v5.6.8 [zdh_web]新增任务暂停状态,废弃数字表示
  + v5.6.8 [zdh_web]删除二级缓存
  
  + v5.6.9 [zdh_web]增加认证后跳转
  + v5.6.9 [zdh_web]优化营销策略,增加下游重试,增加更新时间
  + v5.6.9 [zdh_web]优化代码
  
  + v5.6.10 [zdh_web]优化营销模块代码,插件提出公共模块,函数模块优化
  + v5.6.10 [zdh_web]营销模块增加异步检查逻辑,增加失败重试
  + v5.6.10 [zdh_web]优化参数模块-统计增加产品前缀
  + v5.6.10 [zdh_web]营销模块-新增人群文件模板下载
  + v5.6.10 [zdh_web]流程图增加执行结果量级
  
  + v5.6.11 [zdh_web]优化代码
  + v5.6.11 [zdh_web]营销模块支持异步任务
  
  + v5.6.12 [zdh_web]函数管理支持新的类型
  + v5.6.12 [zdh_web]修复内部函数执行时类型异常bug
  
  + v5.6.13 [zdh_web]多产品权限独立拆分
  + v5.6.13 [zdh_web]推送服务-新增飞书推送方式(未完全完成)
  + v5.6.13 [zdh_web]营销模块优化
  
  + v5.6.14 [zdh_web]风控模块优化
  
  + v5.6.16 [zdh_web]优化db链接配置
  + v5.6.16 [zdh_web]函数管理优化
  + v5.6.16 [zdh_web]新增策略组实例修改模式
  + v5.6.16 [zdh_web]zdh_rqueue更新版本
  + v5.6.16 [zdh_web]营销模块-修改启动脚本(历史部分配置不生效)
  
  + v5.6.17 [zdh_web]推送服务-新增通道池
  + v5.6.17 [zdh_web]营销模块-新增用户画像(适合小数据量客户管理(50w以下))
  + v5.6.17 [zdh_web]营销模块bug修复
  
  + v5.6.18 [zdh_web]修复etl模块,进程杀死无效bug
  + v5.6.18 [zdh_web]优化通知消息,状态流转消息通知
  + v5.6.18 [zdh_web]优化日志id丢失问题
  + v5.6.18 [zdh_web]优化代码
  + v5.6.18 [zdh_web]修复历史bug

  + v5.6.19 [zdh_web]增加内容短链生成(点击短链可直接查询结果)
  + v5.6.19 [zdh_web]代码生成工具-支持生成前端(html,js)
  + v5.6.19 [zdh_web]优化日志结构
  + v5.6.19 [zdh_web]引入ai编码, 优化系统登录页面
  + v5.6.19 [zdh_web]首页增加ai问答(仅开发了一个页面功能暂未实现-计划做当前项目的客服问答)
  + v5.6.19 [zdh_web]pushx模块增加微信相关推送
  + v5.6.19 [zdh_web]优化http工具类-增加重试,链接池,日志等功能
  + v5.6.19 [zdh_web]前端优化文件上传-支持托拽(部分功能)
  + v5.6.19 [zdh_web]优化客户画像批量上传
  + v5.6.19 [zdh_web]5.6.19是5.6.x最后一个版本,5.7.x版本会删除所有闭源依赖(minio等)

  + v5.7.0 [zdh_web]重构代码,优化项目结构
  + v5.7.0 [zdh_web]新增产品资源同步
  + v5.7.0 [zdh_web]优化httputil
  + v5.7.0 [zdh_web]推送服务-新增微信相关推送能力
  + v5.7.0 [zdh_web]优化文件上传
  + v5.7.0 [zdh_web]权限增加url唯一限制,部分接口修改权限控制仅管理员可修改
  + v5.7.0 [zdh_web]审批流修改跨产品审批bug

  + v5.7.1 [zdh_web]优化推送模块
  + v5.7.1 [zdh_web]营销模块安全优化

  + v5.7.2 [zdh_web]支持多数据源(为之后接入doris做日志存储做基础)
  + v5.7.2 [zdh_web]优化日志格式,优化流程图展示
  + v5.7.2 [zdh_web]推送模板优化, 新增个推推送配置

  + v5.7.3 [zdh_web]推送模块-新增统一参数配置功能
  + v5.7.3 [zdh_web]优化HttpUtil 工具类
  + v5.7.3 [zdh_web]营销模块-修复bug
  + v5.7.3 [zdh_web]推送服务-新增服务号打标功能
  + v5.7.3 [zdh_web]修复代码生成工具bug
  + v5.7.3 [zdh_web]新增服务号文章,评论等功能

  + v5.7.4 [zdh_web]新增问卷功能
  + v5.7.4 [zdh_web]优化ai客服页面
  + v5.7.4 [zdh_web]新增rag调用(需要结合zdh_rag项目使用)
  + v5.7.4 [zdh_web]优化数据仓库,数据资产等页面

  + v5.7.5 [zdh_web]接入bpm2审批流
  + v5.7.5 [zdh_web]新增短信签名管理,优化消息模版,增加审批流
  + v5.7.5 [zdh_web]新增文件上传接口
  + v5.7.5 [zdh_web]修复历史bug
  + v5.7.5 [zdh_web]新增移动端审批
  + v5.7.5 [zdh_web]优化页面展示
  + v5.7.5 [zdh_web]重构ai模块(支持知识库,历史对话记录等)

  + v5.8.0 [zdh_web]优化服务统一增加service层
  + v5.8.0 [zdh_web]重构营销风控测试页面
  + v5.8.0 [zdh_web]优化调度启动自动修复逻辑
  + v5.8.0 [zdh_web]推送模块-新增ntfy推送, 企业微信应用号推送, welink推送
  + v5.8.0 [zdh_web]优化minio存储,统一接口上传下载


# 版本迁移步骤  
## 4.7.15迁移4.7.16
    alter table data_sources_info add column update_time timestamp default null comment '更新时间';
    alter table etl_task_info add column update_time timestamp default current_timestamp() comment '更新时间';
    alter table etl_task_info add column is_delete varchar(16) default "0" comment '是否删除,0:未删除,1:删除';
    
    alter table etl_more_task_info add column update_time timestamp default current_timestamp() comment '更新时间';
    alter table etl_more_task_info add column is_delete varchar(16) default "0" comment '是否删除,0:未删除,1:删除';
    
    alter table sql_task_info add column update_time timestamp default current_timestamp() comment '更新时间';
    alter table sql_task_info add column is_delete varchar(16) default "0" comment '是否删除,0:未删除,1:删除';
    
    alter table ssh_task_info add column update_time timestamp default current_timestamp() comment '更新时间';
    alter table ssh_task_info add column is_delete varchar(16) default "0" comment '是否删除,0:未删除,1:删除';
    
    
    alter table etl_task_flink_info add column is_delete varchar(16) default "0" comment '是否删除,0:未删除,1:删除';
    
    alter table etl_task_jdbc_info add column update_time timestamp default current_timestamp() comment '更新时间';
    alter table etl_task_jdbc_info add column is_delete varchar(16) default "0" comment '是否删除,0:未删除,1:删除';
    
    alter table etl_task_datax_info add column update_time timestamp default current_timestamp() comment '更新时间';
    alter table etl_task_datax_info add column is_delete varchar(16) default "0" comment '是否删除,0:未删除,1:删除';
    
    alter table etl_apply_task_info add column update_time timestamp default current_timestamp() comment '更新时间';
    
    CREATE TABLE `alarm_sms_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `title` varchar(500) DEFAULT NULL COMMENT '任务说明',
      `msg` text COMMENT '信息',
      `msg_type` varchar(100) DEFAULT NULL COMMENT '信息类型，通知,营销',
      `msg_url` varchar(500) DEFAULT NULL COMMENT '短信附带连接',
      `phone` varchar(100) DEFAULT NULL COMMENT '手机号',
      `status` varchar(8) DEFAULT '0' COMMENT '状态,0:未处理,1:处理中,2:失败,3:成功,4:不处理',
      `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
      `update_time` timestamp NULL DEFAULT NULL COMMENT '更新时间',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ;
    
    CREATE TABLE `user_operate_log` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `owner` varchar(500) DEFAULT NULL COMMENT '账号',
      `user_name` varchar(500) DEFAULT NULL COMMENT '用户名',
      `operate_url` varchar(500) COMMENT '操作url',
      `operate_context` varchar(500) COMMENT '操作说明',
      `operate_input` text  COMMENT '输入参数',
      `operate_output` text COMMENT '输出结果',
      `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
      `update_time` timestamp NULL DEFAULT NULL COMMENT '更新时间',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ;

## 4.7.16迁移4.7.17
     CREATE TABLE `etl_task_batch_info` (
       `id` bigint NOT NULL AUTO_INCREMENT,
       `etl_pre_context` varchar(200) DEFAULT NULL COMMENT '任务说明',
       `etl_suffix_context` varchar(200) DEFAULT NULL COMMENT '任务说明',
       `data_sources_choose_input` varchar(100) DEFAULT NULL COMMENT '输入数据源id',
       `data_source_type_input` varchar(100) DEFAULT NULL COMMENT '输入数据源类型',
       `data_sources_table_name_input` varchar(100) DEFAULT NULL COMMENT '输入数据源表名',
       `data_sources_file_name_input` varchar(100) DEFAULT NULL COMMENT '输入数据源文件名',
       `data_sources_params_input` varchar(500) DEFAULT NULL COMMENT '输入数据源参数',
       `data_sources_filter_input` varchar(500) DEFAULT NULL COMMENT '输入数据源过滤条件',
       `data_sources_choose_output` varchar(100) DEFAULT NULL COMMENT '输出数据源id',
       `data_source_type_output` varchar(100) DEFAULT NULL COMMENT '输出数据源类型',
       `data_sources_table_name_output` varchar(100) DEFAULT NULL COMMENT '输出数据源表名',
       `data_sources_file_name_output` varchar(100) DEFAULT NULL COMMENT '输出数据源文件名',
       `data_sources_params_output` varchar(500) DEFAULT NULL COMMENT '输出数据源参数',
       `data_sources_clear_output` varchar(500) DEFAULT NULL COMMENT '数据源数据源删除条件',
       `owner` varchar(100) DEFAULT NULL COMMENT '拥有者',
       `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
       `company` varchar(100) DEFAULT NULL COMMENT '表所属公司',
       `section` varchar(100) DEFAULT NULL COMMENT '表所属部门',
       `service` varchar(100) DEFAULT NULL COMMENT '表所属服务',
       `update_context` varchar(100) DEFAULT NULL COMMENT '更新说明',
       `file_type_input` varchar(10) DEFAULT NULL COMMENT '输入文件类型',
       `encoding_input` varchar(10) DEFAULT NULL COMMENT '输入文件编码',
       `sep_input` varchar(10) DEFAULT NULL COMMENT '输入分割符',
       `file_type_output` varchar(10) DEFAULT NULL COMMENT '输出文件类型',
       `encoding_output` varchar(10) DEFAULT NULL COMMENT '输出文件编码',
       `sep_output` varchar(10) DEFAULT NULL COMMENT '输出文件分割符',
       `header_input` varchar(10) DEFAULT NULL COMMENT '输入是否包含表头',
       `header_output` varchar(10) DEFAULT NULL COMMENT '输出是否包含表头',
       `repartition_num_input` varchar(64) NOT NULL DEFAULT '' COMMENT '洗牌个数默认空',
       `repartition_cols_input` varchar(256) NOT NULL DEFAULT '' COMMENT '洗牌字段默认空',
       `model_output` varchar(64) NOT NULL DEFAULT '' COMMENT '写入模式默认空',
       `partition_by_output` varchar(256) NOT NULL DEFAULT '' COMMENT '分区字段默认空',
       `merge_output` varchar(256) NOT NULL DEFAULT '-1' COMMENT '合并小文件默认-1 不合并',
       `update_time` timestamp NULL DEFAULT NULL COMMENT '更新时间',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `status` varchar(8) not null default '0' comment '0:未执行,1:执行中,2:执行失败,3:执行成功',
       PRIMARY KEY (`id`)
     ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

    alter table resource_tree_info add column notice_title varchar(8) not null default '' comment '提示语';

## 4.7.17迁移4.7.18
    CREATE TABLE `quartz_executor_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `instance_name` varchar(512) DEFAULT NULL COMMENT '调度器唯一实例名',
      `status` varchar(200) DEFAULT NULL COMMENT '任务说明',
      `is_handle` varchar(100) DEFAULT NULL COMMENT '是否处理过,true/false',
      `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
      `update_time` timestamp NULL DEFAULT NULL COMMENT '更新时间',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    
    -- 此处qrtz表名确定是否大写,如果数据库开启不区分大小写,可小写,否则必须使用QRTZ_SCHEDULER_STATE
    alter table qrtz_scheduler_state add column STATUS varchar(16) not null default 'online' comment '状态，下线offline,上线online';

    -- 调度增加策略模式
    alter table quartz_job_info add column misfire varchar(8) not null default '0' comment '恢复策略,0:无操作,1:所有历史重新执行,2:最近一次历史重新执行';
    -- 增加审批流优化
    alter table resource_tree_info add column event_code varchar(64) not null default '' comment '绑定事件';
    update resource_tree_info set event_code='data_pub' where url='issue_data_add';
    update resource_tree_info set event_code='data_apply' where url='data_apply_add';
    
    -- 增加枚举管理
    CREATE TABLE `enum_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `enum_code` varchar(512) DEFAULT NULL COMMENT '枚举标识',
      `enum_context` varchar(200) DEFAULT NULL COMMENT '枚举说明',
      `enum_type` varchar(100) DEFAULT NULL COMMENT '枚举类型',
      `enum_json` text comment '枚举明细',
      `owner` varchar(64) default null COMMENT '拥有者',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
      `update_time` timestamp NULL DEFAULT NULL COMMENT '更新时间',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
   
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(934820298253930496, '802848818109353984', '枚举管理', '2', '1', 'fa fa-cubes', '', '10', '1', '2022-01-23 14:42:07', '2022-01-23 14:42:41', 'enum_index', '2', '', '');
    INSERT INTOresource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(934820739683454976, '934820298253930496', '查询', '3', '1', 'fa fa-coffee', '', '1', '1', '2022-01-23 14:43:52', '2022-01-23 14:43:52', 'enum_list', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(934899005698084864, '934820298253930496', '新增页面', '3', '1', 'fa fa-coffee', '', '2', '1', '2022-01-23 19:54:53', '2022-01-23 19:54:53', 'enum_add_index', '3', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(934899134614212608, '934820298253930496', '新增', '3', '1', 'fa fa-coffee', '', '3', '1', '2022-01-23 19:55:23', '2022-01-23 19:55:23', 'enum_add', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(934899250242785280, '934820298253930496', '删除', '3', '1', 'fa fa-coffee', '', '4', '1', '2022-01-23 19:55:51', '2022-01-23 19:55:51', 'enum_delete', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(934899352286007296, '934820298253930496', '更新', '3', '1', 'fa fa-coffee', '', '5', '1', '2022-01-23 19:56:15', '2022-01-23 19:56:15', 'enum_update', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(934926419119575040, '934820298253930496', '明细', '3', '1', 'fa fa-coffee', '', '6', '1', '2022-01-23 21:43:48', '2022-01-23 21:43:48', 'enum_detail', '5', '', '');

    CREATE TABLE `param_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `param_name` varchar(512) DEFAULT NULL COMMENT '参数名称',
      `param_value` text COMMENT '参数名称',
      `param_context` varchar(200) DEFAULT NULL COMMENT '参数说明',
      `param_type` varchar(100) DEFAULT NULL COMMENT '参数类型',
      `param_timeout` varchar(200) DEFAULT NULL COMMENT '缓存超时时间,单位秒',
      `owner` varchar(64) default null COMMENT '拥有者',
      `status` varchar(64) default null COMMENT '状态,启用:on, 关闭:off',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `create_time` timestamp  DEFAULT NULL COMMENT '创建时间',
      `update_time` timestamp  DEFAULT NULL COMMENT '更新时间',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    
    
    ALTER USER 'zyc'@'%' IDENTIFIED WITH mysql_native_password BY '123456';
    ALTER USER 'zyc'@'127.0.0.1' IDENTIFIED WITH mysql_native_password BY '123456';
    
    FLUSH PRIVILEGES;
    
    alter table issue_data_info add column label_params text  comment '数据标签,多个逗号分割';
    
    CREATE TABLE `data_tag_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `tag_code` varchar(512) DEFAULT NULL COMMENT '标识code',
      `tag_name` varchar(200) DEFAULT NULL COMMENT '标识名称',
      `product_code` varchar(100) DEFAULT NULL COMMENT '产品code',
      `owner` varchar(64) default null COMMENT '拥有者',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
      `update_time` timestamp NULL DEFAULT NULL COMMENT '更新时间',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    
    CREATE TABLE `product_tag_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `product_code` varchar(512) DEFAULT NULL COMMENT '产品标识code',
      `product_name` varchar(200) DEFAULT NULL COMMENT '产品名称',
      `owner` varchar(64) default null COMMENT '拥有者',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
      `update_time` timestamp NULL DEFAULT NULL COMMENT '更新时间',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    
    CREATE TABLE `data_tag_group_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `tag_group_code` varchar(512) DEFAULT NULL COMMENT '标识组code',
      `tag_group_name` varchar(200) DEFAULT NULL COMMENT '标识组名称',
      `tag_codes` varchar(512) DEFAULT NULL COMMENT '标识code列表,逗号分割',
      `product_code` varchar(100) DEFAULT NULL COMMENT '产品code',
      `owner` varchar(64) default null COMMENT '拥有者',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
      `update_time` timestamp NULL DEFAULT NULL COMMENT '更新时间',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    
    alter table account_info add column tag_group_code varchar(512) not null default ''  comment '数据组标识,多个逗号分割';
    alter table data_sources_info add column tag_group_code varchar(512) not null default ''  comment '数据组标识,多个逗号分割';
    
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(934940905796800512, '802848818109353984', 'WEMOCK', '2', '1', 'fa fa-cube', '', '150', '1', '2022-01-23 22:41:22', '2022-01-23 22:41:22', 'abc.html', '2', '开发中', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(936723230184443904, '802919157430489088', 'SparkSql查询表结构', '4', '1', 'fa fa-coffee', '', '7', '1', '2022-01-28 20:43:42', '2022-01-28 20:43:42', 'desc_table', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(936943441596649472, '926763179978002432', '参数配置', '3', '1', 'fa fa-diamond', '', '4', '1', '2022-01-29 11:18:44', '2022-01-29 11:18:44', 'param_index', '2', '管理员', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(936943543832809472, '936943441596649472', '查询', '4', '1', 'fa fa-coffee', '', '1', '1', '2022-01-29 11:19:08', '2022-01-29 11:19:08', 'param_list', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(936943806161358848, '936943441596649472', '更新页面', '4', '1', 'fa fa-coffee', '', '2', '1', '2022-01-29 11:20:11', '2022-01-29 11:20:11', 'param_add_index', '3', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(936943897400053760, '936943441596649472', '新增', '4', '1', 'fa fa-coffee', '', '3', '1', '2022-01-29 11:20:33', '2022-01-29 11:20:33', 'param_add', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(936943979792961536, '936943441596649472', '更新', '4', '1', 'fa fa-coffee', '', '4', '1', '2022-01-29 11:20:52', '2022-01-29 11:20:52', 'param_update', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(936944089763418112, '936943441596649472', '删除', '4', '1', 'fa fa-coffee', '', '5', '1', '2022-01-29 11:21:19', '2022-01-29 11:21:19', 'param_delete', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(936956093823717376, '936943441596649472', '查询明细', '4', '1', 'fa fa-coffee', '', '6', '1', '2022-01-29 12:09:01', '2022-01-29 12:09:01', 'param_detail', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(937123552732123136, '810817759893000192', '数据资产', '3', '1', 'fa fa-coffee', '', '4', '1', '2022-01-29 23:14:26', '2022-01-29 23:14:26', 'data_ware_house_index_plus', '2', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(938782846959489024, '802932548165439488', '功能权限', '3', '1', 'fa fa-cog', '', '1', '1', '2022-02-03 13:07:52', '2022-02-03 13:08:07', '', '1', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(938783170151583744, '802932548165439488', '数据权限', '3', '1', 'fa fa-cog', '', '2', '1', '2022-02-03 13:09:10', '2022-02-03 13:09:10', '', '1', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(938783478181269504, '938783170151583744', '数据标识', '4', '1', 'fa fa-cog', '', '1', '1', '2022-02-03 13:10:23', '2022-02-03 13:11:33', 'data_tag_index', '2', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(938783882944188416, '938783478181269504', '查询', '5', '1', 'fa fa-coffee', '', '1', '1', '2022-02-03 13:11:59', '2022-02-03 13:11:59', 'data_tag_list', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(938784014171377664, '938783478181269504', '新增页面', '5', '1', 'fa fa-coffee', '', '2', '1', '2022-02-03 13:12:31', '2022-02-03 13:12:31', 'data_tag_add_index', '3', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(938784115174412288, '938783478181269504', '新增', '5', '1', 'fa fa-coffee', '', '3', '1', '2022-02-03 13:12:55', '2022-02-03 13:12:55', 'data_tag_add', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(938784216877895680, '938783478181269504', '更新', '5', '1', 'fa fa-coffee', '', '4', '1', '2022-02-03 13:13:19', '2022-02-03 13:13:19', 'data_tag_update', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(938784333840257024, '938783478181269504', '删除', '5', '1', 'fa fa-coffee', '', '5', '1', '2022-02-03 13:13:47', '2022-02-03 13:13:47', 'data_tag_delete', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(938785006883442688, '938783170151583744', '产品标识', '4', '1', 'fa fa-cog', '', '2', '1', '2022-02-03 13:16:27', '2022-02-03 13:19:15', 'product_tag_index', '2', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(938785227138928640, '938785006883442688', '查询', '5', '1', 'fa fa-coffee', '', '1', '1', '2022-02-03 13:17:20', '2022-02-03 13:17:20', 'product_tag_list', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(938785661765292032, '938785006883442688', '新增页面', '5', '1', 'fa fa-coffee', '', '2', '1', '2022-02-03 13:19:04', '2022-02-03 13:19:04', 'product_tag_add_index', '3', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(938785831097733120, '938785006883442688', '新增', '5', '1', 'fa fa-coffee', '', '3', '1', '2022-02-03 13:19:44', '2022-02-03 13:19:44', 'product_tag_add', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(938785942548779008, '938785006883442688', '更新', '5', '1', 'fa fa-coffee', '', '4', '1', '2022-02-03 13:20:11', '2022-02-03 13:20:11', 'product_tag_update', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(938786051592294400, '938785006883442688', '删除', '5', '1', 'fa fa-coffee', '', '5', '1', '2022-02-03 13:20:37', '2022-02-03 13:20:37', 'product_tag_delete', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(938879140692496384, '938783478181269504', '明细', '5', '1', 'fa fa-coffee', '', '6', '1', '2022-02-03 19:30:31', '2022-02-03 19:30:31', 'data_tag_detail', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(938879269428269056, '938785006883442688', '明细', '5', '1', 'fa fa-coffee', '', '6', '1', '2022-02-03 19:31:01', '2022-02-03 19:31:01', 'product_tag_detail', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(939102606079299584, '938783170151583744', '标识组', '4', '1', 'fa fa-cog', '', '3', '1', '2022-02-04 10:18:29', '2022-02-04 10:18:29', 'data_tag_group_index', '2', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(939102720999034880, '939102606079299584', '查询', '5', '1', 'fa fa-coffee', '', '1', '1', '2022-02-04 10:18:56', '2022-02-04 10:18:56', 'data_tag_group_list', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(939102954936340480, '939102606079299584', '新增页面', '5', '1', 'fa fa-coffee', '', '2', '1', '2022-02-04 10:19:52', '2022-02-04 10:19:52', 'data_tag_group_add_index', '3', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(939103070598467584, '939102606079299584', '新增', '5', '1', 'fa fa-coffee', '', '3', '1', '2022-02-04 10:20:20', '2022-02-04 10:20:20', 'data_tag_group_add', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(939103467824222208, '939102606079299584', '更新', '5', '1', 'fa fa-coffee', '', '4', '1', '2022-02-04 10:21:54', '2022-02-04 10:21:54', 'data_tag_group_update', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(939103572845400064, '939102606079299584', '删除', '5', '1', 'fa fa-coffee', '', '5', '1', '2022-02-04 10:22:19', '2022-02-04 10:22:19', 'data_tag_group_delete', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(939103663475920896, '939102606079299584', '明细', '5', '1', 'fa fa-coffee', '', '6', '1', '2022-02-04 10:22:41', '2022-02-04 10:22:41', 'data_tag_group_detail', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(939113343006806016, '938783478181269504', '产品code查询', '5', '1', 'fa fa-coffee', '', '7', '1', '2022-02-04 11:01:09', '2022-02-04 11:01:09', 'data_tag_by_product_code', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(939830350585008128, '802918652050411520', '查询数据组标识', '3', '1', 'fa fa-coffee', '', '10', '1', '2022-02-06 10:30:17', '2022-02-06 10:30:17', 'user_tag_group_code', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(939848526425231360, '936943441596649472', '同步redis', '4', '1', 'fa fa-coffee', '', '7', '1', '2022-02-06 11:42:30', '2022-02-06 11:42:30', 'param_to_redis', '5', '', '');

## 4.7.18迁移5.0.0

    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(942052856712663040, '937123552732123136', '查询', '4', '1', 'fa fa-coffee', '', '1', '1', '2022-02-12 13:41:44', '2022-02-12 13:41:44', 'data_ware_house_list6', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(942052978712383488, '937123552732123136', '标签查询', '4', '1', 'fa fa-coffee', '', '2', '1', '2022-02-12 13:42:13', '2022-02-12 13:42:13', 'data_ware_house_label', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(942053081317642240, '937123552732123136', '样本数据查询', '4', '1', 'fa fa-coffee', '', '3', '1', '2022-02-12 13:42:37', '2022-02-12 13:43:08', 'data_ware_house_sample', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(942053175202942976, '937123552732123136', '样本数据导出', '4', '1', 'fa fa-coffee', '', '4', '1', '2022-02-12 13:42:59', '2022-02-12 13:42:59', 'data_ware_house_export', '5', '', '');

    CREATE TABLE `etl_task_unstructure_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `unstructure_context` varchar(200) DEFAULT NULL COMMENT '任务说明',
      `project_id` varchar(100) DEFAULT NULL,
      `data_sources_choose_file_input` varchar(100) DEFAULT null comment '输入数据源',
      `input_path` varchar(512) DEFAULT null comment '文件读取路径',
      `data_sources_choose_file_output` varchar(100) DEFAULT NULL,
      `data_sources_choose_jdbc_output` varchar(100) DEFAULT NULL,
      `output_path` varchar(512) DEFAULT null comment '文件写入路径',
      `etl_sql` text,
      `unstructure_params_output` varchar(500) DEFAULT NULL,
      `owner` varchar(100) DEFAULT NULL COMMENT '拥有者',
      `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
      `company` varchar(100) DEFAULT NULL COMMENT '表所属公司',
      `section` varchar(100) DEFAULT NULL COMMENT '表所属部门',
      `service` varchar(100) DEFAULT NULL COMMENT '表所属服务',
      `update_context` varchar(100) DEFAULT NULL COMMENT '更新说明',
      `update_time` timestamp NULL DEFAULT NULL COMMENT '更新时间',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

    CREATE TABLE `etl_task_unstructure_log_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `unstructure_id` varchar(100) DEFAULT null comment '非结构化任务ID',
      `unstructure_context` varchar(200) DEFAULT NULL COMMENT '任务说明',
      `project_id` varchar(100) DEFAULT NULL,
      `data_sources_choose_file_input` varchar(100) DEFAULT null comment '输入数据源',
      `input_path` varchar(512) DEFAULT null comment '文件读取路径',
      `data_sources_choose_file_output` varchar(100) DEFAULT NULL,
      `data_sources_choose_jdbc_output` varchar(100) DEFAULT NULL,
      `output_path` varchar(512) DEFAULT null comment '文件写入路径',
      `etl_sql` text,
      `unstructure_params_output` varchar(500) DEFAULT NULL,
      `msg` text comment '执行日志',
      `status` varchar(64) default null COMMENT '状态,true/false',
      `owner` varchar(100) DEFAULT NULL COMMENT '拥有者',
      `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
      `company` varchar(100) DEFAULT NULL COMMENT '表所属公司',
      `section` varchar(100) DEFAULT NULL COMMENT '表所属部门',
      `service` varchar(100) DEFAULT NULL COMMENT '表所属服务',
      `update_time` timestamp NULL DEFAULT NULL COMMENT '更新时间',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(943266657919307776, '802852358580080640', '非结构化采集', '3', '1', 'non', '', '11', '1', '2022-02-15 22:04:56', '2022-02-15 22:05:37', 'etl_task_unstructure_index', '2', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(943266905408409600, '943266657919307776', '查询', '4', '1', 'fa fa-coffee', '', '1', '1', '2022-02-15 22:05:55', '2022-02-15 22:05:55', 'etl_task_unstructure_list', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(943267015571804160, '943266657919307776', '新增页面', '4', '1', 'fa fa-coffee', '', '2', '1', '2022-02-15 22:06:22', '2022-02-15 22:06:22', 'etl_task_unstructure_add_index', '3', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(943267126561476608, '943266657919307776', '新增', '4', '1', 'fa fa-coffee', '', '3', '1', '2022-02-15 22:06:48', '2022-02-15 22:06:48', 'etl_task_unstructure_add', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(943267228420149248, '943266657919307776', '更新', '4', '1', 'fa fa-coffee', '', '4', '1', '2022-02-15 22:07:12', '2022-02-15 22:07:12', 'etl_task_unstructure_update', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(943267317154844672, '943266657919307776', '删除', '4', '1', 'fa fa-coffee', '', '5', '1', '2022-02-15 22:07:33', '2022-02-15 22:07:33', 'etl_task_unstructure_delete', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(943633847528984576, '943266657919307776', '上传文件页面', '4', '1', 'fa fa-coffee', '', '6', '1', '2022-02-16 22:24:01', '2022-02-16 22:24:01', 'etl_task_unstructure_upload_index', '3', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(943633913723490304, '943266657919307776', '上传文件', '4', '1', 'fa fa-coffee', '', '7', '1', '2022-02-16 22:24:17', '2022-02-16 22:24:17', 'etl_task_unstructure_upload', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(944568364485840896, '943266657919307776', '日志页面', '4', '1', 'fa fa-coffee', '', '8', '1', '2022-02-19 12:17:27', '2022-02-19 12:17:27', 'etl_task_unstructure_log_index', '3', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(944568478025650176, '943266657919307776', '日志查询', '4', '1', 'fa fa-coffee', '', '9', '1', '2022-02-19 12:17:54', '2022-02-19 12:17:54', 'etl_task_unstructure_log_list', '5', '', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code)
    VALUES(944718135569682432, '943266657919307776', '日志删除', '4', '1', 'fa fa-coffee', '', '10', '1', '2022-02-19 22:12:36', '2022-02-19 22:12:36', 'etl_task_unstructure_log_delete', '5', '', '');

    alter table resource_tree_info add column product_code varchar(100) not null default ''  comment '产品code';
    
    update resource_tree_info set product_code='zdh';
    
    alter table role_info add column product_code varchar(100) not null default ''  comment '产品code';
    
    update role_info set product_code='zdh';

    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(958858421291978752, '930966518835974144', '查询系统任务', '4', '1', 'fa fa-coffee', '', '3', '1', '2022-03-30 22:41:02', '2022-03-30 22:41:02', 'dispatch_system_task_list', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(958858522265653248, '930966518835974144', '启用系统任务', '4', '1', 'fa fa-coffee', '', '4', '1', '2022-03-30 22:41:26', '2022-03-30 22:41:26', 'dispatch_system_task_create', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(958858665077510144, '930966518835974144', '禁用系统任务', '4', '1', 'fa fa-coffee', '', '5', '1', '2022-03-30 22:42:00', '2022-03-30 22:42:00', 'dispatch_system_task_delete', '5', '', '', 'zdh');

    alter table user_operate_log add column `time` varchar(100) not null default ''  comment '请求响应耗时';
    alter table user_operate_log add column `ip` varchar(16) not null default ''  comment 'ip';
   
    alter table QRTZ_SCHEDULER_STATE add column RUNNING varchar(16) not null default '' comment '正在执行中的任务数';
  
    alter table approval_event_info add column `update_time` timestamp NULL DEFAULT NULL COMMENT '更新时间'
    alter table approval_event_info add column `skip_account` text  comment '可跳过审批的用户';
    
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(960131981750833152, '930966518835974144', '新增系统任务页面', '4', '1', 'fa fa-coffee', '', '6', '1', '2022-04-03 11:01:43', '2022-04-03 11:02:13', 'dispatch_system_task_add_index', '3', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(960132057952948224, '930966518835974144', '新增系统任务', '4', '1', 'fa fa-coffee', '', '7', '1', '2022-04-03 11:02:01', '2022-04-03 11:02:01', 'dispatch_system_task_add', '5', '', '', 'zdh');

    alter table blood_source_info add column `input_json` text  comment '输入源配置';
    alter table blood_source_info add column `output_json` text  comment '输出源配置';
    
    INSERT INTO param_info
    (id, param_name, param_value, param_context, param_type, param_timeout, owner, status, is_delete, create_time, update_time)
    VALUES(4, 'zdh_is_pass', 'false', '系统访问控制', '1', '120', '1', 'on', '0', '2022-04-05 18:27:30', '2022-04-05 19:57:47');

    ALTER TABLE apply_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE apply_info MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    
    ALTER TABLE approval_auditor_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    
    ALTER TABLE approval_config_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    
    ALTER TABLE approval_event_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE approval_event_info MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    ALTER TABLE blood_source_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    
    ALTER TABLE data_tag_group_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE data_tag_group_info MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    
    ALTER TABLE data_tag_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE data_tag_info MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    ALTER TABLE enum_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE enum_info MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    ALTER TABLE etl_task_update_logs MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    ALTER TABLE issue_data_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    
    ALTER TABLE jar_file_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    
    ALTER TABLE jar_task_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    
    ALTER TABLE notice_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE notice_info MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    ALTER TABLE param_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE param_info MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    
    ALTER TABLE process_flow_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    
    ALTER TABLE product_tag_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE product_tag_info MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    ALTER TABLE quality MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    
    ALTER TABLE quality_rule_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE quality_rule_info MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    ALTER TABLE quality_task_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE quality_task_info MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    ALTER TABLE quartz_executor_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE quartz_executor_info MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    ALTER TABLE quartz_job_info MODIFY COLUMN start_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '开始时间';
    ALTER TABLE quartz_job_info MODIFY COLUMN end_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '结束时间';
    ALTER TABLE quartz_job_info MODIFY COLUMN last_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '上次调度时间';
    ALTER TABLE quartz_job_info MODIFY COLUMN next_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '下次调度时间';
    ALTER TABLE quartz_job_info MODIFY COLUMN quartz_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '实例触发时间';
    
    ALTER TABLE resource_tree_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE resource_tree_info MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    ALTER TABLE role_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE role_info MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    ALTER TABLE role_resource_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE role_resource_info MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    ALTER TABLE server_task_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE server_task_info MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    ALTER TABLE server_task_instance MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE server_task_instance MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    ALTER TABLE task_group_log_instance MODIFY COLUMN cur_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '实例逻辑调度时间';
    ALTER TABLE task_group_log_instance MODIFY COLUMN run_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '实例开始执行时间';
    ALTER TABLE task_group_log_instance MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '实例更新时间';
    ALTER TABLE task_group_log_instance MODIFY COLUMN start_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '开始时间';
    ALTER TABLE task_group_log_instance MODIFY COLUMN end_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '结束时间';
    ALTER TABLE task_group_log_instance MODIFY COLUMN last_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '上次调度时间';
    ALTER TABLE task_group_log_instance MODIFY COLUMN next_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '下次调度时间';
    ALTER TABLE task_group_log_instance MODIFY COLUMN quartz_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '实例触发时间';
    
    ALTER TABLE task_log_instance MODIFY COLUMN cur_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '实例逻辑调度时间';
    ALTER TABLE task_log_instance MODIFY COLUMN run_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '实例开始执行时间';
    ALTER TABLE task_log_instance MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '实例更新时间';
    ALTER TABLE task_log_instance MODIFY COLUMN start_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '开始时间';
    ALTER TABLE task_log_instance MODIFY COLUMN end_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '结束时间';
    ALTER TABLE task_log_instance MODIFY COLUMN last_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '上次调度时间';
    ALTER TABLE task_log_instance MODIFY COLUMN next_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '下次调度时间';
    ALTER TABLE task_log_instance MODIFY COLUMN quartz_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '实例触发时间';
    
    ALTER TABLE user_group_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE user_group_info MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    
    ALTER TABLE user_operate_log MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    ALTER TABLE user_operate_log MODIFY COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '更新时间';
    
    ALTER TABLE zdh_download_info MODIFY COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间';
    
    ALTER TABLE zdh_logs MODIFY COLUMN log_time DATETIME DEFAULT CURRENT_TIMESTAMP NULL COMMENT '日志生成时间';
  
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(962422175220895744, '937123552732123136', '申请人查询', '4', '1', 'fa fa-coffee', '', '5', '1', '2022-04-09 18:42:08', '2022-04-09 18:42:08', 'data_ware_house_apply', '5', '', '', 'zdh');

    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(962774453505232896, '904058054746574848', 'HTTP页面', '5', '1', 'fa fa-coffee', '', '7', '1', '2022-04-10 18:01:57', '2022-04-10 18:01:57', 'http_detail.html', '3', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(962774552792797184, '904058054746574848', 'EMAIL页面', '5', '1', 'fa fa-coffee', '', '8', '1', '2022-04-10 18:02:21', '2022-04-10 18:02:21', 'email_detail.html', '3', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(963925904835219456, '802848818109353984', '智能营销', '2', '1', 'fa fa-coffee', '', '1', '1', '2022-04-13 22:17:25', '2022-04-13 22:56:59', '', '1', '高级', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(963926116140060672, '963925904835219456', '标签管理', '3', '1', 'fa fa-coffee', '', '1', '1', '2022-04-13 22:18:15', '2022-04-13 22:41:37', '', '1', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(963932648793706496, '963925904835219456', '智能策略', '3', '1', 'fa fa-coffee', '', '5', '1', '2022-04-13 22:44:12', '2022-04-13 22:49:01', '', '1', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(963933243336298496, '963925904835219456', '智能调度', '3', '1', 'fa fa-coffee', '', '8', '1', '2022-04-13 22:46:34', '2022-04-13 22:49:09', '', '1', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(963933821948923904, '963925904835219456', '智能圈人', '3', '1', 'fa fa-coffee', '', '2', '1', '2022-04-13 22:48:52', '2022-04-13 22:48:52', '', '1', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(963934828250533888, '963925904835219456', '效果分析', '3', '1', 'fa fa-coffee', '', '9', '1', '2022-04-13 22:52:52', '2022-04-13 22:53:12', '', '1', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(964797665709658112, '802848818109353984', '自助服务', '2', '1', 'fa fa-coffee', '', '5', '1', '2022-04-16 08:01:29', '2022-04-16 08:14:44', 'self_service_index.html', '2', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(964801146247974912, '964797665709658112', '新增页面', '3', '1', 'fa fa-coffee', '', '1', '1', '2022-04-16 08:15:18', '2022-04-16 08:15:18', 'self_service_add_index', '3', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(964801241953603584, '964797665709658112', '新增', '3', '1', 'fa fa-coffee', '', '2', '1', '2022-04-16 08:15:41', '2022-04-16 08:15:41', 'self_service_add', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(964801341513797632, '964797665709658112', '更新', '3', '1', 'fa fa-coffee', '', '3', '1', '2022-04-16 08:16:05', '2022-04-16 08:16:05', 'self_service_update', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(964801483776200704, '964797665709658112', '删除', '3', '1', 'fa fa-coffee', '', '4', '1', '2022-04-16 08:16:39', '2022-04-16 08:16:39', 'self_service_delete', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(964801562897551360, '964797665709658112', '查询', '3', '1', 'fa fa-coffee', '', '5', '1', '2022-04-16 08:16:58', '2022-04-16 08:16:58', 'self_service_list', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(965011294216261632, '964797665709658112', '明细', '3', '1', 'fa fa-coffee', '', '6', '1', '2022-04-16 22:10:22', '2022-04-16 22:10:22', 'self_service_detail', '4', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(965206803035983872, '964797665709658112', '执行SQL', '3', '1', 'fa fa-coffee', '', '7', '1', '2022-04-17 11:07:15', '2022-04-17 11:07:15', 'self_service_execute', '5', '', '', 'zdh');

    CREATE TABLE `self_history` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `history_context` varchar(200) DEFAULT NULL COMMENT '说明',
      `etl_sql` text COMMENT 'sql',
      `data_sources_choose_input` varchar(100) DEFAULT NULL COMMENT '输入数据源id',
      `owner` varchar(500) DEFAULT NULL COMMENT '账号',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(967380640318099456, '802852358580080640', '日志采集', '3', '1', 'non', '', '13', '1', '2022-04-23 11:05:18', '2022-04-23 11:05:52', 'etl_task_log_index.html', '2', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(967465655009808384, '926763179978002432', '数据库监控', '3', '1', 'fa fa-coffee', '', '5', '1', '2022-04-23 16:43:07', '2022-04-23 16:43:07', 'druid', '2', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(969710130591436800, '964797665709658112', '导出', '3', '1', 'fa fa-coffee', '', '8', '1', '2022-04-29 21:21:51', '2022-04-29 21:21:51', 'self_service_export', '5', '', '', 'zdh');
## 5.0.0迁移5.1.0


     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(974986583612592128, '963926116140060672', '查询', '4', '1', 'fa fa-coffee', '', '1', '1', '2022-05-14 10:48:36', '2022-05-14 10:48:36', 'label_list', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(974987038673604608, '963926116140060672', '新增页面', '4', '1', 'fa fa-coffee', '', '2', '1', '2022-05-14 10:50:24', '2022-05-14 10:50:24', 'label_add_index', '3', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(974987097733599232, '963926116140060672', '新增', '4', '1', 'fa fa-coffee', '', '3', '1', '2022-05-14 10:50:38', '2022-05-14 10:50:38', 'label_add', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(974987174132846592, '963926116140060672', '更新', '4', '1', 'fa fa-coffee', '', '4', '1', '2022-05-14 10:50:57', '2022-05-14 10:50:57', 'label_update', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(974987256076963840, '963926116140060672', '删除', '4', '1', 'fa fa-coffee', '', '5', '1', '2022-05-14 10:51:16', '2022-05-14 10:51:16', 'label_delete', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(974987629709758464, '963933821948923904', '查询', '4', '1', 'fa fa-coffee', '', '1', '1', '2022-05-14 10:52:45', '2022-05-14 10:52:45', 'crowd_rule_list', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(974987770135056384, '963933821948923904', '新增页面', '4', '1', 'fa fa-coffee', '', '2', '1', '2022-05-14 10:53:19', '2022-05-14 10:53:19', 'crowd_rule_add_index', '3', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(974987840259624960, '963933821948923904', '新增', '4', '1', 'fa fa-coffee', '', '3', '1', '2022-05-14 10:53:36', '2022-05-14 10:53:36', 'crowd_rule_add', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(974987907989245952, '963933821948923904', '更新', '4', '1', 'fa fa-coffee', '', '4', '1', '2022-05-14 10:53:52', '2022-05-14 10:53:52', 'crowd_rule_update', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(974988002122010624, '963933821948923904', '删除', '4', '1', 'fa fa-coffee', '', '5', '1', '2022-05-14 10:54:14', '2022-05-14 10:54:14', 'crowd_rule_delete', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(987426332449181696, '802932548165439488', '权限申请', '3', '1', 'fa fa-coffee', '', '4', '1', '2022-06-17 18:39:43', '2022-06-18 14:30:39', 'permission_apply_index', '2', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988020939167895552, '963926116140060672', '明细', '4', '1', 'fa fa-coffee', '', '6', '1', '2022-06-19 10:02:28', '2022-06-19 10:02:28', 'label_detail', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988021168218836992, '963926116140060672', '标签code查询标签信息', '4', '1', 'fa fa-coffee', '', '7', '1', '2022-06-19 10:03:23', '2022-06-19 10:03:23', 'label_detail_by_code', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988023428319547392, '963933821948923904', '明细', '4', '1', 'fa fa-coffee', '', '6', '1', '2022-06-19 10:12:22', '2022-06-19 10:12:22', 'crowd_rule_detail', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988023698587914240, '963933821948923904', '标签规则明细页面', '4', '1', 'fa fa-coffee', '', '7', '1', '2022-06-19 10:13:26', '2022-06-19 10:17:09', 'rule_detail', '3', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988023855152893952, '963933821948923904', '规则手动执行页', '4', '1', 'fa fa-coffee', '', '9', '1', '2022-06-19 10:14:04', '2022-06-19 10:14:04', 'crowd_task_exe_detail_index', '3', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988024141342838784, '963933821948923904', '规则手动执行', '4', '1', 'fa fa-coffee', '', '10', '1', '2022-06-19 10:15:12', '2022-06-19 10:15:12', 'crowd_task_execute', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988024587952328704, '963932648793706496', '人群文件页面', '4', '1', 'fa fa-coffee', '', '11', '1', '2022-06-19 10:16:58', '2022-06-19 10:16:58', 'crowd_file_detail', '3', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988025722125684736, '963932648793706496', '人群规则页面', '4', '1', 'fa fa-coffee', '', '12', '1', '2022-06-19 10:21:29', '2022-06-19 10:21:29', 'crowd_rule_detail', '3', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988025838093996032, '963932648793706496', '过滤页面', '4', '1', 'fa fa-coffee', '', '13', '1', '2022-06-19 10:21:56', '2022-06-19 10:21:56', 'filter_detail', '3', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988027167994548224, '963932648793706496', '分流页面', '4', '1', 'fa fa-coffee', '', '15', '1', '2022-06-19 10:27:14', '2022-06-19 10:27:14', 'filter_detail', '3', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988027328611225600, '963932648793706496', '人群文件查询', '4', '1', 'fa fa-coffee', '', '16', '1', '2022-06-19 10:27:52', '2022-06-19 10:27:52', 'crowd_file_list', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988027429379379200, '963932648793706496', '过滤查询', '4', '1', 'fa fa-coffee', '', '17', '1', '2022-06-19 10:28:16', '2022-06-19 10:28:16', 'filter_list', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988027741334933504, '963932648793706496', '查询', '4', '1', 'fa fa-coffee', '', '1', '1', '2022-06-19 10:29:30', '2022-06-19 10:29:30', 'strategy_group_list', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988027835996180480, '963932648793706496', '新增页面', '4', '1', 'fa fa-coffee', '', '2', '1', '2022-06-19 10:29:53', '2022-06-19 10:29:53', 'strategy_group_add_index', '3', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988027976589250560, '963932648793706496', '新增', '4', '1', 'fa fa-coffee', '', '3', '1', '2022-06-19 10:30:26', '2022-06-19 10:30:26', 'strategy_group_add', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988028025406754816, '963932648793706496', '更新', '4', '1', 'fa fa-coffee', '', '4', '1', '2022-06-19 10:30:38', '2022-06-19 10:30:38', 'strategy_group_update', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988028086198996992, '963932648793706496', '删除', '4', '1', 'fa fa-coffee', '', '5', '1', '2022-06-19 10:30:52', '2022-06-19 10:30:52', 'strategy_group_delete', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988028170500313088, '963932648793706496', '明细', '4', '1', 'fa fa-coffee', '', '6', '1', '2022-06-19 10:31:13', '2022-06-19 10:31:13', 'strategy_group_detail', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988028688685600768, '802848818109353984', '获取登录页错误信息', '2', '1', 'fa fa-coffee', '', '111', '1', '2022-06-19 10:33:16', '2022-06-19 10:33:16', 'get_error_msg', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988029269500235776, '802848818109353984', '获取系统名', '2', '1', 'fa fa-coffee', '', '111', '1', '2022-06-19 10:35:35', '2022-06-19 10:35:35', 'get_platform_name', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988029562510118912, '987426332449181696', '查询', '4', '1', 'fa fa-coffee', '', '1', '1', '2022-06-19 10:36:44', '2022-06-19 10:36:44', 'permission_apply_list', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988029673092943872, '987426332449181696', '新增页面', '4', '1', 'fa fa-coffee', '', '2', '1', '2022-06-19 10:37:11', '2022-06-19 10:37:11', 'permission_apply_add_index', '3', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988029759902453760, '987426332449181696', '新增', '4', '1', 'fa fa-coffee', '', '3', '1', '2022-06-19 10:37:31', '2022-06-19 10:37:31', 'permission_apply_add', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988029991528697856, '987426332449181696', '删除', '4', '1', 'fa fa-coffee', '', '4', '1', '2022-06-19 10:38:27', '2022-06-19 10:38:27', 'permission_apply_delete', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988030101989888000, '987426332449181696', '明细', '4', '1', 'fa fa-coffee', '', '5', '1', '2022-06-19 10:38:53', '2022-06-19 10:38:53', 'permission_apply_detail', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988030254691913728, '987426332449181696', '获取申请对象参数', '4', '1', 'fa fa-coffee', '', '6', '1', '2022-06-19 10:39:29', '2022-06-19 10:39:29', 'permission_apply_by_product_code', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(988031774011428864, '934820298253930496', '根据code查询枚举', '3', '1', 'fa fa-coffee', '', '7', '1', '2022-06-19 10:45:32', '2022-06-19 10:45:32', 'enum_by_code', '5', '', '', 'zdh');

     CREATE TABLE `permission_user_info` (
       `id` int NOT NULL AUTO_INCREMENT,
       `user_account` varchar(50) DEFAULT NULL COMMENT '用户账号',
       `user_name` varchar(50) DEFAULT NULL COMMENT '用户名',
       `user_password` varchar(100) DEFAULT NULL COMMENT '密码',
       `email` varchar(100) DEFAULT NULL COMMENT '电子邮箱',
       `is_use_email` varchar(10) DEFAULT NULL COMMENT '是否开启邮箱告警',
       `phone` varchar(11) DEFAULT NULL COMMENT '手机号',
       `is_use_phone` varchar(10) DEFAULT NULL COMMENT '是否开启手机告警',
       `enable` varchar(8) DEFAULT 'false' COMMENT '是否启用true/false',
       `user_group` varchar(8) DEFAULT '' COMMENT '用户所在组',
       `product_code` varchar(128) DEFAULT '' COMMENT '用户所属产品',
       `roles` text COMMENT '角色列表',
       `signature` varchar(64) DEFAULT NULL COMMENT '签名',
       `tag_group_code` varchar(512) NOT NULL DEFAULT '' COMMENT '数据组标识,多个逗号分割',
       PRIMARY KEY (`id`)
     ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     ALTER TABLE product_tag_info add COLUMN status varchar(128) not null default '0' COMMENT '0:启用,1:不可申请,2:禁用';
     ALTER TABLE product_tag_info add COLUMN ak varchar(128) not null default '' COMMENT '产品ak';
     ALTER TABLE product_tag_info add COLUMN sk varchar(128) not null default '' COMMENT '产品sk';
     
    INSERT INTO permission_user_info
    (id, user_account, user_name, user_password, email, is_use_email, phone, is_use_phone, enable, user_group, product_code, roles, signature, tag_group_code)
    VALUES(1, 'zyc', 'zyc', '123456', '1209687056@qq.com', NULL, '', NULL, 'true', '6', 'zdh', '894201076759138304', '', 'test_group1');
    INSERT INTO permission_user_info
    (id, user_account, user_name, user_password, email, is_use_email, phone, is_use_phone, enable, user_group, product_code, roles, signature, tag_group_code)
    VALUES(2, 'admin', 'admin', '1', '', NULL, '', NULL, 'true', '6', 'zdh', '894201076759138304', '', 'test_group1');


     ALTER TABLE user_group_info add COLUMN product_code varchar(128) not null default '' COMMENT '所属产品';
     ALTER TABLE approval_auditor_info modify COLUMN auditor_id varchar(128) not null default '' COMMENT '用户账户';
     
     update user_group_info set product_code = 'zdh';
     
     update process_flow_info set auditor_id = 'zyc' where auditor_id =1;
     update process_flow_info set owner = 'zyc' where owner  ='1';
     update process_flow_info set owner = "admin" where owner='2';
     
     CREATE TABLE `strategy_group_info` (
       `id` bigint NOT NULL AUTO_INCREMENT,
       `group_context` varchar(256) DEFAULT NULL COMMENT '策略组说明',
       `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
       `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
       `jsmind_data` text  COMMENT '策略关系',
       `owner` varchar(500) DEFAULT NULL COMMENT '账号',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       PRIMARY KEY (`id`)
     ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     
     CREATE TABLE `crowd_file_info` (
       `id` int NOT NULL AUTO_INCREMENT,
       `file_name` varchar(256) DEFAULT NULL COMMENT '文件名',
       `file_url` varchar(2048) DEFAULT NULL COMMENT '文件地址',
       `owner` varchar(500) DEFAULT NULL COMMENT '账号',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       PRIMARY KEY (`id`)
     ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     update account_info set `user_password`='4280d89a5a03f812751f504cc10ee8a5' where `user_password`='123456';
     
     
     CREATE TABLE `permission_apply_info` (
       `id` bigint NOT NULL AUTO_INCREMENT,
       `product_code` varchar(100) DEFAULT NULL COMMENT '产品code',
       `apply_type` varchar(512) DEFAULT NULL COMMENT '申请类型',
       `apply_code` varchar(200) DEFAULT NULL COMMENT '申请对象标识',
       `reason` varchar(512) DEFAULT NULL COMMENT '申请原因',
       `status` varchar(8) DEFAULT '0' COMMENT '状态,0:未处理,1:处理中,2:不通过,3:通过,4:撤销',
       `flow_id` varchar(64) NOT NULL DEFAULT '0' COMMENT '流程标识id',
       `owner` varchar(64) default null COMMENT '拥有者',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
       `update_time` timestamp NULL DEFAULT NULL COMMENT '更新时间',
       PRIMARY KEY (`id`)
     ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     
     ALTER TABLE process_flow_info add COLUMN other_handle varchar(128) default '0' COMMENT '外部系统接入审批流-事件触发标识,0:未处理,1:已处理,2:处理失败';
     
     update process_flow_info set `other_handle`='0' where `other_handle`='' or other_handle is null;
     
     ALTER TABLE process_flow_info modify COLUMN context varchar(1024) not null default '' COMMENT '事件说明';
     
     CREATE TABLE `filter_info` (
       `id` int NOT NULL AUTO_INCREMENT,
       `filter_code` varchar(256) DEFAULT NULL COMMENT '过滤code',
       `filter_name` varchar(2048) DEFAULT NULL COMMENT '过滤名称',
       `owner` varchar(500) DEFAULT NULL COMMENT '账号',
       `enable` varchar(8) DEFAULT '2' COMMENT '启用状态,1:启用,2:未启用',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       PRIMARY KEY (`id`)
     ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     alter table approval_event_info add column `call_back` text  comment '回调接口';
     
     alter table strategy_group_info add column `expr` varchar(100) DEFAULT NULL COMMENT 'cron表达式/自定义表达式';
     alter table strategy_group_info add column misfire varchar(8) not null default '0' comment '恢复策略，0:无操作,1:所有历史重新执行,2:最近一次历史重新执行';
     alter table strategy_group_info add column `priority` varchar(4) DEFAULT NULL COMMENT '任务优先级';
     alter table strategy_group_info add column `status` varchar(100) DEFAULT NULL COMMENT '调度任务状态,create,running,pause,finish,remove,error';
     
     alter table strategy_group_info add column `quartz_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '实例触发时间';
     alter table strategy_group_info add column  `use_quartz_time` varchar(5) DEFAULT NULL COMMENT '是否使用quartz 调度时间';
     alter table strategy_group_info add column   `time_diff` varchar(50) DEFAULT NULL COMMENT '后退时间差';
     
     alter table strategy_group_info add column `schedule_source` varchar(64) NOT NULL DEFAULT '1' COMMENT '调度来源,1:例行,2:手动';
     alter table strategy_group_info add column `cur_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '实例逻辑调度时间';
     alter table strategy_group_info add column `run_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '实例开始执行时间';
     
     -- zdh.strategy_group_info definition
     drop table strategy_group_instance;
     drop table strategy_instance;
     CREATE TABLE `strategy_group_instance` (
       `id` bigint NOT NULL AUTO_INCREMENT,
       `group_context` varchar(256) DEFAULT NULL COMMENT '策略组说明',
       `start_time` datetime DEFAULT NULL COMMENT '开始时间',
       `end_time` datetime DEFAULT NULL COMMENT '结束时间',
       `jsmind_data` text COMMENT '策略关系',
       `owner` varchar(500) DEFAULT NULL COMMENT '账号',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       `expr` varchar(100) DEFAULT NULL COMMENT 'cron表达式/自定义表达式',
       `misfire` varchar(8) NOT NULL DEFAULT '0' COMMENT '恢复策略，0:无操作,1:所有历史重新执行,2:最近一次历史重新执行',
       `priority` varchar(4) DEFAULT NULL COMMENT '任务优先级',
       `status` varchar(100) DEFAULT NULL COMMENT '调度任务状态,create,running,pause,finish,remove,error',
       `quartz_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '实例触发时间',
       `use_quartz_time` varchar(5) DEFAULT NULL COMMENT '是否使用quartz 调度时间',
       `time_diff` varchar(50) DEFAULT NULL COMMENT '后退时间差',
       `schedule_source` varchar(64) NOT NULL DEFAULT '1' COMMENT '调度来源,1:例行,2:手动',
       `cur_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '实例逻辑调度时间',
       `run_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '实例开始执行时间',
       `run_jsmind_data` text COMMENT '生成实例血源关系',
       `next_tasks` text COMMENT '下游任务组实例id',
       `pre_tasks` text COMMENT '上游任务组实例id',
       PRIMARY KEY (`id`)
     ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     CREATE TABLE `strategy_instance` (
       `id` bigint NOT NULL AUTO_INCREMENT,
       `strategy_context` varchar(100) DEFAULT NULL COMMENT '策略说明',
       `group_id` varchar(100) DEFAULT NULL COMMENT '组实例id',
       `group_context` varchar(100) DEFAULT NULL COMMENT '组实例说明',
       `start_time` datetime DEFAULT NULL COMMENT '开始时间',
       `end_time` datetime DEFAULT NULL COMMENT '结束时间',
       `jsmind_data` text COMMENT '策略关系',
       `owner` varchar(500) DEFAULT NULL COMMENT '账号',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       `expr` varchar(100) DEFAULT NULL COMMENT 'cron表达式/自定义表达式',
       `misfire` varchar(8) NOT NULL DEFAULT '0' COMMENT '恢复策略，0:无操作,1:所有历史重新执行,2:最近一次历史重新执行',
       `priority` varchar(4) DEFAULT NULL COMMENT '任务优先级',
       `status` varchar(100) DEFAULT NULL COMMENT '调度任务状态,create,running,pause,finish,remove,error',
       `quartz_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '实例触发时间',
       `use_quartz_time` varchar(5) DEFAULT NULL COMMENT '是否使用quartz 调度时间',
       `time_diff` varchar(50) DEFAULT NULL COMMENT '后退时间差',
       `schedule_source` varchar(64) NOT NULL DEFAULT '1' COMMENT '调度来源,1:例行,2:手动',
       `cur_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '实例逻辑调度时间',
       `run_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '实例开始执行时间',
       `run_jsmind_data` text COMMENT '生成实例血源关系',
       `next_tasks` text COMMENT '下游任务实例id',
       `pre_tasks` text COMMENT '上游任务实例id',
       `is_disenable` varchar(10) DEFAULT NULL COMMENT '是否禁用true:禁用,false:启用',
       `depend_level` varchar(10) NOT NULL DEFAULT '0' COMMENT '判定级别0：成功时运行,1:杀死时运行,2:失败时运行,默认成功时运行',
       PRIMARY KEY (`id`)
     ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     
     
     alter table label_info add column `label_expression` text  COMMENT '运算表达式,仅支持sql';
     alter table label_info add column `label_engine` varchar(16)  default '' COMMENT '标签计算引擎,mysql,hive,spark,presto';
     
     -- 标签依赖数据
     CREATE TABLE `label_depend_data_info` (
       `id` int NOT NULL AUTO_INCREMENT,
       `data_code` varchar(256) DEFAULT NULL COMMENT '过滤code',
       `data_name` varchar(2048) DEFAULT NULL COMMENT '过滤名称',
       `data_time` varchar(2048) DEFAULT NULL COMMENT '过滤名称',
       `owner` varchar(500) DEFAULT NULL COMMENT '账号',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       PRIMARY KEY (`id`)
     ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     -- 标签计算信息表
     CREATE TABLE `label_compute_info` (
       `id` int NOT NULL AUTO_INCREMENT,u
       `label_code` varchar(256) DEFAULT NULL COMMENT '过滤code',
       `filter_name` varchar(2048) DEFAULT NULL COMMENT '过滤名称',
       `owner` varchar(500) DEFAULT NULL COMMENT '账号',
       `enable` varchar(8) DEFAULT '2' COMMENT '启用状态,1:启用,2:未启用',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       PRIMARY KEY (`id`)
     ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     
     alter table quartz_job_info add column update_time DATETIME default CURRENT_TIMESTAMP comment '更新时间';
     alter table quartz_job_info add column is_delete varchar(16) default "0" comment '是否删除,0:未删除,1:删除';
     
     update etl_task_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update zdh_nginx a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update etl_more_task_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update sql_task_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update etl_task_update_logs a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update meta_database_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update jar_file_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update ssh_task_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update etl_task_flink_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update etl_task_jdbc_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update etl_task_datax_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update etl_task_unstructure_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update etl_task_unstructure_log_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update etl_apply_task_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update etl_drools_task_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update quartz_job_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update data_sources_info a ,account_info  b set a.owner = b.user_name where a.owner = cast(b.id as char) ;
     update quality_rule_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update quality_task_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update etl_task_batch_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update enum_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update notice_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update zdh_download_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update data_tag_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update data_tag_group_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update product_tag_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update approval_config_info a ,account_info  b set a.employee_id = b.user_name where a.employee_id =cast(b.id as char) ;
     
     update issue_data_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update apply_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update apply_info a ,account_info  b set a.approve_id = b.user_name where a.approve_id =cast(b.id as char) ;
     
     update resource_tree_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     
     update label_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update crowd_rule_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     update strategy_group_info a ,account_info  b set a.owner = b.user_name where a.owner =cast(b.id as char) ;
     
     alter table account_info add column `create_time` datetime  default CURRENT_TIMESTAMP COMMENT '创建时间';
     
     alter table task_group_log_instance add index idx_date_job_id(etl_date, job_id);
     alter table task_group_log_instance add index idx_status(status);
     
     alter table task_log_instance add index idx_group_id(group_id);
     alter table task_log_instance add index idx_status(status);
     alter table task_log_instance add index idx_notice(is_notice);
     
     ALTER TABLE approval_auditor_info add COLUMN product_code varchar(128) not null default '' COMMENT '所属产品';
     ALTER TABLE approval_auditor_info add COLUMN auditor_context varchar(128) not null default '' COMMENT '环节说明';
     
     drop table approval_auditor_flow_info;
     CREATE TABLE `approval_auditor_flow_info` (
       `id` bigint NOT NULL AUTO_INCREMENT,
       `flow_context` varchar(256) DEFAULT NULL COMMENT '审批流说明',
       `flow_code` varchar(64) DEFAULT NULL COMMENT '审批流code',
       `product_code` varchar(64) DEFAULT NULL COMMENT '产品代码',
       `jsmind_data` text COMMENT '审批关系',
       `owner` varchar(500) DEFAULT NULL COMMENT '账号',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       PRIMARY KEY (`id`)
     ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     CREATE TABLE `etl_task_log_info` (
       `id` bigint NOT NULL AUTO_INCREMENT,
       `log_code` varchar(256) DEFAULT NULL COMMENT '日志唯一标识code',
       `log_context` varchar(256) DEFAULT NULL COMMENT '日志说明',
       `flume_command` varchar(1024) DEFAULT NULL COMMENT 'flume启动命令',
       `flume_path` varchar(256) DEFAULT NULL COMMENT 'flume地址',
       `job_config` text COMMENT '任务配置',
       `host` varchar(100) DEFAULT null COMMENT '主机地址',
       `port` varchar(100) DEFAULT null COMMENT '主机端口',
       `user_name` varchar(500) DEFAULT null COMMENT '用户名',
       `password` varchar(100) DEFAULT null COMMENT '密码',
       `log_example` text COMMENT '日志样例',
       `log_resovle_type` varchar(256) DEFAULT NULL COMMENT '日志解析类型,1:正则解析',
       `log_resovle_expr` varchar(256) DEFAULT NULL COMMENT '日志解析表达式',
       `log_output_type` varchar(256) DEFAULT NULL COMMENT '日志输出类型,string,json',
       `log_output_config` text COMMENT '日志输出配置',
       `data_sources_choose_output` varchar(100) DEFAULT NULL COMMENT '输出数据源id',
       `data_source_type_output` varchar(100) DEFAULT NULL COMMENT '输出数据源类型',
       `data_sources_output` varchar(100) DEFAULT NULL COMMENT '输出数据源表名,文件名,topic',  
       `data_sources_output_columns` text COMMENT '输出数据字段',
       
       `owner` varchar(500) DEFAULT NULL COMMENT '账号',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       PRIMARY KEY (`id`)
     ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(997677161387134976, '891283647431184384', '审批流配置', '3', 'zyc', 'fa fa-coffee', '', '2', '1', '2022-07-16 01:32:51', '2022-07-16 01:32:51', 'approval_auditor_flow_index', '2', '审批流', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1003258949274701824, '802848818109353984', '优先级队列', '2', 'zyc', 'fa fa-coffee', '', '', '1', '2022-07-31 11:12:53', '2022-07-31 11:12:53', 'zdh_queue_index', '2', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1003281904503361536, '1003258949274701824', '查询', '3', 'zyc', 'fa fa-coffee', '', '1', '1', '2022-07-31 12:44:06', '2022-07-31 12:44:06', 'zdh_queue_list', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1003299570198777856, '1003258949274701824', '新增页面', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2022-07-31 13:54:18', '2022-07-31 13:54:18', 'zdh_queue_add_index', '3', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1003300888858595328, '1003258949274701824', '更新', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2022-07-31 13:59:32', '2022-07-31 13:59:32', 'zdh_queue_update', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1007983687721029632, '997677161387134976', '审批流-查询', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2022-08-13 12:07:19', '2022-08-13 12:07:19', 'approval_auditor_flow_list', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1007983949596594176, '997677161387134976', '审批流-新增页面', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2022-08-13 12:08:21', '2022-08-13 12:08:21', 'approval_auditor_flow_add_index', '3', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1007984086867775488, '997677161387134976', '审批流-新增', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2022-08-13 12:08:54', '2022-08-13 12:08:54', 'approval_auditor_flow_add', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1007984170279899136, '997677161387134976', '审批流-删除', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2022-08-13 12:09:14', '2022-08-13 12:09:14', 'approval_auditor_flow_delete', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1007984244334530560, '997677161387134976', '审批流-更新', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2022-08-13 12:09:31', '2022-08-13 12:09:31', 'approval_auditor_flow_update', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1007984327604047872, '997677161387134976', '审批流-明细', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2022-08-13 12:09:51', '2022-08-13 12:09:51', 'approval_auditor_flow_detail', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1007993626464096256, '937123552732123136', '通知下游页面', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2022-08-13 12:46:48', '2022-08-13 12:46:48', 'notice_downstream_email_index', '3', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1007993710824132608, '937123552732123136', '通知下游', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2022-08-13 12:47:08', '2022-08-13 12:47:08', 'notice_downstream_email', '5', '', '', 'zdh');
     
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1008151332059615232, '904053585896017920', '子任务-跳过', '6', 'zyc', 'fa fa-coffee', '', '6', '1', '2022-08-13 23:13:28', '2022-08-13 23:13:28', 'skip', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1013053374364389376, '963925904835219456', '人群文件', '3', 'zyc', 'fa fa-coffee', '', '6', '1', '2022-08-27 11:52:26', '2022-08-27 11:52:26', 'crowd_file_index', '2', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1013053483735060480, '963925904835219456', '过滤规则', '3', 'zyc', 'fa fa-coffee', '', '7', '1', '2022-08-27 11:52:52', '2022-08-27 11:52:52', 'filter_index', '2', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1015583013045538816, '967380640318099456', '查询', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2022-09-03 11:24:19', '2022-09-03 11:24:19', 'etl_task_log_list', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1015583094641528832, '967380640318099456', '明细', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2022-09-03 11:24:38', '2022-09-03 11:24:38', 'etl_task_log_detail', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1015583234529955840, '967380640318099456', '新增页面', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2022-09-03 11:25:12', '2022-09-03 11:25:12', 'etl_task_log_add_index', '3', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1015583353778212864, '967380640318099456', '新增', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2022-09-03 11:25:40', '2022-09-03 11:25:40', 'etl_task_log_add', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1015583426222231552, '967380640318099456', '删除', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2022-09-03 11:25:57', '2022-09-03 11:25:57', 'etl_task_log_delete', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1015583512050274304, '967380640318099456', '更新', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2022-09-03 11:26:18', '2022-09-03 11:26:18', 'etl_task_log_update', '5', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1015585046146322432, '904058054746574848', 'FLUME页面', '5', 'zyc', 'fa fa-coffee', '', '9', '1', '2022-09-03 11:32:24', '2022-09-03 11:32:24', 'flume_detail', '3', '', '', 'zdh');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
     VALUES(1019003620370157568, '802848818109353984', 'API文档', '2', 'zyc', 'fa fa-coffee', '', '0', '1', '2022-09-12 21:56:35', '2022-09-12 21:56:35', 'smart_doc/api.html', '2', '接口文档', '', 'zdh');

## 5.1.0迁移5.1.1
    CREATE TABLE `we_mock_tree_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `parent` varchar(100) DEFAULT NULL,
      `text` varchar(1024) DEFAULT NULL,
      `level` varchar(10) DEFAULT NULL COMMENT '层级',
      `owner` varchar(100) DEFAULT NULL COMMENT '拥有者',
      `icon` varchar(200) DEFAULT NULL,
      `resource_desc` varchar(10) DEFAULT NULL COMMENT '资源说明',
      `order` varchar(200) DEFAULT NULL,
      `is_delete` varchar(10) not null DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `url` text COMMENT 'url链接',
      `resource_type` varchar(64) DEFAULT NULL COMMENT '1:目录,2:菜单',
      `notice_title` varchar(8) NOT NULL DEFAULT '' COMMENT '提示语',
      `event_code` varchar(64) NOT NULL DEFAULT '' COMMENT '绑定事件',
      `product_code` varchar(100) NOT NULL DEFAULT '' COMMENT '产品code',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    
    
    INSERT INTO param_info
    (id, param_name, param_value, param_context, param_type, param_timeout, owner, status, is_delete, create_time, update_time)
    VALUES(10, 'zdh_check_impls', 'com.zyc.zdh.job.CheckDepJob', '系统调度检查实现类', '1', '-1', 'zyc', 'on', '0', '2022-10-08 20:55:56', '2022-10-08 20:55:56');
    
    
    CREATE TABLE `we_mock_data_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `wemock_context` varchar(128) DEFAULT NULL,
      `req_type` varchar(1024) DEFAULT 'post' COMMENT '请求类型',
      `req_encode` varchar(128) DEFAULT 'utf-8' comment '请求编码',
      `req_timeout` varchar(128) DEFAULT '10' comment '超时时间',
      `resp_content_type` varchar(256) DEFAULT 'application/json' comment '响应content_type',
      `resp_encode` varchar(128) DEFAULT 'utf-8' comment '响应编码',
      `url` varchar(2048) DEFAULT NULL COMMENT 'url',
      `header` text  COMMENT '响应信息',
      `resolve_type` varchar(200) DEFAULT null COMMENT '解析类型,0:静态，1:动态',
      `resp_context` text COMMENT '内容',
      `owner` varchar(500) DEFAULT NULL COMMENT '账号',
      `is_delete` varchar(10) not null DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `product_code` varchar(100) NOT NULL DEFAULT '' COMMENT '产品code',
      `mock_tree_id` varchar(100) NOT NULL DEFAULT '' COMMENT 'mock tree id',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    
    
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1025372388994322432, '#', 'test_product', '1', 'zyc', 'fa fa-folder', '', '1', '1', '2022-09-30 11:43:48', '2022-09-30 11:43:48', '', NULL, '', '', 'test_product');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1030640518721179648, '934940905796800512', '树形信息新增页面', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2022-10-15 00:37:28', '2022-10-15 00:37:28', 'wemock_jstree_add_index', '3', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1030640652699832320, '934940905796800512', '树形-查询所有节点', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2022-10-15 00:38:00', '2022-10-15 00:40:10', 'wemock_jstree_node', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1030640747650486272, '934940905796800512', '树形-新增根节点', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2022-10-15 00:38:23', '2022-10-15 00:39:52', 'wemock_add_root_node', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1030640849358163968, '934940905796800512', '树形-查询指定节点信息', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2022-10-15 00:38:47', '2022-10-15 00:40:21', 'wemock_jstree_get_node', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1030641377911771136, '934940905796800512', '树形-更新节点信息', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2022-10-15 00:40:53', '2022-10-15 00:40:53', 'wemock_update_node', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1030641431800188928, '934940905796800512', '树形-新增节点信息', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2022-10-15 00:41:06', '2022-10-15 00:41:06', 'wemock_add_node', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1030641488435875840, '934940905796800512', '树形-删除节点信息', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2022-10-15 00:41:19', '2022-10-15 00:41:19', 'wemock_del_node', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1030641579972366336, '934940905796800512', '树形-更新节点层级', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2022-10-15 00:41:41', '2022-10-15 00:41:41', 'wemock_update_parent', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1030641732816998400, '934940905796800512', 'mock数据-查询', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2022-10-15 00:42:18', '2022-10-15 00:42:18', 'wemock_data_list', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1030641800286572544, '934940905796800512', 'mock数据-查询明细', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2022-10-15 00:42:34', '2022-10-15 00:42:34', 'wemock_data_detail', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1030641851285114880, '934940905796800512', 'mock数据-新增', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2022-10-15 00:42:46', '2022-10-15 00:42:46', 'wemock_data_add', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1030641898072576000, '934940905796800512', 'mock数据-更新', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2022-10-15 00:42:57', '2022-10-15 00:42:57', 'wemock_data_update', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1030641985137938432, '934940905796800512', 'mock数据-新增页面', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2022-10-15 00:43:18', '2022-10-15 00:43:18', 'wemock_data_add_index', '3', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1030642818059603968, '934940905796800512', 'mock数据-删除', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2022-10-15 00:46:36', '2022-10-15 00:46:36', 'wemock_data_delete', '3', '', '', 'zdh');
    
    
    ALTER TABLE strategy_instance add COLUMN touch_type varchar(128) not null default 'database' COMMENT '推送类型,database,queue';
    ALTER TABLE strategy_instance add COLUMN strategy_id varchar(128) not null default '0' COMMENT '策略id';
    ALTER TABLE strategy_group_instance add COLUMN strategy_group_id varchar(128) not null default '0' COMMENT '策略组id';

    CREATE TABLE `touch_config_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `touch_context` varchar(128) DEFAULT NULL,
      `touch_config` text COMMENT '配置json格式',
      `touch_task` varchar(128) DEFAULT 'email' comment '触达任务类型',
      `owner` varchar(500) DEFAULT NULL COMMENT '账号',
      `is_delete` varchar(10) not null DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    
    
    ALTER TABLE label_info add COLUMN data_sources_choose_input varchar(128) not null default '0' COMMENT '数据源id';
    
    ALTER TABLE crowd_file_info add COLUMN data_type varchar(128) not null default '' COMMENT '数据类型,phone,email,id_card,可扩展';
    
    drop table etl_task_datax_auto_info
    CREATE TABLE `etl_task_datax_auto_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `etl_context` varchar(200) DEFAULT NULL COMMENT '任务说明',
      `data_sources_choose_input` varchar(100) DEFAULT NULL COMMENT '输入数据源id',
      `data_source_type_input` varchar(100) DEFAULT NULL COMMENT '输入数据源类型',
      `data_sources_table_name_input` varchar(100) DEFAULT NULL COMMENT '输入数据源表名',
      `data_sources_file_name_input` varchar(100) DEFAULT NULL COMMENT '输入数据源文件名',
      `data_sources_table_columns` text COMMENT '输入数据源表列名',
      `data_sources_params_input` varchar(500) DEFAULT NULL COMMENT '输入数据源参数',
      `data_sources_filter_input` varchar(500) DEFAULT NULL COMMENT '输入数据源过滤条件',
      `data_sources_choose_output` varchar(100) DEFAULT NULL COMMENT '输出数据源id',
      `data_source_type_output` varchar(100) DEFAULT NULL COMMENT '输出数据源类型',
      `data_sources_table_name_output` varchar(100) DEFAULT NULL COMMENT '输出数据源表名',
      `data_sources_file_name_output` varchar(100) DEFAULT NULL COMMENT '输出数据源文件名',
      `data_sources_params_output` varchar(500) DEFAULT NULL COMMENT '输出数据源参数',
      `column_datas` text COMMENT '输入输出自定映射关系',
      `data_sources_clear_output` varchar(500) DEFAULT NULL COMMENT '数据源数据源删除条件',
      `owner` varchar(100) DEFAULT NULL COMMENT '拥有者',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `company` varchar(100) DEFAULT NULL COMMENT '表所属公司',
      `section` varchar(100) DEFAULT NULL COMMENT '表所属部门',
      `service` varchar(100) DEFAULT NULL COMMENT '表所属服务',
      `update_context` varchar(100) DEFAULT NULL COMMENT '更新说明',
      `column_size` varchar(100) DEFAULT NULL COMMENT '字段个数',
      `rows_range` varchar(100) DEFAULT NULL COMMENT '行数范围',
      `error_rate` varchar(10) DEFAULT NULL COMMENT '错误率',
      `enable_quality` varchar(10) DEFAULT NULL COMMENT '是否开启质量检测',
      `duplicate_columns` varchar(200) DEFAULT NULL COMMENT '去重字段',
      `primary_columns` varchar(100) DEFAULT NULL COMMENT '不可重复字段',
      `file_type_input` varchar(10) DEFAULT NULL COMMENT '输入文件类型',
      `encoding_input` varchar(10) DEFAULT NULL COMMENT '输入文件编码',
      `sep_input` varchar(10) DEFAULT NULL COMMENT '输入分割符',
      `file_type_output` varchar(10) DEFAULT NULL COMMENT '输出文件类型',
      `encoding_output` varchar(10) DEFAULT NULL COMMENT '输出文件编码',
      `sep_output` varchar(10) DEFAULT NULL COMMENT '输出文件分割符',
      `header_input` varchar(10) DEFAULT NULL COMMENT '输入是否包含表头',
      `header_output` varchar(10) DEFAULT NULL COMMENT '输出是否包含表头',
      `repartition_cols_input` varchar(256) NOT NULL DEFAULT '' COMMENT '洗牌字段默认空',
      `model_output` varchar(64) NOT NULL DEFAULT '' COMMENT '写入模式默认空',
      `partition_by_output` varchar(256) NOT NULL DEFAULT '' COMMENT '分区字段默认空',
      `merge_output` varchar(256) NOT NULL DEFAULT '-1' COMMENT '合并小文件默认-1 不合并',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    
    ALTER TABLE role_resource_info add COLUMN role_code varchar(128) not null default '' COMMENT '角色code';
    update role_resource_info a left join role_info b on a.role_id =b.id set a.role_code=b.code;
    update permission_user_info set roles='admin' where user_account ='zyc';
    
    alter table touch_config_info add column sign varchar(128) not null default '' comment '签名';
    alter table touch_config_info add column template_code varchar(256) not null default '' comment '模板code';
    alter table touch_config_info add column platform varchar(256) not null default '' comment '短信平台';
    
    alter table product_tag_info add column product_type varchar(256) not null default '' comment '产品类型';
    
    drop table permission_bigdata_info;
    CREATE TABLE `permission_bigdata_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `user_account` varchar(200) DEFAULT NULL COMMENT '产品code',
      `product_code` varchar(200) DEFAULT NULL COMMENT '产品code',
      `product_type` varchar(100) DEFAULT NULL COMMENT '产品类型',
      `resource_type` varchar(100) DEFAULT NULL COMMENT '资源类型,文件,目录,表',
      `resource_manage_group` varchar(100) DEFAULT NULL COMMENT '用户组是否作为当前路径管理层',
      `permission_rule` varchar(100) DEFAULT NULL COMMENT '权限规则',
      `path` varchar(100) DEFAULT NULL COMMENT '路径',
      `user_group_code` varchar(100) DEFAULT NULL COMMENT '用户组',
      `permission_depth_level` varchar(100) DEFAULT NULL COMMENT '权限层级',
      `owner` varchar(100) DEFAULT NULL COMMENT '拥有者',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    
    alter table user_group_info add column group_code varchar(256) not null default '' comment '组code';
    ALTER TABLE we_mock_data_info add COLUMN is_disenable varchar(128) not null default 'on' COMMENT '是否禁用on,off';
    
    alter table task_log_instance add column schedule_id varchar(256) not null default '' comment '调度器标识';
    alter table process_flow_info add column agent_user varchar(256) not null default '' comment '代理人id';
    
    alter table label_info add column label_use_type varchar(16) not null default 'batch' comment '使用方式,batch:值查人,single:人查值';
    alter table label_info add column label_data_time_effect varchar(16) not null default 'day' comment '数据时效性, day:天级,hour:小时级,second:准实时';
    alter table label_info add column label_data_update_type varchar(16) not null default 'overwrite' comment '数据更新类型,overwrite:覆盖,append:追加,get_append:值追加';
    alter table label_info add column label_event_time_column varchar(256) not null default '' comment '事件事件字段,默认为空';
    alter table label_info add column label_data_code varchar(256) not null default '' comment '数据标识,使用场景：从kafka来的数据根据此标识找到可以加工的标签都有哪些';
    
    CREATE TABLE `plugin_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `plugin_type` varchar(200) not null DEFAULT '' COMMENT '插件类型',
      `plugin_code` varchar(200) not null DEFAULT '' COMMENT '插件code',
      `plugin_name` varchar(200) not null DEFAULT '' COMMENT '插件名称',
      `plugin_json` text COMMENT '插件配置',
      `owner` varchar(100) not null DEFAULT '' COMMENT '拥有者',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    
    ALTER TABLE approval_auditor_info add COLUMN auditor_rule varchar(128) not null default '' COMMENT '审批规则,根据规则自动查询审批人信息,实现动态审批人效果';
    
    update user_group_info set group_code ='bigdata1' where id='6';
    update user_group_info set group_code ='bigdata2' where id='7';
    update user_group_info set group_code ='bigdata3' where id='8';
    update user_group_info set group_code ='bigdata5' where id='9';
    update user_group_info set group_code ='g1' where id='10';
    
    update permission_user_info a inner join user_group_info b on a.user_group = b.id set a.user_group =b.group_code ;
    
    update approval_auditor_info a inner join user_group_info b on find_in_set(b.id, a.auditor_group) 
    set a.auditor_group  = replace(a.auditor_group, b.id, b.group_code);
    
    ALTER TABLE user_group_info add COLUMN teams text  COMMENT '组下所属团队';
    
    ALTER TABLE touch_config_info add COLUMN touch_param_codes text  COMMENT '触达参数,多个逗号分割';
    
    alter table strategy_group_info add column group_type varchar(256) not null default 'offline' comment '实时online,离线:offline';
    alter table strategy_group_info add column data_node varchar(1024) not null default '' comment '数据节点';
    alter table strategy_group_instance add column group_type varchar(256) not null default 'offline' comment '实时online,离线:offline';
    alter table strategy_group_instance add column data_node varchar(1024) not null default '' comment '数据节点';
    
    alter table strategy_instance add column group_type varchar(256) not null default 'offline' comment '实时online,离线:offline';
    alter table strategy_instance add column data_node varchar(1024) not null default '' comment '数据节点';
    
    alter table label_info add column label_data_update_time varchar(256) not null default '' comment '数据更新时间,调度根据此时间决定是否加工标签数据';
    alter table label_info add column status varchar(8) not null default '2' comment '1:发布,2:未发布';
    alter table label_info add column label_default varchar(1024) not null default '' comment '标签默认值,json格式';
    
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122088565212188672, '963932648793706496', '策略组手动执行页面', '4', 'zyc', 'fa fa-coffee', '', '20', '1', '2023-06-24 08:59:21', '2023-06-24 08:59:21', 'strategy_group_task_exe_detail_index', '3', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122088667641286656, '963932648793706496', '策略组手动执行', '4', 'zyc', 'fa fa-coffee', '', '21', '1', '2023-06-24 08:59:46', '2023-06-24 08:59:46', 'strategy_group_task_execute', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122088892451786752, '963932648793706496', '策略组执行实例页面', '4', 'zyc', 'fa fa-coffee', '', '22', '1', '2023-06-24 09:00:39', '2023-06-24 09:00:39', 'strategy_group_instance_index', '3', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122089036400300032, '963932648793706496', '策略组执行列表', '4', 'zyc', 'fa fa-coffee', '', '23', '1', '2023-06-24 09:01:14', '2023-06-24 09:01:14', 'strategy_group_instance_list', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122089246555901952, '963932648793706496', '获取组策略实例信息', '4', 'zyc', 'fa fa-coffee', '', '24', '1', '2023-06-24 09:02:04', '2023-06-24 09:02:04', 'strategy_group_instance_list2', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122089348783673344, '963932648793706496', '策略实例执行日志首页', '4', 'zyc', 'fa fa-coffee', '', '25', '1', '2023-06-24 09:02:28', '2023-06-24 09:06:15', 'strategy_instance_index', '3', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122089757464072192, '963932648793706496', '获取策略组实例下的所有子策略', '4', 'zyc', 'fa fa-coffee', '', '26', '1', '2023-06-24 09:04:06', '2023-06-24 09:04:06', 'strategy_instance_list', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122089903845281792, '963932648793706496', '策略组实例重试首页', '4', 'zyc', 'fa fa-coffee', '', '27', '1', '2023-06-24 09:04:40', '2023-06-24 09:06:07', 'strategy_group_retry_detail_index', '3', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122090226374676480, '963932648793706496', '策略组实例重试', '4', 'zyc', 'fa fa-coffee', '', '27', '1', '2023-06-24 09:05:57', '2023-06-24 09:05:57', 'retry_strategy_group_instance', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122090586501812224, '963932648793706496', '杀死单个策略实例任务', '4', 'zyc', 'fa fa-coffee', '', '28', '1', '2023-06-24 09:07:23', '2023-06-24 09:07:23', 'killStrategy', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122090760456376320, '963932648793706496', '开启调度策略组', '4', 'zyc', 'fa fa-coffee', '', '28', '1', '2023-06-24 09:08:05', '2023-06-24 09:08:05', 'strategy_group_execute_quartz', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122090815657611264, '963932648793706496', '暂停调度策略组', '4', 'zyc', 'fa fa-coffee', '', '28', '1', '2023-06-24 09:08:18', '2023-06-24 09:08:18', 'strategy_group_quartz_pause', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122091016275365888, '963932648793706496', '关闭调度策略组', '4', 'zyc', 'fa fa-coffee', '', '28', '1', '2023-06-24 09:09:06', '2023-06-24 09:09:06', 'strategy_group_quartz_del', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122092526900088832, '963926116140060672', '启用标签', '4', 'zyc', 'fa fa-coffee', '', '8', '1', '2023-06-24 09:15:06', '2023-06-24 09:15:06', 'label_enable', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122094404123758592, '1013053483735060480', '查询', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-06-24 09:22:33', '2023-06-24 09:22:33', 'filter_list', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122094539536863232, '1013053483735060480', '新增页面', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2023-06-24 09:23:06', '2023-06-24 09:23:06', 'filter_add_index', '3', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122094634240053248, '1013053483735060480', '明细', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2023-06-24 09:23:28', '2023-06-24 09:23:28', 'filter_detail', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122094697305608192, '1013053483735060480', '更新', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2023-06-24 09:23:43', '2023-06-24 09:23:43', 'filter_update', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122094755254112256, '1013053483735060480', '新增', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2023-06-24 09:23:57', '2023-06-24 09:23:57', 'filter_add', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122094827526164480, '1013053483735060480', '删除', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2023-06-24 09:24:14', '2023-06-24 09:24:14', 'filter_delete', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122095893332365312, '1013053374364389376', '查询', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-06-24 09:28:29', '2023-06-24 09:28:29', 'crowd_file_list', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122095997707620352, '1013053374364389376', '新增首页', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-06-24 09:28:53', '2023-06-24 09:28:53', 'crowd_file_add_index', '3', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122096075528736768, '1013053374364389376', '明细', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-06-24 09:29:12', '2023-06-24 09:29:12', 'crowd_file_detail', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122096196618293248, '1013053374364389376', '更新', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-06-24 09:29:41', '2023-06-24 09:29:41', 'crowd_file_update', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122096248828989440, '1013053374364389376', '新增', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-06-24 09:29:53', '2023-06-24 09:29:53', 'crowd_file_add', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122096327245697024, '1013053374364389376', '删除', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-06-24 09:30:12', '2023-06-24 09:30:12', 'crowd_file_delete', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122096513946750976, '1086584826015780864', '查询', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-06-24 09:30:56', '2023-06-24 09:30:56', 'plugin_list', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122096595349803008, '1086584826015780864', '新增页面', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-06-24 09:31:16', '2023-06-24 09:31:16', 'plugin_add_index', '3', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122096658411163648, '1086584826015780864', '明细', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-06-24 09:31:31', '2023-06-24 09:31:31', 'plugin_detail', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122101476781461504, '963932648793706496', '插件页面', '4', 'zyc', 'fa fa-coffee', '', '10', '1', '2023-06-24 09:50:40', '2023-06-24 09:50:40', 'plugin_detail2', '2', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122101737163853824, '1086584826015780864', 'code查询插件信息', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2023-06-24 09:51:42', '2023-06-24 09:51:42', 'plugin_detail_by_code', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122101825579782144, '1086584826015780864', '更新', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2023-06-24 09:52:03', '2023-06-24 09:52:03', 'plugin_update', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122101889572278272, '1086584826015780864', '新增', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2023-06-24 09:52:18', '2023-06-24 09:52:18', 'plugin_add', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122101956072968192, '1086584826015780864', '删除', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2023-06-24 09:52:34', '2023-06-24 09:52:34', 'plugin_delete', '5', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122102401994592256, '963932648793706496', '在线节点页面', '4', 'zyc', 'fa fa-coffee', '', '10', '1', '2023-06-24 09:54:20', '2023-06-24 09:54:20', 'online_detail', '3', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122102597474324480, '963932648793706496', '触达页面', '4', 'zyc', 'fa fa-coffee', '', '10', '1', '2023-06-24 09:55:07', '2023-06-24 09:55:07', 'touch_detail', '3', '', '', 'zdh');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code)
    VALUES(1122102818098909184, '963932648793706496', 'idmapping页面', '4', 'zyc', 'fa fa-coffee', '', '10', '1', '2023-06-24 09:55:59', '2023-06-24 09:55:59', 'id_mapping_detail', '3', '', '', 'zdh');

## 5.1.1迁移5.1.2
     CREATE TABLE `risk_event_info` (
       `id` bigint NOT NULL AUTO_INCREMENT,
       `event_type` varchar(200) not null DEFAULT '' COMMENT '事件类型',
       `event_code` varchar(200) not null DEFAULT '' COMMENT '事件code',
       `event_name` varchar(200) not null DEFAULT '' COMMENT '事件名称',
       `event_json` text COMMENT '事件配置',
       `owner` varchar(100) not null DEFAULT '' COMMENT '拥有者',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       PRIMARY KEY (`id`)
     ) comment '风控事件信息' ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     -- 标签依赖数据
     CREATE TABLE `label_depend_data_info` (
       `id` int NOT NULL AUTO_INCREMENT,
       `data_code` varchar(256) DEFAULT NULL COMMENT '过滤code',
       `data_name` varchar(2048) DEFAULT NULL COMMENT '过滤名称',
       `data_time` varchar(2048) DEFAULT NULL COMMENT '过滤名称',
       `owner` varchar(500) DEFAULT NULL COMMENT '账号',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       PRIMARY KEY (`id`)
     ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     -- 标签计算信息表
     CREATE TABLE `label_complete_info` (
       `id` int NOT NULL AUTO_INCREMENT,
       `label_code` varchar(256) DEFAULT NULL COMMENT '标签code',
       `task_time` varchar(2048) DEFAULT NULL COMMENT '任务时间',
       `owner` varchar(500) DEFAULT NULL COMMENT '账号',
       `enable` varchar(8) DEFAULT '2' COMMENT '启用状态,1:启用,2:未启用',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       PRIMARY KEY (`id`)
     ) comment '标签完成信息' ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     alter table filter_info add column engine_type varchar(16) not null default 'file' comment '计算引擎类型,file,redis,hive';
     
     alter table resource_tree_info MODIFY COLUMN resource_desc text COMMENT '资源说明';
     
     CREATE TABLE `permission_dimension_info` (
       `id` int NOT NULL AUTO_INCREMENT,
       `dim_code` varchar(256) DEFAULT NULL COMMENT '维度code',
       `dim_name` varchar(256) DEFAULT NULL COMMENT '维度名称',
       `dim_value` varchar(2048) DEFAULT NULL COMMENT '维度值',
       `product_code` varchar(200) DEFAULT NULL COMMENT '产品code',
       `owner` varchar(500) DEFAULT NULL COMMENT '账号',
       `enable` varchar(8) DEFAULT '2' COMMENT '启用状态,1:启用,2:未启用',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       PRIMARY KEY (`id`)
     ) comment '维度信息' ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     CREATE TABLE `permission_dimension_value_info` (
       `id` int NOT NULL AUTO_INCREMENT,
       `dim_value_code` varchar(256) DEFAULT '' COMMENT '维度值code',
       `dim_value_name` varchar(256) DEFAULT '' COMMENT '维度值名称',
       `parent_dim_value_code` varchar(256) DEFAULT '-1' COMMENT '父级维度值code',
       `dim_code` varchar(256) DEFAULT '' COMMENT '维度code',
       `product_code` varchar(200) DEFAULT '' COMMENT '产品code',
       `owner` varchar(500) DEFAULT '' COMMENT '账号',
       `enable` varchar(8) DEFAULT '2' COMMENT '启用状态,1:启用,2:未启用',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       PRIMARY KEY (`id`)
     ) comment '维度值信息' ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     
     CREATE TABLE `permission_user_dimension_value_info` (
       `id` int NOT NULL AUTO_INCREMENT,
       `user_account` varchar(256) DEFAULT '' COMMENT '账号',
       `dim_code` varchar(256) DEFAULT '' COMMENT '维度code',
       `dim_value_code` varchar(256) DEFAULT '' COMMENT '维度值code',
       `product_code` varchar(200) DEFAULT '' COMMENT '产品code',
       `owner` varchar(500) DEFAULT '' COMMENT '账号',
       `enable` varchar(8) DEFAULT '2' COMMENT '启用状态,1:启用,2:未启用',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       PRIMARY KEY (`id`)
     ) comment '用户维度关系信息' ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     CREATE TABLE `permission_usergroup_dimension_value_info` (
       `id` int NOT NULL AUTO_INCREMENT,
       `group_code` varchar(256) DEFAULT '' COMMENT '用户组code',
       `dim_code` varchar(256) DEFAULT '' COMMENT '维度code',
       `dim_value_code` varchar(256) DEFAULT '' COMMENT '维度值code',
       `product_code` varchar(200) DEFAULT '' COMMENT '产品code',
       `owner` varchar(500) DEFAULT '' COMMENT '账号',
       `enable` varchar(8) DEFAULT '2' COMMENT '启用状态,1:启用,2:未启用',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       PRIMARY KEY (`id`)
     ) comment '用户组维度关系信息' ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     alter table role_resource_info add column product_code varchar(200) not null default '' comment '产品code';
     alter table product_tag_info add column product_admin varchar(1024) not null default '' comment '产品管理员';
     update product_tag_info set product_admin='zyc';
     alter table approval_config_info add column product_code varchar(200) not null default '' comment '产品code';
     update approval_config_info set product_code='zdh';
     alter table approval_event_info add column product_code varchar(200) not null default '' comment '产品code';
     update approval_event_info set product_code='zdh';
     alter table process_flow_info add column product_code varchar(200) not null default '' comment '产品code';
     update process_flow_info set product_code='zdh';
     
     CREATE TABLE `help_document_info` (
       `id` int NOT NULL AUTO_INCREMENT,
       `title` varchar(256) DEFAULT '' COMMENT '标题',
       `doc_type` varchar(256) DEFAULT '' COMMENT '分类',
       `doc_context` mediumtext  COMMENT '内容',
       `owner` varchar(500) DEFAULT '' COMMENT '账号',
       `enable` varchar(8) DEFAULT '2' COMMENT '启用状态,1:启用,2:未启用',
       `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
       `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
       PRIMARY KEY (`id`)
     ) comment '帮助文档' ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
     
     
     update strategy_group_info set use_quartz_time='on';
     
     ALTER TABLE strategy_group_info MODIFY COLUMN jsmind_data mediumtext COMMENT '策略关系';
     ALTER TABLE strategy_group_instance MODIFY COLUMN jsmind_data mediumtext COMMENT '策略关系';
     ALTER TABLE strategy_group_instance MODIFY COLUMN run_jsmind_data mediumtext COMMENT '策略实例关系';
     ALTER TABLE strategy_instance MODIFY COLUMN jsmind_data mediumtext COMMENT '策略关系';
     ALTER TABLE strategy_instance MODIFY COLUMN run_jsmind_data mediumtext COMMENT '策略实例关系';
     update role_resource_info set product_code ='zdh';
     
     alter table account_info add index idx_username(user_name);
     alter table apply_info add index idx_approve_id(approve_id);
     alter table approval_config_info add index idx_code(code);
     alter table approval_event_info add index idx_event_code(product_code,event_code);
     alter table data_sources_info add index idx_data_source_type(data_source_type);
     alter table data_tag_group_info add index idx_data_source_type(product_code,tag_group_code);
     alter table data_tag_info add index idx_tag_code(product_code,tag_code);
     alter table enum_info add index idx_enum_code(enum_code);
     alter table etl_apply_task_info add index idx_owner(owner);
     alter table etl_drools_task_info add index idx_owner(owner);
     alter table etl_more_task_info add index idx_owner(owner);
     alter table etl_task_batch_info add index idx_owner(owner);
     alter table etl_task_datax_auto_info add index idx_owner(owner);
     alter table etl_task_datax_info add index idx_owner(owner);
     alter table etl_task_flink_info add index idx_owner(owner);
     alter table etl_task_info add index idx_owner(owner);
     alter table etl_task_jdbc_info add index idx_owner(owner);
     alter table etl_task_log_info add index idx_owner(owner);
     alter table etl_task_unstructure_info add index idx_owner(owner);
     
     alter table filter_info add index idx_owner(owner);
     alter table filter_info add index idx_filter_code(filter_code);
     alter table issue_data_info add index idx_owner(owner);
     
     alter table label_info add index idx_label_code(label_code);
     alter table notice_info add index idx_owner(owner);
     alter table param_info add index idx_param_name(param_name);
     alter table permission_apply_info add index idx_product_code_owner(product_code,owner);
     alter table permission_dimension_info add index idx_product_code_dim(product_code,dim_code);
     alter table permission_dimension_value_info add index idx_product_code_dim_value(product_code,dim_code,dim_value_code);
     alter table permission_user_dimension_value_info add index idx_product_code_user_dim(product_code,user_account,dim_code);
     alter table permission_user_info add index idx_product_code_user(product_code,user_account);
     alter table permission_usergroup_dimension_value_info add index idx_product_code_group_dim(product_code,group_code,dim_code);
     alter table plugin_info add index idx_plugin_code(plugin_code);
     
     alter table product_tag_info add index idx_product_code(product_code);
     alter table resource_tree_info add index idx_product_code(product_code);
     alter table role_info add index idx_product_code(product_code);
     alter table role_resource_info add index idx_product_code(product_code,role_code);
     
     alter table self_history add index idx_owner(owner);
     alter table sql_task_info add index idx_owner(owner);
     alter table ssh_task_info add index idx_owner(owner);
     
     alter table strategy_group_info add index idx_owner(owner);
     alter table strategy_group_instance add index idx_strategy_group_id_owner(strategy_group_id,owner);
     alter table strategy_instance add index idx_strategy_group_id_owner(group_id,group_strategy_id,owner);
     
     alter table task_group_log_instance add index idx_job_id_owner(job_id,owner);
     alter table task_log_instance add index idx_job_id_owner(group_id,owner);
     
     alter table touch_config_info add index idx_template_code_owner(template_code,owner);
     alter table user_group_info add index idx_product_code_owner(product_code,group_code);
     
     alter table user_operate_log add index idx_create_time(create_time);
     alter table user_resource_info add index idx_user_id(user_id);
     
     alter table we_mock_tree_info add index idx_product_code_owner(product_code,owner);
     alter table zdh_download_info add index idx_owner(owner);
     alter table zdh_ha_info add index idx_zdh_instance(zdh_instance);
     alter table zdh_logs add index idx_task_logs_id(task_logs_id);
     alter table zdh_nginx add index idx_owner(owner);
 
     alter table strategy_group_info add index idx_dim_group_owner(dim_group, owner);
     
     alter table resource_tree_info add column qps varchar(16) not null default '' comment 'qps限制';
     
     alter table strategy_group_info add column dim_group varchar(64) not null default '' comment '用户组';
     alter table strategy_group_instance add column dim_group varchar(64) not null default '' comment '用户组';
     
     alter table label_info add column product_code varchar(64) not null default '' comment '产品code';
     update label_info set product_code ='zdh';
     
     alter table strategy_group_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table strategy_group_instance add column product_code varchar(64) not null default '' comment '产品code';
     update strategy_group_info set product_code ='zdh';
     update strategy_group_info set dim_group ='group3';
     
     alter table risk_event_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table risk_event_info add column dim_group varchar(64) not null default '' comment '用户组';
     update risk_event_info set product_code ='zdh';
     update risk_event_info set dim_group ='group3';
     
     alter table filter_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table filter_info add column dim_group varchar(64) not null default '' comment '用户组';
     update filter_info set product_code ='zdh';
     update filter_info set dim_group ='group3';
     
     
     alter table crowd_file_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table crowd_file_info add column dim_group varchar(64) not null default '' comment '用户组';
     update crowd_file_info set product_code ='zdh';
     update crowd_file_info set dim_group ='group3';
     
     
     alter table touch_config_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table touch_config_info add column dim_group varchar(64) not null default '' comment '用户组';
     update touch_config_info set product_code ='zdh';
     update touch_config_info set dim_group ='group3';
     
     alter table plugin_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table plugin_info add column dim_group varchar(64) not null default '' comment '用户组';
     update plugin_info set product_code ='zdh';
     update plugin_info set dim_group ='group3';     
     
     
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1129779712252448768, '963925904835219456', '风控事件', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2023-07-15 14:21:14', '2023-07-15 14:21:14', 'risk_event_index', '2', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1129876614897733632, '963925904835219456', '风控测试', '3', 'zyc', 'fa fa-coffee', '', '20', '1', '2023-07-15 20:46:17', '2023-07-15 20:46:17', 'risk_test_index', '2', '测试', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1135693658922684416, '963925904835219456', '变量服务', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2023-07-31 22:01:08', '2023-07-31 22:01:08', 'variable_index', '2', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1135693780490391552, '1135693658922684416', '变量查询', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2023-07-31 22:01:37', '2023-07-31 22:01:37', 'variable_detail', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1135693826770341888, '1135693658922684416', '变量更新', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2023-07-31 22:01:48', '2023-07-31 22:01:48', 'variable_update', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1135693883263422464, '1135693658922684416', '变量删除', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2023-07-31 22:02:02', '2023-07-31 22:02:02', 'variable_delete', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1135694022996660224, '1135693658922684416', '变量新增首页', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2023-07-31 22:02:35', '2023-07-31 22:02:35', 'variable_add_index', '3', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1141158177291636736, '938783170151583744', '维度管理', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2023-08-15 23:55:11', '2023-08-15 23:55:11', 'permission_dimension_index', '2', '', '', 'zdh', '');

     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163129500876148736, '1141158177291636736', '维度列表-查询', '5', 'zyc', 'fa fa-coffee', '', '2', '1', '2023-10-15 15:01:23', '2023-10-15 15:01:23', 'permission_dimension_list', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163129640751992832, '1141158177291636736', '维度新增页面', '5', 'zyc', 'fa fa-coffee', '', '3', '1', '2023-10-15 15:01:56', '2023-10-15 15:01:56', 'permission_dimension_add_index', '3', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163129724076036096, '1141158177291636736', '维度列表-明细', '5', 'zyc', 'fa fa-coffee', '', '4', '1', '2023-10-15 15:02:16', '2023-10-15 15:03:52', 'permission_dimension_detail', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163129902422036480, '1141158177291636736', '维度列表-更新', '5', 'zyc', 'fa fa-coffee', '', '5', '1', '2023-10-15 15:02:59', '2023-10-15 15:03:58', 'permission_dimension_update', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163129946898436096, '1141158177291636736', '维度列表-新增', '5', 'zyc', 'fa fa-coffee', '', '6', '1', '2023-10-15 15:03:09', '2023-10-15 15:04:05', 'permission_dimension_add', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163130030486720512, '1141158177291636736', '维度列表-删除', '5', 'zyc', 'fa fa-coffee', '', '7', '1', '2023-10-15 15:03:29', '2023-10-15 15:04:13', 'permission_dimension_delete', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163130743853944832, '1141158177291636736', '维度值列表-页面', '5', 'zyc', 'fa fa-coffee', '', '11', '1', '2023-10-15 15:06:19', '2023-10-15 15:06:19', 'permission_dimension_value_index', '3', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163130889614397440, '1141158177291636736', '维度值列表-查询', '5', 'zyc', 'fa fa-coffee', '', '11', '1', '2023-10-15 15:06:54', '2023-10-15 15:06:54', 'permission_dimension_value_list', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163130997894549504, '1141158177291636736', '维度值列表-新增页面', '5', 'zyc', 'fa fa-coffee', '', '13', '1', '2023-10-15 15:07:20', '2023-10-15 15:07:20', 'permission_dimension_value_add_index', '3', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163131113439236096, '1141158177291636736', '维度值列表-更新', '5', 'zyc', 'fa fa-coffee', '', '14', '1', '2023-10-15 15:07:47', '2023-10-15 15:07:47', 'permission_dimension_value_update', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163131211195879424, '1141158177291636736', '维度值列表-新增', '5', 'zyc', 'fa fa-coffee', '', '15', '1', '2023-10-15 15:08:11', '2023-10-15 15:08:11', 'permission_dimension_value_add', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163131275121266688, '1141158177291636736', '维度值列表-删除', '5', 'zyc', 'fa fa-coffee', '', '15', '1', '2023-10-15 15:08:26', '2023-10-15 15:08:26', 'permission_dimension_value_delete', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163131406742720512, '1141158177291636736', '维度值列表-更新父节点', '5', 'zyc', 'fa fa-coffee', '', '16', '1', '2023-10-15 15:08:57', '2023-10-15 15:08:57', 'permission_dimension_value_parent', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163131508848857088, '1141158177291636736', '维度值列表-明细', '5', 'zyc', 'fa fa-coffee', '', '17', '1', '2023-10-15 15:09:22', '2023-10-15 15:09:22', 'permission_dimension_value_detail', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163131762461642752, '1141158177291636736', '维度值列表-根据维度值code查询维度值', '5', 'zyc', 'fa fa-coffee', '', '18', '1', '2023-10-15 15:10:22', '2023-10-15 15:10:22', 'permission_dimension_value_detail_by_code', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163132274800070656, '1141158177291636736', '维度值列表-维度值信息列表(根据维度code查询所有维度值)', '5', 'zyc', 'fa fa-coffee', '', '18', '1', '2023-10-15 15:12:24', '2023-10-15 15:12:24', 'permission_dimension_value_node', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163132951395831808, '1141158177291636736', '维度列表-查询维度明细(根据产品code查询)', '5', 'zyc', 'fa fa-coffee', '', '8', '1', '2023-10-15 15:15:06', '2023-10-15 15:15:06', 'permission_dimension_list_by_product_code', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163133585738174464, '893817125867622400', '用户配置-维度页面', '4', 'zyc', 'fa fa-coffee', '', '11', '1', '2023-10-15 15:17:37', '2023-10-15 15:17:37', 'permission_user_dimension_value_index', '3', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163133715493163008, '893817125867622400', '用户配置-维度列表', '4', 'zyc', 'fa fa-coffee', '', '12', '1', '2023-10-15 15:18:08', '2023-10-15 15:18:08', 'permission_user_dimension_list', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163133813501464576, '893817125867622400', '用户配置-维度值列表', '4', 'zyc', 'fa fa-coffee', '', '13', '1', '2023-10-15 15:18:31', '2023-10-15 15:18:31', 'permission_user_dimension_value_list', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163133972306202624, '893817125867622400', '用户配置-维度值页面', '4', 'zyc', 'fa fa-coffee', '', '12', '1', '2023-10-15 15:19:09', '2023-10-15 15:19:09', 'permission_user_dimension_value_add_index', '3', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163134061577768960, '893817125867622400', '用户配置-维度值明细', '4', 'zyc', 'fa fa-coffee', '', '14', '1', '2023-10-15 15:19:30', '2023-10-15 15:20:13', 'permission_user_dimension_value_detail', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163134143626743808, '893817125867622400', '用户配置-维度值更新', '4', 'zyc', 'fa fa-coffee', '', '15', '1', '2023-10-15 15:19:50', '2023-10-15 15:19:50', 'permission_user_dimension_value_update', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163134766648659968, '1050183823079247872', '用户组-维度页面', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2023-10-15 15:22:18', '2023-10-15 15:22:18', 'permission_usergroup_dimension_value_index', '3', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163134908525187072, '1050183823079247872', '用户组-维度列表', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2023-10-15 15:22:52', '2023-10-15 15:22:52', 'permission_usergroup_dimension_list', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163134982940528640, '1050183823079247872', '用户组-维度值列表', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2023-10-15 15:23:10', '2023-10-15 15:23:10', 'permission_usergroup_dimension_value_list', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163135062913323008, '1050183823079247872', '用户组-维度值页面', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2023-10-15 15:23:29', '2023-10-15 15:23:29', 'permission_usergroup_dimension_value_add_index', '3', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163135177799503872, '1050183823079247872', '用户组-维度值更新', '4', 'zyc', 'fa fa-coffee', '', '8', '1', '2023-10-15 15:23:56', '2023-10-15 15:23:56', 'permission_usergroup_dimension_value_update', '3', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163136555754196992, '938785006883442688', '查询所有产品', '5', 'zyc', 'fa fa-coffee', '', '7', '1', '2023-10-15 15:29:25', '2023-10-15 15:29:25', 'product_tag_all', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163136793244078080, '893810193274507264', '菜单配置-查询资源说明', '5', 'zyc', 'fa fa-coffee', '', '8', '1', '2023-10-15 15:30:22', '2023-10-15 15:30:22', 'jstree_get_desc', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163137319918637056, '963932648793706496', '策略手动重试', '4', 'zyc', 'fa fa-coffee', '', '30', '1', '2023-10-15 15:32:27', '2023-10-15 15:32:27', 'strategy_retry', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163137449908506624, '963932648793706496', '策略手动跳过', '4', 'zyc', 'fa fa-coffee', '', '31', '1', '2023-10-15 15:32:58', '2023-10-15 15:32:58', 'strategy_skip', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163137896278921216, '963932648793706496', '策略组实例杀死', '4', 'zyc', 'fa fa-coffee', '', '27', '1', '2023-10-15 15:34:45', '2023-10-15 15:34:45', 'killStrategyGroup', '1', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163139082172239872, '1141158177291636736', '维度值查询-获取当前用户绑定的归属组', '5', 'zyc', 'fa fa-coffee', '', '21', '1', '2023-10-15 15:39:27', '2023-10-15 15:39:27', 'get_dim_group', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163139161562025984, '1141158177291636736', '维度值查询-获取当前用户绑定的归属产品', '5', 'zyc', 'fa fa-coffee', '', '22', '1', '2023-10-15 15:39:46', '2023-10-15 15:39:46', 'get_dim_product', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163139680552620032, '963932648793706496', '代码块页面', '4', 'zyc', 'fa fa-coffee', '', '12', '1', '2023-10-15 15:41:50', '2023-10-15 15:41:50', 'code_block_detail', '3', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163140002545143808, '963932648793706496', 'tn页面', '4', 'zyc', 'fa fa-coffee', '', '12', '1', '2023-10-15 15:43:07', '2023-10-15 15:43:07', 'tn_detail', '3', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163140084707364864, '963932648793706496', '人工确认页面', '4', 'zyc', 'fa fa-coffee', '', '12', '1', '2023-10-15 15:43:26', '2023-10-15 15:43:26', 'manual_confirm_detail', '3', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163140168496975872, '963932648793706496', '自定义名单页面', '4', 'zyc', 'fa fa-coffee', '', '12', '1', '2023-10-15 15:43:46', '2023-10-15 15:43:46', 'custom_list_detail', '3', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163140436072599552, '963932648793706496', '查询用户上传人群文件', '4', 'zyc', 'fa fa-coffee', '', '12', '1', '2023-10-15 15:44:50', '2023-10-15 15:44:50', 'crowd_file_list_by_owner', '5', '', '', 'zdh', '');
     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163140754785177600, '963932648793706496', '权益页面', '4', 'zyc', 'fa fa-coffee', '', '12', '1', '2023-10-15 15:46:06', '2023-10-15 15:46:06', 'rights_detail', '3', '', '', 'zdh', '');
## 5.1.2迁移5.1.3

     INSERT INTO resource_tree_info
     (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
     VALUES(1163975745324716032, '802848818109353984', '烽火台', '2', 'zyc', 'fa fa-fire', '', '14', '1', '2023-10-17 23:04:03', '2023-10-17 23:09:37', 'beacon_fire_index', '1', '告警', '', 'zdh', '');

     alter table etl_apply_task_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table etl_apply_task_info add column dim_group varchar(64) not null default '' comment '用户组';
     update etl_apply_task_info set product_code ='zdh';
     update etl_apply_task_info set dim_group ='group3';
     
     alter table etl_task_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table etl_task_info add column dim_group varchar(64) not null default '' comment '用户组';
     update etl_task_info set product_code ='zdh';
     update etl_task_info set dim_group ='group3';
     
     alter table etl_more_task_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table etl_more_task_info add column dim_group varchar(64) not null default '' comment '用户组';
     update etl_more_task_info set product_code ='zdh';
     update etl_more_task_info set dim_group ='group3';
     
     alter table sql_task_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table sql_task_info add column dim_group varchar(64) not null default '' comment '用户组';
     update sql_task_info set product_code ='zdh';
     update sql_task_info set dim_group ='group3';
     
     alter table ssh_task_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table ssh_task_info add column dim_group varchar(64) not null default '' comment '用户组';
     update ssh_task_info set product_code ='zdh';
     update ssh_task_info set dim_group ='group3';
     
     alter table etl_task_flink_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table etl_task_flink_info add column dim_group varchar(64) not null default '' comment '用户组';
     update etl_task_flink_info set product_code ='zdh';
     update etl_task_flink_info set dim_group ='group3';
     
     alter table etl_task_jdbc_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table etl_task_jdbc_info add column dim_group varchar(64) not null default '' comment '用户组';
     update etl_task_jdbc_info set product_code ='zdh';
     update etl_task_jdbc_info set dim_group ='group3';
     
     alter table etl_task_datax_auto_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table etl_task_datax_auto_info add column dim_group varchar(64) not null default '' comment '用户组';
     update etl_task_datax_auto_info set product_code ='zdh';
     update etl_task_datax_auto_info set dim_group ='group3';
     
     alter table etl_task_datax_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table etl_task_datax_info add column dim_group varchar(64) not null default '' comment '用户组';
     update etl_task_datax_info set product_code ='zdh';
     update etl_task_datax_info set dim_group ='group3';
     
     alter table etl_task_unstructure_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table etl_task_unstructure_info add column dim_group varchar(64) not null default '' comment '用户组';
     update etl_task_unstructure_info set product_code ='zdh';
     update etl_task_unstructure_info set dim_group ='group3';
     
     alter table etl_task_log_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table etl_task_log_info add column dim_group varchar(64) not null default '' comment '用户组';
     update etl_task_log_info set product_code ='zdh';
     update etl_task_log_info set dim_group ='group3';
     
     alter table etl_task_batch_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table etl_task_batch_info add column dim_group varchar(64) not null default '' comment '用户组';
     update etl_task_batch_info set product_code ='zdh';
     update etl_task_batch_info set dim_group ='group3';
     
     alter table quartz_job_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table quartz_job_info add column dim_group varchar(64) not null default '' comment '用户组';
     update quartz_job_info set product_code ='zdh';
     update quartz_job_info set dim_group ='group3';
     
     alter table data_sources_info add column product_code varchar(64) not null default '' comment '产品code';
     alter table data_sources_info add column dim_group varchar(64) not null default '' comment '用户组';
     update data_sources_info set product_code ='zdh';
     update data_sources_info set dim_group ='group3';

## 5.1.3迁移5.2.0
    alter table strategy_group_instance add column small_flow_rate varchar(16) not null default '' comment '小流量比例:1,100';
    
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1170343658487025664, '963932648793706496', '策略组分流页面', '4', 'zyc', 'fa fa-coffee', '', '50', '1', '2023-11-04 12:47:52', '2023-11-04 12:47:52', 'small_flow_rate_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1170343820332634112, '963932648793706496', '策略组分流更新', '4', 'zyc', 'fa fa-coffee', '', '51', '1', '2023-11-04 12:48:31', '2023-11-04 12:48:31', 'small_flow_rate_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1170343925882294272, '963932648793706496', '策略组分流同步生效', '4', 'zyc', 'fa fa-coffee', '', '52', '1', '2023-11-04 12:48:56', '2023-11-04 12:48:56', 'small_flow_rate_refash', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1170678293867794432, '1163975745324716032', '告警任务', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2023-11-05 10:57:35', '2023-11-05 10:57:35', 'beacon_fire_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1170678953501790208, '1163975745324716032', '告警组', '3', 'zyc', 'fa fa-coffee', '', '8', '1', '2023-11-05 11:00:13', '2023-11-05 11:00:13', 'beacon_fire_alarm_group_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1170680193438715904, '1170678293867794432', '告警任务新增页面', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2023-11-05 11:05:08', '2023-11-05 11:05:08', 'beacon_fire_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1170680256411996160, '1170678293867794432', '告警任务新增', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2023-11-05 11:05:23', '2023-11-05 11:05:23', 'beacon_fire_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1170680341342457856, '1170678293867794432', '告警任务更新', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2023-11-05 11:05:44', '2023-11-05 11:05:44', 'beacon_fire_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1170680409818664960, '1170678293867794432', '告警任务删除', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2023-11-05 11:06:00', '2023-11-05 11:06:00', 'beacon_fire_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1170681277829877760, '1170678293867794432', '告警任务明细', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2023-11-05 11:09:27', '2023-11-05 11:09:27', 'beacon_fire_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1170681616238907392, '1170678293867794432', '告警任务列表', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2023-11-05 11:10:48', '2023-11-05 11:10:48', 'beacon_fire_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1172299587939995648, '1163975745324716032', '告警记录', '3', 'zyc', 'fa fa-coffee', '', '3', '1', '2023-11-09 22:20:02', '2023-11-09 22:20:02', 'beacon_fire_alarm_msg_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1172992401774481408, '1170678953501790208', '告警组列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-11-11 20:13:02', '2023-11-11 20:13:02', 'beacon_fire_alarm_group_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1172992468912705536, '1170678953501790208', '告警组新增', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2023-11-11 20:13:18', '2023-11-11 20:13:18', 'beacon_fire_alarm_group_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1172992518313218048, '1170678953501790208', '告警组更新', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2023-11-11 20:13:30', '2023-11-11 20:13:30', 'beacon_fire_alarm_group_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1172992577394184192, '1170678953501790208', '告警组明细', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2023-11-11 20:13:44', '2023-11-11 20:13:44', 'beacon_fire_alarm_group_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1172992674496516096, '1170678953501790208', '告警组新增页面', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2023-11-11 20:14:07', '2023-11-11 20:14:07', 'beacon_fire_alarm_group_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1172992785742041088, '1170678953501790208', '告警组删除', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2023-11-11 20:14:33', '2023-11-11 20:14:33', 'beacon_fire_alarm_group_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1172992900204597248, '1172299587939995648', '告警记录列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-11-11 20:15:01', '2023-11-11 20:15:01', 'beacon_fire_alarm_msg_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1172999782117937152, '1170678293867794432', '告警任务状态', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2023-11-11 20:42:21', '2023-11-11 20:42:21', 'beacon_fire_status', '5', '', '', 'zdh', '');


    INSERT INTO role_info
    (id, code, name, enable, create_time, update_time, product_code)
    VALUES(1172958891420422144, 'role_market', '智能营销模块角色', 'true', '2023-11-11 17:59:52', '2023-11-11 17:59:52', 'zdh');
    INSERT INTO role_info
    (id, code, name, enable, create_time, update_time, product_code)
    VALUES(1172960263029133312, 'role_beaconfire', '烽火台模块角色', 'true', '2023-11-11 18:05:19', '2023-11-11 18:05:19', 'zdh');
    
    CREATE TABLE `beacon_fire_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `beacon_fire_context` varchar(128) not null DEFAULT '' COMMENT '输入数据源id',
      `data_sources_choose_input` varchar(100) not null DEFAULT '' COMMENT '输入数据源id',
      `data_source_type_input` varchar(100) not null DEFAULT '' COMMENT '输入数据源类型',
      `sql_script`  text COMMENT 'sql表达式',
      `groovy_script`  text COMMENT '结果处理脚本',
      `expr` varchar(100) not null DEFAULT '' COMMENT 'cron表达式/自定义表达式',
      `time_diff` varchar(50) DEFAULT NULL COMMENT '后退时间差',
      `alarm_level` varchar(100) not null DEFAULT '' COMMENT '告警级别,p0,p1,p2,p3,数字大小和危险程度成反比',
      `alarm_group` varchar(100) not null DEFAULT '' COMMENT '告警组',
      `status` varchar(8) not null DEFAULT 'off' COMMENT '状态,on:开启,off:关闭',
      `frequency_config` varchar(256) not null DEFAULT '' COMMENT '频次限制:20秒一次,20,1',
      `product_code` varchar(64) not null default '' comment '产品code',
      `dim_group` varchar(64) not null default '' comment '用户组',
      `owner` varchar(100) not null DEFAULT '' COMMENT '拥有者',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      PRIMARY KEY (`id`)
    ) comment '烽火台信息' ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    
    
    CREATE TABLE `beacon_fire_alarm_group_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `alarm_group_code` varchar(128) not null DEFAULT '' COMMENT '告警组code',
      `alarm_group_context` varchar(128) not null DEFAULT '' COMMENT '告警组说明',
      `alarm_config`  text COMMENT '告警配置,告警类型及告警账号',
      `product_code` varchar(64) not null default '' comment '产品code',
      `dim_group` varchar(64) not null default '' comment '用户组',
      `owner` varchar(100) not null DEFAULT '' COMMENT '拥有者',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      PRIMARY KEY (`id`)
    ) comment '烽火台告警组信息' ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    
    CREATE TABLE `beacon_fire_alarm_msg_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `alarm_msg`  text COMMENT '告警配置,告警类型及告警账号',
      `status` varchar(8) not null DEFAULT 'off' COMMENT '状态,1:新建,2:处理中,3:成功,4:失败',
      `product_code` varchar(64) not null default '' comment '产品code',
      `dim_group` varchar(64) not null default '' comment '用户组',
      `owner` varchar(100) not null DEFAULT '' COMMENT '拥有者',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      PRIMARY KEY (`id`)
    ) comment '烽火台告警信息' ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

## 5.2.0迁移5.2.1
    无变动,仅优化逻辑
## 5.2.1迁移5.2.2
    CREATE TABLE `function_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `function_context`  varchar(128) COMMENT '函数说明',
      `function_name`  varchar(64) not null default '' COMMENT '函数名',
      `function_class`  varchar(64) not null default '' COMMENT '函数全类名',
      `function_load_path`  varchar(64) not null default '' COMMENT '函数加载路径',
      `function_scope`  varchar(64) not null default 'local' COMMENT '作用域,global:全局,local:局部',
      `param_json`  text COMMENT '函数参数',
      `function_script`  mediumtext COMMENT '函数逻辑',
      `return_type`  varchar(256) default 'string' COMMENT '函数返回类型,int,long,string,array,map,object',
      `status` varchar(8) not null DEFAULT 'off' COMMENT '状态,offline:下线,online:上线',
      `product_code` varchar(64) not null default '' comment '产品code',
      `owner` varchar(100) not null DEFAULT '' COMMENT '拥有者',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      PRIMARY KEY (`id`)
    ) comment '函数信息' ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    
    alter table function_info add index idx_dim_product_function(product_code, function_name);
    
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1176308421654220800, '963925904835219456', '函数管理', '3', 'zyc', 'fa fa-coffee', '', '25', '1', '2023-11-20 23:49:42', '2023-11-20 23:49:42', 'function_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1176308658741448704, '1176308421654220800', '函数管理-分页列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-11-20 23:50:39', '2023-11-20 23:50:39', 'function_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1178084803161886720, '1176308421654220800', '函数管理-列表', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2023-11-25 21:28:25', '2023-11-25 21:28:25', 'function_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1178084884246171648, '1176308421654220800', '函数管理-新增', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2023-11-25 21:28:44', '2023-11-25 21:28:44', 'function_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1178084936725303296, '1176308421654220800', '函数管理-更新', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2023-11-25 21:28:57', '2023-11-25 21:28:57', 'function_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1178084996754182144, '1176308421654220800', '函数管理-删除', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2023-11-25 21:29:11', '2023-11-25 21:29:11', 'function_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1178085224798490624, '1176308421654220800', '函数管理-根据函数名查询函数信息', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2023-11-25 21:30:05', '2023-11-25 21:30:05', 'function_detail_by_code', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1178085325616975872, '1176308421654220800', '函数管理-明细', '4', 'zyc', 'fa fa-coffee', '', '8', '1', '2023-11-25 21:30:29', '2023-11-25 21:30:29', 'function_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1178085481473118208, '1176308421654220800', '函数管理-函数测试', '4', 'zyc', 'fa fa-coffee', '', '9', '1', '2023-11-25 21:31:07', '2023-11-25 21:31:07', 'function_execute', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1178085570597883904, '1176308421654220800', '函数管理-函数新增页面', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2023-11-25 21:31:28', '2023-11-25 21:31:28', 'function_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1178086181741531136, '963932648793706496', '函数页面', '4', 'zyc', 'fa fa-coffee', '', '15', '1', '2023-11-25 21:33:54', '2023-11-25 21:34:05', 'function_detail2', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1178451081701625856, '1176308421654220800', '函数管理-测试页面', '4', 'zyc', 'fa fa-coffee', '', '10', '1', '2023-11-26 21:43:52', '2023-11-26 21:43:52', 'function_execute_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1179204615170691072, '926763179978002432', '短链服务', '3', 'zyc', 'fa fa-coffee', '', '15', '1', '2023-11-28 23:38:09', '2023-11-30 00:00:36', 'short_url_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1179572594626531328, '1179204615170691072', '短链生成', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-11-30 00:00:22', '2023-11-30 00:00:22', 'short_url_generator', '5', '', '', 'zdh', '');

    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188435003374047232, '1129779712252448768', '风控事件列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-12-24 10:56:25', '2023-12-24 10:56:25', 'risk_event_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188435130465652736, '1129779712252448768', '风控事件新增页面', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2023-12-24 10:56:55', '2023-12-24 10:56:55', 'risk_event_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188435293334671360, '1129779712252448768', '风控事件新增', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2023-12-24 10:57:34', '2023-12-24 10:57:34', 'risk_event_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188435352470163456, '1129779712252448768', '风控事件更新', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2023-12-24 10:57:48', '2023-12-24 10:57:48', 'risk_event_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188435403317710848, '1129779712252448768', '风控事件删除', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2023-12-24 10:58:00', '2023-12-24 10:58:00', 'risk_event_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188435527305531392, '1129779712252448768', '风控事件明细', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2023-12-24 10:58:30', '2023-12-24 10:58:30', 'risk_event_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188436156769898496, '1129779712252448768', '风控事件明细页', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2023-12-24 11:01:00', '2023-12-24 11:01:00', 'risk_event_detail2', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188436549084123136, '1129876614897733632', '风控测试接口', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-12-24 11:02:33', '2023-12-24 11:02:33', 'risk_test', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188437182428221440, '1129779712252448768', '风控事件-根据code查询', '4', 'zyc', 'fa fa-coffee', '', '8', '1', '2023-12-24 11:05:04', '2023-12-24 11:05:04', 'risk_event_detail_by_code', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188438178466369536, '963932648793706496', '运算符页面', '4', 'zyc', 'fa fa-coffee', '', '12', '1', '2023-12-24 11:09:02', '2023-12-24 11:09:02', 'crowd_operate_detail', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188438896954839040, '1038453020246937600', '触达管理-列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2023-12-24 11:11:53', '2023-12-24 11:11:53', 'touch_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188439012172369920, '1038453020246937600', '触达管理-新增页面', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2023-12-24 11:12:21', '2023-12-24 11:12:21', 'touch_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188439112252657664, '1038453020246937600', '触达管理-明细', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2023-12-24 11:12:44', '2023-12-24 11:12:44', 'touch_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188439297678643200, '1038453020246937600', '触达管理-新增', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2023-12-24 11:13:29', '2023-12-24 11:13:29', 'touch_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188439341672697856, '1038453020246937600', '触达管理-更新', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2023-12-24 11:13:39', '2023-12-24 11:13:39', 'touch_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188439382189674496, '1038453020246937600', '触达管理-删除', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2023-12-24 11:13:49', '2023-12-24 11:13:49', 'touch_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188439569721200640, '1038453020246937600', '触达管理-根据类型获取触达列表', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2023-12-24 11:14:34', '2023-12-24 11:14:34', 'touch_list_by_task', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1188458463701766144, '1170678953501790208', '告警组-按用户查询列表', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2023-12-24 12:29:38', '2023-12-24 12:31:05', 'beacon_fire_alarm_group_list_by_owner', '5', '', '', 'zdh', '');

## 5.2.2迁移5.2.3
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1191144927833100288, '963926116140060672', '标签值新增页面', '4', 'zyc', 'fa fa-coffee', '', '10', '1', '2023-12-31 22:24:41', '2023-12-31 22:25:06', 'label_online_add_value_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1191144971562913792, '963926116140060672', '标签值新增', '4', 'zyc', 'fa fa-coffee', '', '11', '1', '2023-12-31 22:24:52', '2023-12-31 22:25:13', 'label_online_add_value', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1191876453948461056, '963932648793706496', '更新策略实例优先级', '4', 'zyc', 'fa fa-coffee', '', '60', '1', '2024-01-02 22:51:31', '2024-01-02 22:51:31', 'strategy_instance_priority', '5', '', '', 'zdh', '');

## 5.2.3迁移5.3.0
    alter table permission_user_info add column `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
    alter table permission_user_info add column `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间';
    alter table strategy_group_info add column small_flow_rate varchar(16) not null default '' comment '默认小流量比例:1,100';
    alter table param_info add column version varchar(64) not null default '' comment '版本,默认为空不区分版本';
    
    CREATE TABLE `etl_task_kettle_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `etl_context` varchar(200) DEFAULT NULL COMMENT '任务说明',
      `kettle_repository_type` varchar(100) DEFAULT NULL COMMENT '存储库类型,可选值:db,file',
      `kettle_repository_user` varchar(100) DEFAULT NULL COMMENT 'kettle存储库账号',
      `kettle_repository_password` varchar(100) DEFAULT NULL COMMENT 'kettle存储库密码',
      `data_sources_choose_input` varchar(100) DEFAULT NULL COMMENT '输入数据源id',
      `data_source_type_input` varchar(100) DEFAULT NULL COMMENT '输入数据源类型',
      `data_sources_params_input` varchar(500) DEFAULT NULL COMMENT '输入数据源参数',
      `kettle_repository` varchar(100) DEFAULT NULL COMMENT '存储库',
      `kettle_repository_path` varchar(100) DEFAULT NULL COMMENT '存储库类型,可选值:db,file',
      `kettle_type` varchar(100) DEFAULT NULL COMMENT 'kettle类型，可选值,job,trans',
      `owner` varchar(100) DEFAULT NULL COMMENT '拥有者',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `company` varchar(100) DEFAULT NULL COMMENT '表所属公司',
      `section` varchar(100) DEFAULT NULL COMMENT '表所属部门',
      `service` varchar(100) DEFAULT NULL COMMENT '表所属服务',
      `update_context` varchar(100) DEFAULT NULL COMMENT '更新说明',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
      `dim_group` varchar(64) NOT NULL DEFAULT '' COMMENT '用户组',
      PRIMARY KEY (`id`),
      KEY `idx_owner` (`owner`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ;
    
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1195487861827178496, '1013053374364389376', '人群文件同步redis', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2024-01-12 22:01:57', '2024-01-12 22:01:57', 'crowd_file_refash2redis', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1210897256677380096, '802852358580080640', 'KETTLE任务', '3', 'zyc', 'non', '', '15', '1', '2024-02-24 10:33:23', '2024-02-24 16:36:20', 'etl_task_kettle_index.html', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1210897515604348928, '1210897256677380096', '查询按钮', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2024-02-24 10:34:25', '2024-02-24 10:34:25', 'etl_task_kettle_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1210897611150594048, '1210897256677380096', '新增kettle任务', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2024-02-24 10:34:48', '2024-02-24 10:34:48', 'etl_task_kettle_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1210897662052667392, '1210897256677380096', '更新kettle任务', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2024-02-24 10:35:00', '2024-02-24 10:35:00', 'etl_task_kettle_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1210897757775073280, '1210897256677380096', '删除kettle任务', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2024-02-24 10:35:23', '2024-02-24 10:35:23', 'etl_task_kettle_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1210897852641841152, '1210897256677380096', '查询kettle明细', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2024-02-24 10:35:45', '2024-02-24 10:35:45', 'etl_task_kettle_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1210897944585179136, '1210897256677380096', '新增kettle页面', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2024-02-24 10:36:07', '2024-02-24 10:36:07', 'etl_task_kettle_add_index', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1211343323873153024, '1210897256677380096', '分页查询按钮', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2024-02-25 16:05:54', '2024-02-25 16:05:54', 'etl_task_kettle_list_by_page', '5', '', '', 'zdh', '');

    alter table account_info comment '用户账号表';
    alter table  alarm_sms_info	comment '短信告警信息表';
    alter table  apply_info	comment '申请信息表';
    alter table  approval_auditor_flow_info	comment '审批流配置表';
    alter table  approval_auditor_info	comment '审批人-审批节点信息表';
    alter table  approval_config_info	comment '审批节点信息表';
    alter table  approval_event_info	comment '审批事件信息表';
    alter table  blood_source_info	comment '数据血缘关系表';
    alter table  crowd_file_info	comment '智能营销-人群文件信息表';
    alter table  crowd_rule_info	comment '智能营销-人群规则信息表';
    alter table  data_sources_info	comment '数据源信息表';
    alter table  data_sources_type_info	comment '数据源类型表';
    alter table  data_tag_group_info	comment '权限-数据标识组信息表';
    alter table  data_tag_info	comment '权限-数据标识信息表';
    alter table  dispatch_task_info	comment '调度任务表(废弃)';
    alter table  enum_info	comment '枚举信息表';
    alter table  etl_apply_task_info comment 'etl申请源任务信息表';
    alter table  etl_drools_task_info	comment 'etl-drools任务表(废弃-不在更新维护)';
    alter table  etl_more_task_info comment 'etl多源任务信息表';	
    alter table  etl_task_batch_info	comment '批量etl任务生成配置信息表';
    alter table  etl_task_datax_auto_info	comment 'etl-datax-web任务信息表';
    alter table  etl_task_datax_info	comment 'etl-datax任务信息表';
    alter table  etl_task_flink_info	comment 'etl-flink任务信息表';
    alter table  etl_task_info	comment 'etl-spark任务信息表';
    alter table  etl_task_jdbc_info	comment 'etl-jdbc任务信息表';
    alter table  etl_task_kettle_info	comment 'etl-kettle任务信息表';
    alter table  etl_task_log_info	comment 'etl-日志采集信息表';
    alter table  etl_task_meta	comment 'etl-任务相关元信息配置(废弃)';
    alter table  etl_task_unstructure_info	comment 'etl-非结构化任务信息表';
    alter table  etl_task_unstructure_log_info	comment 'etl-非结构化任务日志表';
    alter table  etl_task_update_logs	comment 'etl-任务更新日志表';
    alter table  every_day_notice	comment '系统通知信息表';
    alter table  filter_info	comment '智能营销-过滤信息表';
    
    alter table  issue_data_info	comment '发布数据信息表';
    alter table  jar_file_info	comment 'jar文件上传信息表';
    alter table  jar_task_info	comment 'jar任务信息表';
    alter table  label_info	comment '智能营销-标签信息表';
    alter table  meta_database_info	comment '数据库元信息表';
    alter table  notice_info	comment '消息盒子表';
    alter table  param_info	comment '参数配置信息表';
    alter table  permission_apply_info	comment '权限-申请信息表';
    alter table  permission_bigdata_info	comment '权限-大数据权限信息表';
    alter table  permission_user_info	comment '权限-账户信息表';
    alter table  plugin_info	comment '智能营销-插件信息表';
    alter table  process_flow_info	comment '流程-审批流信息表';
    alter table  product_tag_info	comment '权限-产品信息表';
    
    alter table  quality	comment '质量报告信息表';
    alter table  quality_rule_info	comment '质量检测规则信息表';
    alter table  quality_task_info	comment '质量检测任务信息表';
    alter table  quartz_executor_info	comment '调度-执行器信息表';
    alter table  quartz_job_info	comment '调度-任务信息表';
    alter table  resource_tree_info	comment '权限-资源树信息表';
    
    alter table  role_info	comment '权限-角色信息表';
    alter table  role_resource_info	comment '权限-角色资源树关系表';
    alter table  self_history	comment '自助服务-个人历史信息表';
    alter table  server_task_info	comment '服务器-服务部署任务信息表';
    alter table  server_task_instance	comment '服务器-服务部署日志表';
    alter table  sql_task_info	comment 'etl-sql任务信息表';
    alter table  ssh_task_info	comment 'etl-ssh任务信息表';
    alter table  strategy_group_info	comment '智能营销-策略组信息表';
    alter table  strategy_group_instance	comment '智能营销-策略组实例任务表';
    alter table  strategy_instance	comment '智能营销-策略实例任务表';
    alter table  task_group_log_instance	comment '调度-任务组实例表';
    alter table  task_log_instance	comment '调度-任务实例表';
    alter table  test_info	comment '测试表(废弃)';
    alter table  touch_config_info	comment '智能营销-触达配置信息表';
    alter table  user_group_info	comment '权限-用户组信息表';
    alter table  user_operate_log	comment '操作日志表';
    alter table  user_resource_info	comment '权限-用户资源关系表(废弃)';
    alter table  we_mock_data_info	comment 'mock-mock数据信息表';
    alter table  we_mock_tree_info	comment 'mock-mock团队树信息表';
    alter table  zdh_download_info	comment '下载信息表';
    alter table  zdh_ha_info	comment 'zdh-ha表';
    alter table  zdh_logs	comment 'zdh-日志表';
    alter table  zdh_nginx	comment 'zdh-文件服务器信息表';
    
    CREATE TABLE `strategy_group_log` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `log_object_id` bigint NOT NULL DEFAULT '0' COMMENT 'log对象主键id',
      `log_type` varchar(200) DEFAULT '' COMMENT '日志分类',
      `log_version` int NOT NULL DEFAULT '0' COMMENT '日志分类',
      `log_json` mediumtext COMMENT '日志信息',
      `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `update_context` varchar(100) DEFAULT '' COMMENT '更新说明',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
      `dim_group` varchar(64) NOT NULL DEFAULT '' COMMENT '用户组',
      PRIMARY KEY (`id`),
      KEY `idx_owner` (`log_object_id`,`owner`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4; 

## 5.3.0迁移5.3.1
    INSERT INTO role_info
    (id, code, name, enable, create_time, update_time, product_code)
    VALUES(1218937706952790016, 'role_rqueue', '优先级队列角色', 'true', '2024-03-17 15:03:16', '2024-03-17 15:03:16', 'zdh');

## 5.3.1迁移5.3.2
    无改动

## 5.3.2迁移5.3.3
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1229211615895752704, '963932648793706496', '代码块demo页面', '4', 'zyc', 'fa fa-coffee', '', '12', '1', '2024-04-14 23:28:07', '2024-04-14 23:36:30', 'code_block_demo_index', '3', '', '', 'zdh', '1');

## 5.3.3迁移5.3.4
    update quartz_job_info set jsmind_data  = regexp_replace(jsmind_data, "\"单源ETL\"", "\"ETL\"");
    update quartz_job_info set jsmind_data  = regexp_replace(jsmind_data, "\"多源源ETL\"", "\"MORE_ETL\"");
    
    update task_group_log_instance set jsmind_data  = regexp_replace(jsmind_data, "\"单源ETL\"", "\"ETL\"");
    update task_group_log_instance set jsmind_data  = regexp_replace(jsmind_data, "\"多源源ETL\"", "\"MORE_ETL\"");
    update task_group_log_instance set run_jsmind_data  = regexp_replace(jsmind_data, "\"单源ETL\"", "\"ETL\"");
    update task_group_log_instance set run_jsmind_data  = regexp_replace(jsmind_data, "\"多源源ETL\"", "\"MORE_ETL\"");
    
    update task_log_instance set jsmind_data  = regexp_replace(jsmind_data, "\"单源ETL\"", "\"ETL\"");
    update task_log_instance set jsmind_data  = regexp_replace(jsmind_data, "\"多源源ETL\"", "\"MORE_ETL\"");
    update task_log_instance set run_jsmind_data  = regexp_replace(jsmind_data, "\"单源ETL\"", "\"ETL\"");
    update task_log_instance set run_jsmind_data  = regexp_replace(jsmind_data, "\"多源源ETL\"", "\"MORE_ETL\"");

    alter table strategy_instance add column `is_notice` varchar(16) DEFAULT 'false' COMMENT '是否已通知';
    alter table strategy_group_instance add column `is_notice` varchar(16) DEFAULT 'false' COMMENT '是否已通知';
    
    alter table task_log_instance modify column etl_info mediumtext comment '具体执行任务信息';
    alter table zdh_logs modify column msg mediumtext comment '日志';
    
    alter table task_log_instance modify column jsmind_data mediumtext comment '血源关系';
    alter table task_log_instance modify column run_jsmind_data mediumtext comment '生成实例血源关系';
   
    alter table task_group_log_instance modify column jsmind_data mediumtext comment '血源关系';
    alter table task_group_log_instance modify column run_jsmind_data mediumtext comment '生成实例血源关系';
    
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1234638077633236992, '893810193274507264', '菜单配置-图标展示', '5', 'zyc', 'fa fa-coffee', '', '11', '1', '2024-04-29 22:50:56', '2024-04-29 22:50:56', 'fontawesome', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1234647094988378112, '1170678293867794432', '告警任务-处理例子', '4', 'zyc', 'fa fa-coffee', '', '10', '1', '2024-04-29 23:26:46', '2024-04-29 23:27:00', 'beacon_fire_demo_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1235175718967578624, '1013053483735060480', '新增过滤值页面', '4', 'zyc', 'fa fa-coffee', '', '8', '1', '2024-05-01 10:27:20', '2024-05-01 10:27:20', 'filter_add_value_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1235175766610677760, '1013053483735060480', '新增过滤值', '4', 'zyc', 'fa fa-coffee', '', '9', '1', '2024-05-01 10:27:31', '2024-05-01 10:27:31', 'filter_add_value', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1235189017322983424, '1135693658922684416', '变量所有查询', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2024-05-01 11:20:10', '2024-05-01 11:20:10', 'variable_all', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1235190179082276864, '963925904835219456', '客户管理', '3', 'zyc', 'fa fa-coffee', '', '15', '1', '2024-05-01 11:24:47', '2024-05-01 11:28:51', 'customer_manager', '1', '用户画像', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1235190696558727168, '1235190179082276864', '客户画像', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2024-05-01 11:26:51', '2024-05-01 11:26:51', 'customer_portrait_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1235194291270193152, '1235190696558727168', '客户画像查询', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2024-05-01 11:41:08', '2024-05-01 11:41:08', 'customer_portrait_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1236335694494830592, '1235190179082276864', '客户列表', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2024-05-04 15:16:40', '2024-05-04 15:16:40', 'customer_manager_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1241379329280053248, '802918760057933824', '查询系统参数', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2024-05-18 13:18:16', '2024-05-18 13:18:16', 'system_params_index', '3', '', '', 'zdh', '');

## 5.3.4迁移5.3.5
    CREATE TABLE `project_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `project_code` varchar(200) DEFAULT '' COMMENT '项目code',
      `project_name` varchar(200) DEFAULT '' COMMENT '项目名称',
      `project_type` varchar(64) DEFAULT '' COMMENT '项目类型',
      `project_json` text  COMMENT '项目子参数',
      `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
      `dim_group` varchar(64) NOT NULL DEFAULT '' COMMENT '用户组',
      PRIMARY KEY (`id`),
      KEY `idx_owner` (`project_code`,`owner`),
      KEY `idx_product_owner` (`product_code`,`project_code`,`owner`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目信息';
    
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1242990496440127488, '926763179978002432', '项目管理', '3', 'zyc', 'fa fa-coffee', '项目管理,根据业务场景创建项目,在营销模块策略中绑定项目,可用于后期策略效果分析', '11', '1', '2024-05-23 00:00:28', '2024-05-23 00:00:28', 'project_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1244052222535274496, '1242990496440127488', '查询', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2024-05-25 22:19:23', '2024-05-25 22:19:23', 'project_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1244052353175261184, '1242990496440127488', '分页查询', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2024-05-25 22:19:54', '2024-05-25 22:19:54', 'project_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1244052515385774080, '1242990496440127488', '新增页面', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2024-05-25 22:20:33', '2024-05-25 22:20:33', 'project_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1244052569974640640, '1242990496440127488', '新增', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2024-05-25 22:20:46', '2024-05-25 22:20:46', 'project_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1244052663427928064, '1242990496440127488', '更新', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2024-05-25 22:21:08', '2024-05-25 22:21:08', 'project_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1244052721875554304, '1242990496440127488', '明细', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2024-05-25 22:21:22', '2024-05-25 22:21:22', 'project_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1244052784299380736, '1242990496440127488', '删除', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2024-05-25 22:21:37', '2024-05-25 22:21:37', 'project_delete', '5', '', '', 'zdh', '');

    update strategy_group_info set jsmind_data  = regexp_replace(jsmind_data, "\"crowd_rule\":", "\"rule_id\":");
    update strategy_group_info set jsmind_data  = regexp_replace(jsmind_data, "\"crowd_rule_context\":", "\"rule_context\":");
    update strategy_group_info set jsmind_data  = regexp_replace(jsmind_data, "\"crowd_file\":", "\"rule_id\":");
    update strategy_group_info set jsmind_data  = regexp_replace(jsmind_data, "\"crowd_file_context\":", "\"rule_context\":");
    update strategy_group_info set jsmind_data  =regexp_replace(jsmind_data, "\"filter\":", "\"rule_id\":");
    update strategy_group_info set jsmind_data  = regexp_replace(jsmind_data, "\"id_mapping_code\":", "\"rule_id\":");
    update strategy_group_info set jsmind_data  = regexp_replace(jsmind_data, "\"rights\":", "\"rule_id\":");
    update strategy_group_info set jsmind_data  = regexp_replace(jsmind_data, "\"rights_context\":", "\"rule_context\":");
    update strategy_group_info set jsmind_data  = regexp_replace(jsmind_data, "\"shunt\":", "\"rule_id\":");
    update strategy_group_info set jsmind_data  = regexp_replace(jsmind_data, "\"touch_id\":", "\"rule_id\":");
    
    update strategy_group_instance set jsmind_data  = regexp_replace(jsmind_data, "\"crowd_rule\":", "\"rule_id\":");
    update strategy_group_instance set jsmind_data  = regexp_replace(jsmind_data, "\"crowd_rule_context\":", "\"rule_context\":");
    update strategy_group_instance set jsmind_data  = regexp_replace(jsmind_data, "\"crowd_file\":", "\"rule_id\":");
    update strategy_group_instance set jsmind_data  = regexp_replace(jsmind_data, "\"crowd_file_context\":", "\"rule_context\":");
    update strategy_group_instance set jsmind_data  =regexp_replace(jsmind_data, "\"filter\":", "\"rule_id\":");
    update strategy_group_instance set jsmind_data  = regexp_replace(jsmind_data, "\"id_mapping_code\":", "\"rule_id\":");
    update strategy_group_instance set jsmind_data  = regexp_replace(jsmind_data, "\"rights\":", "\"rule_id\":");
    update strategy_group_instance set jsmind_data  = regexp_replace(jsmind_data, "\"rights_context\":", "\"rule_context\":");
    update strategy_group_instance set jsmind_data  = regexp_replace(jsmind_data, "\"shunt\":", "\"rule_id\":");
    update strategy_group_instance set jsmind_data  = regexp_replace(jsmind_data, "\"touch_id\":", "\"rule_id\":");
    
    update strategy_group_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"crowd_rule\":", "\"rule_id\":");
    update strategy_group_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"crowd_rule_context\":", "\"rule_context\":");
    update strategy_group_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"crowd_file\":", "\"rule_id\":");
    update strategy_group_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"crowd_file_context\":", "\"rule_context\":");
    update strategy_group_instance set run_jsmind_data  =regexp_replace(run_jsmind_data, "\"filter\":", "\"rule_id\":");
    update strategy_group_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"id_mapping_code\":", "\"rule_id\":");
    update strategy_group_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"rights\":", "\"rule_id\":");
    update strategy_group_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"rights_context\":", "\"rule_context\":");
    update strategy_group_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"shunt\":", "\"rule_id\":");
    update strategy_group_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"touch_id\":", "\"rule_id\":");
    
    update strategy_instance set jsmind_data  = regexp_replace(jsmind_data, "\"crowd_rule\":", "\"rule_id\":");
    update strategy_instance set jsmind_data  = regexp_replace(jsmind_data, "\"crowd_rule_context\":", "\"rule_context\":");
    update strategy_instance set jsmind_data  = regexp_replace(jsmind_data, "\"crowd_file\":", "\"rule_id\":");
    update strategy_instance set jsmind_data  = regexp_replace(jsmind_data, "\"crowd_file_context\":", "\"rule_context\":");
    update strategy_instance set jsmind_data  =regexp_replace(jsmind_data, "\"filter\":", "\"rule_id\":");
    update strategy_instance set jsmind_data  = regexp_replace(jsmind_data, "\"id_mapping_code\":", "\"rule_id\":");
    update strategy_instance set jsmind_data  = regexp_replace(jsmind_data, "\"rights\":", "\"rule_id\":");
    update strategy_instance set jsmind_data  = regexp_replace(jsmind_data, "\"rights_context\":", "\"rule_context\":");
    update strategy_instance set jsmind_data  = regexp_replace(jsmind_data, "\"shunt\":", "\"rule_id\":");
    update strategy_instance set jsmind_data  = regexp_replace(jsmind_data, "\"touch_id\":", "\"rule_id\":");
    
    update strategy_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"crowd_rule\":", "\"rule_id\":");
    update strategy_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"crowd_rule_context\":", "\"rule_context\":");
    update strategy_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"crowd_file\":", "\"rule_id\":");
    update strategy_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"crowd_file_context\":", "\"rule_context\":");
    update strategy_instance set run_jsmind_data  =regexp_replace(run_jsmind_data, "\"filter\":", "\"rule_id\":");
    update strategy_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"id_mapping_code\":", "\"rule_id\":");
    update strategy_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"rights\":", "\"rule_id\":");
    update strategy_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"rights_context\":", "\"rule_context\":");
    update strategy_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"shunt\":", "\"rule_id\":");
    update strategy_instance set run_jsmind_data  = regexp_replace(run_jsmind_data, "\"touch_id\":", "\"rule_id\":");

## 5.3.5迁移5.3.6
    无改动

## 5.3.6迁移5.4.0
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1251927048050446336, '1251925635509522432', '模板管理', '3', 'zyc', 'fa fa-coffee', '', '1', '1', '2024-06-16 15:51:08', '2024-06-16 15:51:08', 'push_template_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1251927230410395648, '1251927048050446336', '模板分页查询', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2024-06-16 15:51:51', '2024-06-16 15:51:51', 'push_template_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1251927279542472704, '1251927048050446336', '模板查询', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2024-06-16 15:52:03', '2024-06-16 15:52:03', 'push_template_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1251927474338533376, '1251927048050446336', '模板新增页面', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2024-06-16 15:52:50', '2024-06-16 15:52:50', 'push_template_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1251927521780305920, '1251927048050446336', '模板新增', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2024-06-16 15:53:01', '2024-06-16 15:53:01', 'push_template_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1251927576704716800, '1251927048050446336', '模板更新', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2024-06-16 15:53:14', '2024-06-16 15:53:14', 'push_template_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1251927641867423744, '1251927048050446336', '模板删除', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2024-06-16 15:53:30', '2024-06-16 15:53:30', 'push_template_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1251929207898902528, '1251927048050446336', '模板明细', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2024-06-16 15:59:43', '2024-06-16 15:59:43', 'push_template_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1254096059366379520, '1251925635509522432', '通道管理', '3', 'zyc', 'fa fa-coffee', '', '2', '1', '2024-06-22 15:30:01', '2024-06-22 15:30:01', 'push_channel_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1254096243294998528, '1254096059366379520', '通道列表查询', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2024-06-22 15:30:44', '2024-06-22 15:30:44', 'push_channel_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1254096330221948928, '1254096059366379520', '通道新增页面', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2024-06-22 15:31:05', '2024-06-22 15:31:05', 'push_channel_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1254096378498387968, '1254096059366379520', '通道新增', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2024-06-22 15:31:17', '2024-06-22 15:31:17', 'push_channel_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1254096423490686976, '1254096059366379520', '通道更新', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2024-06-22 15:31:27', '2024-06-22 15:31:27', 'push_channel_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1254096473407098880, '1254096059366379520', '通道删除', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2024-06-22 15:31:39', '2024-06-22 15:31:39', 'push_channel_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1254098403315421184, '1254096059366379520', '通道分页列表查询', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2024-06-22 15:39:19', '2024-06-22 15:39:19', 'push_channel_list_by_page', '5', '', '', 'zdh', '');

    CREATE TABLE `push_template_info` (
          `id` bigint NOT NULL AUTO_INCREMENT,
          `template_name` varchar(128) DEFAULT '' COMMENT '模板名称',
          `template_id` varchar(128) DEFAULT '' COMMENT '模板Id',
          `push_type` varchar(16) DEFAULT '' COMMENT '消息类型,1:营销,2:通知,3:验证码,4:告警,5:其他',
          `push_server` varchar(256) DEFAULT '' COMMENT '推送服务,sms,email',
          `config` text  COMMENT '推送配置,json结构',
          `status` varchar(8) not null DEFAULT '0' COMMENT '状态,0:编辑,1:启用,2:审批中,3:审批失败,4:禁用',
          `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
          `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
          `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
          `update_context` varchar(100) DEFAULT '' COMMENT '更新说明',
          `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
          `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
          `dim_group` varchar(64) NOT NULL DEFAULT '' COMMENT '用户组',
          PRIMARY KEY (`id`)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 comment 'push模板配置';
        
    CREATE TABLE `push_channel_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `channel_name` varchar(128) DEFAULT '' COMMENT '通道名称',
      `channel_code` varchar(128) DEFAULT '' COMMENT '通道码',
      `channel_type` varchar(128) DEFAULT '' COMMENT '通道类型',
      `channel_server` varchar(128) DEFAULT '' COMMENT '通道服务商',
      `config` text  COMMENT '通道配置,json结构',
      `status` varchar(8) not null DEFAULT '0' COMMENT '状态,0:编辑,1:启用,2:禁用',
      `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
      `dim_group` varchar(64) NOT NULL DEFAULT '' COMMENT '用户组',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT 'push通道配置';    
    
    CREATE TABLE `push_app_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `app` varchar(128) DEFAULT '' COMMENT 'app',
      `app_name` varchar(128) DEFAULT '' COMMENT 'app名称',
      `company` varchar(256) DEFAULT '' COMMENT '厂商,多个逗号分割',
      `config` text  COMMENT 'app配置,json结构',
      `status` varchar(8) not null DEFAULT '0' COMMENT '状态,0:编辑,1:启用,2:禁用',
      `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
      `dim_group` varchar(64) NOT NULL DEFAULT '' COMMENT '用户组',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT 'push app 配置';

## 5.4.0迁移5.4.1
    无改动
## 5.4.1迁移5.5.0
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1274480729182441472, '963932648793706496', '变量池页面', '4', 'zyc', 'fa fa-coffee', '', '16', '1', '2024-08-17 21:31:25', '2024-08-17 21:31:25', 'varpool_detail', '3', '', '', 'zdh', '');
## 5.5.0迁移5.5.1
    无改动
## 5.5.1迁移5.5.2
    无改动
## 5.5.2迁移5.5.3
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1281972395984293888, '927514031458095104', '血缘上报首页', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2024-09-07 13:40:37', '2024-09-07 13:40:37', 'blood_source_report_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1281972597222805504, '1281972395984293888', '血缘上报', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2024-09-07 13:41:25', '2024-09-07 13:41:25', 'blood_source_report', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1284291050919170048, '963925904835219456', '服务控制', '3', 'zyc', 'fa fa-coffee', '', '30', '1', '2024-09-13 23:14:08', '2024-09-13 23:14:21', 'service_manager_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1284291433347420160, '1284291050919170048', '服务注册明细', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2024-09-13 23:15:39', '2024-09-13 23:15:39', 'service_manager_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1285576557141692416, '1284291050919170048', '服务明细页面', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2024-09-17 12:22:16', '2024-09-17 12:22:16', 'service_manager_detail_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1285576637307424768, '1284291050919170048', '服务槽位页面', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2024-09-17 12:22:35', '2024-09-17 12:22:35', 'service_manager_slot_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1285576718135857152, '1284291050919170048', '服务列表', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2024-09-17 12:22:54', '2024-09-17 12:22:54', 'service_manager_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1285576806329487360, '1284291050919170048', '服务暂停', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2024-09-17 12:23:15', '2024-09-17 12:23:15', 'service_manager_suspend', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1285576861232926720, '1284291050919170048', '服务停止', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2024-09-17 12:23:29', '2024-09-17 12:23:29', 'service_manager_stop', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1285576929478447104, '1284291050919170048', '服务重启', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2024-09-17 12:23:45', '2024-09-17 12:23:45', 'service_manager_run', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1285577011909103616, '1284291050919170048', '服务分槽', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2024-09-17 12:24:05', '2024-09-17 12:24:05', 'service_manager_slot_update', '5', '', '', 'zdh', '');

## 5.5.3迁移5.5.4
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1290600080570585088, '893817125867622400', '用户配置-维度解除绑定', '4', 'zyc', 'fa fa-coffee', '', '16', '1', '2024-10-01 09:03:57', '2024-10-01 09:03:57', 'permission_user_dimension_value_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1290600309638303744, '893817125867622400', '用户配置-维度值绑定属性查询', '4', 'zyc', 'fa fa-coffee', '', '17', '1', '2024-10-01 09:04:52', '2024-10-01 09:04:52', 'permission_user_dimension_value_attr', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1290600404450545664, '893817125867622400', '用户配置-维度值绑定属性更新', '4', 'zyc', 'fa fa-coffee', '', '18', '1', '2024-10-01 09:05:15', '2024-10-01 09:05:15', 'permission_user_dimension_value_attr_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1290600772047736832, '1050183823079247872', '用户组-维度解除绑定', '4', 'zyc', 'fa fa-coffee', '', '9', '1', '2024-10-01 09:06:42', '2024-10-01 09:06:42', 'permission_usergroup_dimension_value_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1290600865647824896, '1050183823079247872', '用户组-维度值绑定查询', '4', 'zyc', 'fa fa-coffee', '', '10', '1', '2024-10-01 09:07:05', '2024-10-01 09:07:45', 'permission_usergroup_dimension_value_attr', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1290600989954412544, '1050183823079247872', '用户组-维度值绑定属性', '4', 'zyc', 'fa fa-coffee', '', '11', '1', '2024-10-01 09:07:34', '2024-10-01 09:07:34', 'permission_usergroup_dimension_value_attr_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1290604117240057856, '963932648793706496', '变量计算页面', '4', 'zyc', 'fa fa-coffee', '', '17', '1', '2024-10-01 09:20:00', '2024-10-01 09:20:24', 'variable_detail', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1302298055239798784, '1284291050919170048', '服务版本页面', '4', 'zyc', 'fa fa-coffee', '', '11', '1', '2024-11-02 15:47:32', '2024-11-02 15:47:56', 'service_manager_version_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1302298318746947584, '1284291050919170048', '服务版本', '4', 'zyc', 'fa fa-coffee', '', '12', '1', '2024-11-02 15:48:35', '2024-11-02 15:48:35', 'service_manager_version_update', '5', '', '', 'zdh', '');

    alter table permission_user_dimension_value_info add column ext text comment '权限扩展信息';
    alter table permission_usergroup_dimension_value_info add column ext text comment '权限扩展信息';
    update permission_user_dimension_value_info set ext='{"add":"true","edit":"true","approve":"true","del":"true"}';
    update permission_usergroup_dimension_value_info set ext='{"add":"true","edit":"true","approve":"true","del":"true"}';

## 5.5.4迁移5.5.5

    CREATE TABLE `data_code_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `code` varchar(128) DEFAULT '' COMMENT 'code',
      `code_name` varchar(128) DEFAULT '' COMMENT 'code名称',
      `code_desc` text  COMMENT '节点说明',
      `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
      `dim_group` varchar(64) NOT NULL DEFAULT '' COMMENT '用户组',
      PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT 'data节点配置';
    
    INSERT INTO data_code_info
    (id, code, code_name, code_desc, owner, create_time, update_time, is_delete, product_code, dim_group)
    VALUES(1305147770033672192, 'data_a', '测试节点A', '测试节点A', 'zyc', '2024-11-10 12:31:17', '2024-11-10 12:31:17', '0', 'zdh', 'group3');
    INSERT INTO data_code_info
    (id, code, code_name, code_desc, owner, create_time, update_time, is_delete, product_code, dim_group)
    VALUES(1305148006860853248, 'data_b', '测试节点B', '测试节点B', 'zyc', '2024-11-10 12:32:13', '2024-11-10 12:32:13', '0', 'zdh', 'group3');

    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1305132001602310144, '963925904835219456', '风控节点', '3', 'zyc', 'fa fa-coffee', '', '17', '1', '2024-11-10 11:28:37', '2024-11-10 11:28:37', 'data_code_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1307750248646447104, '1129876614897733632', '获取风控命中策略树实例列表', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2024-11-17 16:52:36', '2024-11-17 16:52:36', 'risk_strategygroupinstance_by_request_id', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1307750453190070272, '1129876614897733632', '获取风控命中策略树实例执行日志', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2024-11-17 16:53:25', '2024-11-17 16:53:25', 'risk_result_by_request_id_and_strategygroupinstance_id', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1307751555524464640, '1305132001602310144', '风控数据节点列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2024-11-17 16:57:48', '2024-11-17 16:57:48', 'data_code_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1307751685908598784, '1305132001602310144', '风控数据节点列表分页', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2024-11-17 16:58:19', '2024-11-17 16:58:19', 'data_code_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1307751803797901312, '1305132001602310144', '风控数据节点新增页面', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2024-11-17 16:58:47', '2024-11-17 16:58:47', 'data_code_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1307751877500211200, '1305132001602310144', '风控数据节点明细', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2024-11-17 16:59:04', '2024-11-17 16:59:04', 'data_code_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1307751974988419072, '1305132001602310144', '风控数据节点更新', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2024-11-17 16:59:28', '2024-11-17 16:59:28', 'data_code_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1307752059893714944, '1305132001602310144', '风控数据节点新增', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2024-11-17 16:59:48', '2024-11-17 16:59:48', 'data_code_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1307752171248291840, '1305132001602310144', '风控数据节点删除', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2024-11-17 17:00:14', '2024-11-17 17:00:14', 'data_code_delete', '5', '', '', 'zdh', '');

## 5.5.5迁移5.5.6
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1317605718085341184, '963932648793706496', '策略参数页面', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2024-12-14 21:34:43', '2024-12-14 21:34:43', 'strategy_params_index', '3', '', '', 'zdh', '');

## 5.5.6迁移5.6.0
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1322930795119120384, '810816897514737664', '数据集市-申请页面', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2024-12-29 14:14:40', '2024-12-29 14:14:40', 'data_apply_add_index', '3', '', '', 'zdh', '');

    alter table account_info drop column `user_group`;
    alter table account_info drop column   `roles`;
    alter table account_info drop column   `signature`;
    alter table account_info drop column   `tag_group_code`;
    
    alter table issue_data_info add column product_code varchar(64) NOT NULL DEFAULT '' COMMENT '产品code';
    update issue_data_info set product_code='zdh'; 
    alter table issue_data_info add column dim_group varchar(64) NOT NULL DEFAULT '' COMMENT '用户组';
    update issue_data_info set dim_group='group3'; 
    
    alter table apply_info add column product_code varchar(64) NOT NULL DEFAULT '' COMMENT '产品code';
    update apply_info set product_code='zdh'; 
    alter table apply_info add column dim_group varchar(64) NOT NULL DEFAULT '' COMMENT '用户组';
    update apply_info set dim_group='group3'; 
    
    alter table blood_source_info add column product_code varchar(64) NOT NULL DEFAULT '' COMMENT '产品code';
    update blood_source_info set product_code='zdh';
    
    alter table every_day_notice add column product_code varchar(64) NOT NULL DEFAULT '' COMMENT '产品code';
    update every_day_notice set product_code='zdh'; 
    alter table enum_info add column product_code varchar(64) NOT NULL DEFAULT '' COMMENT '产品code';
    update enum_info set product_code='zdh'; 
    
    alter table quality_task_info add column product_code varchar(64) NOT NULL DEFAULT '' COMMENT '产品code';
    update quality_task_info set product_code='zdh'; 
    alter table quality_task_info add column dim_group varchar(64) NOT NULL DEFAULT '' COMMENT '用户组';
    update quality_task_info set dim_group='group3'; 
    alter table quality_task_info add column is_delete varchar(16) default "0" comment '是否删除,0:未删除,1:删除';
    
    alter table quality_rule_info add column product_code varchar(64) NOT NULL DEFAULT '' COMMENT '产品code';
    update quality_rule_info set product_code='zdh'; 
    alter table quality_rule_info add column dim_group varchar(64) NOT NULL DEFAULT '' COMMENT '用户组';
    update quality_rule_info set dim_group='group3'; 
    alter table quality_rule_info add column is_delete varchar(16) default "0" comment '是否删除,0:未删除,1:删除';

## 5.6.0迁移5.6.1
    alter table param_info add column product_code varchar(64) NOT NULL DEFAULT '' COMMENT '产品code';
    update param_info set product_code='zdh';

## 5.6.1迁移5.6.2
    无改动

## 5.6.2迁移5.6.3
    无改动  

## 5.6.3迁移5.6.4
    无改动  

## 5.6.4迁移5.6.5
    INSERT INTO plugin_info
    (id, plugin_type, plugin_code, plugin_name, plugin_json, owner, create_time, update_time, is_delete, product_code, dim_group)
    VALUES(1355565795773517824, 'redis', 'redis', 'redis', '[{"param_code":"url","param_context":"连接地址","param_operate":"=","param_type":"string","param_value":"127.0.0.1:6379"},{"param_code":"password","param_context":"密码","param_operate":"=","param_type":"string","param_value":""},{"param_code":"command","param_context":"操作命令","param_operate":"=","param_type":"string","param_value":""},{"param_code":"key","param_context":"键","param_operate":"=","param_type":"string","param_value":""},{"param_code":"value","param_context":"键值","param_operate":"=","param_type":"string","param_value":""},{"param_code":"expire","param_context":"过期时间(秒)","param_operate":"=","param_type":"int","param_value":""},{"param_code":"mode","param_context":"写入模式","param_operate":"=","param_type":"string","param_value":"nx"}]', 'zyc', '2025-03-29 15:34:31', '2025-03-29 21:33:02', '0', 'zdh', 'group3');

## 5.6.5迁移5.6.6
    无改动

## 5.6.6迁移5.6.7
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1360692877092458496, '963932648793706496', '策略组实例重启', '4', 'zyc', 'fa fa-coffee', '策略组实例重启-针对在线策略用于回溯到旧版本', '28', '1', '2025-04-12 19:07:42', '2025-04-12 19:07:42', 'strategy_group_instance_restart', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1360715138977501184, '963932648793706496', '下载策略数据', '4', 'zyc', 'fa fa-coffee', '', '61', '1', '2025-04-12 20:36:10', '2025-04-12 20:36:41', 'strategy_task_download', '5', '', '', 'zdh', '');

## 5.6.7迁移5.6.8
    alter table data_code_info add index idx_code(code);
    
    CREATE TABLE `push_channel_pool_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `pool_code` varchar(128) DEFAULT '' COMMENT '池code',
      `pool_name` varchar(128) DEFAULT '' COMMENT '池名称',
      `pool_config` text COMMENT '池配置',
      `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
      `dim_group` varchar(64) NOT NULL DEFAULT '' COMMENT '用户组',
      PRIMARY KEY (`id`),
      KEY `idx_pool_code` (`pool_code`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='push通道池配置'
    
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1365697172829376512, '1251925635509522432', '通道池配置', '3', 'zyc', 'fa fa-coffee', '通道池是多种通道的集合,用户在配置模板时选择通道池进行推送', '4', '1', '2025-04-26 14:32:59', '2025-04-26 14:32:59', 'push_channel_pool_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1370850188213620736, '1210897256677380096', '查询kettle任务名称列表', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2025-05-10 19:49:14', '2025-05-10 19:49:14', 'etl_task_kettle_job_list', '5', '', '', 'zdh', '');

## 5.6.8迁移5.6.9
    无改动

## 5.6.9迁移5.6.10
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1383481812575064064, '1013053374364389376', '下载人群文件模板', '4', 'zyc', 'fa fa-coffee', '', '8', '1', '2025-06-14 16:22:48', '2025-06-14 16:22:48', 'crowd_file_document_download', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1383487130193367040, '1176308421654220800', '函数表达式demo', '4', 'zyc', 'fa fa-coffee', '', '12', '1', '2025-06-14 16:43:56', '2025-06-14 16:43:56', 'function_demo_index', '3', '', '', 'zdh', '');

## 5.6.10迁移5.6.11
    alter table push_template_info add column push_msg_type varchar(64) NOT NULL DEFAULT '' COMMENT '消息类型,1:营销,2:通知,3:验证码,4:告警,5:其他';
    update push_template_info set push_msg_type=push_type;  

## 5.6.11迁移5.6.12
    无改动 

## 5.6.12迁移5.6.13
    INSERT INTO function_info
    (id, function_context, function_name, function_class, function_load_path, function_scope, param_json, function_script, return_type, status, product_code, owner, create_time, update_time, is_delete)
    VALUES(1383491039670571008, '字符串是否为空', 'isEmpty', 'org.apache.commons.lang3.StringUtils', '', '', '[{"param_code":"str","param_context":"输入字符串","param_type":"string"}]', '', 'boolean', 'off', 'zdh', 'zyc', '2025-06-14 16:59:28', '2025-06-14 16:59:45', '0');
    INSERT INTO function_info
    (id, function_context, function_name, function_class, function_load_path, function_scope, param_json, function_script, return_type, status, product_code, owner, create_time, update_time, is_delete)
    VALUES(1383491376720646144, '去除字符串左右空格', 'trim', 'org.apache.commons.lang3.StringUtils', '', '', '[{"param_code":"str","param_context":"输入字符串","param_type":"string"}]', '', 'string', 'off', 'zdh', 'zyc', '2025-06-14 17:00:48', '2025-06-14 17:00:48', '0');
    INSERT INTO function_info
    (id, function_context, function_name, function_class, function_load_path, function_scope, param_json, function_script, return_type, status, product_code, owner, create_time, update_time, is_delete)
    VALUES(1383491918477922304, '判断字符所在位置', 'indexOf', 'org.apache.commons.lang3.StringUtils', '', '', '[{"param_code":"str","param_context":"输入字符串","param_type":"string"},{"param_code":"serach","param_context":"搜索字符串","param_type":"string"}]', '', 'int', 'off', 'zdh', 'zyc', '2025-06-14 17:02:57', '2025-06-14 17:02:57', '0');
    INSERT INTO function_info
    (id, function_context, function_name, function_class, function_load_path, function_scope, param_json, function_script, return_type, status, product_code, owner, create_time, update_time, is_delete)
    VALUES(1386835334133714944, '移除字符串两端的空白(如空格、制表符、换行符等)', 'strip', 'org.apache.commons.lang3.StringUtils', '', '', '[{"param_code":"str","param_context":"输入字符串","param_type":"string"}]', '', 'string', 'off', 'zdh', 'zyc', '2025-06-23 22:28:30', '2025-06-23 22:28:30', '0');
    INSERT INTO function_info
    (id, function_context, function_name, function_class, function_load_path, function_scope, param_json, function_script, return_type, status, product_code, owner, create_time, update_time, is_delete)
    VALUES(1386835658823176192, '字符串比较', 'compare', 'org.apache.commons.lang3.StringUtils', '', '', '[{"param_code":"str","param_context":"输入字符串","param_type":"string"},{"param_code":"str2","param_context":"输入字符串","param_type":"string"}]', '/**
    函数使用说明
    参数str和str2 比较大小, str 大于 str2 返回正数, str 小于 str2 返回负数 相等返回0
    **/', 'int', 'off', 'zdh', 'zyc', '2025-06-23 22:29:47', '2025-06-23 22:34:56', '0');
    INSERT INTO function_info
    (id, function_context, function_name, function_class, function_load_path, function_scope, param_json, function_script, return_type, status, product_code, owner, create_time, update_time, is_delete)
    VALUES(1386837272409673728, '字符串比较(忽略大小写)', 'compareIgnoreCase', 'org.apache.commons.lang3.StringUtils', '', '', '[{"param_code":"str","param_context":"输入字符串","param_type":"string"},{"param_code":"str2","param_context":"输入字符串","param_type":"string"}]', '/**
    函数使用说明
    参数str和str2 比较大小, str 大于 str2 返回正数, str 小于 str2 返回负数 相等返回0
    **/', 'int', 'off', 'zdh', 'zyc', '2025-06-23 22:36:12', '2025-06-23 22:36:12', '0');
    INSERT INTO function_info
    (id, function_context, function_name, function_class, function_load_path, function_scope, param_json, function_script, return_type, status, product_code, owner, create_time, update_time, is_delete)
    VALUES(1386837989430136832, '字符串截取', 'substring', 'org.apache.commons.lang3.StringUtils', '', '', '[{"param_code":"str","param_context":"输入字符串","param_type":"string"},{"param_code":"start","param_context":"开始位置","param_type":"int"}]', '/**
    函数使用说明
    截取字符串 例子
         * StringUtils.substring(null, *)   = null
         * StringUtils.substring("", *)     = ""
         * StringUtils.substring("abc", 0)  = "abc"
         * StringUtils.substring("abc", 2)  = "c"
         * StringUtils.substring("abc", 4)  = ""
         * StringUtils.substring("abc", -2) = "bc"
         * StringUtils.substring("abc", -4) = "abc"
    **/', 'string', 'off', 'zdh', 'zyc', '2025-06-23 22:39:03', '2025-06-23 22:39:03', '0');    

## 5.6.13迁移5.6.14
    无改动

## 5.6.14迁移5.6.15
    无改动

## 5.6.15迁移5.6.16
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1403688322361987072, '963932648793706496', '策略组实例更新页面', '4', 'zyc', 'fa fa-coffee', '', '70', '1', '2025-08-09 10:36:15', '2025-08-09 10:36:15', 'strategy_group_instance_update_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1403688414485680128, '963932648793706496', '策略组实例更新', '4', 'zyc', 'fa fa-coffee', '', '71', '1', '2025-08-09 10:36:37', '2025-08-09 10:36:37', 'strategy_group_instance_update', '5', '', '', 'zdh', '');

## 5.6.16迁移5.6.17
    CREATE TABLE `customer_manager_info` (
      `id` bigint NOT NULL AUTO_INCREMENT,
      `uid` varchar(128) DEFAULT '' COMMENT '用户id',
      `uid_type` varchar(128) DEFAULT '' COMMENT '用户id类型',
      `source` varchar(128) DEFAULT '' COMMENT '用户所属平台',
      `config` mediumtext COMMENT '其他信息--公司,地址等',
      `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
      `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
      `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
      `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
      PRIMARY KEY (`id`),
      KEY `idx_uid` (`product_code`,`uid`, `source`, `uid_type`),
      KEY `idx_source` (`product_code`,`source`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户信息表';
    
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1422877091350712320, '1365697172829376512', '通道池列表查询', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2025-10-01 09:25:34', '2025-10-01 09:25:34', 'push_channel_pool_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1422877162398027776, '1365697172829376512', '通道池列表分页查询', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2025-10-01 09:25:51', '2025-10-01 09:25:51', 'push_channel_pool_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1422877265074589696, '1365697172829376512', '通道池新增页面', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2025-10-01 09:26:16', '2025-10-01 09:26:16', 'push_channel_pool_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1422877363993055232, '1365697172829376512', '通道池明细', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2025-10-01 09:26:39', '2025-10-01 09:26:39', 'push_channel_pool_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1422877425905176576, '1365697172829376512', '通道池更新', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2025-10-01 09:26:54', '2025-10-01 09:26:54', 'push_channel_pool_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1422877484621238272, '1365697172829376512', '通道池新增', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2025-10-01 09:27:08', '2025-10-01 09:27:08', 'push_channel_pool_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1422877546457862144, '1365697172829376512', '通道池删除', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2025-10-01 09:27:23', '2025-10-01 09:27:23', 'push_channel_pool_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1434473081971150848, '1236335694494830592', '客户列表-查询(不分页)', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2025-11-02 09:23:54', '2025-11-02 09:23:54', 'customer_manager_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1434473152733253632, '1236335694494830592', '客户列表-查询(分页)', '5', 'zyc', 'fa fa-coffee', '', '2', '1', '2025-11-02 09:24:11', '2025-11-02 09:24:11', 'customer_manager_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1434473257246920704, '1236335694494830592', '客户列表-新增页面', '5', 'zyc', 'fa fa-coffee', '', '3', '1', '2025-11-02 09:24:36', '2025-11-02 09:24:36', 'customer_manager_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1434473331142168576, '1236335694494830592', '客户列表-明细', '5', 'zyc', 'fa fa-coffee', '', '4', '1', '2025-11-02 09:24:53', '2025-11-02 09:24:53', 'customer_manager_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1434473386842525696, '1236335694494830592', '客户列表-更新', '5', 'zyc', 'fa fa-coffee', '', '5', '1', '2025-11-02 09:25:07', '2025-11-02 09:25:07', 'customer_manager_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1434473491351998464, '1236335694494830592', '客户列表-新增', '5', 'zyc', 'fa fa-coffee', '', '6', '1', '2025-11-02 09:25:32', '2025-11-02 09:25:32', 'customer_manager_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1434473563259146240, '1236335694494830592', '客户列表-删除', '5', 'zyc', 'fa fa-coffee', '', '7', '1', '2025-11-02 09:25:49', '2025-11-02 09:25:49', 'customer_manager_delete', '5', '', '', 'zdh', ''); 
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1434485913282416640, '1251927048050446336', '模板管理-微信公众号模板查询', '4', 'zyc', 'fa fa-coffee', '', '8', '1', '2025-11-02 10:14:53', '2025-11-02 10:14:53', 'push_template_wechattemplate_detail', '5', '', '', 'zdh', '');

## 5.6.17迁移5.6.18
    无改动

## 5.6.18迁移5.6.19
    CREATE TABLE `wechat_tag_info` (
        `id` bigint NOT NULL AUTO_INCREMENT,
        `tid` varchar(128) DEFAULT '' COMMENT '微信tag_id',
        `tname` varchar(128) DEFAULT '' COMMENT '微信tag_name',
        `count` bigint DEFAULT '0' COMMENT '用户量',
        `wechat_app` varchar(128) DEFAULT '' COMMENT '公众号',
        `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
        `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
        `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
        `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
        `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
        PRIMARY KEY (`id`),
        KEY `idx_tid` (`tid`),
        KEY `idx_product_code` (`product_code`,`tid`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信标签信息表';
   
    CREATE TABLE `wechat_qrcode_info` (
        `id` bigint NOT NULL AUTO_INCREMENT,
        `qrcode` varchar(128) DEFAULT '' COMMENT '二维码code',
        `qrcode_name` varchar(128) DEFAULT '' COMMENT '二维码名称',
        `expire_seconds` varchar(128) DEFAULT '' COMMENT '有效时间（秒），最大2592000',
        `action_name` varchar(128) DEFAULT '' COMMENT '二维码类型：QR_SCENE(临时整型)/QR_STR_SCENE(临时字符串)/QR_LIMIT_SCENE(永久整型)/QR_LIMIT_STR_SCENE(永久字符串)',
        `action_info` mediumtext COMMENT '二维码详细信息',
        `ticket` text COMMENT '获取的二维码ticket，凭借此ticket可以在有效时间内换取二维码。',
        `qrcode_image` mediumtext COMMENT '二维码base64',
        `url` text COMMENT '二维码图片解析后的地址，开发者可根据该地址自行生成需要的二维码图片',
        `qrcode_custom_image` mediumtext COMMENT '自定义二维码base64',
        `wechat_app` varchar(128) DEFAULT '' COMMENT '公众号',
        `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
        `status` varchar(100) DEFAULT '' COMMENT '1:新建,2:成功,3:失败,4:过期',
        `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
        `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
        `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
        `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
        PRIMARY KEY (`id`),
        KEY `idx_qrcode` (`qrcode`),
        KEY `idx_product_code` (`product_code`,`qrcode`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信二维码信息表';

    CREATE TABLE `wechat_qrscene_info` (
        `id` bigint NOT NULL AUTO_INCREMENT,
        `qrscene` varchar(128) DEFAULT '' COMMENT '场景',
        `qrscene_name` varchar(128) DEFAULT '' COMMENT '场景名称',
        `wechat_app` varchar(128) DEFAULT '' COMMENT '公众号',
        `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
        `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
        `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
        `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
        `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
        PRIMARY KEY (`id`),
        KEY `idx_qrcode` (`qrscene`),
        KEY `idx_product_code` (`product_code`,`qrscene`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信二维码场景信息表';

    CREATE TABLE `wechat_menu_info` (
        `id` bigint NOT NULL AUTO_INCREMENT,
        `wechat_app` varchar(128) DEFAULT '' COMMENT '公众号',
        `menu_type` varchar(16) DEFAULT '1' COMMENT '1:自定义菜单,2:个性化菜单',
        `status` varchar(16) DEFAULT '' COMMENT '1:新建,2:启用,3:禁用',
        `menu_name` varchar(128) DEFAULT '' COMMENT '菜单名称',
        `tag_id` varchar(16) comment '微信tag_id',
        `client_platform_type` varchar(4) comment '客户端版本，当前只具体到系统型号：IOS(1), Android(2),Others(3)',
        `config`mediumtext COMMENT '菜单配置',
        `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
        `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
        `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
        `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
        `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
        PRIMARY KEY (`id`),
        KEY `idx_wechat_app` (`wechat_app`),
        KEY `idx_product_code` (`product_code`,`wechat_app`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信菜单信息表';


    CREATE TABLE `wechat_subscription_info` (
        `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
        `wechat_channel` varchar(100) NOT NULL DEFAULT '' COMMENT '服务号',
        `wechat_id` varchar(100) NOT NULL DEFAULT ''COMMENT '服务号ID',
        `openid` varchar(100) NOT NULL DEFAULT ''COMMENT '用户OpenID',
        `unionid` varchar(100) NOT NULL DEFAULT ''COMMENT '用户unionid',
        `remark` varchar(100) NOT NULL DEFAULT '' COMMENT '备注',
        `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '关注状态:1-关注,2-取消关注',
        `subscribe_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
        `unsubscribe_time` datetime NOT NULL DEFAULT '1970-01-01 00:00:00' COMMENT '取注时间',
        `subscribe_scene` varchar(100) NOT NULL DEFAULT '' COMMENT '关注渠道,ADD_SCENE_SEARCH 公众号搜索，ADD_SCENE_ACCOUNT_MIGRATION 公众号迁移，ADD_SCENE_PROFILE_CARD 名片分享，ADD_SCENE_QR_CODE 扫描二维码，ADD_SCENE_PROFILE_LINK 图文页内名称点击，ADD_SCENE_PROFILE_ITEM 图文页右上角菜单，ADD_SCENE_PAID 支付后关注，ADD_SCENE_WECHAT_ADVERTISEMENT 微信广告，ADD_SCENE_REPRINT 他人转载，ADD_SCENE_LIVESTREAM 视频号直播，ADD_SCENE_CHANNELS 视频号，ADD_SCENE_WXA 小程序关注，ADD_SCENE_OTHERS 其他',
        `qr_scene_str` varchar(100) NOT NULL DEFAULT '' COMMENT '二维码扫码场景描述（开发者自定义）',
        `is_delete` tinyint(1) NOT NULL DEFAULT '0' COMMENT '删除标志:0-未删除,1-已删除',
        `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
        `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
        PRIMARY KEY (`id`),
        KEY `idx_wechat_channel` (`wechat_channel`),
        KEY `idx_wechat_id` (`wechat_id`),
        KEY `idx_openid` (`openid`),
        KEY `idx_status` (`status`),
        KEY `idx_create_time` (`create_time`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信关注状态表';

    CREATE TABLE `wechat_callback_log` (
        `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
        `wechat_channel` varchar(100) NOT NULL COMMENT '服务号',
        `wechat_id` varchar(100) NOT NULL COMMENT '服务号ID',
        `openid` varchar(64) NOT NULL COMMENT '用户OpenID',
        `msg_type` varchar(32) NOT NULL COMMENT '消息类型',
        `event` varchar(128) NOT NULL COMMENT '事件类型',
        `event_key` varchar(100) NOT NULL COMMENT '事件key',
        `ext` mediumtext COMMENT '回调内容',
        `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
        `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
        PRIMARY KEY (`id`),
        KEY `idx_wechat_channel` (`wechat_channel`),
        KEY `idx_wechat_id` (`wechat_id`),
        KEY `idx_openid` (`openid`),
        KEY `idx_event` (`event`,`event_key`),
        KEY `idx_create_time` (`create_time`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信回调表';

## 5.6.19迁移5.7.0

    CREATE TABLE `wechat_rule_info` (
        `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
        `wechat_channel` varchar(100) NOT NULL DEFAULT '' COMMENT '服务号',
        `rule_name` varchar(100) NOT NULL DEFAULT ''COMMENT '规则名称',
        `event` varchar(128) NOT NULL COMMENT '事件类型',
        `event_key` varchar(100) NOT NULL COMMENT '事件key',
        `weight` varchar(8) NOT NULL COMMENT '权重',
        `rule_config` mediumtext COMMENT '回复规则',
        `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
        `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
        `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
        `status`varchar(8) NOT NULL DEFAULT '2' COMMENT '状态:1-启用,2-禁用',
        `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
        `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_wechat_channel` (`wechat_channel`),
    KEY `idx_event` (`event`),
    KEY `idx_event_key` (`event_key`),
    KEY `idx_create_time` (`create_time`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信回复规则表';
    
    
    CREATE TABLE IF NOT EXISTS push_task_log (
        id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
        request_id BIGINT COMMENT '由当前服务自动生成(表示当前一次会话id)',
        message_id BIGINT COMMENT '由当前服务生成,唯一的一条消息id',
        source VARCHAR(16) NOT NULL COMMENT '来源，一般指平台名称',
        sub_source VARCHAR(64) COMMENT '子来源，SAAS服务使用方公司的标识',
        template_id VARCHAR(128) NOT NULL COMMENT '推送模版ID',
        acc VARCHAR(128) NOT NULL COMMENT '推送账号',
        acc_type VARCHAR(16) NOT NULL COMMENT '账号类型',
        title VARCHAR(256) COMMENT '推送标题',
        content TEXT COMMENT '推送内容，支持变量',
        sign_name VARCHAR(64) COMMENT '内容签名',
        param TEXT COMMENT '自定义参数，JSON格式',
        `ref` VARCHAR(255) COMMENT '其他引用',
        channel VARCHAR(64) COMMENT '渠道',
        request_time VARCHAR(32) COMMENT '请求时间,毫秒级时间戳',
        push_server VARCHAR(64) COMMENT '当前推送服务',
        push_msg_type VARCHAR(8) COMMENT '消息类型',
        queue_name VARCHAR(128) COMMENT '队列名称',
        channel_pool VARCHAR(64) COMMENT '通道池',
        channel_acc VARCHAR(128) COMMENT '通道可识别的用户账号',
        channel_acc_type VARCHAR(16) COMMENT '通道用户账号类型',
        device_type VARCHAR(16) COMMENT '设备类型, ios, huawei, android',
        device_id VARCHAR(256) COMMENT '设备ID',
        app VARCHAR(64) COMMENT 'app标识, 主要用于push推送时区分app应用',
        push_channel VARCHAR(64) COMMENT '通道商',
        channel_template_id VARCHAR(128) COMMENT '通道商模版id',
        id_mapping_url VARCHAR(512) COMMENT '完整id mapping url',
        is_html TINYINT(1) DEFAULT 0 COMMENT '是否html, 0:false, 1:true',
        app_id VARCHAR(64) COMMENT '小程序应用id',
        miniprogram_state VARCHAR(32) DEFAULT 'formal' COMMENT '跳转小程序类型：developer为开发版；trial为体验版；formal为正式版；默认为正式版',
        page VARCHAR(512) COMMENT '点击模板卡片后的跳转页面，仅限本小程序内的页面',
        lang VARCHAR(16) DEFAULT 'zh_CN' COMMENT '进入小程序查看的语言类型',
        url VARCHAR(512) COMMENT 'URL',
        status VARCHAR(8) COMMENT '当前任务状态: 1:新建,2:发送中,3:调用成功,4:调用失败',
        error_code VARCHAR(255) COMMENT '失败码',
        error_msg VARCHAR(512) COMMENT '失败说明',
        third_code VARCHAR(255) COMMENT '第三方失败码',
        third_msg VARCHAR(512) COMMENT '第三方失败说明',
        deliver_time VARCHAR(32) COMMENT '送达时间',
        deliver_status VARCHAR(32) COMMENT '送达状态',
        channels VARCHAR(512) COMMENT '已经使用过的通道列表，JSON数组格式',
        `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
        `dim_group` varchar(64) NOT NULL DEFAULT '' COMMENT '用户组',
        `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
        create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
        update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_source (source),
    INDEX idx_template_id (template_id),
    INDEX idx_acc (acc),
    INDEX idx_acc_type (acc_type),
    INDEX idx_create_time (create_time),
    INDEX idx_request_id (request_id),
    INDEX idx_message_id (message_id),
    INDEX idx_status (status)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推送任务基础表';
    
    
    CREATE TABLE `wechat_media_info` (
        `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
        `wechat_channel` varchar(100) NOT NULL DEFAULT '' COMMENT '服务号',
        `media_name` varchar(128) NOT NULL DEFAULT '' COMMENT '规则名称',
        `media_desc` varchar(512) NOT NULL DEFAULT '' COMMENT '素材说明',
        `media_category` varchar(8) NOT NULL DEFAULT '' COMMENT '素材分类,1:永久,2:临时',
        `media_type` varchar(16) NOT NULL DEFAULT '' COMMENT '素材类型,image, voice, video, thumb',
        `media_str` mediumtext COMMENT '素材字符串,base64加密,素材不超过1M大小',
        `media_id` varchar(512) NOT NULL DEFAULT '' COMMENT '素材id',
        `url` text COMMENT '素材链接',
        `title` varchar(128) NOT NULL DEFAULT '' COMMENT '视频标题',
        `introduction` text COMMENT '视频标题简介',
        `valid_start_time` varchar(20) NOT NULL DEFAULT ''  COMMENT '有效开始时间',
        `valid_end_time` varchar(20) NOT NULL DEFAULT '' COMMENT '有效结束时间',
        `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
        `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
        `is_delete` varchar(8) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
        `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
        `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_wechat_channel` (`wechat_channel`),
    KEY `idx_media_id` (`media_id`),
    KEY `idx_media_name` (`media_name`),
    KEY `idx_create_time` (`create_time`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信素材表';
    
    alter table wechat_qrcode_info add column `appid` varchar(256) not null DEFAULT '' COMMENT '小程序appid' after qrcode_custom_image,
    add column `path` varchar(256) not null DEFAULT '' COMMENT '小程序页面路径'  after appid,
    add column `open_version` varchar(8) not null DEFAULT '3' COMMENT '小程序版本,1:开发版 2:体验版 3:正式版'  after path,
    add column `debug_url` text COMMENT '测试链接'  after open_version,
    add column `permit_sub_rule` varchar(8) not null DEFAULT '1' COMMENT '子路径独占规则,1:不占用 2:独占' after debug_url;

    CREATE TABLE `wechat_draft_info` (
        `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
        `wechat_channel` varchar(100) NOT NULL DEFAULT '' COMMENT '服务号',
        `draft_name` varchar(128) NOT NULL DEFAULT '' COMMENT '草稿名称',
        `article_type` varchar(128) NOT NULL DEFAULT 'news' COMMENT '文章类型，分别有图文消息（news）、图片消息（newspic），不填默认为图文消息（news）',
        `title` varchar(32) NOT NULL DEFAULT '' COMMENT '标题',
        `author` varchar(16) NOT NULL DEFAULT '' COMMENT '作者',
        `digest` varchar(128) NOT NULL DEFAULT '' COMMENT '图文消息的摘要，总长度不超过128个字。仅有单图文消息才有摘要，多图文此处为空。如果本字段为没有填写，则默认抓取正文前54个字',
        `content` text COMMENT '图文消息的具体内容',
        `content_source_url` text COMMENT '即点击“阅读原文”后的URL',
        `thumb_media_id` text COMMENT 'article_type为图文消息（news）时必填，图文消息的封面图片素材id（必须是永久MediaID）',
        `need_open_comment` varchar(4) NOT NULL DEFAULT '0' COMMENT '是否打开评论，0不打开(默认)，1打开',
        `only_fans_can_comment` varchar(4) NOT NULL DEFAULT '0' COMMENT '是否粉丝才可评论，0所有人可评论(默认)，1粉丝才可评论',
        `pic_crop_235_1` varchar(128) NOT NULL DEFAULT '' COMMENT '图文消息封面裁剪为2.35:1规格的坐标字段。以原始图片（thumb_media_id）左上角（0,0），右下角（1,1）建立平面坐标系，经过裁剪后的图片，其左上角所在的坐标即为（X1,Y1）,右下角所在的坐标则为（X2,Y2），用分隔符_拼接为X1_Y1_X2_Y2，每个坐标值的精度为不超过小数点后6位数字。示例见下图，图中(X1,Y1) 等于（0.1945,0）,(X2,Y2)等于（1,0.5236），所以请求参数值为0.1945_0_1_0.5236。',
        `pic_crop_1_1` varchar(128) NOT NULL DEFAULT '' COMMENT '图文消息封面裁剪为1:1规格的坐标字段，裁剪原理同pic_crop_235_1，裁剪后的图片必须符合规格要求。',
        `image_info` text COMMENT '图片消息里的图片相关信息，图片数量最多为20张，首张图片即为封面图',
        `cover_info` text COMMENT '图片消息的封面信息',
        `product_info` text COMMENT '商品信息',
        `media_id` varchar(512) NOT NULL DEFAULT '' COMMENT '草稿上传微信后生成的素材id',
        `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
        `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
        `is_delete` varchar(8) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
        `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
        `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_wechat_channel` (`wechat_channel`),
    KEY `idx_product_media_id` (`product_code`,`media_id`),
    KEY `idx_draft_name` (`draft_name`),
    KEY `idx_create_time` (`create_time`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信草稿表';

    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1439659600709160960, '1251925635509522432', '微信服务', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2025-11-16 16:53:16', '2025-11-16 16:53:16', '', '1', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1440477003969990656, '1439659600709160960', '微信标签', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2025-11-18 23:01:21', '2025-11-18 23:01:21', 'wechat_tag_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1441227630736052224, '1439659600709160960', '微信二维码', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2025-11-21 00:44:04', '2025-11-21 00:44:04', 'wechat_qrcode_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1441228994446888960, '1439659600709160960', '微信菜单', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2025-11-21 00:49:29', '2025-11-21 00:49:29', 'wechat_menu_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1441750812706476032, '1439659600709160960', '微信场景', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2025-11-22 11:23:00', '2025-11-22 11:23:00', 'wechat_qrscene_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1444502365553037312, '802848818109353984', '控制台', '2', 'zyc', 'fa fa-coffee', '', '-1', '1', '2025-11-30 01:36:42', '2025-12-31 09:53:47', 'cloud_console', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1450892516483141632, '1439659600709160960', '自动回复', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2025-12-17 16:48:52', '2025-12-17 16:48:52', 'wechat_rule_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1452294164623396864, '1251925635509522432', '消息记录', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2025-12-21 13:38:31', '2025-12-21 13:38:31', 'push_task_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1454271454639034368, '1439659600709160960', '微信素材', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2025-12-27 00:35:34', '2025-12-27 00:35:34', 'wechat_media_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456306298827051008, '1440477003969990656', '微信标签列表', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 15:21:19', '2026-01-01 15:21:19', 'wechat_tag_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456306377038237696, '1440477003969990656', '微信标签分页列表', '5', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-01-01 15:21:37', '2026-01-01 15:21:37', 'wechat_tag_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456306506659008512, '1440477003969990656', '微信标签-新增页面', '5', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-01-01 15:22:08', '2026-01-01 15:22:08', 'wechat_tag_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456306729154252800, '1440477003969990656', '微信标签-明细', '5', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-01-01 15:23:01', '2026-01-01 15:23:01', 'wechat_tag_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456306791762628608, '1440477003969990656', '微信标签-更新', '5', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-01-01 15:23:16', '2026-01-01 15:23:16', 'wechat_tag_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456306853976739840, '1440477003969990656', '微信标签-新增', '5', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-01-01 15:23:31', '2026-01-01 15:23:31', 'wechat_tag_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456306913552633856, '1440477003969990656', '微信标签-删除', '5', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-01-01 15:23:45', '2026-01-01 15:23:45', 'wechat_tag_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456307096554311680, '1440477003969990656', '微信标签-同步微信', '5', 'zyc', 'fa fa-coffee', '', '8', '1', '2026-01-01 15:24:29', '2026-01-01 15:24:29', 'wechat_tag_cloud_edit', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456307202359824384, '1440477003969990656', '微信标签-微信删除', '5', 'zyc', 'fa fa-coffee', '', '8', '1', '2026-01-01 15:24:54', '2026-01-01 15:24:54', 'wechat_tag_cloud_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456307966348103680, '1441227630736052224', '微信二维码-列表', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 15:27:56', '2026-01-01 15:27:56', 'wechat_qrcode_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456308021759053824, '1441227630736052224', '微信二维码-分页列表', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 15:28:09', '2026-01-01 15:28:09', 'wechat_qrcode_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456308141514821632, '1441227630736052224', '微信二维码-新增页面', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 15:28:38', '2026-01-01 15:29:14', 'wechat_qrcode_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456308221806383104, '1441227630736052224', '微信二维码-自定义二维码页面', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 15:28:57', '2026-01-01 15:28:57', 'wechat_qrcode_custom_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456308858577227776, '1441227630736052224', '微信二维码-新增自定义二维码', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:31:29', '2026-01-01 15:31:29', 'wechat_qrcode_custom_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456311848822378496, '1441227630736052224', '微信二维码-明细', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:43:22', '2026-01-01 15:43:22', 'wechat_qrcode_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456311893592379392, '1441227630736052224', '微信二维码-更新', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:43:32', '2026-01-01 15:43:32', 'wechat_qrcode_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456311962639011840, '1441227630736052224', '微信二维码-新增', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:43:49', '2026-01-01 15:43:49', 'wechat_qrcode_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456312012018552832, '1441227630736052224', '微信二维码-删除', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:44:01', '2026-01-01 15:44:01', 'wechat_qrcode_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456312088799481856, '1441227630736052224', '微信二维码-生成二维码', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:44:19', '2026-01-01 15:44:19', 'wechat_qrcode_cloud_edit', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456312164930293760, '1441227630736052224', '微信二维码-更新二维码规则', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:44:37', '2026-01-01 15:44:37', 'wechat_qrcode_cloud_app_edit', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456312223386308608, '1441227630736052224', '微信二维码-发布二维码规则', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:44:51', '2026-01-01 15:44:51', 'wechat_qrcode_cloud_app_publish', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456312458443493376, '1441228994446888960', '微信菜单-列表', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:45:47', '2026-01-01 15:45:47', 'wechat_menu_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456312505075765248, '1441228994446888960', '微信菜单-分页列表', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:45:58', '2026-01-01 15:45:58', 'wechat_menu_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456312660155961344, '1441228994446888960', '微信菜单-新增页面', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:46:35', '2026-01-01 15:46:35', 'wechat_menu_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456312748278288384, '1441228994446888960', '微信菜单-菜单配置新增页面', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:46:56', '2026-01-01 15:48:29', 'wechat_menu_add_index2', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456312910107119616, '1441228994446888960', '微信菜单-菜单配置页面', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:47:35', '2026-01-01 15:47:35', 'wechat_menu_add_index3', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456313261799510016, '1441228994446888960', '微信菜单-明细', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:48:59', '2026-01-01 15:48:59', 'wechat_menu_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456314346303918080, '1441228994446888960', '微信菜单-更新', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:53:17', '2026-01-01 15:53:17', 'wechat_menu_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456314417707749376, '1441228994446888960', '微信菜单-新增', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:53:34', '2026-01-01 15:53:34', 'wechat_menu_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456314467968094208, '1441228994446888960', '微信菜单-删除', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:53:46', '2026-01-01 15:53:46', 'wechat_menu_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456314545348808704, '1441228994446888960', '微信菜单-新增菜单按钮', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:54:05', '2026-01-01 15:54:05', 'wechat_menu_add_node', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456314610477961216, '1441228994446888960', '微信菜单-更新菜单按钮', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:54:20', '2026-01-01 15:54:20', 'wechat_menu_update_node', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456314673119891456, '1441228994446888960', '微信菜单-删除菜单按钮', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:54:35', '2026-01-01 15:54:35', 'wechat_menu_del_node', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456314748592197632, '1441228994446888960', '微信菜单-上传微信', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:54:53', '2026-01-01 15:54:53', 'wechat_menu_upload', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456314909863186432, '1441750812706476032', '微信场景-列表', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:55:32', '2026-01-01 15:55:32', 'wechat_qrscene_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456314959532134400, '1441750812706476032', '微信场景-分页列表', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:55:43', '2026-01-01 15:55:43', 'wechat_qrscene_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456315068235911168, '1441750812706476032', '微信场景-新增页面', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:56:09', '2026-01-01 15:56:09', 'wechat_qrscene_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456315121344188416, '1441750812706476032', '微信场景-明细', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:56:22', '2026-01-01 15:56:22', 'wechat_qrscene_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456315166172909568, '1441750812706476032', '微信场景-更新', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:56:33', '2026-01-01 15:56:33', 'wechat_qrscene_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456315211030990848, '1441750812706476032', '微信场景-新增', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:56:43', '2026-01-01 15:56:43', 'wechat_qrscene_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456315258514706432, '1441750812706476032', '微信场景-删除', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 15:56:55', '2026-01-01 15:56:55', 'wechat_qrscene_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456329909055000576, '1450892516483141632', '自动回复-列表', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 16:55:08', '2026-01-01 16:55:08', 'wechat_rule_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456329909059194880, '1450892516483141632', '自动回复-分页列表', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 16:55:08', '2026-01-01 16:55:08', 'wechat_rule_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456329909059194881, '1450892516483141632', '自动回复-新增页面', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 16:55:08', '2026-01-01 16:55:08', 'wechat_rule_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456329909059194882, '1450892516483141632', '自动回复-明细', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 16:55:08', '2026-01-01 16:55:08', 'wechat_rule_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456329909063389184, '1450892516483141632', '自动回复-新增', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 16:55:08', '2026-01-01 16:55:08', 'wechat_rule_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456329909063389185, '1450892516483141632', '自动回复-更新', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 16:55:08', '2026-01-01 16:55:08', 'wechat_rule_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456329909063389186, '1450892516483141632', '自动回复-删除', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 16:55:08', '2026-01-01 16:55:08', 'wechat_rule_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456329984447614976, '1454271454639034368', '微信素材-列表', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 16:55:26', '2026-01-01 16:55:26', 'wechat_media_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456329984447614977, '1454271454639034368', '微信素材-分页列表', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 16:55:26', '2026-01-01 16:55:26', 'wechat_media_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456329984451809280, '1454271454639034368', '微信素材-新增页面', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 16:55:26', '2026-01-01 16:55:26', 'wechat_media_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456329984451809281, '1454271454639034368', '微信素材-明细', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 16:55:26', '2026-01-01 16:55:26', 'wechat_media_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456329984451809282, '1454271454639034368', '微信素材-新增', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 16:55:26', '2026-01-01 16:55:26', 'wechat_media_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456329984456003584, '1454271454639034368', '微信素材-更新', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 16:55:26', '2026-01-01 16:55:26', 'wechat_media_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456329984456003585, '1454271454639034368', '微信素材-删除', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-01 16:55:26', '2026-01-01 16:55:26', 'wechat_media_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456330939561938944, '893810193274507264', '菜单配置-快速生成', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 16:59:13', '2026-01-01 16:59:13', 'jstree_quick_add_nodes', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1456331792071004160, '1450892516483141632', '自动回复-启用禁用', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-01 17:02:37', '2026-01-01 17:02:37', 'wechat_rule_status', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1458971535824916480, '1439659600709160960', '微信草稿', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-08 23:52:01', '2026-01-08 23:52:01', 'wechat_draft_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1458972088177004544, '1458971535824916480', '微信草稿-列表', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-08 23:54:12', '2026-01-08 23:54:12', 'wechat_draft_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1458972088181198848, '1458971535824916480', '微信草稿-分页列表', '5', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-01-08 23:54:12', '2026-01-08 23:54:12', 'wechat_draft_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1458972088185393152, '1458971535824916480', '微信草稿-新增页面', '5', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-01-08 23:54:12', '2026-01-08 23:54:12', 'wechat_draft_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1458972088185393153, '1458971535824916480', '微信草稿-明细', '5', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-01-08 23:54:12', '2026-01-08 23:54:12', 'wechat_draft_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1458972088185393154, '1458971535824916480', '微信草稿-新增', '5', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-01-08 23:54:12', '2026-01-08 23:54:12', 'wechat_draft_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1458972088189587456, '1458971535824916480', '微信草稿-更新', '5', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-01-08 23:54:12', '2026-01-08 23:54:12', 'wechat_draft_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1458972088189587457, '1458971535824916480', '微信草稿-删除', '5', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-01-08 23:54:12', '2026-01-08 23:54:12', 'wechat_draft_delete', '5', '', '', 'zdh', '');

## 5.7.0迁移5.7.1
    update param_info set param_type='string' where param_type = 1 ;
    update param_info set param_type='json' where param_type = 2 ;

## 5.7.1迁移5.7.2
    alter table push_app_info modify column config mediumtext comment 'app配置,json结构';

## 5.7.2迁移5.7.3
    CREATE TABLE `push_config_info` (
        `id` bigint NOT NULL AUTO_INCREMENT,
        `config_key` varchar(128) DEFAULT '' COMMENT '配置标识',
        `config_name` varchar(128) DEFAULT '' COMMENT '配置名称',
        `config_type` varchar(128) DEFAULT '' COMMENT '配置类型',
        `config` text  COMMENT 'app配置,json结构',
        `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
        `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
        `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
        `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
        `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
    PRIMARY KEY (`id`),
    KEY `idx_config_key` (`product_code`,`config_key`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT 'push 通用配置';

    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1464405001924251648, '1251925635509522432', '推送设置', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-23 23:42:40', '2026-01-23 23:42:40', 'push_config_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1464405075152605184, '1464405001924251648', '推送设置-列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-23 23:42:57', '2026-01-23 23:42:57', 'push_config_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1464405075156799488, '1464405001924251648', '推送设置-分页列表', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-01-23 23:42:57', '2026-01-23 23:42:57', 'push_config_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1464405075156799489, '1464405001924251648', '推送设置-新增页面', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-01-23 23:42:57', '2026-01-23 23:42:57', 'push_config_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1464405075156799490, '1464405001924251648', '推送设置-明细', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-01-23 23:42:57', '2026-01-23 23:42:57', 'push_config_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1464405075160993792, '1464405001924251648', '推送设置-新增', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-01-23 23:42:57', '2026-01-23 23:42:57', 'push_config_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1464405075160993793, '1464405001924251648', '推送设置-更新', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-01-23 23:42:57', '2026-01-23 23:42:57', 'push_config_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1464405075160993794, '1464405001924251648', '推送设置-删除', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-01-23 23:42:57', '2026-01-23 23:42:57', 'push_config_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1464735889027502080, '1439659600709160960', '粉丝管理', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-01-24 21:37:29', '2026-01-24 21:37:29', 'wechat_follow_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1464736282096701440, '1464735889027502080', '粉丝管理-列表', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-01-24 21:39:03', '2026-01-24 21:39:03', 'wechat_follow_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1464736282100895744, '1464735889027502080', '粉丝管理-分页列表', '5', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-01-24 21:39:03', '2026-01-24 21:39:03', 'wechat_follow_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1464736282100895745, '1464735889027502080', '粉丝管理-新增页面', '5', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-01-24 21:39:03', '2026-01-24 21:39:03', 'wechat_follow_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1464736282105090048, '1464735889027502080', '粉丝管理-明细', '5', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-01-24 21:39:03', '2026-01-24 21:39:03', 'wechat_follow_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1464736282105090049, '1464735889027502080', '粉丝管理-新增', '5', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-01-24 21:39:03', '2026-01-24 21:39:03', 'wechat_follow_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1464736282105090050, '1464735889027502080', '粉丝管理-更新', '5', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-01-24 21:39:03', '2026-01-24 21:39:03', 'wechat_follow_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1464736282105090051, '1464735889027502080', '粉丝管理-删除', '5', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-01-24 21:39:03', '2026-01-24 21:39:03', 'wechat_follow_delete', '5', '', '', 'zdh', '');

    alter table push_task_log add column ext mediumtext comment '扩展信息' after channels;
    
    CREATE TABLE `wechat_user_tag_info` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `wechat_channel` varchar(100) NOT NULL DEFAULT '' COMMENT '服务号',
    `wechat_id` varchar(100) NOT NULL DEFAULT ''COMMENT '服务号ID',
    `openid` varchar(100) NOT NULL DEFAULT ''COMMENT '用户OpenID',
    `unionid` varchar(100) NOT NULL DEFAULT ''COMMENT '用户unionid',
    `tag_id` varchar(100) NOT NULL DEFAULT '' COMMENT '微信标签id',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
    PRIMARY KEY (`id`),
    KEY `idx_wechat_channel_key` (`wechat_channel`,`openid`,`tag_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT '微信用户标签明细';

    CREATE TABLE `wechat_info` (
        `id` bigint NOT NULL AUTO_INCREMENT,
        `wechat_channel` varchar(100) NOT NULL DEFAULT '' COMMENT '服务号',
        `wechat_id` varchar(100) NOT NULL DEFAULT ''COMMENT '服务号ID',
        `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
        `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
        `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
        `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
        `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
    PRIMARY KEY (`id`),
    KEY `idx_wechat_channel_key` (`product_code`,`wechat_channel`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT '微信信息表';

    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1494801046596227072, '1439659600709160960', '用户标签管理', '4', 'zyc', 'fa fa-coffee', '', '10', '1', '2026-04-17 20:45:42', '2026-04-17 20:45:42', 'wechat_user_tag_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1494801086148513792, '1494801046596227072', '用户标签管理-列表', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-04-17 20:45:51', '2026-04-17 20:45:51', 'wechat_user_tag_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1494801086152708096, '1494801046596227072', '用户标签管理-分页列表', '5', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-04-17 20:45:51', '2026-04-17 20:45:51', 'wechat_user_tag_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1494801086152708097, '1494801046596227072', '用户标签管理-新增页面', '5', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-04-17 20:45:51', '2026-04-17 20:45:51', 'wechat_user_tag_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1494801086152708098, '1494801046596227072', '用户标签管理-明细', '5', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-04-17 20:45:51', '2026-04-17 20:45:51', 'wechat_user_tag_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1494801086156902400, '1494801046596227072', '用户标签管理-新增', '5', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-04-17 20:45:51', '2026-04-17 20:45:51', 'wechat_user_tag_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1494801086156902401, '1494801046596227072', '用户标签管理-更新', '5', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-04-17 20:45:51', '2026-04-17 20:45:51', 'wechat_user_tag_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1494801086156902402, '1494801046596227072', '用户标签管理-删除', '5', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-04-17 20:45:51', '2026-04-17 20:45:51', 'wechat_user_tag_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1495051432326336512, '1439659600709160960', '服务号管理', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-04-18 13:20:38', '2026-04-18 13:20:38', 'wechat_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1495051477649985536, '1495051432326336512', '服务号管理-列表', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-04-18 13:20:49', '2026-04-18 13:20:49', 'wechat_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1495051477649985537, '1495051432326336512', '服务号管理-分页列表', '5', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-04-18 13:20:49', '2026-04-18 13:20:49', 'wechat_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1495051477649985538, '1495051432326336512', '服务号管理-新增页面', '5', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-04-18 13:20:49', '2026-04-18 13:20:49', 'wechat_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1495051477649985539, '1495051432326336512', '服务号管理-明细', '5', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-04-18 13:20:49', '2026-04-18 13:20:49', 'wechat_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1495051477649985540, '1495051432326336512', '服务号管理-新增', '5', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-04-18 13:20:49', '2026-04-18 13:20:49', 'wechat_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1495051477649985541, '1495051432326336512', '服务号管理-更新', '5', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-04-18 13:20:49', '2026-04-18 13:20:49', 'wechat_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1495051477654179840, '1495051432326336512', '服务号管理-删除', '5', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-04-18 13:20:49', '2026-04-18 13:20:49', 'wechat_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1496940338407804928, '1495051432326336512', '服务号管理-同步粉丝', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-04-23 18:26:28', '2026-04-23 18:26:28', 'wechat_refresh', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1497232632855924736, '1439659600709160960', '微信文章管理', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-04-24 13:47:57', '2026-04-24 13:47:57', 'wechat_send_news_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1497309172167872512, '1439659600709160960', '评论管理', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-04-24 18:52:05', '2026-04-24 18:52:05', 'wechat_comment_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1497680010725560320, '1497232632855924736', '微信文章管理-列表', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-04-25 19:25:40', '2026-04-25 19:25:40', 'wechat_send_news_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1497680010729754624, '1497232632855924736', '微信文章管理-分页列表', '5', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-04-25 19:25:40', '2026-04-25 19:25:40', 'wechat_send_news_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1497680010729754625, '1497232632855924736', '微信文章管理-新增页面', '5', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-04-25 19:25:40', '2026-04-25 19:25:40', 'wechat_send_news_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1497680010729754626, '1497232632855924736', '微信文章管理-明细', '5', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-04-25 19:25:40', '2026-04-25 19:25:40', 'wechat_send_news_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1497680010733948928, '1497232632855924736', '微信文章管理-新增', '5', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-04-25 19:25:40', '2026-04-25 19:25:40', 'wechat_send_news_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1497680010733948929, '1497232632855924736', '微信文章管理-更新', '5', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-04-25 19:25:40', '2026-04-25 19:25:40', 'wechat_send_news_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1497680010733948930, '1497232632855924736', '微信文章管理-删除', '5', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-04-25 19:25:40', '2026-04-25 19:25:40', 'wechat_send_news_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1497680273897164800, '1497232632855924736', '微信文章管理-同步评论', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-04-25 19:26:43', '2026-04-25 19:26:43', 'wechat_send_news_refresh_comment', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1497680464087879680, '1497309172167872512', '评论管理-分页列表', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-04-25 19:27:28', '2026-04-25 19:27:28', 'wechat_comment_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1497680572644855808, '1497309172167872512', '评论管理-评论回复', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-04-25 19:27:54', '2026-04-25 19:27:54', 'wechat_comment_reply_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1497680664122626048, '1497309172167872512', '评论管理-删除评论回复', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-04-25 19:28:16', '2026-04-25 19:28:16', 'wechat_comment_reply_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1497680723522359296, '1497309172167872512', '评论管理-删除评论', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-04-25 19:28:30', '2026-04-25 19:28:30', 'wechat_comment_delete', '5', '', '', 'zdh', '');

    CREATE TABLE wechat_send_news_info (
    `id` int NOT NULL AUTO_INCREMENT,
    `event` varchar(50) DEFAULT NULL COMMENT '事件,PUBLISHJOBFINISH:发布草稿, MASSSENDJOBFINISH:群发消息',
    `wechat_channel` varchar(50) DEFAULT '' COMMENT '微信服务号',
    `publish_id` varchar(50) DEFAULT '' COMMENT '发布任务id',
    `msg_id` varchar(50) DEFAULT '' COMMENT '群发消息id',
    `msg_data_id` varchar(100) DEFAULT '' COMMENT '内容id',
    `article_id` varchar(100) DEFAULT '' COMMENT '发布成功后的id',
    `status` varchar(8) DEFAULT '' COMMENT '状态,0:成功, 1:失败',
    `wechat_status` varchar(8) DEFAULT '' COMMENT '草稿/群发消息原始错误',
    `wechat_comment_sync_time` varchar(20) DEFAULT '' COMMENT '评论同步时间',
    `ext` text  COMMENT '消息回调数据',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_wechat_channel_key` (`wechat_channel`,`event`,`publish_id`,`msg_id`,`msg_data_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信草稿发布明细';

    CREATE TABLE wechat_comment_info (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `wechat_channel` varchar(100) NOT NULL DEFAULT '' COMMENT '服务号',
    `msg_data_id` varchar(128) NOT NULL DEFAULT '' COMMENT 'msg_data_id',
    `article_id` varchar(128) NOT NULL DEFAULT '' COMMENT '文章ID',
    `comment_id` varchar(128) NOT NULL DEFAULT '' COMMENT '微信评论ID',
    `parent_comment_id` varchar(128) NOT NULL DEFAULT '' COMMENT '父评论ID, 一级评论为空',
    `openid` varchar(100) NOT NULL DEFAULT '' COMMENT '评论用户openid',
    `content` text COMMENT '评论内容',
    `reply_content` text COMMENT '回复内容',
    `comment_time` varchar(32) NOT NULL DEFAULT '' COMMENT '评论时间, 秒级时间戳',
    `reply_time` varchar(32) NOT NULL DEFAULT '' COMMENT '回复时间, 秒级时间戳',
    `is_delete` varchar(8) DEFAULT '0' COMMENT '是否删除,0:未删除,1:删除',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_wechat_comment` (`wechat_channel`,`article_id`,`msg_data_id`,`comment_id`),
    KEY `idx_parent_comment_id` (`parent_comment_id`),
    KEY `idx_openid` (`openid`),
    KEY `idx_comment_time` (`comment_time`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信评论回复信息表';


## 5.7.3迁移5.7.4
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1509846325749878784, '1251925635509522432', '问卷管理', '3', 'zyc', 'fa fa-coffee', '', '9', '1', '2026-05-29 09:10:16', '2026-05-29 09:10:16', 'survey_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1509848454480793600, '1509846325749878784', '问卷管理-列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-05-29 09:18:43', '2026-05-29 09:18:43', 'survey_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1509848454484987904, '1509846325749878784', '问卷管理-分页列表', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-05-29 09:18:43', '2026-05-29 09:18:43', 'survey_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1509848454484987905, '1509846325749878784', '问卷管理-设计页面', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-05-29 09:18:43', '2026-05-29 09:22:36', 'survey_design_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1509848454484987906, '1509846325749878784', '问卷管理-明细', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-05-29 09:18:43', '2026-05-29 09:18:43', 'survey_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1509848454489182208, '1509846325749878784', '问卷管理-预览页面', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-05-29 09:18:43', '2026-05-29 09:23:06', 'survey_preview', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1509848454489182209, '1509846325749878784', '问卷管理-新增', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-05-29 09:18:43', '2026-05-29 09:23:53', 'survey_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1509848454489182210, '1509846325749878784', '问卷管理-删除', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-05-29 09:18:43', '2026-05-29 09:18:43', 'survey_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1509850007283437568, '1509846325749878784', '问卷管理-统计页面', '4', 'zyc', 'fa fa-coffee', '', '8', '1', '2026-05-29 09:24:53', '2026-05-29 09:24:53', 'survey_statistics_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1509850137424302080, '1509846325749878784', '问卷管理-统计查询', '4', 'zyc', 'fa fa-coffee', '', '8', '1', '2026-05-29 09:25:24', '2026-05-29 09:25:24', 'survey_statistics', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1509850213601251328, '1509846325749878784', '问卷管理-提交', '4', 'zyc', 'fa fa-coffee', '', '9', '1', '2026-05-29 09:25:43', '2026-05-29 09:25:43', 'survey_submit', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1511390651554467840, '1495051432326336512', '服务号管理-生成授权链接', '5', 'zyc', 'fa fa-coffee', '', '10', '1', '2026-06-02 15:26:52', '2026-06-02 15:26:52', 'wechat_gen_auth_url', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1511390807054094336, '1495051432326336512', '服务号管理-授权链接页面', '5', 'zyc', 'fa fa-coffee', '', '11', '1', '2026-06-02 15:27:29', '2026-06-02 15:27:29', 'wechat_auth_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1512755864832839680, '1464735889027502080', '粉丝管理-属性列表页面', '5', 'zyc', 'fa fa-coffee', '', '', '1', '2026-06-06 09:51:44', '2026-06-06 09:52:47', 'wechat_user_attribute_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1512755949427757056, '1512755864832839680', '粉丝管理-属性列表页面-列表', '6', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-06-06 09:52:04', '2026-06-06 09:53:34', 'wechat_user_attribute_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1512755949431951360, '1512755864832839680', '粉丝管理-属性列表页面-分页列表', '6', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-06-06 09:52:04', '2026-06-06 09:53:40', 'wechat_user_attribute_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1512755949431951361, '1512755864832839680', '粉丝管理-属性列表页面-新增页面', '6', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-06-06 09:52:04', '2026-06-06 09:53:46', 'wechat_user_attribute_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1512755949436145664, '1512755864832839680', '粉丝管理-属性列表页面-明细', '6', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-06-06 09:52:04', '2026-06-06 09:53:52', 'wechat_user_attribute_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1512755949436145665, '1512755864832839680', '粉丝管理-属性列表页面-新增', '6', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-06-06 09:52:04', '2026-06-06 09:53:58', 'wechat_user_attribute_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1512755949436145666, '1512755864832839680', '粉丝管理-属性列表页面-更新', '6', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-06-06 09:52:04', '2026-06-06 09:54:04', 'wechat_user_attribute_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1512755949440339968, '1512755864832839680', '粉丝管理-属性列表页面-删除', '6', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-06-06 09:52:04', '2026-06-06 09:54:10', 'wechat_user_attribute_delete', '5', '', '', 'zdh', '');


    CREATE TABLE IF NOT EXISTS `survey_info` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `survey_title` varchar(500) NOT NULL COMMENT '问卷标题',
    `survey_desc` text COMMENT '问卷描述',
    `survey_status` varchar(16) DEFAULT '0' COMMENT '问卷状态:0-草稿,1-已发布,2-已关闭',
    `owner` varchar(100) DEFAULT NULL COMMENT '拥有者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_delete` varchar(16) DEFAULT '0' COMMENT '是否删除:0-未删除,1-已删除',
    `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
    PRIMARY KEY (`id`),
    KEY `idx_owner` (`owner`),
    KEY `idx_product_code` (`product_code`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问卷信息表';

    CREATE TABLE IF NOT EXISTS `survey_question_info` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `survey_id` bigint NOT NULL COMMENT '问卷ID',
    `question_type` varchar(32) NOT NULL COMMENT '问题类型:single-单选,multi-多选,text-文本,textarea-多行文本,score-评分,date-日期',
    `question_title` varchar(1000) NOT NULL COMMENT '问题标题',
    `question_options` text COMMENT '选项内容(JSON格式)',
    `question_required` varchar(4) DEFAULT '0' COMMENT '是否必填:0-否,1-是',
    `sort_order` int DEFAULT 0 COMMENT '排序序号',
    `owner` varchar(100) DEFAULT NULL COMMENT '拥有者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_survey_id` (`survey_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问卷问题表';
    
    CREATE TABLE `survey_answer_info` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `survey_id` varchar(64) NOT NULL COMMENT '问卷ID',
    `question_id` varchar(64) NOT NULL COMMENT '问题ID',
    `question_type` varchar(32) NOT NULL COMMENT '问题类型',
    `answer_value` text COMMENT '答案内容',
    `answer_text` text COMMENT '答案文本（中文显示内容）' ,
    `answer_user` varchar(100) DEFAULT NULL COMMENT '答题人',
    `ip_address` varchar(64) DEFAULT NULL COMMENT 'IP地址',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    PRIMARY KEY (`id`),
    KEY `idx_survey_id` (`survey_id`),
    KEY `idx_question_id` (`question_id`),
    KEY `idx_answer_user` (`answer_user`),
    KEY `idx_create_time` (`create_time`)
    )ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问卷记录表';

    CREATE TABLE wechat_third_authorizer_info (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键自增',
    authorizer_appid VARCHAR(64) NOT NULL COMMENT '授权公众号APPID',
    authorizer_access_token VARCHAR(512) DEFAULT '' COMMENT '代公众号调用接口凭证',
    expires_in INT DEFAULT 7200 COMMENT '过期时间(秒)',
    authorizer_refresh_token VARCHAR(512) DEFAULT '' COMMENT '长期刷新令牌',
    func_info TEXT COMMENT '已授权权限列表JSON',
    auth_code VARCHAR(128) DEFAULT '' COMMENT '授权码',
    state VARCHAR(128) DEFAULT '' COMMENT '状态参数',
    wechat_channel VARCHAR(128) DEFAULT '' COMMENT '微信通道标识',
    status INT DEFAULT 1 COMMENT '状态 1有效 0无效',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_authorizer_appid (authorizer_appid)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信第三方授权方信息';

    CREATE TABLE `wechat_user_attribute` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `wechat_channel` varchar(100) NOT NULL DEFAULT '' COMMENT '服务号',
    `openid` varchar(100) NOT NULL DEFAULT '' COMMENT '用户OpenID',
    `attribute_type` varchar(128) NOT NULL DEFAULT '' COMMENT '属性类型:phone/email/name/id_card/company/position',
    `attribute_value` varchar(2048) NOT NULL DEFAULT '' COMMENT '属性值',
    `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '状态:1-有效,0-已解绑',
    `is_delete` tinyint(1) NOT NULL DEFAULT '0' COMMENT '删除标志:0-未删除,1-已删除',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_channel_openid_attr` (`wechat_channel`, `openid`, `attribute_type`),
    KEY `idx_wechat_channel` (`wechat_channel`),
    KEY `idx_openid` (`openid`),
    KEY `idx_attribute_type` (`attribute_type`),
    KEY `idx_attribute_value` (`attribute_value`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信用户属性绑定表';


## 5.7.4迁移5.7.5
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1517456414715416576, '1254096059366379520', '通道明细', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-06-19 09:10:02', '2026-06-19 09:10:02', 'push_channel_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1520472850132112212, '1520472850132112069', '信令管理', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-06-27 16:56:16', '2026-06-27 16:56:16', 'wechat_signal_enum_index', '2', '', '', 'wxcdjcfk', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1520472850132112213, '1520472850132112212', '信令管理-列表', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-06-27 16:56:16', '2026-06-27 16:56:16', 'wechat_signal_enum_list', '5', '', '', 'wxcdjcfk', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1520472850132112214, '1520472850132112212', '信令管理-分页列表', '5', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-06-27 16:56:16', '2026-06-27 16:56:16', 'wechat_signal_enum_list_by_page', '5', '', '', 'wxcdjcfk', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1520472850132112215, '1520472850132112212', '信令管理-新增页面', '5', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-06-27 16:56:16', '2026-06-27 16:56:16', 'wechat_signal_enum_add_index', '3', '', '', 'wxcdjcfk', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1520472850132112216, '1520472850132112212', '信令管理-明细', '5', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-06-27 16:56:16', '2026-06-27 16:56:16', 'wechat_signal_enum_detail', '5', '', '', 'wxcdjcfk', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1520472850132112217, '1520472850132112212', '信令管理-新增', '5', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-06-27 16:56:16', '2026-06-27 16:56:16', 'wechat_signal_enum_add', '5', '', '', 'wxcdjcfk', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1520472850136305664, '1520472850132112212', '信令管理-更新', '5', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-06-27 16:56:16', '2026-06-27 16:56:16', 'wechat_signal_enum_update', '5', '', '', 'wxcdjcfk', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1520472850136305665, '1520472850132112212', '信令管理-删除', '5', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-06-27 16:56:16', '2026-06-27 16:56:16', 'wechat_signal_enum_delete', '5', '', '', 'wxcdjcfk', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1528131082761801728, '839059609225269248', '我的审批-获取审批按钮配置', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-07-18 20:07:21', '2026-07-18 20:07:21', 'process_flow_action_buttons', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1528188772045295616, '1251925635509522432', '围栏管理', '3', 'zyc', 'fa fa-coffee', '', '9', '1', '2026-07-18 23:56:36', '2026-07-18 23:56:36', 'geofence_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1528188819080220672, '1528188772045295616', '围栏管理-列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-07-18 23:56:47', '2026-07-18 23:56:47', 'geofence_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1528188819080220673, '1528188772045295616', '围栏管理-分页列表', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-07-18 23:56:47', '2026-07-18 23:56:47', 'geofence_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1528188819080220674, '1528188772045295616', '围栏管理-新增页面', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-07-18 23:56:47', '2026-07-18 23:56:47', 'geofence_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1528188819084414976, '1528188772045295616', '围栏管理-明细', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-07-18 23:56:47', '2026-07-18 23:56:47', 'geofence_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1528188819084414977, '1528188772045295616', '围栏管理-新增', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-07-18 23:56:47', '2026-07-18 23:56:47', 'geofence_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1528188819084414978, '1528188772045295616', '围栏管理-更新', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-07-18 23:56:47', '2026-07-18 23:56:47', 'geofence_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1528188819084414979, '1528188772045295616', '围栏管理-删除', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-07-18 23:56:47', '2026-07-18 23:56:47', 'geofence_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1528200019792891904, '839059609225269248', '我的审批-分页查询', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-19 00:41:17', '2026-07-19 00:41:17', 'process_flow_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1528200104526221312, '902346927830470656', '我的流程-分页查询', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-19 00:41:38', '2026-07-19 00:41:38', 'process_flow_list2_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530583739250249728, '1251925635509522432', '签名管理', '3', 'zyc', 'fa fa-coffee', '', '10', '1', '2026-07-25 14:33:20', '2026-07-25 14:33:20', 'sms_signature_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530583783978307584, '1530583739250249728', '签名管理-列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-07-25 14:33:31', '2026-07-25 14:33:31', 'sms_signature_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530583783978307585, '1530583739250249728', '签名管理-分页列表', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-07-25 14:33:31', '2026-07-25 14:33:31', 'sms_signature_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530583783978307586, '1530583739250249728', '签名管理-新增页面', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-07-25 14:33:31', '2026-07-25 14:33:31', 'sms_signature_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530583783982501888, '1530583739250249728', '签名管理-明细', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-07-25 14:33:31', '2026-07-25 14:33:31', 'sms_signature_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530583783982501889, '1530583739250249728', '签名管理-新增', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-07-25 14:33:31', '2026-07-25 14:33:31', 'sms_signature_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530583783982501890, '1530583739250249728', '签名管理-更新', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-07-25 14:33:31', '2026-07-25 14:33:31', 'sms_signature_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530583783982501891, '1530583739250249728', '签名管理-删除', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-07-25 14:33:31', '2026-07-25 14:33:31', 'sms_signature_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530584052522815488, '1530583739250249728', '签名管理-报备', '4', 'zyc', 'fa fa-coffee', '', '8', '1', '2026-07-25 14:34:35', '2026-07-25 14:34:35', 'sms_signature_report', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530584150363344896, '1530583739250249728', '签名管理-状态更新', '4', 'zyc', 'fa fa-coffee', '', '9', '1', '2026-07-25 14:34:58', '2026-07-25 14:34:58', 'sms_signature_update_status', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530943111876841472, '891283647431184384', 'BPM审批流', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-26 14:21:21', '2026-07-26 14:29:06', 'bpm_definition_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530943167015161856, '1530943111876841472', 'BPM审批流-列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-07-26 14:21:35', '2026-07-26 14:21:35', 'bpm_definition_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530943167019356160, '1530943111876841472', 'BPM审批流-分页列表', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-07-26 14:21:35', '2026-07-26 14:21:35', 'bpm_definition_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530943167019356161, '1530943111876841472', 'BPM审批流-设计页面', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-07-26 14:21:35', '2026-07-26 14:22:52', 'bpm_designer_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530943167019356162, '1530943111876841472', 'BPM审批流-明细', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-07-26 14:21:35', '2026-07-26 14:21:35', 'bpm_definition_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530943167019356163, '1530943111876841472', 'BPM审批流-新增更新', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-07-26 14:21:35', '2026-07-26 14:23:09', 'bpm_definition_save', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530943167019356164, '1530943111876841472', 'BPM审批流-部署', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-07-26 14:21:35', '2026-07-26 14:23:35', 'bpm_definition_deploy', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530943167023550464, '1530943111876841472', 'BPM审批流-删除', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-07-26 14:21:35', '2026-07-26 14:21:35', 'bpm_definition_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530943822417104896, '1530943111876841472', 'BPM审批流-停用', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-26 14:24:11', '2026-07-26 14:24:11', 'bpm_definition_disable', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530943876913696768, '1530943111876841472', 'BPM审批流-启用', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-26 14:24:24', '2026-07-26 14:24:24', 'bpm_definition_enable', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530943991594356736, '1530943111876841472', 'BPM审批流-流程节点列表', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-26 14:24:51', '2026-07-26 14:24:51', 'bpm_node_config_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530944074045984768, '1530943111876841472', 'BPM审批流-流程节点明细', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-26 14:25:11', '2026-07-26 14:25:11', 'bpm_node_config_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530944139682648064, '1530943111876841472', 'BPM审批流-流程节点保存', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-26 14:25:26', '2026-07-26 14:25:26', 'bpm_node_config_save', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530944197316579328, '1530943111876841472', 'BPM审批流-流程节点批量保存', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-26 14:25:40', '2026-07-26 14:25:40', 'bpm_node_config_batch_save', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530944328447299584, '1530943111876841472', 'BPM审批流-测试页面', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-26 14:26:11', '2026-07-26 14:26:11', 'bpm_process_test_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530944490645229568, '1530943111876841472', 'BPM审批流-测试创建审批流', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-26 14:26:50', '2026-07-26 14:26:50', 'bpm_process_test_create', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530944575198203904, '1530943111876841472', 'BPM审批流-流程进度页面', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-26 14:27:10', '2026-07-26 14:27:10', 'bpm_process_progress_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1530944646606229504, '1530943111876841472', 'BPM审批流-流程进度详情', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-26 14:27:27', '2026-07-26 14:27:27', 'bpm_process_progress_data', '5', '', '', 'zdh', '');


    CREATE TABLE `wechat_signal_enum` (
    `id` bigint(20) NOT NULL auto_increment COMMENT '主键ID',
    `product_code` varchar(64) DEFAULT NULL COMMENT '产品Code',
    `wechat_channel` varchar(64) DEFAULT NULL COMMENT '服务号',
    `signal_code` varchar(128) NOT NULL COMMENT '信令Code',
    `signal_name` varchar(256) NOT NULL COMMENT '信令名称',
    `signal_desc` text DEFAULT NULL COMMENT '信令说明',
    `owner` varchar(64) DEFAULT NULL COMMENT '负责人/Owner',
    `is_delete` char(1) DEFAULT '0' COMMENT '删除标志:0-未删除,1-已删除',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_signal_code_channel` (`signal_code`, `wechat_channel`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='信令枚举管理表';
    
    INSERT INTO wechat_signal_enum
    (id, product_code, wechat_channel, signal_code, signal_name, signal_desc, owner, is_delete, create_time, update_time)
    VALUES(1, 'zdh', 'wechat_account_channel', 'carid', '车牌号', '具体说明使用方式 BND 车牌号 xxxx', 'zyc', '0', '2026-06-19 14:40:08', '2026-06-19 14:46:36');
    INSERT INTO wechat_signal_enum
    (id, product_code, wechat_channel, signal_code, signal_name, signal_desc, owner, is_delete, create_time, update_time)
    VALUES(2, 'zdh', 'wechat_account_channel', 'phone', '手机号', '手机号信息支持BND, UND, GET操作', 'zyc', '0', '2026-06-19 19:11:03', '2026-06-19 19:11:53');
    INSERT INTO wechat_signal_enum
    (id, product_code, wechat_channel, signal_code, signal_name, signal_desc, owner, is_delete, create_time, update_time)
    VALUES(3, 'zdh', 'wechat_account_channel', 'email', '邮箱', '邮箱信息支持BND, UND, GET操作', 'zyc', '0', '2026-06-19 19:11:45', '2026-06-19 23:47:57');
    INSERT INTO wechat_signal_enum
    (id, product_code, wechat_channel, signal_code, signal_name, signal_desc, owner, is_delete, create_time, update_time)
    VALUES(4, 'zdh', 'wechat_account_channel', 'name', '姓名', '姓名信息支持BND, UND, GET操作', 'zyc', '0', '2026-06-19 19:12:36', '2026-06-19 19:12:36');
    INSERT INTO wechat_signal_enum
    (id, product_code, wechat_channel, signal_code, signal_name, signal_desc, owner, is_delete, create_time, update_time)
    VALUES(5, 'zdh', 'wechat_account_channel', 'id_card', '身份证', '身份证信息支持BND, UND, GET操作', 'zyc', '0', '2026-06-19 19:12:54', '2026-06-19 19:12:54');
    INSERT INTO wechat_signal_enum
    (id, product_code, wechat_channel, signal_code, signal_name, signal_desc, owner, is_delete, create_time, update_time)
    VALUES(6, 'zdh', 'wechat_account_channel', 'company', '公司', '公司信息支持BND, UND, GET操作', 'zyc', '0', '2026-06-19 19:13:12', '2026-06-19 19:13:12');

    CREATE TABLE `wechat_op_task` (
    `id` bigint(20) NOT NULL auto_increment COMMENT '主键ID',
    `task_name` varchar(128) NOT NULL COMMENT '任务名称',
    `product_code` varchar(64) DEFAULT NULL COMMENT '产品Code（权限控制）',
    `wechat_channel` varchar(64) DEFAULT NULL COMMENT '服务号（权限控制）',
    `user_attributes` text DEFAULT NULL COMMENT '用户属性ID列表，逗号分隔（多选）',
    `user_tags` text DEFAULT NULL COMMENT '用户标签ID列表，逗号分隔（多选）',
    `template_id` varchar(128) DEFAULT NULL COMMENT '推送模板ID',
    `template_params` TEXT NULL COMMENT '模版自定义参数',
    `cron_expression` varchar(100) NOT NULL COMMENT 'Cron表达式',
    `next_exec_time` datetime DEFAULT NULL COMMENT '下次执行时间（根据cron自动计算）',
    `status` char(1) DEFAULT '0' COMMENT '状态:0-待执行,1-执行中,2-已暂停,3-已完成',
    `owner` varchar(64) DEFAULT NULL COMMENT '负责人/Owner',
    `task_desc` text DEFAULT NULL COMMENT '任务说明',
    `is_delete` char(1) DEFAULT '0' COMMENT '删除标志:0-未删除,1-已删除',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_status_nextexec` (`status`, `next_exec_time`) COMMENT '扫描索引'
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运营任务管理表';

    CREATE TABLE `wechat_op_task_exec_log` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `task_id` bigint(20) NOT NULL COMMENT '运营任务ID',
    `task_name` varchar(128) DEFAULT NULL COMMENT '任务名称（冗余）',
    `product_code` varchar(64) DEFAULT NULL COMMENT '产品Code（权限控制）',
    `wechat_channel` varchar(64) DEFAULT NULL COMMENT '服务号（权限控制）',
    `user_attributes` text COMMENT '用户属性ID列表，逗号分隔（多选）',
    `user_tags` text COMMENT '用户标签ID列表，逗号分隔（多选）',
    `template_id` varchar(128) DEFAULT NULL COMMENT '推送模板ID',
    `template_params` TEXT NULL COMMENT '模版自定义参数',
    `plan_exec_time` datetime DEFAULT NULL COMMENT '计划执行时间（来自任务的next_exec_time）',
    `exec_time` datetime DEFAULT NULL COMMENT '实际扫描/触发时间',
    `status` char(1) DEFAULT '0' COMMENT '执行状态:0-待执行,1-执行中,2-执行成功,3-执行失败',
    `error_msg` text COMMENT '错误信息',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_task_id` (`task_id`) COMMENT '任务ID索引',
    KEY `idx_status_planexectime` (`status`, `plan_exec_time`) COMMENT '状态和计划执行时间索引'
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信运营任务执行记录表';

    ALTER TABLE permission_user_info MODIFY COLUMN user_group varchar(64) default '' COMMENT '用户所在组';
    CREATE TABLE push_template_draft_info (
    id bigint NOT NULL AUTO_INCREMENT,
    source_id varchar(64) DEFAULT NULL COMMENT '关联正式表记录id',
    template_name varchar(200) DEFAULT NULL COMMENT '模板名称',
    template_id varchar(200) DEFAULT NULL COMMENT '模板ID',
    push_msg_type varchar(64) DEFAULT NULL COMMENT '消息类型',
    push_server varchar(200) DEFAULT NULL COMMENT '推送服务',
    status varchar(32) DEFAULT '0' COMMENT '草稿状态,0:编辑,2:审批中,3:审批失败',
    owner varchar(64) DEFAULT NULL COMMENT '拥有者',
    create_time timestamp NULL DEFAULT NULL,
    update_time timestamp NULL DEFAULT NULL,
    update_context varchar(500) DEFAULT NULL COMMENT '更新说明',
    is_delete varchar(8) DEFAULT '0' COMMENT '是否删除',
    product_code varchar(64) DEFAULT NULL,
    dim_group varchar(64) DEFAULT NULL,
    config text DEFAULT NULL COMMENT '推送配置,json结构',
    flow_id varchar(64) DEFAULT NULL COMMENT '审批流id',
    PRIMARY KEY (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推送模板草稿表';

    INSERT INTO approval_config_info
    (code, code_name, `type`, create_time, employee_id, product_code)
    VALUES('template_code', '模版审批', 1, '2026-07-18 16:28:03', 'zyc', 'zdh');

    INSERT INTO approval_event_info
    (code, event_code, event_context, create_time, update_time, skip_account, call_back, product_code)
    VALUES('template_code', 'push_template_approve', '消息模板审批', '2026-07-12 15:04:11', '2026-07-12 15:04:11', '', '', 'zdh');

    alter table process_flow_info add column approval_auditor_id varchar(128) DEFAULT '' COMMENT '关联approval_auditor_info主键ID';
    
    ALTER TABLE approval_auditor_info
    ADD COLUMN action_buttons varchar(200) DEFAULT 'approve,reject' COMMENT '操作按钮配置,逗号分隔(approve,reject,custom)',
    ADD COLUMN custom_event_code varchar(200) DEFAULT NULL COMMENT '自定义事件标识';

    CREATE TABLE sms_signature_info (
    id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    signature_name varchar(200) DEFAULT '' COMMENT '签名名称',
    signature_code varchar(50) DEFAULT '' COMMENT '签名编码',
    signature_source varchar(8) DEFAULT '' COMMENT '签名来源,0:企事业单位,1:备案网站,2:APP,3:公众号,4:电商,5:商标',
    signature_purpose varchar(8) DEFAULT '' COMMENT '签名用途,0:自用,1:他用',
    channel_codes varchar(500) DEFAULT '' COMMENT '关联通道编码,多个逗号分隔',
    report_status varchar(8) DEFAULT '0' COMMENT '报备状态,0:待报备,1:报备中,2:通过,3:失败',
    report_channel_server varchar(200) DEFAULT '' COMMENT '报备通道商',
    company varchar(128) DEFAULT '' COMMENT '公司名称',
    legal_person varchar(16) DEFAULT '' COMMENT '法人姓名',
    credit_code varchar(128) DEFAULT '' COMMENT '信用代码',
    credit_username varchar(16) DEFAULT '' COMMENT '经办人姓名',
    id_card varchar(20) DEFAULT '' COMMENT '经办人身份证号码',
    phone varchar(11) DEFAULT '' COMMENT '经办人手机号',
    report_msg varchar(500) DEFAULT '' COMMENT '报备返回信息',
    report_time timestamp DEFAULT NULL COMMENT '报备时间',
    status varchar(8) DEFAULT '0' COMMENT '状态,0:编辑,1:启用,2:禁用',
    owner varchar(64) DEFAULT NULL COMMENT '拥有者',
    is_delete varchar(8) DEFAULT '0' COMMENT '是否删除',
    create_time timestamp DEFAULT NULL,
    update_time timestamp DEFAULT NULL,
    product_code varchar(64) DEFAULT '',
    dim_group varchar(64) DEFAULT '',
    materials_config text DEFAULT NULL COMMENT '报备材料配置JSON',
    remark varchar(500) DEFAULT '' COMMENT '备注',
    PRIMARY KEY (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='短信签名信息表';
    
    CREATE TABLE IF NOT EXISTS `file_storage_info` (
    id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `file_token` varchar(64) NOT NULL COMMENT '文件令牌,用于生成访问URL的唯一标识',
    `original_name` varchar(500) DEFAULT '' COMMENT '原始文件名',
    `file_name` varchar(200) DEFAULT '' COMMENT '存储文件名',
    `file_path` varchar(1000) DEFAULT '' COMMENT '文件存储路径(本地路径或对象存储key)',
    `storage_type` varchar(20) NOT NULL DEFAULT 'local' COMMENT '存储类型(local:本地, minio:MinIO, s3:S3, oss:阿里OSS)',
    `file_size` bigint DEFAULT '0' COMMENT '文件大小(字节)',
    `content_type` varchar(200) DEFAULT '' COMMENT '文件MIME类型',
    `directory` varchar(100) DEFAULT '' COMMENT '业务目录(如 sms_signature, bpm, common等)',
    `url` varchar(500) DEFAULT '' COMMENT '文件访问URL(通过token访问: /file/s/{token})',
    `biz_id` varchar(64) DEFAULT '' COMMENT '关联业务ID(可选)',
    `biz_type` varchar(100) DEFAULT '' COMMENT '关联业务类型(可选)',
    `is_delete` varchar(10) NOT NULL DEFAULT '0' COMMENT '是否删除(0:否, 1:是)',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar(500) DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_file_token` (`file_token`),
    KEY `idx_directory` (`directory`),
    KEY `idx_biz` (`biz_type`, `biz_id`),
    KEY `idx_storage_type` (`storage_type`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件存储信息表';
    
    
    CREATE TABLE IF NOT EXISTS `bpm_definition_info` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `name` varchar(200) NOT NULL COMMENT '流程名称',
    `code` varchar(200) DEFAULT '' COMMENT '流程编码',
    `category` varchar(100) DEFAULT '' COMMENT '流程分类',
    `description` varchar(200) DEFAULT '' COMMENT '流程分类',
    `xml_content` longtext COMMENT 'BPMN XML内容',
    `svg_content` longtext COMMENT 'SVG图形内容',
    `version` int DEFAULT 1 COMMENT '版本号',
    `deploy_status` varchar(10) DEFAULT '0' COMMENT '部署状态(0:未部署, 1:已部署)',
    `event_code` varchar(200) DEFAULT '' COMMENT '审批事件编码(兼容现有审批流)',
    `callback_url` varchar(500) DEFAULT '' COMMENT '回调接口(兼容现有审批流)',
    `skip_account` varchar(200) DEFAULT '' COMMENT '跳过审批的账号(兼容现有审批流)',
    `params_config` text DEFAULT '' COMMENT '流程参数配置(JSON格式)',
    `user_group_codes` text COMMENT '审批流对应用户组,多个逗号分隔',
    `owner` varchar(100) DEFAULT '' COMMENT '拥有者',
    `is_delete` varchar(10) NOT NULL DEFAULT '0' COMMENT '是否删除(0:否, 1:是)',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `product_code` varchar(100) DEFAULT '' COMMENT '产品code',
    `remark` varchar(500) DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_code` (`code`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='BPMN流程定义表';
    
    CREATE TABLE IF NOT EXISTS `bpm_node_config_info` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `definition_id` varchar(64) DEFAULT '' COMMENT '流程定义ID',
    `node_id` varchar(200) DEFAULT '' COMMENT 'BPMN节点ID',
    `node_name` varchar(200) DEFAULT '' COMMENT '节点名称',
    `node_type` varchar(50) DEFAULT '' COMMENT '节点类型(UserTask/ServiceTask/ExclusiveGateway等)',
    `auditor_id` varchar(200) DEFAULT '' COMMENT '审批人ID',
    `audit_type` varchar(50) DEFAULT '' COMMENT '审批类型',
    `action_buttons` varchar(500) DEFAULT '' COMMENT '操作按钮配置(json)',
    `custom_event_code` varchar(200) DEFAULT '' COMMENT '自定义事件标识',
    `event_code` varchar(200) DEFAULT '' COMMENT '事件编码',
    `callback_url` varchar(500) DEFAULT '' COMMENT '回调URL',
    `skip_account` varchar(200) DEFAULT '' COMMENT '跳转账号',
    `timeout_minutes` int DEFAULT 0 COMMENT '超时时间(分钟)',
    `condition_expr` varchar(500) DEFAULT '' COMMENT '条件表达式(排他网关出边)',
    `ext_config` text COMMENT '扩展配置(json)',
    `is_delete` varchar(10) NOT NULL DEFAULT '0' COMMENT '是否删除(0:否, 1:是)',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_definition_id` (`definition_id`),
    KEY `idx_node_id` (`node_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='BPMN节点配置表';

    ALTER TABLE `process_flow_info` ADD COLUMN `definition_id` varchar(64) DEFAULT '' COMMENT 'BPMN流程定义ID(关联bpm_definition_info.id)';
    ALTER TABLE process_flow_info ADD COLUMN comment varchar(500) DEFAULT '' COMMENT '审批意见' AFTER definition_id;

    CREATE TABLE `geofence_task` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `task_name` varchar(128) NOT NULL COMMENT '围栏任务名称',
    `product_code` varchar(64) DEFAULT NULL COMMENT '产品Code（权限控制）',
    `fence_type` varchar(20) NOT NULL COMMENT '围栏类型:adcode-行政区划,polygon-多边形,circle-圆形',
    `fence_data` text COMMENT '围栏数据(JSON)',
    `center_point` varchar(64) DEFAULT NULL COMMENT '中心点坐标(lng,lat)',
    `radius` double DEFAULT NULL COMMENT '圆形围栏半径(米)',
    `status` char(1) DEFAULT '0' COMMENT '状态:0-启用,1-停用',
    `owner` varchar(64) DEFAULT NULL COMMENT '负责人/Owner',
    `task_desc` text COMMENT '任务说明',
    `template_id` text COMMENT '消息模板ID',
    `template_params` text COMMENT '消息模板参数',
    `is_delete` char(1) DEFAULT '0' COMMENT '删除标志:0-未删除,1-已删除',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_product_status` (`product_code`,`status`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地图围栏任务管理表'

    CREATE TABLE IF NOT EXISTS `push_param_info` (
    `id` varchar(64) NOT NULL,
    `param_code` varchar(200) NOT NULL COMMENT '参数编码(唯一标识)',
    `param_name` varchar(200) DEFAULT NULL COMMENT '参数名称',
    `param_value` text COMMENT '参数值',
    `param_type` varchar(20) DEFAULT 'string' COMMENT '参数类型(string/number/boolean/json)',
    `description` varchar(500) DEFAULT NULL COMMENT '描述',
    `owner` varchar(100) DEFAULT NULL COMMENT '拥有者',
    `product_code` varchar(100) DEFAULT NULL COMMENT '产品code',
    `is_delete` varchar(10) NOT NULL DEFAULT '0' COMMENT '是否删除(0:否,1:是)',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_param_code` (`product_code`,`param_code`,`is_delete`),
    KEY `idx_product_code` (`product_code`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模版参数配置表';
    
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1532872761263788032, '1251927048050446336', '模板管理-草稿页面', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-31 22:09:06', '2026-07-31 22:09:06', 'push_template_draft_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1532872971947872256, '1251927048050446336', '模板管理-草稿明细', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-31 22:09:56', '2026-07-31 22:09:56', 'push_template_draft_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1532873107000266752, '1251927048050446336', '模板管理-草稿保存', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-31 22:10:28', '2026-07-31 22:10:28', 'push_template_draft_save', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1532873214739353600, '1251927048050446336', '模板管理-草稿提交', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-31 22:10:54', '2026-07-31 22:10:54', 'push_template_submit_approve', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1532873728315101184, '1251927048050446336', '模板管理-草稿详情-草稿id查询', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-31 22:12:56', '2026-07-31 22:12:56', 'push_template_detail_by_draft', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1532876785509732352, '1251925635509522432', '模板参数', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2026-07-31 22:25:05', '2026-07-31 22:25:05', 'push_param_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1532876846935314432, '1532876785509732352', '模板参数-列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-07-31 22:25:20', '2026-07-31 22:25:20', 'push_param_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1532876846935314433, '1532876785509732352', '模板参数-分页列表', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-07-31 22:25:20', '2026-07-31 22:25:20', 'push_param_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1532876846935314434, '1532876785509732352', '模板参数-新增页面', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-07-31 22:25:20', '2026-07-31 22:25:20', 'push_param_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1532876846939508736, '1532876785509732352', '模板参数-明细', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-07-31 22:25:20', '2026-07-31 22:25:20', 'push_param_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1532876846939508737, '1532876785509732352', '模板参数-新增', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-07-31 22:25:20', '2026-07-31 22:25:20', 'push_param_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1532876846939508738, '1532876785509732352', '模板参数-更新', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-07-31 22:25:20', '2026-07-31 22:25:20', 'push_param_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1532876846939508739, '1532876785509732352', '模板参数-删除', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-07-31 22:25:20', '2026-07-31 22:25:20', 'push_param_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1534317439536336896, '1439659600709160960', '微信推送', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-08-04 21:49:44', '2026-08-04 21:49:44', 'wechat_op_task_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1534317478014881792, '1534317439536336896', '微信推送-列表', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-08-04 21:49:53', '2026-08-04 21:49:53', 'wechat_op_task_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1534317478019076096, '1534317439536336896', '微信推送-分页列表', '5', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-08-04 21:49:53', '2026-08-04 21:49:53', 'wechat_op_task_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1534317478019076097, '1534317439536336896', '微信推送-新增页面', '5', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-08-04 21:49:53', '2026-08-04 21:49:53', 'wechat_op_task_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1534317478019076098, '1534317439536336896', '微信推送-明细', '5', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-08-04 21:49:53', '2026-08-04 21:49:53', 'wechat_op_task_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1534317478023270400, '1534317439536336896', '微信推送-新增', '5', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-08-04 21:49:53', '2026-08-04 21:49:53', 'wechat_op_task_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1534317478023270401, '1534317439536336896', '微信推送-更新', '5', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-08-04 21:49:53', '2026-08-04 21:49:53', 'wechat_op_task_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1534317478023270402, '1534317439536336896', '微信推送-删除', '5', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-08-04 21:49:53', '2026-08-04 21:49:53', 'wechat_op_task_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1535933325267439616, '1251925635509522432', '场景推送', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2026-08-09 08:50:41', '2026-08-09 08:50:41', 'push_scene_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1535933395786272768, '1535933325267439616', '场景推送-列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-08-09 08:50:58', '2026-08-09 08:50:58', 'push_scene_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1535933395790467072, '1535933325267439616', '场景推送-分页列表', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-08-09 08:50:58', '2026-08-09 08:50:58', 'push_scene_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1535933395790467073, '1535933325267439616', '场景推送-新增页面', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-08-09 08:50:58', '2026-08-09 08:50:58', 'push_scene_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1535933395790467074, '1535933325267439616', '场景推送-明细', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-08-09 08:50:58', '2026-08-09 08:50:58', 'push_scene_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1535933395794661376, '1535933325267439616', '场景推送-新增', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-08-09 08:50:58', '2026-08-09 08:50:58', 'push_scene_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1535933395794661377, '1535933325267439616', '场景推送-更新', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-08-09 08:50:58', '2026-08-09 08:50:58', 'push_scene_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1535933395794661378, '1535933325267439616', '场景推送-删除', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-08-09 08:50:58', '2026-08-09 08:50:58', 'push_scene_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1537966129484402688, '987426332449181696', '权限申请-分页查询', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-08-14 23:28:19', '2026-08-14 23:28:19', 'permission_apply_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1546181173334511616, '1535933325267439616', '场景推送记录列表页面', '4', 'zyc', 'fa fa-coffee', '', '8', '1', '2026-09-06 15:31:58', '2026-09-06 15:34:21', 'push_scene_exec_log_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1546181206238826496, '1546181173334511616', '场景推送记录列表页面-列表', '5', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-09-06 15:32:06', '2026-09-06 15:32:06', 'push_scene_exec_log_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1546181206238826497, '1546181173334511616', '场景推送记录列表页面-分页列表', '5', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-09-06 15:32:06', '2026-09-06 15:32:06', 'push_scene_exec_log_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1546181206238826498, '1546181173334511616', '场景推送记录列表页面-新增页面', '5', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-09-06 15:32:06', '2026-09-06 15:32:06', 'push_scene_exec_log_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1546181206243020800, '1546181173334511616', '场景推送记录列表页面-明细', '5', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-09-06 15:32:06', '2026-09-06 15:32:06', 'push_scene_exec_log_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1546181206243020801, '1546181173334511616', '场景推送记录列表页面-新增', '5', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-09-06 15:32:06', '2026-09-06 15:32:06', 'push_scene_exec_log_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1546181206243020802, '1546181173334511616', '场景推送记录列表页面-更新', '5', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-09-06 15:32:06', '2026-09-06 15:32:06', 'push_scene_exec_log_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1546181206243020803, '1546181173334511616', '场景推送记录列表页面-删除', '5', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-09-06 15:32:06', '2026-09-06 15:32:06', 'push_scene_exec_log_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1550899852357931008, '916107476942721024', '分页查询', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-09-19 16:02:19', '2026-09-19 16:02:19', 'etl_task_datax_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1550900327765512192, '839152432125579264', '发布原ETL-分页查询列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-09-19 16:04:12', '2026-09-19 16:04:12', 'etl_task_apply_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1550900508598734848, '802931116691427328', 'SSH任务-分页查询', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-09-19 16:04:56', '2026-09-19 16:04:56', 'etl_task_ssh_list_by_page', '5', '', '', 'zdh', '');
    INSERT into resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1550900670528229376, '802919157430489088', 'SparkSql任务-分页查询列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-09-19 16:05:34', '2026-09-19 16:05:34', 'sql_task_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1550900830381543424, '802919044364636160', '多源ETL-分页查询列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-09-19 16:06:12', '2026-09-19 16:06:12', 'etl_task_more_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1550900956353269760, '802918760057933824', 'ETL任务-分页查询列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-09-19 16:06:42', '2026-09-19 16:06:42', 'etl_task_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1550901178974343168, '858320387178500096', 'FlinkSql任务-分页查询列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-09-19 16:07:35', '2026-09-19 16:07:35', 'etl_task_flink_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1550901331714117632, '913940784099627008', 'jdbc任务-分页查询列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-09-19 16:08:12', '2026-09-19 16:08:12', 'etl_task_jdbc_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1550901593275109376, '943266657919307776', '非结构化采集-分页列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-09-19 16:09:14', '2026-09-19 16:09:14', 'etl_task_unstructure_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1550901752688021504, '967380640318099456', '日志采集-分页查询列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-09-19 16:09:52', '2026-09-19 16:09:52', 'etl_task_log_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1553382653346975744, '1251925635509522432', '预算管理', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2026-09-26 12:28:05', '2026-09-26 12:28:05', 'push_budget_index', '2', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1553382756505882624, '1553382653346975744', '预算管理-列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-09-26 12:28:30', '2026-09-26 12:28:30', 'push_budget_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1553382756505882625, '1553382653346975744', '预算管理-分页列表', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-09-26 12:28:30', '2026-09-26 12:28:30', 'push_budget_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1553382756505882626, '1553382653346975744', '预算管理-新增页面', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-09-26 12:28:30', '2026-09-26 12:28:30', 'push_budget_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1553382756510076928, '1553382653346975744', '预算管理-明细', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-09-26 12:28:30', '2026-09-26 12:28:30', 'push_budget_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1553382756510076929, '1553382653346975744', '预算管理-新增', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-09-26 12:28:30', '2026-09-26 12:28:30', 'push_budget_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1553382756510076930, '1553382653346975744', '预算管理-更新', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-09-26 12:28:30', '2026-09-26 12:28:30', 'push_budget_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, text, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1553382756510076931, '1553382653346975744', '预算管理-删除', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-09-26 12:28:30', '2026-09-26 12:28:30', 'push_budget_delete', '5', '', '', 'zdh', '');


    alter table push_template_draft_info add column template_config text COMMENT '通道模版配置';
    alter table push_template_info add column template_config text COMMENT '通道模版配置';
    ALTER TABLE push_template_draft_info ADD COLUMN token varchar(128) not null default '' COMMENT '唯一token，通过此token可不经过验证调用此模版';
    ALTER TABLE push_template_info ADD COLUMN token varchar(128) not null default '' COMMENT '唯一token，通过此token可不经过验证调用此模版';
    ALTER TABLE wechat_info ADD COLUMN prompt text COMMENT 'AI提示词' AFTER wechat_id;
    ALTER TABLE wechat_qrcode_info ADD COLUMN expire_time datetime DEFAULT '2099-12-31 00:00:00' COMMENT '过期时间' AFTER expire_seconds;
    ALTER TABLE push_task_log MODIFY COLUMN acc varchar(256)  NOT null default '' COMMENT '推送账号';
    update push_task_log set channel_acc = '' where channel_acc  is null; 
    ALTER TABLE push_task_log MODIFY COLUMN channel_acc varchar(256) NOT null default '' COMMENT '通道可识别的用户账号';
    ALTER TABLE bpm_definition_info ADD COLUMN mobile_form_config MEDIUMTEXT COMMENT '移动端表单配置json';
    ALTER TABLE process_flow_info ADD COLUMN param text COMMENT '发起参数json';
    ALTER TABLE wechat_media_info ADD COLUMN media_source_type varchar(50) DEFAULT '' COMMENT '素材来源分类,wechat:微信服务号,qywechat:企业微信应用号';

    CREATE TABLE knowledge_base_info (
    id bigint NOT NULL AUTO_INCREMENT,
    kb_name varchar(100) DEFAULT '' COMMENT '知识库名称',
    description varchar(500) DEFAULT '' COMMENT '知识库名称',
    owner varchar(64) DEFAULT '' COMMENT '拥有者',
    is_delete varchar(8) DEFAULT '0' COMMENT '是否删除',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_kb_name` (`kb_name`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库信息';
    
    CREATE TABLE knowledge_file_info (
    id bigint NOT NULL AUTO_INCREMENT,
    kb_id varchar(50) DEFAULT '' comment '知识库id',
    file_name varchar(200) DEFAULT '' comment '文件名称',
    file_token varchar(100) DEFAULT '' comment '文件token',
    file_size bigint DEFAULT '0' comment '文件大小',
    content_type varchar(100) DEFAULT '' comment '文件类型',
    sync_status varchar(8) DEFAULT '0' comment '同步状态 0:未同步,1:同步成功,2:同步失败',
    sync_msg varchar(500) DEFAULT '' comment '同步信息',
    owner varchar(100)  DEFAULT '' COMMENT '拥有者',
    is_delete varchar(8) DEFAULT '0' COMMENT '是否删除',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_kb_name` (`kb_id`,`file_token`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库文件信息';
    
    
    CREATE TABLE `cloud_conversation_info` (
    id bigint NOT NULL AUTO_INCREMENT,
    `title` varchar(256) DEFAULT NULL COMMENT '对话标题',
    `owner` varchar(128) DEFAULT NULL COMMENT '归属用户',
    `is_delete` varchar(1) DEFAULT '0' COMMENT '是否删除(0:否,1:是)',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_owner` (`owner`,`is_delete`,`update_time`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='云控制台对话';
    
    CREATE TABLE `cloud_conversation_message` (
    id bigint NOT NULL AUTO_INCREMENT,
    `conv_id` varchar(64) NOT NULL COMMENT '所属对话id',
    `role` varchar(16) NOT NULL COMMENT '角色(user/assistant)',
    `content` mediumtext COMMENT '消息内容',
    `system_constraint` text COMMENT '系统提示词约束,拼接在提示词内容之后',
    `owner` varchar(128) DEFAULT NULL COMMENT '归属用户',
    `is_delete` varchar(1) DEFAULT '0' COMMENT '是否删除(0:否,1:是)',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_conv` (`conv_id`,`is_delete`,`create_time`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='云控制台对话消息';

    CREATE TABLE `prompt_template_info` (
    `id` varchar(64) NOT NULL COMMENT '主键ID',
    `prompt_code` varchar(128) NOT NULL COMMENT '提示词编码,全局唯一,如SLOT_EXTRACT',
    `prompt_name` varchar(256) DEFAULT NULL COMMENT '提示词名称',
    `content` mediumtext COMMENT '提示词内容',
    `system_constraint` text COMMENT '系统提示词约束,拼接在提示词内容之后',
    `scene` varchar(64) DEFAULT NULL COMMENT '使用场景(intent_route/slot_extract/sub_prompt/common)',
    `status` varchar(2) DEFAULT '1' COMMENT '状态(1:启用,0:停用)',
    `version` int DEFAULT '1' COMMENT '版本号',
    `update_context` varchar(512) DEFAULT NULL COMMENT '更新说明',
    `owner` varchar(128) DEFAULT NULL COMMENT '创建人',
    `product_code` varchar(64) DEFAULT NULL COMMENT '产品code',
    `is_delete` varchar(2) DEFAULT '0' COMMENT '是否删除(0:否,1:是)',
    `create_time` datetime(3) DEFAULT NULL COMMENT '创建时间',
    `update_time` datetime(3) DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_owner` (`product_code`,`prompt_code`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='提示词模板';

    CREATE TABLE `risk_log` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `request_id` varchar(100) DEFAULT '' comment '请求ID',
    `msg` mediumtext COMMENT '日志',
    `business_id` varchar(100) DEFAULT '' comment '业务id',
    `product_code` varchar(64) NOT NULL DEFAULT '' COMMENT '产品code',
    `dim_group` varchar(64) NOT NULL DEFAULT '' COMMENT '用户组',
    `is_delete` varchar(2) DEFAULT '0' COMMENT '是否删除(0:否,1:是)',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '日志生成时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '日志生成时间',
    PRIMARY KEY (`id`),
    KEY `idx_request_id` (`request_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风控决策-日志表';

    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579062718743187456, '1444502365553037312', '提示词列表页面', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:11:30', '2026-12-06 09:11:30', 'prompt_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579062771692081152, '1579062718743187456', '提示词列表页面-列表', '4', 'zyc', 'fa fa-coffee', '', '1', '1', '2026-12-06 09:11:42', '2026-12-06 09:11:42', 'prompt_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579062771692081153, '1579062718743187456', '提示词列表页面-分页列表', '4', 'zyc', 'fa fa-coffee', '', '2', '1', '2026-12-06 09:11:42', '2026-12-06 09:11:42', 'prompt_list_by_page', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579062771692081154, '1579062718743187456', '提示词列表页面-新增页面', '4', 'zyc', 'fa fa-coffee', '', '3', '1', '2026-12-06 09:11:42', '2026-12-06 09:11:42', 'prompt_add_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579062771692081155, '1579062718743187456', '提示词列表页面-明细', '4', 'zyc', 'fa fa-coffee', '', '4', '1', '2026-12-06 09:11:42', '2026-12-06 09:11:42', 'prompt_detail', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579062771692081156, '1579062718743187456', '提示词列表页面-新增', '4', 'zyc', 'fa fa-coffee', '', '5', '1', '2026-12-06 09:11:42', '2026-12-06 09:11:42', 'prompt_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579062771692081157, '1579062718743187456', '提示词列表页面-更新', '4', 'zyc', 'fa fa-coffee', '', '6', '1', '2026-12-06 09:11:42', '2026-12-06 09:11:42', 'prompt_update', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579062771692081158, '1579062718743187456', '提示词列表页面-删除', '4', 'zyc', 'fa fa-coffee', '', '7', '1', '2026-12-06 09:11:42', '2026-12-06 09:11:42', 'prompt_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579063090614374400, '1579062718743187456', '提示词列表页面-根据code查询提示词', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:12:58', '2026-12-06 09:12:58', 'prompt_select_by_code', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579063567980695552, '1444502365553037312', '知识库列表页面', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:14:52', '2026-12-06 09:14:52', 'kb_index', '3', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579063813360062464, '1579063567980695552', '知识库列表页面-新增', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:15:51', '2026-12-06 09:15:51', 'kb_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579063923619926016, '1579063567980695552', '知识库列表页面-列表', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:16:17', '2026-12-06 09:16:17', 'kb_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579064031862329344, '1579063567980695552', '知识库列表页面-删除', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:16:43', '2026-12-06 09:16:43', 'kb_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579064104885161984, '1579063567980695552', '知识库列表页面-上传文件', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:17:00', '2026-12-06 09:17:00', 'kb_file_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579064224523489280, '1579063567980695552', '知识库列表页面-文件列表', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:17:29', '2026-12-06 09:17:29', 'kb_file_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579064280571973632, '1579063567980695552', '知识库列表页面-文件删除', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:17:42', '2026-12-06 09:17:42', 'kb_file_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579064350738485248, '1579063567980695552', '知识库列表页面-文件同步知识库', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:17:59', '2026-12-06 09:17:59', 'kb_file_sync', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579064749713264640, '1444502365553037312', 'AI问答', '3', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:19:34', '2026-12-06 09:19:34', 'cloud_question', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579064980416761856, '1579064749713264640', '业务指令-意图识别', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:20:29', '2026-12-06 09:20:29', 'cloud_command_intent', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579065127284510720, '1579064749713264640', '业务指令-意图执行', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:21:04', '2026-12-06 09:21:04', 'cloud_command_execute', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579065263146405888, '1579064749713264640', 'AI问答-新建对话', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:21:36', '2026-12-06 09:21:36', 'conv_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579065337041653760, '1579064749713264640', 'AI问答-对话列表', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:21:54', '2026-12-06 09:21:54', 'conv_list', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579065385083211776, '1579064749713264640', 'AI问答-对话删除', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:22:05', '2026-12-06 09:22:05', 'conv_delete', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579065444537470976, '1579064749713264640', 'AI问答-对话清空', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:22:20', '2026-12-06 09:22:20', 'conv_clear', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579065515240853504, '1579064749713264640', 'AI问答-追加对话消息', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:22:36', '2026-12-06 09:23:04', 'conv_msg_add', '5', '', '', 'zdh', '');
    INSERT INTO resource_tree_info
    (id, parent, `text`, `level`, owner, icon, resource_desc, `order`, is_enable, create_time, update_time, url, resource_type, notice_title, event_code, product_code, qps)
    VALUES(1579065587319967744, '1579064749713264640', 'AI问答-对话消息列表', '4', 'zyc', 'fa fa-coffee', '', '', '1', '2026-12-06 09:22:54', '2026-12-06 09:22:54', 'conv_msg_list', '5', '', '', 'zdh', '');
