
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
              title: '提示词配置',
              shadeClose: false,
              resize: true,
              fixed: false,
              maxmin: true,
              shade: 0.1,
              area : ['60%', '70%'],
              content: server_context+"/prompt_add_index?id=-1", //iframe的url
              end : function () {
                  refreshTable();
              }
          });
      });

      //标签管理入口
      $('#tag_manage').click(function () {
          parent.layer.open({
              type: 2,
              title: '标签管理',
              shadeClose: false,
              resize: true,
              fixed: false,
              maxmin: true,
              shade: 0.1,
              area : ['60%', '70%'],
              content: server_context+"/prompt_tag_index", //iframe的url
              end : function () {
                  refreshTable();
              }
          });
      });

      $('#remove').click(function () {

        var rows = $("#exampleTableEvents").bootstrapTable('getSelections');// 获得要删除的数据
        if (rows.length == 0) {// rows 主要是为了判断是否选中，下面的else内容才是主要
            layer.msg("请先选择要删除的记录!");
            return;
        } else {

            layer.confirm('是否删除提示词', {
                btn: ['确定','取消'] //按钮
            }, function(index){
                var ids = new Array();// 声明一个数组
                $(rows).each(function() {// 通过获得别选中的来进行遍历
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
              url : server_context+"/prompt_delete",
              data : "ids=" + ids,
              type : "post",
              async:false,
              dataType : "json",
              success : function(data) {
                  if(data.code != '200'){
                      console.error(data.msg);
                      parent.layer.msg("执行失败");
                      return ;
                  }
                  parent.layer.msg("执行成功");
                  refreshTable();
              },
              error: function (data) {
                  console.info("error: " + data.responseText);
              }

          });
      }

      //刷新表格
      function refreshTable() {
          $('#exampleTableEvents').bootstrapTable('refresh', {
              url: server_context+"/prompt_list_by_page?"+$("#prompt_form").serialize()+"&tm="+new Date(),
              contentType: "application/json;charset=utf-8",
              dataType: "json",
              queryParams: function (params) {
                  // 此处使用了LayUi组件 是为加载层
                  loadIndex = layer.load(1);
                  let resRepor = {
                      //服务端分页所需要的参数
                      limit: params.limit,
                      offset: params.offset
                  };
                  return resRepor;
              },
          });
      }

      //场景中文说明
      function getSceneDesc(value) {
          var map = {
              intent_route: '意图路由',
              slot_extract: '槽位提取',
              sub_prompt: '子提示词',
              common: '通用'
          };
          return map[value] || value;
      }

      //状态中文说明
      function getStatusDesc(value) {
          if (value == '1') {
              return '启用';
          }
          return '停用';
      }

      window.operateEvents = {
          'click #edit': function (e, value, row, index) {
              parent.layer.open({
                  type: 2,
                  title: '提示词配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['60%', '70%'],
                  content: server_context+"/prompt_add_index?id="+row.id, //iframe的url
                  end:function () {
                      refreshTable();
                  }
              });

          },
          'click #del': function (e, value, row, index) {
              layer.confirm('是否删除提示词', {
                  btn: ['确定','取消'] //按钮
              }, function(index){
                  var ids = new Array();// 声明一个数组
                  ids.push(row.id);
                  deleteMs(ids);
                  layer.close(layer.index);
              }, function(){

              });
          }
      };

      function operateFormatter(value, row, index) {
          var edit_class = "btn btn-primary btn-xs "+ get_edit_class(row);
          var del_class = "btn btn-danger btn-xs "+ get_del_class(row);
          return [
              '<div role="group">',
              '<button id="edit" name="edit" type="button" class="'+edit_class+'" title="更新" style="margin-right:4px;"><i class="glyphicon glyphicon-edit" aria-hidden="true"></i>编辑</button>',
              '<button id="del" name="del" type="button" class="'+del_class+'" title="删除"><i class="glyphicon glyphicon-trash" aria-hidden="true"></i>删除</button>',
              '</div>'
          ].join('');

      }

      var columns= [{
          checkbox: true,
          field:'state',
          sortable:false
      }, {
          field: 'prompt_code',
          title: '提示词编码',
          sortable:false
      }, {
          field: 'prompt_name',
          title: '提示词名称',
          sortable:false
      },{
          field: 'scene',
          title: '场景',
          sortable:false,
          formatter: function (value, row, index) {
              return getSceneDesc(value);
          }
      },{
          field: 'status',
          title: '状态',
          sortable:false,
          formatter: function (value, row, index) {
              return getStatusDesc(value);
          }
      },{
          field: 'version',
          title: '版本',
          sortable:false
      },{
          field: 'owner',
          title: '创建人',
          sortable:false
      },{
          field: 'update_time',
          title: '更新时间',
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

      var bootstrapTableConf = getTablePageCommon(server_context+"/prompt_list_by_page?"+$("#prompt_form").serialize()+"&tm="+new Date());
      bootstrapTableConf['columns'] = columns;
      $('#exampleTableEvents').bootstrapTable(bootstrapTableConf);

  })();
})(document, window, jQuery);
