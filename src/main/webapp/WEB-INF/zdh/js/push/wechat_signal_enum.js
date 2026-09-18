(function(document, window, $) {

  // Example Bootstrap Table Events
  // ------------------------------
  (function() {
      var height=400;
      if($(document.body).height()*0.8>height){
          height=$(document.body).height()*0.8
      }
      $('#exampleTableEvents').attr("data-height",height);
      $('#add').click(function () {
          parent.layer.open({
              type: 2,
              title: '信令枚举配置',
              shadeClose: false,
              resize: true,
              fixed: false,
              maxmin: true,
              shade: 0.1,
              area : ['100%', '100%'],
              content: server_context+"/wechat_signal_enum_add_index?id=-1",
              end : function () {
                  $('#exampleTableEvents-table').bootstrapTable('destroy');
                  $('#exampleTableEvents').bootstrapTable('refresh', {
                      url: server_context+"/wechat_signal_enum_list_by_page?"+$("#wechat_signal_enum_form").serialize()+"&tm="+new Date(),
                      contentType: "application/json;charset=utf-8",
                      dataType: "json"
                  });
              }
          });
      });

      $('#remove').click(function () {

        var rows = $("#exampleTableEvents").bootstrapTable('getSelections');
        if (rows.length == 0) {
            layer.msg("请先选择要删除的记录!");
            return;
        } else {
            layer.confirm('是否删除选中的信令枚举记录？', {
                btn: ['确定','取消']
            }, function(index){
                var ids = new Array();
                $(rows).each(function() {
                    ids.push(this.id);
                });
                deleteMs(ids);
                layer.close(layer.index);
            }, function(){

            });
        }

    });

      function deleteMs(ids) {
          $.ajax({
              url : server_context+"/wechat_signal_enum_delete",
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
                      url: server_context+"/wechat_signal_enum_list_by_page?"+$("#wechat_signal_enum_form").serialize(),
                      contentType: "application/json;charset=utf-8",
                      dataType: "json"
                  });
              },
              error: function (data) {
                  console.info("error: " + data.responseText);
              }

          });
      }

      window.operateEvents = {
          'click #edit': function (e, value, row, index) {
              $("#id").val(row.id);
              top.layer.open({
                  type: 2,
                  title: '信令枚举配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['100%', '100%'],
                  content: server_context+"/wechat_signal_enum_add_index?id="+row.id,
                  end:function () {
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url: server_context+"/wechat_signal_enum_list_by_page?"+$("#wechat_signal_enum_form").serialize(),
                          contentType: "application/json;charset=utf-8",
                          dataType: "json"
                      });
                  }
              });

          },
          'click #copy': function (e, value, row, index) {
              $("#id").val(row.id);
              top.layer.open({
                  type: 2,
                  title: '信令枚举配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['100%', '100%'],
                  content: server_context+"/wechat_signal_enum_add_index?id="+row.id+"&is_copy=true",
                  end:function () {
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url: server_context+"/wechat_signal_enum_list_by_page?"+$("#wechat_signal_enum_form").serialize(),
                          contentType: "application/json;charset=utf-8",
                          dataType: "json"
                      });
                  }
              });

          },
          'click #del': function (e, value, row, index) {
              layer.confirm('是否删除该条信令枚举记录？', {
                  btn: ['确定','取消']
              }, function(index){
                  var ids = new Array();
                  ids.push(row.id);
                  deleteMs(ids);
                  layer.close(layer.index)
              }, function(){

              });
          },

      };

      function operateFormatter(value, row, index) {
          var edit_class = "btn btn-primary btn-xs "+ get_edit_class(row);
          var copy_class = "btn btn-info btn-xs "+ get_edit_class(row);
          var del_class = "btn btn-danger btn-xs "+ get_del_class(row);
          return [
              '<div role="group">',
              '<button id="edit" name="edit" type="button" class="'+edit_class+'" title="更新" style="margin-right:4px;"><i class="glyphicon glyphicon-edit" aria-hidden="true"></i>编辑</button>',
              '<button id="copy" name="copy" type="button" class="'+copy_class+'" title="复制" style="margin-right:4px;"><i class="glyphicon glyphicon-copyright-mark" aria-hidden="true"></i>复制</button>',
              '<button id="del" name="del" type="button" class="'+del_class+'" title="删除"><i class="glyphicon glyphicon-trash" aria-hidden="true"></i>删除</button>',
              '</div>'
          ].join('');

      }

      var columns = [
          {
              checkbox: true,
              field:'state',
              sortable:false
          },
          {
              field: 'id',
              title: '主键ID',
              sortable:false
          },
          {
              field: 'product_code',
              title: '产品Code',
              sortable:false
          },
          {
              field: 'wechat_channel',
              title: '服务号',
              sortable:false
          },
          {
              field: 'signal_code',
              title: '信令Code',
              sortable:false
          },
          {
              field: 'signal_name',
              title: '信令名称',
              sortable:false
          },
          {
              field: 'signal_desc',
              title: '信令说明',
              sortable:false
          },
          {
              field: 'owner',
              title: 'Owner',
              sortable:false
          },
          {
              field: 'create_time',
              title: '创建时间',
              sortable:true,
              formatter: function (value, row, index) {
                  return getMyDate(value);
              }
          },  {
              field: 'update_time',
              title: '更新时间',
              sortable:false,
              formatter: function (value, row, index) {
                  return getMyDate(value);
              }
          },{
              field: 'operate',
              title: '操作',
              events: operateEvents,
              width:250,
              formatter: operateFormatter
          }];

      var url = '';
      var bootstrapTableConf = getTablePageCommon(url);
      bootstrapTableConf['columns'] = columns;
      $('#exampleTableEvents').bootstrapTable('destroy').bootstrapTable(bootstrapTableConf);

  })();
})(document, window, jQuery);
