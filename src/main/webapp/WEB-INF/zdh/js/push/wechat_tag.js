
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
              title: '微信标签信息表配置',
              shadeClose: false,
              resize: true,
              fixed: false,
              maxmin: true,
              shade: 0.1,
              area : ['100%', '100%'],//[宽度,高度]
              //area: ['450px', '500px'],
              content: server_context+"/wechat_tag_add_index?id=-1", //iframe的url
              end : function () {
                  $('#exampleTableEvents-table').bootstrapTable('destroy');
                  $('#exampleTableEvents').bootstrapTable('refresh', {
                      url: server_context+"/wechat_tag_list_by_page?"+$("#wechat_tag_form").serialize()+"&tm="+new Date(),
                      contentType: "application/json;charset=utf-8",
                      dataType: "json"
                  });
              }
          });
      });

      $('#remove').click(function () {

        var rows = $("#exampleTableEvents").bootstrapTable('getSelections');// 获得要删除的数据
        if (rows.length == 0) {// rows 主要是为了判断是否选中，下面的else内容才是主要
            layer.msg("请先选择要删除的记录!");
            return;
        } else {
            layer.confirm('是否删除规则', {
                btn: ['确定','取消'] //按钮
            }, function(index){
                var ids = new Array();// 声明一个数组
                $(rows).each(function() {// 通过获得别选中的来进行遍历
                    ids.push(this.id);// cid为获得到的整条数据中的一列
                });
                console.log(ids);
                deleteMs(ids);
                layer.close(layer.index);
            }, function(){

            });
        }

    });

      function deleteMs(ids) {
          var index_loading = parent.layer.load(1, {
              shade: [0.1,'#fff'] //0.1透明度的白色背景
          });
          $.ajax({
              url : server_context+"/wechat_tag_delete",
              data : "ids=" + ids,
              type : "post",
              dataType : "json",
              success : function(data) {
                  if(data.code != '200'){
                      parent.layer.msg("执行失败");
                      return ;
                  }
                  parent.layer.msg("执行成功");
                  $('#exampleTableEvents').bootstrapTable('refresh', {
                      url: server_context+"/wechat_tag_list_by_page?"+$("#wechat_tag_form").serialize(),
                      contentType: "application/json;charset=utf-8",
                      dataType: "json"
                  });
              },
              error: function (data) {
                  console.info("error: " + data.responseText);
              },
              complete: function () {
                  parent.layer.close(index_loading);
              }

          });
      }

      function wechat_tag_cloud_edit(id) {
          var index_loading = parent.layer.load(1, {
              shade: [0.1,'#fff'] //0.1透明度的白色背景
          });
          $.ajax({
              url : server_context+"/wechat_tag_cloud_edit",
              data : {"id": id},
              type : "post",
              dataType : "json",
              success : function(data) {
                  if(data.code != '200'){
                      parent.layer.msg("执行失败");
                      return ;
                  }
                  parent.layer.msg("执行成功");
                  $('#exampleTableEvents').bootstrapTable('refresh', {
                      url: server_context+"/wechat_tag_list_by_page?"+$("#wechat_menu_form").serialize(),
                      contentType: "application/json;charset=utf-8",
                      dataType: "json"
                  });
              },
              error: function (data) {
                  console.info("error: " + data.responseText);
              },
              complete: function () {
                  parent.layer.close(index_loading);
              }

          });
      }

      function wechat_tag_cloud_delete(id) {
          var index_loading = parent.layer.load(1, {
              shade: [0.1,'#fff'] //0.1透明度的白色背景
          });
          $.ajax({
              url : server_context+"/wechat_tag_cloud_delete",
              data : {"id": id},
              type : "post",
              dataType : "json",
              success : function(data) {
                  if(data.code != '200'){
                      parent.layer.msg("执行失败");
                      return ;
                  }
                  parent.layer.msg("执行成功");
                  $('#exampleTableEvents').bootstrapTable('refresh', {
                      url: server_context+"/wechat_tag_list_by_page?"+$("#wechat_menu_form").serialize(),
                      contentType: "application/json;charset=utf-8",
                      dataType: "json"
                  });
              },
              error: function (data) {
                  console.info("error: " + data.responseText);
              },
              complete: function () {
                  parent.layer.close(index_loading);
              }

          });
      }

      window.operateEvents = {
          'click #edit': function (e, value, row, index) {
              $("#id").val(row.id);
              top.layer.open({
                  type: 2,
                  title: '微信标签信息表配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['100%', '100%'],
                  //area: ['450px', '500px'],
                  content: server_context+"/wechat_tag_add_index?id="+row.id, //iframe的url
                  end:function () {
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url : server_context+'/wechat_tag_list_by_page'
                      });
                  }
              });

          },
          'click #copy': function (e, value, row, index) {
              $("#id").val(row.id);
              top.layer.open({
                  type: 2,
                  title: '微信标签信息表配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['100%', '100%'],
                  //area: ['450px', '500px'],
                  content: server_context+"/wechat_tag_add_index?id="+row.id+"&is_copy=true", //iframe的url
                  end:function () {
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url: server_context+"/wechat_tag_list_by_page?"+$("#wechat_tag_form").serialize(),
                          contentType: "application/json;charset=utf-8",
                          dataType: "json"
                      });
                  }
              });

          },
          'click #del': function (e, value, row, index) {
              layer.confirm('是否删除任务', {
                  btn: ['确定','取消'] //按钮
              }, function(index){
                  var ids = new Array();// 声明一个数组
                  ids.push(row.id);
                  deleteMs(ids);
                  layer.close(layer.index)
              }, function(){

              });
          },
          'click #wechat_tag_cloud_edit': function (e, value, row, index) {
              layer.confirm('是否同步微信', {
                  btn: ['确定','取消'] //按钮
              }, function(index){
                  wechat_tag_cloud_edit(row.id);
                  layer.close(layer.index)
              }, function(){

              });
          },
          'click #wechat_tag_cloud_delete': function (e, value, row, index) {
              layer.confirm('是否删除微信标签', {
                  btn: ['确定','取消'] //按钮
              }, function(index){
                  wechat_tag_cloud_delete(row.id);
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
              '<button id="del" name="del" type="button" class="'+del_class+'" title="删除" style="margin-right:4px;"><i class="glyphicon glyphicon-trash" aria-hidden="true"></i>删除</button>',
              '<button id="wechat_tag_cloud_edit" name="wechat_tag_cloud_edit" type="button" class="'+edit_class+'" title="同步到微信" style="margin-right:4px;"><i class="glyphicon glyphicon-cloud-upload" aria-hidden="true"></i>同步到微信</button>',
              '<button id="wechat_tag_cloud_delete" name="wechat_tag_cloud_delete" type="button" class="'+edit_class+'" title="删除到微信"><i class="glyphicon glyphicon-cloud-download" aria-hidden="true"></i>删除到微信</button>',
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
              title: '',
              sortable:false
          },
          {
              field: 'tid',
              title: '微信tag_id',
              sortable:false
          },
          {
              field: 'tname',
              title: '微信tag_name',
              sortable:false
          },
          {
              field: 'wechat_app',
              title: '公众号',
              sortable:false
          },
          {
              field: 'is_delete',
              title: '是否删除,0:未删除,1:删除',
              sortable:false
          },
          {
              field: 'create_time',
              title: '任 务 创 建 时 间',
              sortable:true,
              formatter: function (value, row, index) {
                  return getMyDate(value);
              }
          },{
              field: 'operate',
              title: '常用操作按钮事件',
              events: operateEvents,//给按钮注册事件
              width:250,
              formatter: operateFormatter //表格中增加按钮
          }];

      var url = server_context+"/wechat_tag_list_by_page?"+$("#wechat_tag_form").serialize();
      var bootstrapTableConf = getTablePageCommon(url);
      bootstrapTableConf['columns'] = columns;
      $('#exampleTableEvents').bootstrapTable('destroy').bootstrapTable(bootstrapTableConf);

  })();
})(document, window, jQuery);
