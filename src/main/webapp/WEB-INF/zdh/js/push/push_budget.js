(function(document, window, $) {

  // 推送预算配置
  // ------------------------------
  (function() {
      var height=400;
      if($(document.body).height()*0.8>height){
          height=$(document.body).height()*0.8
      }
      $('#exampleTableEvents').attr("data-height",height);

      // 推送服务中文标签映射（与push_channel的channel_type一致）
      var PUSH_SERVER_LABELS = {
          "sms": "短信",
          "voice": "语音",
          "email": "邮件",
          "apppush": "APPPUSH",
          "wechatofficialaccount": "微信公众号",
          "wechatcustommessage": "微信客服",
          "wechatnews": "微信图文"
      };
      function getPushServerLabel(value) {
          return PUSH_SERVER_LABELS[value] || value;
      }

      function openEdit(productCode, pushServer,channelCode) {
          $("#id").val(productCode + "|" + pushServer);
          parent.layer.open({
              type: 2,
              title: '推送预算配置',
              shadeClose: false,
              resize: true,
              fixed: false,
              maxmin: true,
              shade: 0.1,
              area : ['45%', '55%'],
              content: server_context+"/push_budget_add_index?id=1&product_code="+productCode+"&push_server="+pushServer+"&channel_code="+channelCode, //iframe的url
              end: function () {
                  $('#search').click();
              }
          });
      }

      function deleteMs(ids) {
          $.ajax({
              url : server_context+"/push_budget_delete",
              data : "ids=" + ids,
              type : "post",
              dataType : "json",
              success : function(data) {
                  if(data.code != '200'){
                      parent.layer.msg("执行失败");
                      return ;
                  }
                  parent.layer.msg("执行成功");
                  $('#search').click();
              },
              error: function (data) {
                  console.info("error: " + data.responseText);
              }

          });
      }

      $('#add').click(function () {
          parent.layer.open({
              type: 2,
              title: '推送预算配置',
              shadeClose: false,
              resize: true,
              fixed: false,
              maxmin: true,
              shade: 0.1,
              area : ['45%', '55%'],
              content: server_context+"/push_budget_add_index?id=-1", //iframe的url
              end : function () {
                  $('#search').click();
              }
          });
      });

      $('#edit').click(function () {
          var rows = $("#exampleTableEvents").bootstrapTable('getSelections');// 获得要编辑的数据
          if (rows.length != 1) {
              layer.msg("请选择一条要编辑的记录!");
              return;
          }
          openEdit(rows[0].product_code, rows[0].push_server, rows[0].channel_code);
      });

      $('#remove').click(function () {
          var rows = $("#exampleTableEvents").bootstrapTable('getSelections');// 获得要删除的数据
          if (rows.length == 0) {// rows 主要是为了判断是否选中，下面的else内容才是主要
              layer.msg("请先选择要删除的记录!");
              return;
          } else {
              layer.confirm('是否删除选中的推送预算', {
                  btn: ['确定','取消'] //按钮
              }, function(index){
                  var ids = new Array();// 声明一个数组
                  $(rows).each(function() {// 通过获得别选中的来进行遍历
                      ids.push(this.product_code + '|' + this.push_server+'|'+this.channel_code);// 组合主键: product_code|push_server
                  });
                  deleteMs(ids);
                  layer.close(layer.index);
              }, function(){

              });
          }
      });

      window.operateEvents = {
          'click #edit': function (e, value, row, index) {
              openEdit(row.product_code, row.push_server, row.channel_code);
          },
          'click #del': function (e, value, row, index) {
              layer.confirm('是否删除产品['+row.product_code+']的['+getPushServerLabel(row.push_server)+']推送预算', {
                  btn: ['确定','取消'] //按钮
              }, function(index){
                  var ids = new Array();// 声明一个数组
                  ids.push(row.product_code + '|' + row.push_server+'|'+row.channel_code);
                  deleteMs(ids);
                  layer.close(layer.index)
              }, function(){

              });
          },
      };

      function operateFormatter(value, row, index) {
          var edit_class = "btn btn-primary btn-xs "+ get_edit_class(row);
          var del_class = "btn btn-danger btn-xs "+ get_del_class(row);
          return [
              '<div role="group">',
              '<button id="edit" name="edit" type="button" class="'+edit_class+'" title="编辑" style="margin-right:4px;"><i class="glyphicon glyphicon-edit" aria-hidden="true"></i>编辑</button>',
              '<button id="del" name="del" type="button" class="'+del_class+'" title="删除"><i class="glyphicon glyphicon-trash" aria-hidden="true"></i>删除</button>',
              '</div>'
          ].join('');

      }

      var columns =  [{
          checkbox: true,
          field:'state',
          sortable:false
      }, {
          field: 'product_code',
          title: '产品Code',
          sortable:false
      }, {
          field: 'push_server',
          title: '推送服务',
          sortable:false,
          formatter: function (value, row, index) {
              return getPushServerLabel(value);
          }
      }, {
          field: 'channel_code',
          title: '渠道',
          sortable:false
      },{
          field: 'budget_count',
          title: '预算条数',
          sortable:false
      },{
          field: 'update_time',
          title: '更新时间',
          sortable:false,
          formatter: function (value, row, index) {
              return getMyDate(value);
          }
      },{
          field: 'operate',
          title: '操作',
          events: operateEvents,//给按钮注册事件
          width:250,
          formatter: operateFormatter //表格中增加按钮
      }];

      var bootstrapTableConf = getTablePageCommon(server_context+"/push_budget_list_by_page?"+$("#push_budget_form").serialize());
      bootstrapTableConf['columns'] = columns;
      $('#exampleTableEvents').bootstrapTable(bootstrapTableConf);

  })();
})(document, window, jQuery);
