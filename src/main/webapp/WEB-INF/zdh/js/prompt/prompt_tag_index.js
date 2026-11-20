
(function(document, window, $) {

  // Example Bootstrap Table Events
  // ------------------------------
  (function() {
      $('#add').click(function () {
          parent.layer.open({
              type: 2,
              title: '新增标签',
              shadeClose: false,
              resize: true,
              fixed: false,
              maxmin: true,
              shade: 0.1,
              area : ['40%', '50%'],
              content: server_context+"/prompt_tag_add_index", //iframe的url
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

            layer.confirm('是否删除标签(同时解除与提示词的绑定关系)', {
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
              url : server_context+"/prompt_tag_delete",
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
              url: server_context+"/prompt_tag_list?"+$("#prompt_tag_form").serialize()+"&tm="+new Date(),
              contentType: "application/json;charset=utf-8",
              dataType: "json"
          });
      }

      //标签类型中文说明
      function getTagTypeDesc(value) {
          var map = {
              main_intent: '主意图',
              intent_desc: '意图说明',
              custom: '自定义'
          };
          return map[value] || value;
      }

      window.operateEvents = {
          'click #del': function (e, value, row, index) {
              layer.confirm('是否删除标签(同时解除与提示词的绑定关系)', {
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
          var del_class = "btn btn-danger btn-xs "+ get_del_class(row);
          return [
              '<div role="group">',
              '<button id="del" name="del" type="button" class="'+del_class+'" title="删除"><i class="glyphicon glyphicon-trash" aria-hidden="true"></i>删除</button>',
              '</div>'
          ].join('');

      }

      var columns= [{
          checkbox: true,
          field:'state',
          sortable:false
      }, {
          field: 'tag_name',
          title: '标签名称',
          sortable:false
      }, {
          field: 'tag_type',
          title: '标签类型',
          sortable:false,
          formatter: function (value, row, index) {
              return getTagTypeDesc(value);
          }
      },{
          field: 'tag_value',
          title: '标签值',
          sortable:false
      },{
          field: 'remark',
          title: '备注',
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
          width:150,
          formatter: operateFormatter //表格中增加按钮
      }];

      var bootstrapTableConf = getTableCommon(server_context+"/prompt_tag_list?"+$("#prompt_tag_form").serialize()+"&tm="+new Date());
      bootstrapTableConf['columns'] = columns;
      $('#exampleTableEvents').bootstrapTable(bootstrapTableConf);

  })();
})(document, window, jQuery);
