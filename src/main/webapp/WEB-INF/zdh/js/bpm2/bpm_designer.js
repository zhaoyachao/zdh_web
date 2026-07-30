/**
 * ZDH BPMN 审批流程设计器
 * 基于 bpmn-js Modeler 实现
 */

var bpmnModeler = null;
var currentDiagramXml = null;
var currentDiagramId = null;
var currentSelectedElement = null; // 当前选中的元素
var nodeConfigCache = {}; // 节点配置缓存 { nodeId: configObj }
var definitionCache = {}; // 流程定义缓存(用于回填保存表单)
var flowParams = []; // 流程参数配置缓存 [{name,type,label,required,default_value,remark}]
var productCodeForUserGroups = ''; // 用户组加载时暂存的产品code

// 默认空白 BPMN 模板
var emptyBpmnTemplate = '<?xml version="1.0" encoding="UTF-8"?>' +
    '<bpmn:definitions xmlns:bpmn="http://www.omg.org/spec/BPMN/20100524/MODEL" ' +
    'xmlns:bpmndi="http://www.omg.org/spec/BPMN/20100524/DI" ' +
    'xmlns:dc="http://www.omg.org/spec/DD/20100524/DC" ' +
    'xmlns:di="http://www.omg.org/spec/DD/20100524/DI" ' +
    'id="Definitions_1" targetNamespace="http://bpmn.io/schema/bpmn" exporter="ZDH BPMN Designer" exporterVersion="1.0">' +
    '<bpmn:process id="Process_1" isExecutable="true">' +
    '<bpmn:startEvent id="StartEvent_1" name="开始" />' +
    '</bpmn:process>' +
    '<bpmndi:BPMNDiagram id="BPMNDiagram_1">' +
    '<bpmndi:BPMNPlane id="BPMNPlane_1" bpmnElement="Process_1">' +
    '<bpmndi:BPMNShape id="_BPMNShape_StartEvent_1" bpmnElement="StartEvent_1">' +
    '<dc:Bounds x="173" y="102" width="36" height="36" />' +
    '</bpmndi:BPMNShape>' +
    '</bpmndi:BPMNPlane>' +
    '</bpmndi:BPMNDiagram>' +
    '</bpmn:definitions>';

/**
 * 自定义审批流调色板 - 只展示审批流相关组件,隐藏默认组件
 */
function ApprovalPaletteProvider(palette, create, elementFactory, spaceTool, modeling) {
    this._palette = palette;
    this._create = create;
    this._elementFactory = elementFactory;
    this._spaceTool = spaceTool;
    this._modeling = modeling;

    palette.registerProvider(this);
}

ApprovalPaletteProvider.$inject = [
    'palette',
    'create',
    'elementFactory',
    'spaceTool',
    'modeling'
];

// 需要隐藏的默认调色板条目
var HIDDEN_ENTRIES = [
    'create.tasks-abstraction',
    'create.task',
    'create.send-task',
    'create.receive-task',
    'create.user-task',
    'create.manual-task',
    'create.business-rule-task',
    'create.service-task',
    'create.script-task',
    'create.subprocess-expanded',
    'create.call-activity',
    'create.data-object',
    'create.data-store',
    'create.participant-expanded',
    'create.group',
    'create.event-subprocess-expanded',
    'create.intermediate-event',
    'create.intermediate-message-catch',
    'create.intermediate-timer-catch',
    'create.intermediate-signal-catch',
    'create.intermediate-message-throw',
    'create.intermediate-signal-throw',
    'create.intermediate-link-catch',
    'create.intermediate-link-throw',
    'create.intermediate-compensation-throw',
    'create.intermediate-compensation-catch',
    'create.intermediate-escalation-throw',
    'create.intermediate-escalation-catch',
    'create.intermediate-condition-catch',
    'create.end-event',
    'create.message-end',
    'create.signal-end',
    'create.terminate-end',
    'create.escalation-end',
    'create.error-end',
    'create.compensation-end',
    'create.cancel-end',
    'create.start-event',
    'create.message-start',
    'create.timer-start',
    'create.signal-start',
    'create.error-start',
    'create.escalation-start',
    'create.compensation-start',
    'create.condition-start',
    'create.link-start',
    'create.event-subprocess-non-interrupting-start',
    'create.message-event-subprocess-non-interrupting-start',
    'create.timer-event-subprocess-non-interrupting-start',
    'create.signal-event-subprocess-non-interrupting-start',
    'create.error-event-subprocess-non-interrupting-start',
    'create.escalation-event-subprocess-non-interrupting-start',
    'create.compensation-event-subprocess-non-interrupting-start',
    'create.condition-event-subprocess-non-interrupting-start',
    'create.link-event-subprocess-non-interrupting-start',
    'create.gateway',
    'create.exclusive-gateway',
    'create.parallel-gateway',
    'create.inclusive-gateway',
    'create.complex-gateway',
    'hand-tool',
    'lasso-tool',
    'space-tool',
    'global-connect-tool'
];

ApprovalPaletteProvider.prototype.getPaletteEntries = function() {
    var create = this._create;
    var elementFactory = this._elementFactory;

    function createAction(type, group, className, title, options) {
        return function() {
            var shape = elementFactory.createShape({ type: type });
            if (options && options.name) {
                shape.businessObject.name = options.name;
            }
            create.start(event, shape);
        };
    }

    return {
        'create.approval-start-event': {
            group: 'approval',
            className: 'bpmn-icon-start-event-none',
            title: '开始事件',
            action: {
                dragstart: createAction('bpmn:StartEvent', 'approval', 'bpmn-icon-start-event-none', '开始'),
                click: createAction('bpmn:StartEvent', 'approval', 'bpmn-icon-start-event-none', '开始')
            }
        },
        'create.approval-end-event': {
            group: 'approval',
            className: 'bpmn-icon-end-event-none',
            title: '结束事件',
            action: {
                dragstart: createAction('bpmn:EndEvent', 'approval', 'bpmn-icon-end-event-none', '结束'),
                click: createAction('bpmn:EndEvent', 'approval', 'bpmn-icon-end-event-none', '结束')
            }
        },
        'create.approval-exclusive-gateway': {
            group: 'approval',
            className: 'bpmn-icon-gateway-xor',
            title: '排他网关',
            action: {
                dragstart: createAction('bpmn:ExclusiveGateway', 'approval', 'bpmn-icon-gateway-xor', '排他网关'),
                click: createAction('bpmn:ExclusiveGateway', 'approval', 'bpmn-icon-gateway-xor', '排他网关')
            }
        },
        'create.approval-task': {
            group: 'approval',
            className: 'bpmn-icon-user-task approval-icon',
            title: '审批节点',
            action: {
                dragstart: createAction('bpmn:UserTask', 'approval', 'bpmn-icon-user-task', '审批节点', { name: '审批节点' }),
                click: createAction('bpmn:UserTask', 'approval', 'bpmn-icon-user-task', '审批节点', { name: '审批节点' })
            }
        },
        'create.countersign-task': {
            group: 'approval',
            className: 'bpmn-icon-user-task countersign-icon',
            title: '会签节点',
            action: {
                dragstart: createAction('bpmn:UserTask', 'approval', 'bpmn-icon-user-task', '会签节点', { name: '会签节点' }),
                click: createAction('bpmn:UserTask', 'approval', 'bpmn-icon-user-task', '会签节点', { name: '会签节点' })
            }
        },
        'create.custom-task': {
            group: 'approval',
            className: 'bpmn-icon-service-task custom-icon',
            title: '自定义节点',
            action: {
                dragstart: createAction('bpmn:ServiceTask', 'approval', 'bpmn-icon-service-task', '自定义节点', { name: '自定义节点' }),
                click: createAction('bpmn:ServiceTask', 'approval', 'bpmn-icon-service-task', '自定义节点', { name: '自定义节点' })
            }
        }
    };
};

/**
 * 初始化 BPMN 设计器
 */
function initBpmnModeler() {
    // 检查 bpmn-js 是否加载
    if (typeof BpmnJS === 'undefined') {
        layer.msg("BPMN.js 库加载失败，请检查网络连接");
        return;
    }

    try {
        // 自定义审批流调色板模块
        var approvalPaletteModule = {
            __init__: ['approvalPaletteProvider'],
            approvalPaletteProvider: ['type', ApprovalPaletteProvider]
        };

        bpmnModeler = new BpmnJS({
            container: '#bpmn-canvas',
            keyboard: {
                bindTo: document
            },
            additionalModules: [approvalPaletteModule]
        });

        // 加载空白模板
        bpmnModeler.importXML(emptyBpmnTemplate).then(function(result) {
            var canvas = bpmnModeler.get('canvas');
            canvas.zoom('fit-viewport', 'auto');
            updateZoomLevel();
            setStatus('就绪 - 新建流程');
            // 隐藏默认调色板中的非审批流组件
            hideDefaultPaletteEntries();
        }).catch(function(err) {
            console.error('导入BPMN模板失败:', err);
            layer.msg("初始化设计器失败");
        });

        // 监听命令栈变化（撤销/重做状态）
        var eventBus = bpmnModeler.get('eventBus');
        eventBus.on('commandStack.changed', function() {
            setStatus('已修改');
        });

        // 监听选择变化(单击选中并展开配置)
        eventBus.on('selection.changed', function(e) {
            var selection = e.newSelection;
            if (selection && selection.length === 1) {
                currentSelectedElement = selection[0];
                onElementClick(selection[0]);
            } else {
                currentSelectedElement = null;
                hideAllProps();
            }
        });

        // 监听双击事件(双击聚焦第一个输入框)
        eventBus.on('element.dblclick', function(e) {
            var element = e.element;
            if (element && element.businessObject) {
                currentSelectedElement = element;
                // 聚焦第一个可编辑字段
                var $firstInput = $('#bpmn-properties-panel .form-item:visible input:visible, #bpmn-properties-panel .form-item:visible select:visible, #bpmn-properties-panel .form-item:visible textarea:visible').first();
                if ($firstInput.length) {
                    $firstInput.focus();
                }
            }
        });

        // 监听画布缩放
        eventBus.on('canvas.viewbox.changed', function() {
            updateZoomLevel();
        });

    } catch (e) {
        console.error('初始化BPMN设计器异常:', e);
        layer.msg("初始化设计器异常");
    }
}

/**
 * 获取元素类型名称
 */
function getElementType(element) {
    var bo = element.businessObject;
    if (!bo) return '未知';

    var typeMap = {
        'bpmn:StartEvent': '开始事件',
        'bpmn:EndEvent': '结束事件',
        'bpmn:UserTask': '用户任务',
        'bpmn:ServiceTask': '服务任务',
        'bpmn:ScriptTask': '脚本任务',
        'bpmn:ExclusiveGateway': '排他网关',
        'bpmn:ParallelGateway': '并行网关',
        'bpmn:InclusiveGateway': '包容网关',
        'bpmn:SequenceFlow': '连线',
        'bpmn:SubProcess': '子流程',
        'bpmn:CallActivity': '调用活动',
        'bpmn:IntermediateCatchEvent': '中间捕获事件',
        'bpmn:IntermediateThrowEvent': '中间抛出事件',
        'bpmn:BoundaryEvent': '边界事件',
        'bpmn:Group': '分组',
        'bpmn:TextAnnotation': '文本注释'
    };

    return typeMap[bo.$type] || bo.$type || '未知';
}

/**
 * 更新缩放比例显示
 */
function updateZoomLevel() {
    if (!bpmnModeler) return;
    try {
        var canvas = bpmnModeler.get('canvas');
        var zoom = Math.round(canvas.zoom() * 100);
        $('#zoom-level').text(zoom + '%');
    } catch (e) {
        // 忽略
    }
}

/**
 * 设置状态文本
 */
function setStatus(text) {
    $('#bpmn-status').text(text);
}

// ==================== 工具栏操作 ====================

/**
 * 新建流程
 */
function bpmnNewDiagram() {
    layer.confirm('新建流程将清除当前内容，是否继续？', {btn: ['确定', '取消']}, function(index) {
        currentDiagramId = null;
        currentDiagramXml = null;
        bpmnModeler.importXML(emptyBpmnTemplate).then(function() {
            var canvas = bpmnModeler.get('canvas');
            canvas.zoom('fit-viewport', 'auto');
            updateZoomLevel();
            setStatus('就绪 - 新建流程');
        }).catch(function(err) {
            console.error('新建流程失败:', err);
            layer.msg("新建流程失败");
        });
        layer.close(index);
    });
}

/**
 * 打开已有流程
 */
function bpmnOpenDiagram() {
    layer.open({
        type: 2,
        title: '选择流程',
        shadeClose: false,
        area: ['70%', '70%'],
        content: server_context + '/bpm_definition_index',
        end: function() {
            // 子窗口关闭后，如果选择了流程则加载
            if (currentDiagramXml) {
                loadDiagramXml(currentDiagramXml);
            }
            // 加载流程详情以回填保存表单
            if (currentDiagramId) {
                loadDefinitionDetail(currentDiagramId);
            }
        }
    });
}

/**
 * 加载流程定义详情(回填保存表单字段)
 */
function loadDefinitionDetail(id) {
    $.ajax({
        url: server_context + "/bpm_definition_detail",
        data: {id: id},
        type: "post",
        dataType: "json",
        success: function(data) {
            if (data.code == '200' && data.result) {
                var info = data.result;
                definitionCache = {
                    name: info.name || '',
                    code: info.code || '',
                    category: info.category || 'approval',
                    description: info.description || '',
                    event_code: info.event_code || '',
                    callback_url: info.callback_url || '',
                    skip_account: info.skip_account || '',
                    product_code: info.product_code || '',
                    user_group_codes: info.user_group_codes || '',
                    params_config: info.params_config || '[]'
                };
            }
        }
    });
}

/**
 * 导入 BPMN XML 文件
 */
function bpmnImportXml() {
    $('#bpmn-file-input').click();
}

/**
 * 处理文件导入
 */
function handleFileImport(event) {
    var file = event.target.files[0];
    if (!file) return;

    var reader = new FileReader();
    reader.onload = function(e) {
        var xml = e.target.result;
        loadDiagramXml(xml);
        setStatus('就绪 - 已导入: ' + file.name);
    };
    reader.readAsText(file);

    // 重置 input 以允许重复导入同一文件
    event.target.value = '';
}

/**
 * 加载 XML 到设计器
 */
function loadDiagramXml(xml) {
    if (!bpmnModeler) return;

    bpmnModeler.importXML(xml).then(function(result) {
        var canvas = bpmnModeler.get('canvas');
        canvas.zoom('fit-viewport', 'auto');
        updateZoomLevel();

        if (result.warnings && result.warnings.length > 0) {
            console.warn('BPMN导入警告:', result.warnings);
        }

        setStatus('就绪');
    }).catch(function(err) {
        console.error('加载BPMN失败:', err);
        layer.msg("加载流程图失败: " + (err.message || err));
    });
}

/**
 * 导出 XML
 */
function bpmnExportXml() {
    if (!bpmnModeler) return;

    bpmnModeler.saveXML({format: true}).then(function(result) {
        var xml = result.xml;
        downloadFile(xml, 'bpmn-diagram.bpmn', 'application/xml');
        setStatus('已导出XML');
    }).catch(function(err) {
        console.error('导出XML失败:', err);
        layer.msg("导出XML失败");
    });
}

/**
 * 导出 SVG
 */
function bpmnExportSvg() {
    if (!bpmnModeler) return;

    bpmnModeler.saveSVG().then(function(result) {
        var svg = result.svg;
        downloadFile(svg, 'bpmn-diagram.svg', 'image/svg+xml');
        setStatus('已导出SVG');
    }).catch(function(err) {
        console.error('导出SVG失败:', err);
        layer.msg("导出SVG失败");
    });
}

/**
 * 下载文件
 */
function downloadFile(content, filename, mimeType) {
    var blob = new Blob([content], {type: mimeType});
    var url = URL.createObjectURL(blob);
    var a = document.createElement('a');
    a.href = url;
    a.download = filename;
    a.click();
    URL.revokeObjectURL(url);
}

/**
 * 撤销
 */
function bpmnUndo() {
    if (!bpmnModeler) return;
    bpmnModeler.get('commandStack').undo();
}

/**
 * 重做
 */
function bpmnRedo() {
    if (!bpmnModeler) return;
    bpmnModeler.get('commandStack').redo();
}

/**
 * 放大
 */
function bpmnZoomIn() {
    if (!bpmnModeler) return;
    var canvas = bpmnModeler.get('canvas');
    canvas.zoom(canvas.zoom() * 1.1);
    updateZoomLevel();
}

/**
 * 缩小
 */
function bpmnZoomOut() {
    if (!bpmnModeler) return;
    var canvas = bpmnModeler.get('canvas');
    canvas.zoom(canvas.zoom() / 1.1);
    updateZoomLevel();
}

/**
 * 适应画布
 */
function bpmnZoomReset() {
    if (!bpmnModeler) return;
    var canvas = bpmnModeler.get('canvas');
    canvas.zoom('fit-viewport', 'auto');
    updateZoomLevel();
}

/**
 * 保存流程
 */
function bpmnSaveDiagram() {
    if (!bpmnModeler) return;

    bpmnModeler.saveXML({format: true}).then(function(result) {
        var xml = result.xml;

        // 弹出保存表单
        var formHtml = '<div class="bpmn-save-form" style="padding:15px;">' +
            '<div class="form-group">' +
            '<label>流程名称</label>' +
            '<input id="save_name" class="form-control" type="text" placeholder="请输入流程名称" value="' + (definitionCache.name || '') + '">' +
            '</div>' +
            '<div class="form-group">' +
            '<label>流程编码</label>' +
            '<input id="save_code" class="form-control" type="text" placeholder="请输入流程编码(英文)" value="' + (definitionCache.code || '') + '">' +
            '</div>' +
            '<div class="form-group">' +
            '<label>流程分类</label>' +
            '<select id="save_category" class="form-control">' +
            '<option value="approval"' + (definitionCache.category === 'approval' ? ' selected' : '') + '>审批流程</option>' +
            '<option value="data"' + (definitionCache.category === 'data' ? ' selected' : '') + '>数据流程</option>' +
            '<option value="business"' + (definitionCache.category === 'business' ? ' selected' : '') + '>业务流程</option>' +
            '</select>' +
            '</div>' +
            '<div class="form-group">' +
            '<label>产品参数</label>' +
            '<select id="save_product_code" class="form-control">' +
            '<option value="">请选择产品</option>' +
            '</select>' +
            '</div>' +
            '<div class="form-group">' +
            '<label>审批事件编码</label>' +
            '<select id="save_event_code" class="form-control">' +
            '<option value="">-- 使用流程编码 --</option>' +
            '</select>' +
            '<span style="font-size:11px;color:#999;">部署时写入 approval_event_info.event_code, 留空则使用流程编码</span>' +
            '</div>' +
            '<div class="form-group">' +
            '<label>回调接口</label>' +
            '<input id="save_callback_url" class="form-control" type="text" placeholder="审批完成后的回调URL" value="' + (definitionCache.callback_url || '') + '">' +
            '</div>' +
            '<div class="form-group">' +
            '<label>跳过审批账号</label>' +
            '<input id="save_skip_account" class="form-control" type="text" placeholder="跳过审批的账号,多个逗号分隔" value="' + (definitionCache.skip_account || '') + '">' +
            '</div>' +
            '<div class="form-group">' +
            '<label>审批流对应用户组</label>' +
            '<select id="save_user_group_codes" class="chosen-select form-control" multiple data-placeholder="请选择用户组" style="width:100%;"></select>' +
            '</div>' +
            '<div class="form-group">' +
            '<label>流程描述</label>' +
            '<textarea id="save_desc" class="form-control" rows="2" placeholder="请输入流程描述">' + (definitionCache.description || '') + '</textarea>' +
            '</div>' +
            '</div>';

        layer.open({
            type: 1,
            title: '保存流程',
            area: ['420px', '580px'],
            shadeClose: false,
            content: formHtml,
            btn: ['保存', '取消'],
            success: function(layero) {
                // 弹窗打开后加载产品列表和用户组列表
                initSaveFormDropdowns();
            },
            yes: function(index) {
                var name = $('#save_name').val();
                var code = $('#save_code').val();
                var category = $('#save_category').val();
                var desc = $('#save_desc').val();
                var eventCode = $('#save_event_code').val();
                var callbackUrl = $('#save_callback_url').val();
                var skipAccount = $('#save_skip_account').val();
                var productCode = $('#save_product_code').val();
                // 收集chosen多选值
                var selectedGroups = $('#save_user_group_codes').val() || [];
                var userGroupCodes = selectedGroups.join(',');

                if (!name) {
                    layer.msg("流程名称不能为空");
                    return;
                }
                if (!code) {
                    layer.msg("流程编码不能为空");
                    return;
                }

                $.ajax({
                    url: server_context + "/bpm_definition_save",
                    data: {
                        id: currentDiagramId || '',
                        name: name,
                        code: code,
                        category: category,
                        description: desc,
                        xml_content: xml,
                        event_code: eventCode,
                        callback_url: callbackUrl,
                        skip_account: skipAccount,
                        product_code: productCode,
                        user_group_codes: userGroupCodes,
                        params_config: typeof flowParams !== 'undefined' && flowParams ? JSON.stringify(flowParams) : (definitionCache.params_config || '[]')
                    },
                    type: "post",
                    dataType: "json",
                    success: function(data) {
                        if (data.code == '200') {
                            currentDiagramId = data.result;

                            // 保存成功后,将暂存的节点配置一并提交到后端
                            var cachedConfigs = [];
                            var cachedKeys = Object.keys(nodeConfigCache);
                            for (var i = 0; i < cachedKeys.length; i++) {
                                var cfg = nodeConfigCache[cachedKeys[i]];
                                // 跳过SequenceFlow(条件存在BPMN XML中)
                                if (cfg.node_type === 'bpmn:SequenceFlow') continue;
                                cfg.definition_id = currentDiagramId;
                                cachedConfigs.push(cfg);
                            }
                            if (cachedConfigs.length > 0) {
                                $.ajax({
                                    url: server_context + "/bpm_node_config_batch_save",
                                    data: {
                                        definition_id: currentDiagramId,
                                        node_configs: JSON.stringify(cachedConfigs)
                                    },
                                    type: "post",
                                    async: false,
                                    dataType: "json"
                                });
                            }

                            // 重新加载节点配置缓存
                            nodeConfigCache = {};
                            loadAllNodeConfigs(currentDiagramId);
                            layer.msg("保存成功");
                            // 缓存保存表单字段
                            definitionCache = {
                                name: name,
                                code: code,
                                category: category,
                                description: desc,
                                event_code: eventCode,
                                callback_url: callbackUrl,
                                skip_account: skipAccount,
                                product_code: productCode,
                                user_group_codes: userGroupCodes
                            };
                            setStatus('已保存');
                        } else {
                            layer.msg(data.msg || "保存失败");
                        }
                    },
                    error: function(data) {
                        layer.msg("保存失败");
                    }
                });

                layer.close(index);
            }
        });

    }).catch(function(err) {
        console.error('获取XML失败:', err);
        layer.msg("保存失败");
    });
}

/**
 * 部署流程
 */
function bpmnDeployDiagram() {
    if (!bpmnModeler) return;

    if (!currentDiagramId) {
        layer.msg("请先保存流程");
        return;
    }

    layer.confirm('确定部署该流程？部署后审批流将使用此版本。', {btn: ['确定', '取消']}, function(index) {
        $.ajax({
            url: server_context + "/bpm_definition_deploy",
            data: {id: currentDiagramId},
            type: "post",
            dataType: "json",
            success: function(data) {
                if (data.code == '200') {
                    layer.msg("部署成功");
                    setStatus('已部署');
                } else {
                    layer.msg(data.msg || "部署失败");
                }
            },
            error: function(data) {
                layer.msg("部署失败");
            }
        });
        layer.close(index);
    });
}

// ==================== 键盘快捷键 ====================
document.addEventListener('keydown', function(e) {
    if (!bpmnModeler) return;

    // Ctrl+S 保存
    if (e.ctrlKey && e.key === 's') {
        e.preventDefault();
        bpmnSaveDiagram();
    }

    // Ctrl+Z 撤销
    if (e.ctrlKey && e.key === 'z' && !e.shiftKey) {
        e.preventDefault();
        bpmnUndo();
    }

    // Ctrl+Shift+Z 重做
    if (e.ctrlKey && e.shiftKey && e.key === 'Z') {
        e.preventDefault();
        bpmnRedo();
    }

    // Delete 删除选中元素
    if (e.key === 'Delete') {
        var selection = bpmnModeler.get('selection');
        var selected = selection.get();
        if (selected && selected.length > 0) {
            var modeling = bpmnModeler.get('modeling');
            modeling.removeElements(selected);
        }
    }
});

// ==================== 节点属性面板逻辑 ====================

/**
 * 隐藏默认调色板中的非审批流组件
 */
function hideDefaultPaletteEntries() {
    if (!HIDDEN_ENTRIES || HIDDEN_ENTRIES.length === 0) return;
    var $palette = $('.djs-palette');
    if ($palette.length === 0) return;
    for (var i = 0; i < HIDDEN_ENTRIES.length; i++) {
        var entryId = HIDDEN_ENTRIES[i];
        $palette.find('.entry[data-action="' + entryId + '"]').hide();
    }
    // 隐藏默认分组的标题(如果分组内所有条目都隐藏了)
    $palette.find('.group').each(function() {
        var $group = $(this);
        if ($group.find('.entry:visible').length === 0) {
            $group.hide();
        }
    });
}

/**
 * 隐藏所有属性面板区域, 显示流程配置区
 */
function hideAllProps() {
    $('#props-empty').show();
    $('#props-basic, #props-audit, #props-actions, #props-event, #props-condition, #props-save').hide();
    // 回填流程配置
    fillFlowConfig();
}

/**
 * 显示指定属性区域
 */
function showProps(sections) {
    $('#props-empty').hide();
    $('#props-basic, #props-audit, #props-actions, #props-event, #props-condition, #props-save').hide();
    for (var i = 0; i < sections.length; i++) {
        $('#' + sections[i]).show();
    }
}

/**
 * 获取元素类型分类（task/event/gateway/flow）
 */
function getNodeCategory(type) {
    if (type.indexOf('Task') >= 0 || type.indexOf('SubProcess') >= 0 || type.indexOf('Activity') >= 0) return 'task';
    if (type.indexOf('Event') >= 0) return 'event';
    if (type.indexOf('Gateway') >= 0) return 'gateway';
    if (type.indexOf('Flow') >= 0) return 'flow';
    return 'task';
}

/**
 * 单击元素: 选中并展开完整配置面板
 */
function onElementClick(element) {
    var bo = element.businessObject;
    if (!bo) {
        hideAllProps();
        return;
    }

    var nodeType = bo.$type;
    var nodeId = bo.id;
    var nodeName = bo.name || '';
    var category = getNodeCategory(nodeType);
    var typeName = getElementType(element);
    var isSequenceFlow = (nodeType === 'bpmn:SequenceFlow');
    var isTask = (nodeType === 'bpmn:UserTask' || nodeType === 'bpmn:ServiceTask' || nodeType === 'bpmn:ScriptTask' || nodeType === 'bpmn:SubProcess' || nodeType === 'bpmn:CallActivity');
    var isUserTask = (nodeType === 'bpmn:UserTask');
    var isServiceTask = (nodeType === 'bpmn:ServiceTask');

    setStatus('选中: ' + typeName);

    // 填充基本信息
    $('#prop_node_id').val(nodeId);
    $('#prop_node_name').val(nodeName);
    var $badge = $('#prop_node_type_badge');
    $badge.text(typeName);
    $badge.removeClass('task event gateway flow').addClass(category);

    // 单击即展开完整配置
    var sections = ['props-basic', 'props-save'];
    if (isTask) {
        sections.push('props-event');
    }
    if (isUserTask) {
        sections.push('props-audit', 'props-actions');
    }
    if (isServiceTask) {
        sections.push('props-audit');
    }
    if (isSequenceFlow) {
        sections.push('props-condition');
        // 连线: 确保可编辑
        $('#prop_condition_expr').prop('readonly', false);
        $('#prop_condition_expr').css('background-color', '');
    }
    showProps(sections);

    // 加载节点配置
    loadNodeConfig(nodeId);

    // 连线: 显示可用参数提示
    if (isSequenceFlow) {
        renderAvailableParams();
        var sourceRef = bo.sourceRef;
        if (sourceRef && sourceRef.$type === 'bpmn:ExclusiveGateway') {
            $('#prop_condition_expr').attr('placeholder', '排他网关出边必须配置, 如: ${amount > 1000}');
        } else {
            $('#prop_condition_expr').attr('placeholder', '可选条件表达式, 如: ${amount > 1000}');
        }
    }
}

/**
 * 批量加载流程下所有节点配置到缓存
 */
function loadAllNodeConfigs(definitionId) {
    if (!definitionId) return;
    $.ajax({
        url: server_context + "/bpm_node_config_list",
        data: { definition_id: definitionId },
        type: "post",
        dataType: "json",
        success: function(data) {
            if (data.code == '200' && data.result) {
                for (var i = 0; i < data.result.length; i++) {
                    var config = data.result[i];
                    if (config.node_id) {
                        nodeConfigCache[config.node_id] = config;
                    }
                }
            }
        }
    });
}

/**
 * 加载节点配置
 */
function loadNodeConfig(nodeId) {
    // 连线: 优先从BPMN XML的conditionExpression读取条件表达式,缺失时从数据库缓存取
    if (currentSelectedElement && currentSelectedElement.businessObject
        && currentSelectedElement.businessObject.$type === 'bpmn:SequenceFlow') {
        var bo = currentSelectedElement.businessObject;
        var condExpr = '';
        if (bo.conditionExpression && bo.conditionExpression.body) {
            condExpr = bo.conditionExpression.body;
        }
        // 如果BPMN XML中没有条件表达式,尝试从数据库缓存中获取
        if (!condExpr && nodeConfigCache[nodeId] && nodeConfigCache[nodeId].condition_expr) {
            condExpr = nodeConfigCache[nodeId].condition_expr;
        }
        var config = {
            node_id: nodeId,
            node_type: 'bpmn:SequenceFlow',
            node_name: bo.name || '',
            condition_expr: condExpr
        };
        nodeConfigCache[nodeId] = config;
        fillNodeConfigForm(config);
        return;
    }

    // 非连线: 先从缓存取
    if (nodeConfigCache[nodeId]) {
        fillNodeConfigForm(nodeConfigCache[nodeId]);
        return;
    }

    // 如果有 definition_id，从后端加载
    if (!currentDiagramId) {
        resetNodeConfigForm();
        return;
    }

    $.ajax({
        url: server_context + "/bpm_node_config_detail",
        data: "definition_id=" + currentDiagramId + "&node_id=" + nodeId,
        type: "post",
        dataType: "json",
        success: function(data) {
            if (data.code == '200' && data.result) {
                nodeConfigCache[nodeId] = data.result;
                fillNodeConfigForm(data.result);
            } else {
                resetNodeConfigForm();
            }
        },
        error: function() {
            resetNodeConfigForm();
        }
    });
}

/**
 * 将配置数据填充到表单
 */
function fillNodeConfigForm(config) {
    $('#prop_node_name').val(config.node_name || '');
    $('#prop_auditor_id').val(config.auditor_id || '');
    $('#prop_audit_type').val(config.audit_type || '0');
    $('#prop_skip_account').val(config.skip_account || '');
    $('#prop_timeout_minutes').val(config.timeout_minutes || '');
    $('#prop_condition_expr').val(config.condition_expr || '');

    // 操作按钮
    var actions = config.action_buttons ? config.action_buttons.split(',') : [];
    $('#prop_action_approve').prop('checked', actions.indexOf('approve') >= 0);
    $('#prop_action_reject').prop('checked', actions.indexOf('reject') >= 0);
    var hasCustom = actions.indexOf('custom') >= 0;
    $('#prop_action_custom').prop('checked', hasCustom);
    $('#prop_custom_event_wrapper').toggle(hasCustom);
    $('#prop_custom_event_code').val(config.custom_event_code || '');

    // 事件配置
    $('#prop_event_code').val(config.event_code || '');
    $('#prop_callback_url').val(config.callback_url || '');
}

/**
 * 重置节点配置表单
 */
function resetNodeConfigForm() {
    $('#prop_auditor_id').val('');
    $('#prop_audit_type').val('0');
    $('#prop_skip_account').val('');
    $('#prop_timeout_minutes').val('');
    $('#prop_condition_expr').val('');
    $('#prop_action_approve').prop('checked', true);
    $('#prop_action_reject').prop('checked', true);
    $('#prop_action_custom').prop('checked', false);
    $('#prop_custom_event_wrapper').hide();
    $('#prop_custom_event_code').val('');
    $('#prop_event_code').val('');
    $('#prop_callback_url').val('');
}

/**
 * 保存节点配置
 */
function saveNodeConfig() {
    if (!currentSelectedElement) {
        layer.msg("请先选中一个节点再保存");
        return;
    }

    var bo = currentSelectedElement.businessObject;
    if (!bo) {
        layer.msg("节点信息异常，请重新选中");
        return;
    }
    var nodeId = bo.id;
    var nodeType = bo.$type;
    var isSequenceFlow = (nodeType === 'bpmn:SequenceFlow');

    // 同步节点名称到BPMN模型
    var newName = $('#prop_node_name').val();
    if (newName !== (bo.name || '')) {
        var modeling = bpmnModeler.get('modeling');
        modeling.updateProperties(currentSelectedElement, {name: newName});
    }

    // 连线: 将条件表达式写入BPMN XML,不存node_config_info(避免重复存储一行)
    if (isSequenceFlow) {
        var conditionExpr = $('#prop_condition_expr').val();
        updateSequenceFlowCondition(currentSelectedElement, conditionExpr);
        // 缓存到本地(不存数据库)
        nodeConfigCache[nodeId] = {
            node_id: nodeId,
            node_type: nodeType,
            node_name: newName,
            condition_expr: conditionExpr
        };
        layer.msg("连线条件已保存到流程图中");
        return;
    }

    // 构建操作按钮
    var actionButtons = [];
    if ($('#prop_action_approve').is(':checked')) actionButtons.push('approve');
    if ($('#prop_action_reject').is(':checked')) actionButtons.push('reject');
    if ($('#prop_action_custom').is(':checked')) actionButtons.push('custom');

    var configData = {
        definition_id: currentDiagramId || '',
        node_id: nodeId,
        node_type: nodeType,
        node_name: newName,
        auditor_id: $('#prop_auditor_id').val(),
        audit_type: $('#prop_audit_type').val(),
        action_buttons: actionButtons.join(','),
        custom_event_code: $('#prop_custom_event_code').val(),
        event_code: $('#prop_event_code').val(),
        callback_url: $('#prop_callback_url').val(),
        skip_account: $('#prop_skip_account').val(),
        timeout_minutes: $('#prop_timeout_minutes').val() || 0
    };

    // 缓存
    nodeConfigCache[nodeId] = configData;

    // 如果没有 definition_id，只存缓存
    if (!currentDiagramId) {
        layer.msg("节点配置已暂存（保存流程时一并提交）");
        return;
    }

    $.ajax({
        url: server_context + "/bpm_node_config_save",
        data: configData,
        type: "post",
        dataType: "json",
        success: function(data) {
            if (data.code == '200') {
                layer.msg("节点配置保存成功");
            } else {
                layer.msg(data.msg || "保存失败");
            }
        },
        error: function() {
            layer.msg("保存失败");
        }
    });
}

/**
 * 将条件表达式写入BPMN XML的SequenceFlow
 */
function updateSequenceFlowCondition(element, conditionExpr) {
    var moddle = bpmnModeler.get('moddle');
    var modeling = bpmnModeler.get('modeling');

    if (conditionExpr) {
        // 每次创建新的FormalExpression对象,避免多条连线共享同一对象
        var condExpr = moddle.create('bpmn:FormalExpression', { body: conditionExpr });
        modeling.updateProperties(element, { conditionExpression: condExpr });
    } else {
        modeling.updateProperties(element, { conditionExpression: undefined });
    }
}

/**
 * 自定义事件复选框联动
 */
$(document).on('change', '#prop_action_custom', function() {
    $('#prop_custom_event_wrapper').toggle($(this).is(':checked'));
    if (!$(this).is(':checked')) {
        $('#prop_custom_event_code').val('');
    }
});

// ==================== 流程级别配置 ====================

/**
 * 加载产品列表下拉框
 * @param {function} callback 产品列表加载并回填完成后的回调
 */
function loadProductList(callback) {
    $.ajax({
        type: 'POST',
        url: server_context + "/get_dim_product",
        dataType: 'json',
        data: "",
        success: function(data) {
            if (data.code != '200') {
                layer.msg(data.msg);
                return;
            }
            var str = '<option value="">请选择产品</option>';
            for (var i = 0; i < data.result.length; i++) {
                str += '<option value="' + data.result[i].dim_value_code + '">' + data.result[i].dim_value_name + '</option>';
            }
            $('#flow_product_code').html(str);
            // 回填已选中的产品
            if (definitionCache.product_code) {
                $('#flow_product_code').val(definitionCache.product_code);
            }
            if (callback) callback();
        },
        error: function() {
            layer.msg("加载产品列表失败");
        }
    });
}

/**
 * 加载审批事件编码列表,填充流程级和节点级下拉框
 */
function loadEventCodeList() {
    $.ajax({
        type: 'POST',
        url: server_context + "/approval_event_list",
        dataType: 'json',
        data: "",
        success: function(data) {
            if (data.code != '200') {
                layer.msg(data.msg);
                return;
            }
            var flowOpts = '<option value="">-- 使用流程编码 --</option>';
            var propOpts = '<option value="">-- 请选择 --</option>';
            for (var i = 0; i < data.result.length; i++) {
                var item = data.result[i];
                var label = item.event_code + (item.event_context ? ' - ' + item.event_context : '');
                flowOpts += '<option value="' + item.event_code + '">' + label + '</option>';
                propOpts += '<option value="' + item.event_code + '">' + label + '</option>';
            }
            $('#flow_event_code').html(flowOpts);
            $('#prop_event_code').html(propOpts);
            // 回填已选中的事件编码
            if (definitionCache.event_code) {
                $('#flow_event_code').val(definitionCache.event_code);
            }
        },
        error: function() {
            layer.msg("加载审批事件列表失败");
        }
    });
}

/**
 * 初始化保存弹窗的下拉框(产品+用户组+事件编码)
 */
function initSaveFormDropdowns() {
    var $productSel = $('#save_product_code');
    var $groupSel = $('#save_user_group_codes');
    var $eventSel = $('#save_event_code');

    // 加载事件编码列表
    $.ajax({
        type: 'POST',
        url: server_context + "/approval_event_list",
        dataType: 'json',
        data: "",
        success: function(data) {
            if (data.code != '200') return;
            var str = '<option value="">-- 使用流程编码 --</option>';
            for (var i = 0; i < data.result.length; i++) {
                var item = data.result[i];
                var label = item.event_code + (item.event_context ? ' - ' + item.event_context : '');
                str += '<option value="' + item.event_code + '">' + label + '</option>';
            }
            $eventSel.html(str);
            if (definitionCache.event_code) {
                $eventSel.val(definitionCache.event_code);
            }
        },
        error: function() {}
    });

    // 加载产品列表
    $.ajax({
        type: 'POST',
        url: server_context + "/get_dim_product",
        dataType: 'json',
        data: "",
        success: function(data) {
            if (data.code != '200') {
                layer.msg(data.msg);
                return;
            }
            var str = '<option value="">请选择产品</option>';
            for (var i = 0; i < data.result.length; i++) {
                str += '<option value="' + data.result[i].dim_value_code + '">' + data.result[i].dim_value_name + '</option>';
            }
            $productSel.html(str);
            // 回填已选中的产品
            if (definitionCache.product_code) {
                $productSel.val(definitionCache.product_code);
            }
            // 产品变更时重新加载用户组
            $productSel.off('change').on('change', function() {
                loadSaveFormUserGroups($(this).val(), '');
            });
            // 加载用户组
            loadSaveFormUserGroups(definitionCache.product_code || '', definitionCache.user_group_codes || '');
        },
        error: function() {
            layer.msg("加载产品列表失败");
        }
    });
}

/**
 * 加载保存弹窗的用户组列表
 */
function loadSaveFormUserGroups(productCode, selectedCodes) {
    var $sel = $('#save_user_group_codes');
    try { $sel.chosen('destroy'); } catch(e) {}
    $sel.empty();

    if (!productCode) {
        $sel.html('<option value="">请先选择产品</option>');
        $sel.chosen({width: '100%', placeholder_text_multiple: '请先选择产品'});
        $sel.trigger('chosen:updated');
        return;
    }

    $.ajax({
        type: 'POST',
        url: server_context + "/user_group_list",
        dataType: 'json',
        data: { product_code: productCode, enable: 'true' },
        success: function(data) {
            if (data.code != '200') {
                layer.msg(data.msg);
                return;
            }
            var str = '';
            for (var i = 0; i < data.result.length; i++) {
                var g = data.result[i];
                str += '<option value="' + g.group_code + '">' + g.name + '</option>';
            }
            $sel.html(str);
            // 初始化chosen
            $sel.chosen({width: '100%', placeholder_text_multiple: '请选择用户组'});
            // 回填已选中的用户组
            if (selectedCodes) {
                var codes = selectedCodes.split(',');
                $sel.val(codes);
                $sel.trigger('chosen:updated');
            }
        },
        error: function() {
            layer.msg("加载用户组列表失败");
            $sel.chosen({width: '100%', placeholder_text_multiple: '请选择用户组'});
        }
    });
}

/**
 * 加载用户组列表(根据产品code), 使用chosen多选
 */
function loadUserGroupList(productCode, selectedCodes) {
    var $sel = $('#flow_user_group_codes');
    // 销毁旧的chosen实例
    try { $sel.chosen('destroy'); } catch(e) {}
    $sel.empty();

    if (!productCode) {
        $sel.html('<option value="">请先选择产品</option>');
        $sel.chosen({width: '100%', placeholder_text_multiple: '请先选择产品'});
        $sel.trigger('chosen:updated');
        return;
    }

    $.ajax({
        type: 'POST',
        url: server_context + "/user_group_list",
        dataType: 'json',
        data: { product_code: productCode, enable: 'true' },
        success: function(data) {
            if (data.code != '200') {
                layer.msg(data.msg);
                return;
            }
            var str = '';
            for (var i = 0; i < data.result.length; i++) {
                var g = data.result[i];
                str += '<option value="' + g.group_code + '">' + g.name + '</option>';
            }
            $sel.html(str);
            // 初始化chosen
            $sel.chosen({width: '100%', placeholder_text_multiple: '请选择用户组'});
            // 回填已选中的用户组(需在chosen初始化后通过updated触发)
            if (selectedCodes) {
                var codes = selectedCodes.split(',');
                $sel.val(codes);
                $sel.trigger('chosen:updated');
            }
        },
        error: function() {
            layer.msg("加载用户组列表失败");
            $sel.chosen({width: '100%', placeholder_text_multiple: '请选择用户组'});
        }
    });
}

/**
 * 回填流程配置到右侧面板
 */
function fillFlowConfig() {
    $('#flow_name').val(definitionCache.name || '');
    $('#flow_code').val(definitionCache.code || '');
    $('#flow_category').val(definitionCache.category || 'approval');
    $('#flow_event_code').val(definitionCache.event_code || '');
    $('#flow_callback_url').val(definitionCache.callback_url || '');
    $('#flow_skip_account').val(definitionCache.skip_account || '');
    $('#flow_description').val(definitionCache.description || '');
    // 加载产品列表,完成后再加载用户组(确保产品值已回填)
    var productCode = definitionCache.product_code || '';
    var userGroupCodes = definitionCache.user_group_codes || '';
    loadProductList(function() {
        loadUserGroupList(productCode, userGroupCodes);
    });
    // 回填参数配置
    flowParams = definitionCache.params_config ? (typeof definitionCache.params_config === 'string' ? JSON.parse(definitionCache.params_config) : definitionCache.params_config) : [];
    renderFlowParams();
}

/**
 * 保存流程级别配置(含BPMN XML)
 */
function saveFlowConfig() {
    if (!bpmnModeler) return;

    var name = $('#flow_name').val();
    var code = $('#flow_code').val();

    if (!name) {
        layer.msg("流程名称不能为空");
        return;
    }
    if (!code) {
        layer.msg("流程编码不能为空");
        return;
    }

    // 收集参数配置
    collectFlowParams();
    var paramsJson = JSON.stringify(flowParams);

    // 收集用户组多选值(逗号分隔)
    var selectedGroups = $('#flow_user_group_codes').val() || [];
    var userGroupCodes = selectedGroups.join(',');

    bpmnModeler.saveXML({format: true}).then(function(result) {
        var xml = result.xml;

        $.ajax({
            url: server_context + "/bpm_definition_save",
            data: {
                id: currentDiagramId || '',
                name: name,
                code: code,
                category: $('#flow_category').val(),
                description: $('#flow_description').val(),
                xml_content: xml,
                event_code: $('#flow_event_code').val(),
                callback_url: $('#flow_callback_url').val(),
                skip_account: $('#flow_skip_account').val(),
                product_code: $('#flow_product_code').val(),
                user_group_codes: userGroupCodes,
                params_config: paramsJson
            },
            type: "post",
            dataType: "json",
            success: function(data) {
                if (data.code == '200') {
                    currentDiagramId = data.result;

                    // 保存成功后,将暂存的节点配置一并提交到后端
                    var cachedConfigs = [];
                    var cachedKeys = Object.keys(nodeConfigCache);
                    for (var i = 0; i < cachedKeys.length; i++) {
                        var cfg = nodeConfigCache[cachedKeys[i]];
                        if (cfg.node_type === 'bpmn:SequenceFlow') continue;
                        cfg.definition_id = currentDiagramId;
                        cachedConfigs.push(cfg);
                    }
                    if (cachedConfigs.length > 0) {
                        $.ajax({
                            url: server_context + "/bpm_node_config_batch_save",
                            data: {
                                definition_id: currentDiagramId,
                                node_configs: JSON.stringify(cachedConfigs)
                            },
                            type: "post",
                            async: false,
                            dataType: "json"
                        });
                    }
                    nodeConfigCache = {};
                    loadAllNodeConfigs(currentDiagramId);

                    layer.msg("流程配置保存成功");
                    // 同步缓存
                    definitionCache = {
                        name: name,
                        code: code,
                        category: $('#flow_category').val(),
                        description: $('#flow_description').val(),
                        event_code: $('#flow_event_code').val(),
                        callback_url: $('#flow_callback_url').val(),
                        skip_account: $('#flow_skip_account').val(),
                        product_code: $('#flow_product_code').val(),
                        user_group_codes: userGroupCodes,
                        params_config: flowParams
                    };
                    setStatus('已保存');
                } else {
                    layer.msg(data.msg || "保存失败");
                }
            },
            error: function() {
                layer.msg("保存失败");
            }
        });
    }).catch(function(err) {
        console.error('获取XML失败:', err);
        layer.msg("保存失败");
    });
}

// ==================== 参数配置 ====================

/**
 * 添加流程参数
 */
function addFlowParam() {
    flowParams.push({
        name: '',
        type: 'string',
        label: '',
        required: false,
        default_value: '',
        remark: ''
    });
    renderFlowParams();
}

/**
 * 删除流程参数
 */
function removeFlowParam(index) {
    flowParams.splice(index, 1);
    renderFlowParams();
}

/**
 * 渲染参数列表
 */
function renderFlowParams() {
    var $container = $('#flow_params_list');
    $container.empty();

    if (flowParams.length === 0) {
        $container.html('<div style="color:#c0c0c0;font-size:12px;text-align:center;padding:6px;">暂无参数</div>');
        return;
    }

    // 紧凑表头
    var html = '<div class="param-table-header">' +
        '<span class="ph-name">参数名</span>' +
        '<span class="ph-type">类型</span>' +
        '<span class="ph-label">显示名</span>' +
        '<span class="ph-req">必填</span>' +
        '<span class="ph-act"></span>' +
        '</div>';

    for (var i = 0; i < flowParams.length; i++) {
        var p = flowParams[i];
        var hasDetail = (p.default_value || p.remark);
        html += '<div class="param-item" data-index="' + i + '">' +
            '<div class="param-row">' +
            '<input type="text" class="param-name" placeholder="name" value="' + (p.name || '') + '">' +
            '<select class="param-type">' +
            '<option value="string"' + (p.type === 'string' ? ' selected' : '') + '>String</option>' +
            '<option value="number"' + (p.type === 'number' ? ' selected' : '') + '>Number</option>' +
            '<option value="boolean"' + (p.type === 'boolean' ? ' selected' : '') + '>Bool</option>' +
            '<option value="date"' + (p.type === 'date' ? ' selected' : '') + '>Date</option>' +
            '<option value="object"' + (p.type === 'object' ? ' selected' : '') + '>Object</option>' +
            '</select>' +
            '<input type="text" class="param-label" placeholder="显示名" value="' + (p.label || '') + '">' +
            '<label class="param-required"><input type="checkbox"' + (p.required ? ' checked' : '') + '></label>' +
            '<span class="param-actions">' +
            '<button type="button" class="btn btn-link btn-xs param-toggle" onclick="toggleParamDetail(' + i + ')" title="展开详情"><i class="fa fa-chevron-' + (hasDetail ? 'down' : 'right') + '"></i></button>' +
            '<button type="button" class="btn btn-link btn-xs param-del" onclick="removeFlowParam(' + i + ')" title="删除"><i class="fa fa-times text-danger"></i></button>' +
            '</span>' +
            '</div>' +
            '<div class="param-detail" style="display:' + (hasDetail ? 'block' : 'none') + ';">' +
            '<input type="text" class="param-default" placeholder="默认值" value="' + (p.default_value || '') + '" data-field="default_value">' +
            '<input type="text" class="param-remark" placeholder="备注" value="' + (p.remark || '') + '" data-field="remark">' +
            '</div>' +
            '</div>';
    }
    $container.append(html);
}

/**
 * 从UI收集参数数据到flowParams
 */
function collectFlowParams() {
    $('#flow_params_list .param-item').each(function() {
        var index = parseInt($(this).data('index'));
        if (isNaN(index) || index >= flowParams.length) return;

        flowParams[index].name = $(this).find('.param-name').val() || '';
        flowParams[index].type = $(this).find('.param-type').val() || 'string';
        flowParams[index].label = $(this).find('.param-label').val() || '';
        flowParams[index].required = $(this).find('.param-required input').is(':checked');
        flowParams[index].default_value = $(this).find('.param-default').val() || '';
        flowParams[index].remark = $(this).find('.param-remark').val() || '';
    });
    // 过滤掉参数名为空的
    flowParams = flowParams.filter(function(p) { return p.name; });
}

/**
 * 展开/折叠参数详情
 */
function toggleParamDetail(index) {
    var $item = $('#flow_params_list .param-item[data-index="' + index + '"]');
    var $detail = $item.find('.param-detail');
    var $icon = $item.find('.param-toggle i');

    if ($detail.is(':visible')) {
        $detail.slideUp(150);
        $icon.removeClass('fa-chevron-down').addClass('fa-chevron-right');
    } else {
        $detail.slideDown(150);
        $icon.removeClass('fa-chevron-right').addClass('fa-chevron-down');
    }
}

/**
 * 渲染可用参数提示(连线条件表达式中显示)
 */
function renderAvailableParams() {
    var $container = $('#prop_available_params');
    $container.empty();

    collectFlowParams();

    if (flowParams.length === 0) {
        $container.html('<span class="no-params">暂无参数,请在流程配置中添加</span>');
        return;
    }

    for (var i = 0; i < flowParams.length; i++) {
        var p = flowParams[i];
        var label = p.label || p.name;
        var typeHint = p.type === 'number' ? 'N' : p.type === 'boolean' ? 'B' : p.type === 'date' ? 'D' : 'S';
        $container.append('<span class="param-tag" title="' + (p.remark || '') + '" onclick="insertParamToExpr(\'' + p.name + '\')">${' + p.name + '} <small>(' + label + ')</small></span> ');
    }
}

/**
 * 点击参数标签插入到条件表达式输入框
 */
function insertParamToExpr(paramName) {
    var $input = $('#prop_condition_expr');
    var val = $input.val();
    var expr = '${' + paramName + '}';
    if (val.indexOf(expr) < 0) {
        $input.val(val + (val ? ' ' : '') + expr);
    }
}

// ==================== 页面初始化 ====================
$(document).ready(function() {
    initBpmnModeler();
    initResizer();
    // 初始化加载产品列表
    loadProductList();
    // 初始化加载审批事件编码列表
    loadEventCodeList();
    // 产品下拉框变更时重新加载用户组
    $('#flow_product_code').on('change', function() {
        var productCode = $(this).val();
        loadUserGroupList(productCode, '');
    });
    // 如果URL中带有id参数,自动加载对应流程
    var urlParams = new URLSearchParams(window.location.search);
    var loadId = urlParams.get('id');
    if (loadId) {
        currentDiagramId = loadId;
        // 统一通过一次请求加载流程详情,再回填和渲染画布
        $.ajax({
            url: server_context + "/bpm_definition_detail",
            data: { id: loadId },
            type: "post",
            dataType: "json",
            success: function(data) {
                if (data.code == '200' && data.result) {
                    var info = data.result;
                    // 设置流程定义缓存
                    definitionCache = {
                        name: info.name || '',
                        code: info.code || '',
                        category: info.category || 'approval',
                        description: info.description || '',
                        event_code: info.event_code || '',
                        callback_url: info.callback_url || '',
                        skip_account: info.skip_account || '',
                        product_code: info.product_code || '',
                        user_group_codes: info.user_group_codes || '',
                        params_config: info.params_config || '[]'
                    };
                    // 加载XML到画布
                    if (info.xml_content) {
                        loadDiagramXml(info.xml_content);
                    }
                    // 回填流程配置
                    fillFlowConfig();
                    // 加载所有节点配置
                    loadAllNodeConfigs(loadId);
                }
            }
        });
    }
});

// ==================== 面板拖拽调整宽度 ====================

/**
 * 初始化右侧面板拖拽分隔条
 */
function initResizer() {
    var $resizer = $('#bpmn-resizer');
    var $panel = $('#bpmn-properties-panel');
    var $canvas = $('#bpmn-canvas');
    var $wrapper = $('#bpmn-designer-wrapper');
    var isDragging = false;

    $resizer.on('mousedown', function(e) {
        isDragging = true;
        $resizer.addClass('dragging');
        // 阻止iframe捕获事件
        $('body').css('user-select', 'none');
        e.preventDefault();
    });

    $(document).on('mousemove', function(e) {
        if (!isDragging) return;

        var wrapperOffset = $wrapper.offset().left;
        var wrapperWidth = $wrapper.width();
        var panelWidth = wrapperOffset + wrapperWidth - e.clientX;

        // 限制面板宽度范围: 250 ~ 600
        var minWidth = 250;
        var maxWidth = 600;
        panelWidth = Math.max(minWidth, Math.min(maxWidth, panelWidth));

        $panel.css('width', panelWidth + 'px');
        $canvas.css('right', panelWidth + 'px');
        $resizer.css('right', panelWidth + 'px');
    });

    $(document).on('mouseup', function() {
        if (isDragging) {
            isDragging = false;
            $resizer.removeClass('dragging');
            $('body').css('user-select', '');
            // 通知 bpmn-js 画布尺寸变化
            if (bpmnModeler) {
                try {
                    var canvas = bpmnModeler.get('canvas');
                    canvas.resized();
                } catch(e) {
                    // 忽略
                }
            }
        }
    });
}
