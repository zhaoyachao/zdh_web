function product_callback() {
    initPushChannel($('#product_code').val())
}

$('#push_server').chosen();

(function(document, window, $) {

  // 推送预算配置 新增/编辑
  // ------------------------------
  (function() {

      // 解析URL参数 id: -1为新增, 否则为 product_code|push_server
      var url = location.search; //这一条语句获取了包括问号开始到参数的最后，不包括前面的路径
      var params = url.substr(1);//去掉问号
      var pa = params.split("&");
      var s = new Object();
      for(var i = 0; i < pa.length; i ++){
          s[pa[i].split("=")[0]] = unescape(pa[i].split("=")[1]);
      }

      var isEdit = s['id'] == "1";
      var editProductCode = s['product_code'];
      var editPushServer = s['push_server'];
      var editChannelCode = s['channel_code'];

      if (isEdit) {
          // 编辑回填
          $.ajax({
              url: server_context + "/push_budget_detail",
              data: {product_code: editProductCode, push_server: editPushServer, channel_code: editChannelCode},
              type: "post",
              dataType: "json",
              success: function (data) {
                  if (data.code == "200" && data.result) {
                      var info = data.result;
                      $('#product_code').val(info.product_code);
                      $('#product_code').trigger("chosen:updated");
                      // 触发联动填充推送服务选项
                      $('#product_code').trigger("change");
                      $('#push_server').val(info.push_server);
                      $('#push_server').trigger("chosen:updated");

                      $('#channel_code').val(info.channel_code);
                      $('#channel_code').trigger("chosen:updated");

                      $('#budget_count').val(info.budget_count);
                      // 编辑态锁定主键字段（产品Code和推送服务为Redis主键，不可修改）
                      $('#product_code').prop("disabled", true).trigger("chosen:updated");
                      $('#push_server').prop("disabled", true).trigger("chosen:updated");
                      $('#update_dispatch_task').show();
                      $('#save_dispatch_task').hide();
                  } else {
                      parent.layer.msg(data.msg || "查询推送预算配置失败");
                  }
              },
              error: function (data) {
                  console.error("查询推送预算配置失败: " + data.responseText);
              }
          });
      } else {
          $('#update_dispatch_task').hide();
      }

      function buildData() {
          // 编辑态主键字段disabled，使用URL中解析的原值；新增态取下拉值
          var productCode = isEdit ? editProductCode : $('#product_code').val();
          var pushServer = isEdit ? editPushServer : $('#push_server').val();
          var channelCode = isEdit ? editChannelCode : $('#channel_code').val();
          var budgetCount = $('#budget_count').val();
          if (is_empty(productCode)) {
              parent.layer.msg("请选择产品Code");
              return null;
          }
          if (is_empty(pushServer)) {
              parent.layer.msg("请选择推送服务");
              return null;
          }
          if (is_empty(budgetCount) || parseInt(budgetCount) < 0) {
              parent.layer.msg("请输入大于0的预算条数");
              return null;
          }
          return {
              product_code: productCode,
              push_server: pushServer,
              channel_code: channelCode,
              budget_count: parseInt(budgetCount)
          };
      }

      $('#save_dispatch_task').click(function () {
          var data = buildData();
          if (!data) return;
          $.ajax({
              url: server_context + "/push_budget_add",
              data: data,
              type: "post",
              dataType: "json",
              success: function (data) {
                  if (data.code != "200") {
                      parent.layer.msg(data.msg || "新增失败");
                      return;
                  }
                  parent.layer.msg("新增成功");
                  closeLayer();
              },
              error: function (data) {
                  console.error("新增失败: " + data.responseText);
              }
          });
      });

      $('#update_dispatch_task').click(function () {
          var data = buildData();
          if (!data) return;
          $.ajax({
              url: server_context + "/push_budget_update",
              data: data,
              type: "post",
              dataType: "json",
              success: function (data) {
                  if (data.code != "200") {
                      parent.layer.msg(data.msg || "更新失败");
                      return;
                  }
                  parent.layer.msg("更新成功");
                  closeLayer();
              },
              error: function (data) {
                  console.error("更新失败: " + data.responseText);
              }
          });
      });

  })();
})(document, window, jQuery);
