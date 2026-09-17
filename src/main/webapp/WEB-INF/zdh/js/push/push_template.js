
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
              title: '模板配置',
              shadeClose: false,
              resize: true,
              fixed: false,
              maxmin: true,
              shade: 0.1,
              area : ['100%', '100%'],//[宽度,高度]
              //area: ['450px', '500px'],
              content: server_context+"/push_template_add_index?id=-1", //iframe的url
              end : function () {
                  $('#exampleTableEvents-table').bootstrapTable('destroy');
                  $('#exampleTableEvents').bootstrapTable('refresh', {
                      url: server_context+"/push_template_list_by_page?"+$("#push_template_form").serialize()+"&tm="+new Date(),
                      contentType: "application/json;charset=utf-8",
                      dataType: "json",
                      queryParams: function (params) {
                          // 此处使用了LayUi组件 是为加载层
                          //loadIndex = layer.load(1);
                          let resRepor = {
                              //服务端分页所需要的参数
                              limit: params.limit,
                              offset: params.offset
                          };
                          return resRepor;
                      }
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
          $.ajax({
              url : server_context+"/push_template_delete",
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
                      url: server_context+"/push_template_list_by_page?"+$("#push_template_form").serialize(),
                      contentType: "application/json;charset=utf-8",
                      dataType: "json",
                      queryParams: function (params) {
                          // 此处使用了LayUi组件 是为加载层
                          //loadIndex = layer.load(1);
                          let resRepor = {
                              //服务端分页所需要的参数
                              limit: params.limit,
                              offset: params.offset
                          };
                          return resRepor;
                      }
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
                  title: '模板配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['100%', '100%'],
                  //area: ['450px', '500px'],
                  content: server_context+"/push_template_add_index?id="+row.id, //iframe的url
                  end:function () {
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url : server_context+'/push_template_list_by_page?'+$("#push_template_form").serialize(),
                          contentType: "application/json;charset=utf-8",
                          dataType: "json",
                          queryParams: function (params) {
                              // 此处使用了LayUi组件 是为加载层
                              //loadIndex = layer.load(1);
                              let resRepor = {
                                  //服务端分页所需要的参数
                                  limit: params.limit,
                                  offset: params.offset
                              };
                              return resRepor;
                          },
                      });
                  }
              });

          },
          'click #copy': function (e, value, row, index) {
              $("#id").val(row.id);
              top.layer.open({
                  type: 2,
                  title: '模板配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['100%', '100%'],
                  //area: ['450px', '500px'],
                  content: server_context+"/push_template_add_index?id="+row.id+"&is_copy=true", //iframe的url
                  end:function () {
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url: server_context+"/push_template_list_by_page?"+$("#push_template_form").serialize(),
                          contentType: "application/json;charset=utf-8",
                          dataType: "json",
                          queryParams: function (params) {
                              // 此处使用了LayUi组件 是为加载层
                              //loadIndex = layer.load(1);
                              let resRepor = {
                                  //服务端分页所需要的参数
                                  limit: params.limit,
                                  offset: params.offset
                              };
                              return resRepor;
                          }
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
          'click #push_template_add_version': function (e, value, row, index) {
              layer.confirm('发布新版本', {
                  btn: ['确定','取消'] //按钮
              }, function(index){
                  $.ajax({
                      url : server_context+"/push_template_add_version",
                      data : "id=" + row.id,
                      type : "post",
                      dataType : "json",
                      success : function(data) {
                          if(data.code != '200'){
                              parent.layer.msg("执行失败");
                              return ;
                          }
                          parent.layer.msg("执行成功");
                          $('#exampleTableEvents').bootstrapTable('refresh', {
                              url: server_context+"/push_template_list_by_page?"+$("#push_template_form").serialize(),
                              contentType: "application/json;charset=utf-8",
                              dataType: "json",
                              queryParams: function (params) {
                                  // 此处使用了LayUi组件 是为加载层
                                  //loadIndex = layer.load(1);
                                  let resRepor = {
                                      //服务端分页所需要的参数
                                      limit: params.limit,
                                      offset: params.offset
                                  };
                                  return resRepor;
                              }
                          });
                      },
                      error: function (data) {
                          console.info("error: " + data.responseText);
                      }
                  });
                  layer.close(layer.index)
              }, function(){

              });
          },
          'click #view_draft': function (e, value, row, index) {
              window.open(server_context+'/push_template_draft_index?source_id='+row.id);
              // $.ajax({
              //     url: server_context+"/push_template_draft_detail",
              //     data: {source_id: row.id},
              //     type: "post",
              //     dataType: "json",
              //     success: function(data){
              //         if(data.code != '200' || !data.result){
              //             layer.msg("未找到草稿信息");
              //             return;
              //         }
              //         var draft = data.result;
              //         var statusMap = {'0':'编辑中','2':'审批中','3':'审批失败'};
              //         var statusText = statusMap[draft.status] || '未知';
              //         var html = '<div style="padding:15px;">';
              //         html += '<table class="table table-bordered">';
              //         html += '<tr><th style="width:120px;">草稿状态</th><td><span class="label '+(draft.status=='2'?'label-warning':draft.status=='3'?'label-danger':'label-info')+'">'+statusText+'</span></td></tr>';
              //         html += '<tr><th>模板名称</th><td>'+(draft.template_name||'')+'</td></tr>';
              //         html += '<tr><th>模板ID</th><td>'+(draft.template_id||'')+'</td></tr>';
              //         html += '<tr><th>推送服务</th><td>'+(draft.push_server||'')+'</td></tr>';
              //         html += '<tr><th>更新说明</th><td>'+(draft.update_context||'')+'</td></tr>';
              //         html += '<tr><th>草稿保存时间</th><td>'+(draft.update_time||'')+'</td></tr>';
              //         html += '<tr><th>推送配置</th><td><pre style="max-height:300px;overflow:auto;">'+(draft.config?JSON.stringify(JSON.parse(draft.config),null,2):'')+'</pre></td></tr>';
              //         html += '</table></div>';
              //         layer.open({
              //             type: 1,
              //             title: '草稿详情 - '+draft.template_name,
              //             area: ['600px', '500px'],
              //             shadeClose: true,
              //             content: html
              //         });
              //     },
              //     error: function(data){
              //         layer.msg("查询草稿失败");
              //     }
              // });
          }
      };

      function operateFormatter(value, row, index) {
          var edit_class = "btn btn-primary btn-xs "+ get_edit_class(row);
          var copy_class = "btn btn-info btn-xs "+ get_edit_class(row);
          var del_class = "btn btn-danger btn-xs "+ get_del_class(row);
          // 有草稿时显示查看草稿按钮
          var draft_btn = '';
          if(row._draft_status == '0' || row._draft_status == '2' || row._draft_status == '3'){
              draft_btn = ' <button id="view_draft" name="view_draft" type="button" class="btn btn-warn btn-xs btn-info" title="查看草稿"><i class="glyphicon glyphicon-file" aria-hidden="true"></i>草稿\n</button>';
          }
          return [
              ' <div class="btn-group" id="exampleTableEventsToolbar" role="group">' +
              ' <button id="edit" name="edit" type="button" class="'+edit_class+'" title="更新"><i class="glyphicon glyphicon-edit" aria-hidden="true"></i>编辑\n' +
              '                                    </button>',
              ' <button id="copy" name="copy" type="button" class="'+copy_class+'" title="复制"><i class="glyphicon glyphicon-copyright-mark" aria-hidden="true"></i>复制\n' +
              '                                    </button>',
              ' <button id="del" name="del" type="button" class="'+del_class+'" title="删除">\n' +
              '                                        <i class="glyphicon glyphicon-trash" aria-hidden="true"></i>删除\n' +
              '                                    </button>',
              ' <button id="push_template_add_version" name="push_template_add_version" type="button" class="'+edit_class+'" title="发布新版本"><i class="glyphicon glyphicon-refresh" aria-hidden="true"></i>发布新版本\n' +
              '                                    </button>',
              draft_btn +
              '</div>'

          ].join('');

      }

      //表格超出宽度鼠标悬停显示td内容
      function paramsMatter(value, row, index) {
          var span = document.createElement("span");
          span.setAttribute("title", value);
          span.innerHTML = value;
          return span.outerHTML;
      }
      //td宽度以及内容超过宽度隐藏
      function formatTableUnit(value, row, index) {
          return {
              css: {
                  "white-space": "nowrap",
                  "text-overflow": "ellipsis",
                  "overflow": "hidden",
                  "max-width": "40px"
              }
          }
      }

      function getMyDate(str){
          var oDate = new Date(str),
              oYear = oDate.getFullYear(),
              oMonth = oDate.getMonth()+1,
              oDay = oDate.getDate(),
              oHour = oDate.getHours(),
              oMin = oDate.getMinutes(),
              oSen = oDate.getSeconds(),
              oTime = oYear +'-'+ getzf(oMonth) +'-'+ getzf(oDay) +" "+getzf(oHour)+":"+getzf(oMin)+":"+getzf(oSen);//最后拼接时间
          return oTime;
      };
      //补0操作
      function getzf(num){
          if(parseInt(num) < 10){
              num = '0'+num;
          }
          return num;
      }


      $('#exampleTableEvents').bootstrapTable('destroy').bootstrapTable({
      method: "POST",
      url: server_context+"/push_template_list_by_page?"+$("#push_template_form").serialize(),
          dataType: 'json',
          search: true,
          pagination: true,
          showRefresh: true,
          showToggle: true,
          showColumns: true,
          showLoading: true,
          sidePagination: "server",           //分页方式：client客户端分页，server服务端分页（*）
          pageNumber: 1,                       //初始化加载第一页，默认第一页
          pageSize: 10,                       //每页的记录行数（*）
          iconSize: 'outline',
          toolbar: '#exampleTableEventsToolbar',
          icons: {
              refresh: 'glyphicon-repeat',
              toggle: 'glyphicon-list-alt',
              columns: 'glyphicon-list'
          },
      queryParams: function (params) {
          // 此处使用了LayUi组件 是为加载层
          //loadIndex = layer.load(1);
          let resRepor = {
              //服务端分页所需要的参数
              limit: params.limit,
              offset: params.offset
          };
          return resRepor;
      },
     responseHandler: res => {
              // 关闭加载层
              //layer.close(loadIndex);
              layer.msg(res.msg);
              return {
                  "total":res.result.total,
                  "rows": res.result.rows
              }
          },
      toolbar: '#exampleTableEventsToolbar',
      icons: {
        refresh: 'glyphicon-repeat',
        toggle: 'glyphicon-list-alt',
        columns: 'glyphicon-list'
      },
        columns: [{
            checkbox: true,
            field:'state',
            sortable:false
        }, {
            field: 'id',
            title: 'ID',
            sortable:true
        }, {
            field: 'template_name',
            title: '模板名称',
            sortable:true,
        },  {
            field: 'template_id',
            title: '模板ID',
            sortable:true
        },  {
            field: 'push_msg_type',
            title: '消息类型',
            sortable:true,
            formatter: function (value, row, index) {
                var context = value;
                var class_str = "btn-primary btn-xs";
                if(value == "1"){
                    context = "营销";
                }
                if(value == "2"){
                    context = "通知";
                }
                if(value == "3"){
                    context = "验证码";
                }
                if(value == "4"){
                    class_str = "btn-danger btn-xs";
                    context = "告警";
                }
                if(value == "5"){
                    context = "其他";
                }

                return [
                    '<div style="text-align:center" >'+
                    '<div class="btn-group">'+
                    '<button type="button" class="btn '+class_str+'">'+context+'</button>'+
                    '</div>'+
                    '</div>'
                ].join('');
            }
        },{
            field: 'create_time',
            title: '任 务 创 建 时 间',
            sortable:true,
            formatter: function (value, row, index) {
                return getMyDate(value);
            }
        }, {
            field: 'status',
            title: '状态及执行记录',
            sortable: true,
            width:250,
            formatter: function (value, row, index) {
                var context = "未启用";
                var class_str = "btn-danger btn-xs";
                if (value == "0") {
                    context = "未启用";
                    class_str = "btn-danger  btn-xs"
                }
                if (value == "1") {
                    context = "启用";
                    class_str = "btn-primary  btn-xs"
                }
                if (value == "2") {
                    context = "审批中";
                    class_str = "btn-primary  btn-xs"
                }
                if (value == "3") {
                    context = "审批失败";
                    class_str = "btn-danger  btn-xs"
                }
                if (value == "4") {
                    context = "禁用";
                    class_str = "btn-warning btn-xs"
                }
                // 草稿审批状态
                var draft_html = '';
                if(row._draft_status == '0'){
                    draft_html = ' <button type="button" class="btn btn-info btn-xs">有草稿</button>';
                }else if(row._draft_status == '2'){
                    draft_html = ' <button type="button" class="btn btn-warning btn-xs">审批中</button>';
                }else if(row._draft_status == '3'){
                    draft_html = ' <button type="button" class="btn btn-danger btn-xs">审批失败</button>';
                }
                return [
                    '<div style="text-align:center" >'+
                    '<div class="btn-group">'+
                    '<button type="button" class="btn '+class_str+'">'+context+'</button>'+
                    draft_html+
                    '</div>'+
                    '</div>'
                ].join('');
            }

        },{
            field: 'operate',
            title: '常用操作按钮事件',
            events: operateEvents,//给按钮注册事件
            width:250,
            formatter: operateFormatter //表格中增加按钮
        }]
    });

  })();
})(document, window, jQuery);
