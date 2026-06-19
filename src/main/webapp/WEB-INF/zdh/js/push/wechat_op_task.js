(function(document, window, $) {

  (function() {
      var height = 400;
      if($(document.body).height()*0.8 > height){
          height = $(document.body).height()*0.8
      }
      $('#exampleTableEvents').attr("data-height", height);

      // 新增按钮
      $('#add').click(function () {
          parent.layer.open({
              type: 2,
              title: '运营任务配置',
              shadeClose: false,
              resize: true,
              fixed: false,
              maxmin: true,
              shade: 0.1,
              area : ['100%', '100%'],
              content: server_context+"/wechat_op_task_add_index?id=-1",
              end : function () {
                  $('#exampleTableEvents-table').bootstrapTable('destroy');
                  $('#exampleTableEvents').bootstrapTable('refresh', {
                      url: server_context+"/wechat_op_task_list_by_page?"+$("#wechat_op_task_form").serialize()+"&tm="+new Date(),
                      contentType: "application/json;charset=utf-8",
                      dataType: "json"
                  });
              }
          });
      });

      // 删除按钮
      $('#remove').click(function () {
        var rows = $("#exampleTableEvents").bootstrapTable('getSelections');
        if (rows.length == 0) {
            layer.msg("请先选择要删除的记录!");
            return;
        } else {
            layer.confirm('是否删除选中的运营任务记录？', {
                btn: ['确定','取消']
            }, function(index){
                var ids = new Array();
                $(rows).each(function() { ids.push(this.id); });
                deleteMs(ids);
                layer.close(layer.index);
            }, function(){});
        }
    });

      function deleteMs(ids) {
          $.ajax({
              url : server_context+"/wechat_op_task_delete",
              data : "ids=" + ids,
              type : "post",
              dataType : "json",
              success : function(data) {
                  if(data.code != '200'){
                      console.error(data.msg);
                      parent.layer.msg("执行失败");
                      return ;
                  }
                  parent.layer.msg("执行成功");
                  $('#exampleTableEvents').bootstrapTable('refresh', {
                      url: server_context+"/wechat_op_task_list_by_page?"+$("#wechat_op_task_form").serialize(),
                      contentType: "application/json;charset=utf-8",
                      dataType: "json"
                  });
              },
              error: function (data) { console.info("error: " + data.responseText); }
          });
      }

      // 行操作事件
      window.operateEvents = {
          'click #edit': function (e, value, row, index) {
              top.layer.open({
                  type: 2,
                  title: '运营任务配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['100%', '100%'],
                  content: server_context+"/wechat_op_task_add_index?id="+row.id,
                  end:function () {
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url: server_context+"/wechat_op_task_list_by_page?"+$("#wechat_op_task_form").serialize(),
                          contentType: "application/json;charset=utf-8",
                          dataType: "json"
                      });
                  }
              });
          },
          'click #copy': function (e, value, row, index) {
              top.layer.open({
                  type: 2,
                  title: '运营任务配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['100%', '100%'],
                  content: server_context+"/wechat_op_task_add_index?id="+row.id+"&is_copy=true",
                  end:function () {
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url: server_context+"/wechat_op_task_list_by_page?"+$("#wechat_op_task_form").serialize(),
                          contentType: "application/json;charset=utf-8",
                          dataType: "json"
                      });
                  }
              });
          },
          'click #del': function (e, value, row, index) {
              layer.confirm('是否删除该条运营任务记录？', {
                  btn: ['确定','取消']
              }, function(index){
                  var ids = new Array();
                  ids.push(row.id);
                  deleteMs(ids);
                  layer.close(layer.index)
              }, function(){});
          },
      };

      // 操作列格式化
      function operateFormatter(value, row, index) {
          var edit_class = "btn btn-outline btn-sm "+ get_edit_class(row);
          var copy_class = "btn btn-outline btn-sm "+ get_edit_class(row);
          var del_class = "btn btn-outline btn-sm "+ get_del_class(row);
          return [
              '<div class="btn-group" id="exampleTableEventsToolbar" role="group">',
              ' <button id="edit" name="edit" type="button" class="'+edit_class+'" title="更新"><i class="glyphicon glyphicon-edit" aria-hidden="true"></i></button>',
              ' <button id="copy" name="copy" type="button" class="'+copy_class+'" title="复制"><i class="glyphicon glyphicon-copyright-mark" aria-hidden="true"></i></button>',
              ' <button id="del" name="del" type="button" class="'+del_class+'" title="删除"><i class="glyphicon glyphicon-trash" aria-hidden="true"></i></button>',
              '</div>'
          ].join('');
      }

      // 状态格式化
      function statusFormatter(value, row, index) {
          var map = {'0':'<span class="label label-primary">待执行</span>',
                     '1':'<span class="label label-info">执行中</span>',
                     '2':'<span class="label label-warning">已暂停</span>',
                     '3':'<span class="label label-success">已完成</span>'};
          return map[value] || value;
      }

      // 下次执行时间格式化
      function nextExecFormatter(value, row, index) {
          if (!value || value == '') return '-';
          var d = new Date(value);
          var y = d.getFullYear(), m = ('0'+(d.getMonth()+1)).slice(-2), day = ('0'+d.getDate()).slice(-2);
          var h = ('0'+d.getHours()).slice(-2), min = ('0'+d.getMinutes()).slice(-2), sec = ('0'+d.getSeconds()).slice(-2);
          return y+'-'+m+'-'+day+' '+h+':'+min+':'+sec;
      }

      // 时间通用格式化
      function getMyDate(str){
          var oDate = new Date(str),
              oYear = oDate.getFullYear(),
              oMonth = oDate.getMonth()+1,
              oDay = oDate.getDate(),
              oHour = oDate.getHours(),
              oMin = oDate.getMinutes(),
              oSen = oDate.getSeconds(),
              oTime = oYear +'-'+ getzf(oMonth) +'-'+ getzf(oDay) +" "+getzf(oHour)+":"+getzf(oMin)+":"+getzf(oSen);
          return oTime;
      };

      function getzf(num){
          if(parseInt(num) < 10){ num = '0' + num; }
          return num;
      }

      // 初始化表格
      $('#exampleTableEvents').bootstrapTable('destroy').bootstrapTable({
          method: "POST",
          dataType: 'json',
          url: "",
          search: true,
          pagination: true,
          showRefresh: true,
          showToggle: true,
          showColumns: true,
          sidePagination: "server",
          pageNumber: 1,
          pageSize: 10,
          iconSize: 'outline',
          toolbar: '#exampleTableEventsToolbar',
          icons: {
              refresh: 'glyphicon-repeat',
              toggle: 'glyphicon-list-alt',
              columns: 'glyphicon-list'
          },
          queryParams: function (params) {
              loadIndex = layer.load(1);
              return { limit: params.limit, offset: params.offset };
          },
          responseHandler: res => {
              layer.close(loadIndex);
              layer.msg(res.msg);
              return { "total": res.result.total, "rows": res.result.rows };
          },
          columns: [
              { checkbox: true, field:'state', sortable:false },
              { field: 'task_name', title: '任务名称', sortable:false },
              { field: 'product_code', title: '产品Code', sortable:false },
              { field: 'wechat_channel', title: '服务号', sortable:false },
              { field: 'template_id', title: '推送模板', sortable:false },
              { field: 'cron_expression', title: 'Cron表达式', sortable:false,
                formatter: function(v,r,i){ return '<code>'+v+'</code>'; } },
              { field: 'next_exec_time', title: '下次执行时间', sortable:true,
                formatter: nextExecFormatter },
              { field: 'status', title: '状态', sortable:false,
                formatter: statusFormatter },
              { field: 'owner', title: 'Owner', sortable:false },
              { field: 'create_time', title: '创建时间', sortable:true,
                formatter: function(v){ return getMyDate(v); } },
              { field: 'update_time', title: '更新时间', sortable:false,
                formatter: function(v){ return getMyDate(v); } },
              { field: 'operate', title: '操作', events: operateEvents, width:150,
                formatter: operateFormatter }
          ]
      });

  })();
})(document, window, jQuery);
