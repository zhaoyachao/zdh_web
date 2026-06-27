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
              title: '地图围栏配置',
              shadeClose: false,
              resize: true,
              fixed: false,
              maxmin: true,
              shade: 0.1,
              area : ['100%', '100%'],
              content: server_context+"/geofence_add_index?id=-1",
              end : function () {
                  $('#exampleTableEvents-table').bootstrapTable('destroy');
                  $('#exampleTableEvents').bootstrapTable('refresh', {
                      url: server_context+"/geofence_list_by_page?"+$("#geofence_form").serialize()+"&tm="+new Date(),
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
            layer.confirm('是否删除选中的围栏任务？', {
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
              url : server_context+"/geofence_delete",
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
                      url: server_context+"/geofence_list_by_page?"+$("#geofence_form").serialize(),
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
                  title: '地图围栏配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['100%', '100%'],
                  content: server_context+"/geofence_add_index?id="+row.id,
                  end:function () {
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url: server_context+"/geofence_list_by_page?"+$("#geofence_form").serialize(),
                          contentType: "application/json;charset=utf-8",
                          dataType: "json"
                      });
                  }
              });
          },
          'click #copy': function (e, value, row, index) {
              top.layer.open({
                  type: 2,
                  title: '地图围栏配置（复制）',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['100%', '100%'],
                  content: server_context+"/geofence_add_index?id="+row.id+"&is_copy=true",
                  end:function () {
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url: server_context+"/geofence_list_by_page?"+$("#geofence_form").serialize(),
                          contentType: "application/json;charset=utf-8",
                          dataType: "json"
                      });
                  }
              });
          },
          'click #del': function (e, value, row, index) {
              layer.confirm('是否删除该条围栏任务？', {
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
              ' <button id="edit" name="edit" type="button" class="'+edit_class+'" title="编辑"><i class="glyphicon glyphicon-edit" aria-hidden="true"></i></button>',
              ' <button id="copy" name="copy" type="button" class="'+copy_class+'" title="复制"><i class="glyphicon glyphicon-copyright-mark" aria-hidden="true"></i></button>',
              ' <button id="del" name="del" type="button" class="'+del_class+'" title="删除"><i class="glyphicon glyphicon-trash" aria-hidden="true"></i></button>',
              '</div>'
          ].join('');
      }

      // 围栏类型格式化
      function fenceTypeFormatter(value, row, index) {
          var map = {
              'adcode': '<span class="label label-primary"><i class="fa fa-map-marker"></i> 行政区划</span>',
              'polygon': '<span class="label label-success"><i class="fa fa-draw-polygon"></i> 坐标多边形</span>',
              'circle': '<span class="label label-warning"><i class="fa fa-circle-o"></i> 圆形</span>'
          };
          return map[value] || value;
      }

      // 状态格式化
      function statusFormatter(value, row, index) {
          return value === '0'
              ? '<span class="label label-primary">启用</span>'
              : '<span class="label label-default">停用</span>';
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
              oTime = oYear+'-'+getzf(oMonth)+'-'+getzf(oDay)+" "+getzf(oHour)+":"+getzf(oMin)+":"+getzf(oSen);
          return oTime;
      };

      function getzf(num){
          if(parseInt(num)<10){ num='0'+num; }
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
              { field: 'fence_type', title: '围栏类型', sortable:false,
                formatter: fenceTypeFormatter },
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
