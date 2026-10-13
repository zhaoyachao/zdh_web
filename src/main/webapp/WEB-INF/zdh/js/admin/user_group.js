
(function(document, window, $) {

  // Example Bootstrap Table Events
  // ------------------------------
  (function() {
      var height=400;
      if($(document.body).height()*0.8>height){
          height=$(document.body).height()*0.8
      }
      $('#exampleTableEvents').attr("data-height",height);



      $('#btn_add_group').click(function () {

          parent.layer.open({
              type: 2,
              title: '用户组配置',
              shadeClose: false,
              shade: 0.8,
              area: ['450px', '300px'],
              content: server_context+'/user_group_add_index?id=-1', //iframe的url
              end:function () {
                  $('#exampleTableEvents-table').bootstrapTable('destroy');
                  $('#exampleTableEvents').bootstrapTable('refresh', {
                      url: server_context+"/user_group_list2?"+$("#user_group_form").serialize()+"&tm="+new Date(),
                      contentType: "application/json;charset=utf-8",
                      dataType: "json"
                  });
              }
          });

      });

      window.operateEvents = {
          'click #edit': function (e, value, row, index) {
              $("#id").val(row.id);
              parent.layer.open({
                  type: 2,
                  title: '权限申请配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['45%', '60%'],
                  //area: ['450px', '500px'],
                  content: server_context+"/user_group_add_index.html?id="+ row.id, //iframe的url
                  end : function () {
                      $('#exampleTableEvents-table').bootstrapTable('destroy');
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url: server_context+"/user_group_list2?"+$("#user_group_form").serialize()+"&tm="+new Date(),
                          contentType: "application/json;charset=utf-8",
                          dataType: "json"
                      });
                  }
              });
          },
          'click #edit_dim': function (e, value, row, index) {
              $("#id").val(row.id);
              parent.layer.open({
                  type: 2,
                  title: '维度配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['100%', '100%'],
                  //area: ['450px', '500px'],
                  content: server_context+"/permission_usergroup_dimension_value_index.html?group_code="+ row.group_code+"&product_code="+row.product_code, //iframe的url
                  end : function () {
                      $('#exampleTableEvents-table').bootstrapTable('destroy');
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url: server_context+"/user_group_list2?"+$("#user_group_form").serialize()+"&tm="+new Date(),
                          contentType: "application/json;charset=utf-8",
                          dataType: "json"
                      });
                  }
              });
          }
      };

      function operateFormatter(value, row, index) {
          var edit_class = "btn btn-primary btn-xs ";
          return [
              '<div role="group">',
              '<button id="edit" name="edit" type="button" class="'+edit_class+'" title="编辑" style="margin-right:4px;"><i class="glyphicon glyphicon-edit" aria-hidden="true"></i>编辑</button>',
              '<button id="edit_dim" name="edit_dim" type="button" class="'+edit_class+'" title="绑定维度"><i class="glyphicon glyphicon-book" aria-hidden="true"></i>绑定维度</button>',
              '</div>'
          ].join('');

      }

      var columns = [{
          checkbox: true,
          field:'state',
          sortable:false
      }, {
          field: 'id',
          title: 'ID',
          sortable:true
      }, {
          field: 'group_code',
          title: '用户组code',
          sortable:false
      },{
          field: 'name',
          title: '用户组名',
          sortable:false
      },{
          field: 'operate',
          title: '操作',
          events: operateEvents,//给按钮注册事件
          width:250,
          formatter: operateFormatter //表格中增加按钮
      }];

      var url = '';
      var bootstrapTableConf = getTablePageCommon(url);
      bootstrapTableConf['columns'] = columns;
      $('#exampleTableEvents').bootstrapTable(bootstrapTableConf);
  })();
})(document, window, jQuery);
