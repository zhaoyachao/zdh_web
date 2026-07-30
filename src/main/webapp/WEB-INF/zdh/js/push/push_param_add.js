(function(document, window, $) {

  (function() {

      function getUrlParam(name) {
          var reg = new RegExp("(^|&)" + name + "=([^&]*)(&|$)", "i");
          var r = window.location.search.substr(1).match(reg);
          if (r != null) return unescape(r[2]);
          return null;
      }

      var id = getUrlParam('id');

      if (id != '-1' && id != null) {
          $('#update_dispatch_task').show();
          $('#save_dispatch_task').hide();
          loadParamData(id);
      }else{
          $('#update_dispatch_task').hide();
          $('#save_dispatch_task').show();
      }

      function loadParamData(id) {
          $.ajax({
              url: server_context + "/push_param_detail",
              data: "id=" + id,
              type: "post",
              dataType: "json",
              success: function(data) {
                  if (data.code == '200') {
                      var param = data.result;
                      $('#id').val(param.id);
                      $('#product_code').val(param.product_code);
                      $('#product_code').trigger("chosen:updated");
                      $('#param_code').val(param.param_code);
                      $('#param_name').val(param.param_name);
                      $('#param_type').val(param.param_type);
                      $('#param_value').val(param.param_value);
                      $('#description').val(param.description);
                  } else {
                      layer.msg("加载参数失败：" + data.msg);
                  }
              },
              error: function(data) {
                  console.info("error: " + data.responseText);
                  layer.msg("加载参数失败");
              }
          });
      }

      function saveParam() {
          var id = $('#id').val();
          var productCode = $('#product_code').val();
          var paramCode = $('#param_code').val();
          var paramName = $('#param_name').val();
          var paramType = $('#param_type').val();
          var paramValue = $('#param_value').val();
          var description = $('#description').val();

          if (!paramCode || paramCode.trim() == '') {
              layer.msg("参数编码不能为空");
              return;
          }

          if (!paramName || paramName.trim() == '') {
              layer.msg("参数名称不能为空");
              return;
          }

          var formData = {
              'id': id,
              'product_code': productCode,
              'param_code': paramCode,
              'param_name': paramName,
              'param_type': paramType,
              'param_value': paramValue,
              'description': description
          };
          var url = server_context + "/push_param_add";
          if(!is_empty(id)){
              url = server_context + "/push_param_update";
          }

          $.ajax({
              url: url,
              data: formData,
              type: "post",
              dataType: "json",
              success: function(data) {
                  if (data.code == '200') {
                      layer.msg("保存成功");
                      setTimeout(function() {
                          var index = parent.layer.getFrameIndex(window.name);
                          parent.layer.close(index);
                      }, 1000);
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

      // 页面加载完成后绑定事件
      $(document).ready(function() {
          $('#push_param_add_form').on('click', '.btn-primary', function() {
              saveParam();
          });
      });

  })();
})(document, window, jQuery);
