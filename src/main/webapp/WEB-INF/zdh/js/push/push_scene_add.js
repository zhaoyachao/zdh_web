(function(document, window, $) {

  (function() {

      function getUrlParam(name) {
          var reg = new RegExp("(^|&)" + name + "=([^&]*)(&|$)", "i");
          var r = window.location.search.substr(1).match(reg);
          if (r != null) return unescape(r[2]);
          return null;
      }

      var id = getUrlParam('id');
      var isEdit = (id != '-1' && id != null);

      // 加载推送模版列表(在配置区域可见时初始化，确保chosen宽度正确)
      loadTemplateSelect();

      // chosen组件初始化完成后再切换显示区域
      if (isEdit) {
          $('#update_scene').show();
          $('#save_scene').hide();
          // 编辑模式下隐藏场景选择，直接显示配置区域
          $('#scene_select_area').hide();
          loadSceneData(id);
      } else {
          $('#update_scene').hide();
          $('#save_scene').show();
          // 新增模式：chosen已初始化完成，隐藏配置区域
          $('#scene_config_area').hide();
      }

      // ========== Cron表达式辅助函数(定义在HTML全局script中) ==========
      // syncCronToInput, applyCron, analysisCron 在HTML页面的全局<script>中定义

      // 选择场景
      window.selectScene = function(el) {
          // 移除其他选中状态
          $('.scene-card').removeClass('selected');
          $(el).addClass('selected');

          var sceneType = $(el).data('scene-type');
          $('#scene_type').val(sceneType);
          $('#selected_scene_name').text($(el).find('h4').text());

          // 隐藏场景选择，显示配置区域
          $('#scene_select_area').hide();
          $('#scene_config_area').show();

          // 根据场景类型显示/隐藏特定配置
          if (sceneType === 'file_push') {
              $('#file_push_section').show();
          } else {
              $('#file_push_section').hide();
          }
      };

      // 返回场景选择
      window.backToSelect = function() {
          $('#scene_select_area').show();
          $('#scene_config_area').hide();
      };

      // 文件上传
      window.uploadFile = function(input) {
          var file = input.files[0];
          if (!file) return;

          var formData = new FormData();
          formData.append('file', file);
          formData.append('directory', 'push_scene');

          $.ajax({
              url: server_context + '/file/upload',
              type: 'POST',
              data: formData,
              processData: false,
              contentType: false,
              success: function(data) {
                  if (data.code == '200') {
                      $('#file_token').val(data.result.fileToken);
                      $('#file_url').val(data.result.url);
                      $('#file_name').text(data.result.originalName);
                      var sizeKB = (parseInt(data.result.fileSize) / 1024).toFixed(1);
                      $('#file_size').text(sizeKB + ' KB');
                      $('#file_info').show();
                      $('#file_upload_area').hide();
                      layer.msg("文件上传成功");
                  } else {
                      layer.msg("文件上传失败：" + (data.msg || ''));
                  }
              },
              error: function() {
                  layer.msg("文件上传失败");
              }
          });
      };

      // 移除已上传文件
      window.removeFile = function() {
          var fileToken = $('#file_token').val();
          if (fileToken) {
              $.ajax({
                  url: server_context + '/file/delete',
                  type: 'POST',
                  data: 'fileToken=' + fileToken,
                  success: function() {
                      // ignore
                  }
              });
          }
          $('#file_token').val('');
          $('#file_url').val('');
          $('#file_input').val('');
          $('#file_info').hide();
          $('#file_upload_area').show();
      };

      // ========== 加载推送模版下拉(参考wechat_op_task_add_index) ==========
      var templateOptions = [];
      var templateChosenInited = false;
      function loadTemplateSelect(product_code) {
          $.ajax({
              url: server_context + "/push_template_list",
              type: "post",
              async: false,
              data: { product_code: product_code || '' },
              dataType: "json",
              success: function(data) {
                  if (data.code == '200' && data.result) {
                      templateOptions = data.result;
                      var $sel = $('#template_id');
                      $sel.empty().append('<option value="">请选择推送模板</option>');
                      for (var i = 0; i < templateOptions.length; i++) {
                          var t = templateOptions[i];
                          var displayText = t.template_name || t.template_id || '';
                          if (t.template_id && t.template_name) {
                              displayText = t.template_name + ' (' + t.template_id + ')';
                          }
                          $sel.append('<option value="' + t.template_id + '">' + displayText + '</option>');
                      }
                      if (!templateChosenInited) {
                          $sel.chosen();
                          templateChosenInited = true;
                      } else {
                          $sel.trigger("chosen:updated");
                      }
                  } else {
                      templateOptions = [];
                      var $sel = $('#template_id');
                      $sel.empty().append('<option value="">请选择推送模板</option>');
                      if (!templateChosenInited) {
                          $sel.chosen();
                          templateChosenInited = true;
                      } else {
                          $sel.trigger("chosen:updated");
                      }
                  }
              },
              error: function() {
                  templateOptions = [];
                  var $sel = $('#template_id');
                  $sel.empty().append('<option value="">请选择推送模板</option>');
                  if (!templateChosenInited) {
                      $sel.chosen();
                      templateChosenInited = true;
                  } else {
                      $sel.trigger("chosen:updated");
                  }
              }
          });
      }

      // 模版选择变化时，解析参数
      $(document).on('change', '#template_id', function() {
          var templateId = $(this).val();
          if (!templateId) {
              $('#params_container').html('<p style="color:#999;padding:10px;">请先选择推送模版，参数将自动解析生成</p>');
              return;
          }
          // 从templateOptions中找到对应模版，解析config中的参数
          var tpl = null;
          for (var i = 0; i < templateOptions.length; i++) {
              if (String(templateOptions[i].template_id) === String(templateId)) {
                  tpl = templateOptions[i];
                  break;
              }
          }
          if (!tpl) return;
          generateParamInputs(tpl);
      });

      // ========== 解析模版config生成参数输入框 ==========
      function generateParamInputs(tpl) {
          var paramNames = [];
          var configObj = null;

          // 优先从config JSON字符串解析(数据库字段，保证有序列化)
          if (tpl.config) {
              try {
                  configObj = (typeof tpl.config === 'string') ? JSON.parse(tpl.config) : tpl.config;
              } catch(e) {
                  console.error("[push_scene] 解析模版config失败", e, tpl.config);
              }
          }

          // 如果config为空，尝试从configMap解析(如果后端有返回)
          if (!configObj && tpl.configMap) {
              configObj = tpl.configMap;
          }

          if (configObj) {
              for (var key in configObj) {
                  if (!configObj.hasOwnProperty(key)) continue;
                  var channel = configObj[key];
                  if (channel && channel.params) {
                      var pStr = channel.params;
                      // params可能是逗号分隔字符串或数组
                      var pArr = (typeof pStr === 'string') ? pStr.split(',') : (Array.isArray(pStr) ? pStr : []);
                      for (var p = 0; p < pArr.length; p++) {
                          var pname = String(pArr[p]).trim();
                          if (pname && paramNames.indexOf(pname) === -1) {
                              paramNames.push(pname);
                          }
                      }
                  }
              }
          }

          console.log("[push_scene] 模版参数解析结果:", tpl.template_id, "config:", tpl.config ? "有" : "无", "configMap:", tpl.configMap ? "有" : "无", "paramNames:", paramNames);

          var html = '';
          if (paramNames.length === 0) {
              html = '<p style="color:#999;padding:10px;">该模版没有配置参数</p>';
          } else {
              for (var i = 0; i < paramNames.length; i++) {
                  html += '<div class="form-group">' +
                      '<label class="col-sm-2 control-label">' + paramNames[i] + '</label>' +
                      '<div class="col-sm-8">' +
                      '<input type="text" class="form-control param-input" data-param-name="' + paramNames[i] + '" placeholder="请输入 ' + paramNames[i] + ' 的默认值">' +
                      '</div></div>';
              }
          }
          $('#params_container').html(html);
      }

      // 收集参数值
      function collectParamValues() {
          var params = {};
          $('.param-input').each(function() {
              var name = $(this).data('param-name');
              var val = $(this).val();
              if (name) {
                  params[name] = val;
              }
          });
          return JSON.stringify(params);
      }

      // 回填参数值
      function fillParamValues(paramsJson) {
          if (!paramsJson) return;
          try {
              var params = (typeof paramsJson === 'string') ? JSON.parse(paramsJson) : paramsJson;
              $('.param-input').each(function() {
                  var name = $(this).data('param-name');
                  if (name && params[name] !== undefined) {
                      $(this).val(params[name]);
                  }
              });
          } catch(e) {
              console.error("解析参数值失败", e);
          }
      }

      // ========== 加载场景数据(编辑模式) ==========
      var isLoadingSceneData = false;
      function loadSceneData(id) {
          $.ajax({
              url: server_context + "/push_scene_detail",
              data: "id=" + id,
              type: "post",
              dataType: "json",
              success: function(data) {
                  if (data.code == '200') {
                      var scene = data.result;
                      $('#id').val(scene.id);
                      $('#scene_code').val(scene.scene_code);
                      $('#scene_name').val(scene.scene_name);
                      $('#scene_type').val(scene.scene_type);
                      $('#description').val(scene.description);
                      $('#status').val(scene.status);

                      // 标记正在加载场景数据，防止product_callback清空参数
                      isLoadingSceneData = true;

                      // 产品回填 + 按产品重新加载模版列表
                      $('#product_code').val(scene.product_code);
                      $('#product_code').trigger("chosen:updated");
                      // 按产品过滤重新加载模版，确保模版列表正确
                      loadTemplateSelect(scene.product_code);

                      // 已选场景名称
                      var sceneTypeMap = {'file_push': '文件推送'};
                      $('#selected_scene_name').text(sceneTypeMap[scene.scene_type] || scene.scene_type);

                      // 场景类型相关显示
                      if (scene.scene_type === 'file_push') {
                          $('#file_push_section').show();
                      }

                      // 解析scene_config
                      if (scene.scene_config) {
                          try {
                              var config = JSON.parse(scene.scene_config);
                              $('#cron_expression').val(config.cron_expression || '');

                              // 编辑模式：反解析cron到生成器UI
                              if(config.cron_expression){
                                  setTimeout(function(){ analysisCron(); }, 500);
                              }

                              // 模版回填
                              if (config.template_id) {
                                  $('#template_id').val(config.template_id);
                                  $('#template_id').trigger("chosen:updated");
                                  // 在templateOptions中查找模版
                                  var tpl = null;
                                  for (var i = 0; i < templateOptions.length; i++) {
                                      // 兼容类型差异(String vs Number)
                                      if (String(templateOptions[i].template_id) === String(config.template_id)) {
                                          tpl = templateOptions[i];
                                          break;
                                      }
                                  }
                                  console.log("[push_scene] 编辑回填: template_id=" + config.template_id,
                                      "找到模版:", !!tpl,
                                      "templateOptions数量:", templateOptions.length);
                                  if (tpl) {
                                      generateParamInputs(tpl);
                                      // 回填参数值
                                      if (config.template_params) {
                                          setTimeout(function(){ fillParamValues(config.template_params); }, 300);
                                      }
                                  } else {
                                      console.warn("[push_scene] 编辑回填: 未在templateOptions中找到模版", config.template_id);
                                      $('#params_container').html('<p style="color:#f00;padding:10px;">模版信息加载失败，请重新选择模版</p>');
                                  }
                              }

                              // 文件信息回填
                              if (config.file_token) {
                                  $('#file_token').val(config.file_token);
                                  $('#file_url').val(config.file_url || '');
                                  $('#file_name').text(config.file_name || '已上传文件');
                                  $('#file_size').text('');
                                  $('#file_info').show();
                                  $('#file_upload_area').hide();
                              }
                          } catch (e) {
                              console.error("[push_scene] 解析场景配置失败", e);
                          }
                      }

                      // 加载完成，恢复product_callback正常行为
                      isLoadingSceneData = false;
                  } else {
                      isLoadingSceneData = false;
                      layer.msg("加载场景数据失败：" + data.msg);
                  }
              },
              error: function(data) {
                  isLoadingSceneData = false;
                  console.info("error: " + data.responseText);
                  layer.msg("加载场景数据失败");
              }
          });
      }

      // ========== 保存/更新场景 ==========
      function saveScene() {
          var sceneCode = $('#scene_code').val();
          var sceneName = $('#scene_name').val();
          var productCode = $('#product_code').val();
          var sceneType = $('#scene_type').val();
          var description = $('#description').val();
          var status = $('#status').val();
          var cronExpression = $('#cron_expression').val();
          var templateId = $('#template_id').val();
          var fileToken = $('#file_token').val();
          var fileUrl = $('#file_url').val();

          // 校验
          if (!sceneCode || sceneCode.trim() == '') {
              layer.msg("场景编码不能为空"); return;
          }
          if (!sceneName || sceneName.trim() == '') {
              layer.msg("场景名称不能为空"); return;
          }
          if (!productCode) {
              layer.msg("请选择归属产品"); return;
          }
          if (!sceneType) {
              layer.msg("请选择推送场景"); return;
          }
          if (sceneType === 'file_push' && !fileToken) {
              layer.msg("请上传推送文件"); return;
          }
          if (!cronExpression || cronExpression.trim() == '') {
              layer.msg("执行表达式不能为空"); return;
          }
          if (!templateId) {
              layer.msg("请选择推送模版"); return;
          }

          // 收集参数值
          var templateParams = collectParamValues();

          // 构建scene_config JSON
          var configObj = {
              cron_expression: cronExpression,
              template_id: templateId,
              template_params: templateParams,
              file_token: fileToken,
              file_url: fileUrl,
              file_name: $('#file_name').text()
          };
          var sceneConfig = JSON.stringify(configObj);

          var formData = {
              'id': $('#id').val(),
              'scene_code': sceneCode,
              'scene_name': sceneName,
              'product_code': productCode,
              'scene_type': sceneType,
              'description': description,
              'status': status,
              'scene_config': sceneConfig
          };

          var url = server_context + "/push_scene_add";
          if (isEdit) {
              url = server_context + "/push_scene_update";
          }

          $.ajax({
              url: url,
              data: formData,
              type: "post",
              dataType: "json",
              success: function(data) {
                  if (data.code == '200') {
                      layer.msg(isEdit ? "更新成功" : "新增成功", {time: 1000}, function(){
                          closeCurrentTab();
                      });
                  } else {
                      layer.msg("保存失败：" + data.msg);
                  }
              },
              error: function(data) {
                  console.info("error: " + data.responseText);
                  layer.msg("保存失败");
              }
          });
      }

      // ========== 产品切换回调(重新加载模版列表) ==========
      window.product_callback = function() {
          var productCode = $('#product_code').val();
          loadTemplateSelect(productCode);
          // 编辑模式加载数据时不清空参数(由loadSceneData统一处理)
          if (!isLoadingSceneData) {
              $('#params_container').html('<p style="color:#999;padding:10px;">请先选择推送模版，参数将自动解析生成</p>');
          }
      };

      // ========== 关闭当前标签页(iframe内调用) ==========
      function closeCurrentTab() {
          var wpd = $(window.parent.document);
          var tabId = window.location.pathname + window.location.search;
          var $currentTab = wpd.find('.J_menuTab[data-id="' + tabId + '"]');

          if ($currentTab.length === 0) {
              // data-id可能包含server_context前缀，尝试模糊匹配
              wpd.find('.J_menuTab').each(function() {
                  if ($(this).data('id') && $(this).data('id').indexOf(window.location.pathname) !== -1) {
                      $currentTab = $(this);
                      return false;
                  }
              });
          }

          if ($currentTab.length > 0) {
              // 激活前一个或后一个标签页
              var $nextTab = $currentTab.next('.J_menuTab');
              var $prevTab = $currentTab.prev('.J_menuTab');
              if ($nextTab.length) {
                  $nextTab.addClass('active');
                  var nextId = $nextTab.data('id');
                  wpd.find('.J_mainContent .J_iframe[data-id="' + nextId + '"]').show().siblings('.J_iframe').hide();
              } else if ($prevTab.length) {
                  $prevTab.addClass('active');
                  var prevId = $prevTab.data('id');
                  wpd.find('.J_mainContent .J_iframe[data-id="' + prevId + '"]').show().siblings('.J_iframe').hide();
              }
              // 移除当前标签和iframe
              $currentTab.remove();
              wpd.find('.J_mainContent .J_iframe[data-id="' + tabId + '"]').remove();
              // 兼容模糊匹配的data-id
              wpd.find('.J_mainContent .J_iframe').each(function() {
                  if ($(this).data('id') && $(this).data('id').indexOf(window.location.pathname) !== -1) {
                      $(this).remove();
                      return false;
                  }
              });
          } else {
              window.close();
          }
      }

      // ========== 页面事件绑定 ==========
      $(document).ready(function() {
          $('#save_scene').on('click', function() {
              saveScene();
          });
          $('#update_scene').on('click', function() {
              saveScene();
          });
          $('#reset_scene').on('click', function() {
              removeFile();
          });
      });

  })();
})(document, window, jQuery);
