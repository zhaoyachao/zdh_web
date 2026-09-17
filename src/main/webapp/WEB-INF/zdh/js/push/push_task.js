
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
              title: '推送任务基础表配置',
              shadeClose: false,
              resize: true,
              fixed: false,
              maxmin: true,
              shade: 0.1,
              area : ['100%', '100%'],//[宽度,高度]
              //area: ['450px', '500px'],
              content: server_context+"/push_task_add_index?id=-1", //iframe的url
              end : function () {
                  $('#exampleTableEvents-table').bootstrapTable('destroy');
                  $('#exampleTableEvents').bootstrapTable('refresh', {
                      url: server_context+"/push_task_list_by_page?"+$("#push_task_form").serialize()+"&tm="+new Date(),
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
          $.ajax({
              url : server_context+"/push_task_delete",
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
                      url: server_context+"/push_task_list_by_page?"+$("#push_task_form").serialize(),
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
                  title: '推送任务基础表配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['100%', '100%'],
                  //area: ['450px', '500px'],
                  content: server_context+"/push_task_add_index?id="+row.id, //iframe的url
                  end:function () {
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url : server_context+'/push_task_list_by_page'
                      });
                  }
              });

          },
          'click #copy': function (e, value, row, index) {
              $("#id").val(row.id);
              top.layer.open({
                  type: 2,
                  title: '推送任务基础表配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['100%', '100%'],
                  //area: ['450px', '500px'],
                  content: server_context+"/push_task_add_index?id="+row.id+"&is_copy=true", //iframe的url
                  end:function () {
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url: server_context+"/push_task_list_by_page?"+$("#push_task_form").serialize(),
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

      };

      function operateFormatter(value, row, index) {
          var edit_class = "btn btn-primary btn-xs "+ get_edit_class(row);
          var copy_class = "btn btn-info btn-xs "+ get_edit_class(row);
          var del_class = "btn btn-danger btn-xs "+ get_del_class(row);
          return [
              ' <div class="btn-group" id="exampleTableEventsToolbar" role="group">' +
              ' <button id="edit" name="edit" type="button" class="'+edit_class+'" title="更新"><i class="glyphicon glyphicon-edit" aria-hidden="true"></i>编辑\n' +
              '                                    </button>'
              // ' <button id="copy" name="copy" type="button" class="'+copy_class+'" title="复制"><i class="glyphicon glyphicon-copyright-mark" aria-hidden="true"></i>复制\n' +
              // '                                    </button>',
              // ' <button id="del" name="del" type="button" class="'+del_class+'" title="删除">\n' +
              // '                                        <i class="glyphicon glyphicon-trash" aria-hidden="true"></i>删除\n' +
              // '                                    </button>'
               +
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

      function get_push_server_name(push_server){
          switch (push_server) {
              case "sms":
                  return "短信";
              case "voice":
                  return "语音";
              case "email":
                  return "邮件";
              case "apppush":
                  return "APPPUSH";
              case "miniprogramwechat":
                  return "微信小程序";
              case "miniprogrambaidu":
                  return "百度小程序";
              case "miniprogramdouyin":
                  return "抖音小程序";
              case "wechatofficialaccount":
                  return "微信公众号";
              case "feishurobot":
                  return "飞书机器人";
              case "feishu":
                  return "飞书";
              case "wechatcustommessage":
                  return "微信客服";
              case "wechatnews":
                  return "微信图文";
              default:
                  return "未知"

          }
      }



      $('#exampleTableEvents').bootstrapTable('destroy').bootstrapTable({
      method: "POST",
      dataType: 'json',
      url: server_context+"/push_task_list_by_page?"+$("#push_task_form").serialize(),
          search: true,
          pagination: true,
          showRefresh: true,
          showToggle: true,
          showColumns: true,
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
              loadIndex = layer.load(1);
              let resRepor = {
                  //服务端分页所需要的参数
                  limit: params.limit,
                  offset: params.offset
              };
              return resRepor;
          },
          // 请求完成回调 可处理请求到的数据
          responseHandler: res => {
              // 关闭加载层
              layer.close(loadIndex);
              layer.msg(res.msg);
              return {
                  "total":res.result.total,
                  "rows": res.result.rows
              }
          },
        columns: [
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
              field: 'request_id',
              title: '会话id',
              sortable:true,
              formatter: function(value, row, index) {
                  // 关键：将 Long 转为字符串，避免 Number 类型精度截取
                  return value + ''; // 简单粗暴，直接转字符串，保留所有位数
              }
          },
          {
              field: 'message_id',
              title: '消息id',
              sortable:true,
              formatter: function(value, row, index) {
                  // 关键：将 Long 转为字符串，避免 Number 类型精度截取
                  return value + ''; // 简单粗暴，直接转字符串，保留所有位数
              }
          },
          {
              field: 'source',
              title: '来源',
              sortable:false
          },
          {
              field: 'sub_source',
              title: '子来源',
              sortable:false
          },
          {
              field: 'template_id',
              title: '推送模版ID',
              sortable:false
          },
            {
                field: 'push_server',
                title: '当前推送服务',
                sortable:false,
                formatter: function (value, row, index) {
                    return get_push_server_name(value);
                }
            },
          {
              field: 'acc',
              title: '推送账号',
              sortable:false
          },
          {
              field: 'acc_type',
              title: '账号类型',
              sortable:false
          },
          {
              field: 'title',
              title: '推送标题',
              sortable:false
          },
          {
              field: 'sign_name',
              title: '内容签名',
              sortable:false
          },
          {
              field: 'channel',
              title: '渠道',
              sortable:false
          },
          {
              field: 'request_time',
              title: '请求时间,毫秒级时间戳',
              sortable:false,
              formatter: function (value, row, index) {
                  return is_empty(value) || value == null ? "": getMyDate(Number(value));
              }
          },
          {
              field: 'push_msg_type',
              title: '消息类型',
              sortable:false
          },
          {
              field: 'status',
              title: '当前任务状态',
              sortable:false
          },
          {
              field: 'error_code',
              title: '失败码',
              sortable:false
          },
          {
              field: 'error_msg',
              title: '失败说明',
              width: 200,
              formatter: function(value) {
                  if (is_empty(value)) return ''; // 空值处理
                  if (value.length > 100) {
                      return value.substring(0, 100);
                  }
                  return value;
              },
              sortable:false
          },
          {
              field: 'third_code',
              title: '第三方失败码',
              sortable:false
          },
          {
              field: 'third_msg',
              title: '第三方失败说明',
              sortable:false
          },
          {
              field: 'deliver_time',
              title: '送达时间',
              sortable:false,
              formatter: function (value, row, index) {
                  return is_empty(value) || value == null ? "": getMyDate(Number(value));
              }
          },
          {
              field: 'deliver_status',
              title: '送达状态',
              sortable:false
          },
          {
              field: 'content',
              title: '推送内容，支持变量',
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
        }]
    });

  })();
})(document, window, jQuery);
