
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
              title: '短信签名配置',
              shadeClose: false,
              resize: true,
              fixed: false,
              maxmin: true,
              shade: 0.1,
              area : ['100%', '100%'],
              content: server_context+"/sms_signature_add_index?id=-1",
              end : function () {
                  $('#exampleTableEvents-table').bootstrapTable('destroy');
                  $('#exampleTableEvents').bootstrapTable('refresh', {
                      url: server_context+"/sms_signature_list_by_page?"+$("#sms_signature_form").serialize()+"&tm="+new Date(),
                      contentType: "application/json;charset=utf-8",
                      dataType: "json",
                      queryParams: function (params) {
                          let resRepor = {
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
        var rows = $("#exampleTableEvents").bootstrapTable('getSelections');
        if (rows.length == 0) {
            layer.msg("请先选择要删除的记录!");
            return;
        } else {
            layer.confirm('是否删除签名', {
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
              url : server_context+"/sms_signature_delete",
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
                      url: server_context+"/sms_signature_list_by_page?"+$("#sms_signature_form").serialize(),
                      contentType: "application/json;charset=utf-8",
                      dataType: "json",
                      queryParams: function (params) {
                          let resRepor = {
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
              top.layer.open({
                  type: 2,
                  title: '短信签名配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['100%', '100%'],
                  content: server_context+"/sms_signature_add_index?id="+row.id,
                  end:function () {
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url : server_context+'/sms_signature_list_by_page?'+$("#sms_signature_form").serialize(),
                          contentType: "application/json;charset=utf-8",
                          dataType: "json",
                          queryParams: function (params) {
                              let resRepor = {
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
              top.layer.open({
                  type: 2,
                  title: '短信签名配置',
                  shadeClose: false,
                  resize: true,
                  fixed: false,
                  maxmin: true,
                  shade: 0.1,
                  area : ['100%', '100%'],
                  content: server_context+"/sms_signature_add_index?id="+row.id+"&is_copy=true",
                  end:function () {
                      $('#exampleTableEvents').bootstrapTable('refresh', {
                          url: server_context+"/sms_signature_list_by_page?"+$("#sms_signature_form").serialize(),
                          contentType: "application/json;charset=utf-8",
                          dataType: "json",
                          queryParams: function (params) {
                              let resRepor = {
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
              layer.confirm('是否删除签名', {
                  btn: ['确定','取消']
              }, function(index){
                  var ids = new Array();
                  ids.push(row.id);
                  deleteMs(ids);
                  layer.close(layer.index)
              }, function(){

              });
          },
          'click #report': function (e, value, row, index) {
              layer.confirm('确定提交报备？', {
                  btn: ['确定','取消']
              }, function(index){
                  $.ajax({
                      url : server_context+"/sms_signature_report",
                      data : "id=" + row.id,
                      type : "post",
                      dataType : "json",
                      success : function(data) {
                          if(data.code != '200'){
                              layer.msg(data.msg || "报备失败");
                              return ;
                          }
                          layer.msg("已提交报备");
                          $('#exampleTableEvents').bootstrapTable('refresh', {
                              url: server_context+"/sms_signature_list_by_page?"+$("#sms_signature_form").serialize(),
                              contentType: "application/json;charset=utf-8",
                              dataType: "json",
                              queryParams: function (params) {
                                  let resRepor = {
                                      limit: params.limit,
                                      offset: params.offset
                                  };
                                  return resRepor;
                              }
                          });
                      },
                      error: function (data) {
                          layer.msg("报备失败");
                      }
                  });
                  layer.close(layer.index)
              }, function(){

              });
          }
      };

      function operateFormatter(value, row, index) {
          var edit_class = "btn btn-outline btn-sm "+ get_edit_class(row);
          var copy_class = "btn btn-outline btn-sm "+ get_edit_class(row);
          var del_class = "btn btn-outline btn-sm "+ get_del_class(row);
          var report_class = "btn btn-outline btn-sm "+ get_edit_class(row);
          // 报备中的不允许再次报备
          if(row.report_status == '1'){
              report_class = "btn btn-outline btn-sm disabled";
          }
          return [
              ' <div class="btn-group" id="exampleTableEventsToolbar" role="group">' +
              ' <button id="edit" name="edit" type="button" class="'+edit_class+'" title="编辑"><i class="glyphicon glyphicon-edit" aria-hidden="true"></i></button>',
              ' <button id="copy" name="copy" type="button" class="'+copy_class+'" title="复制"><i class="glyphicon glyphicon-copyright-mark" aria-hidden="true"></i></button>',
              ' <button id="del" name="del" type="button" class="'+del_class+'" title="删除"><i class="glyphicon glyphicon-trash" aria-hidden="true"></i></button>',
              ' <button id="report" name="report" type="button" class="'+report_class+'" title="提交报备"><i class="glyphicon glyphicon-upload" aria-hidden="true"></i></button>',
              '</div>'
          ].join('');
      }

      window.operateEvents2 = {
          'click #status': function (e, value, row, index) {
              var text = "是否禁用签名";
              var to_status = 2;
              if(row.status==0|| row.status == 2){
                  text = "是否启用签名";
                  to_status = 1;
              }
              layer.confirm(text, {
                  btn: ['确定','取消']
              }, function(index){
                  $.ajax({
                      url : server_context+"/sms_signature_update_status",
                      data : {"id": row.id, "status": to_status},
                      type : "post",
                      dataType : "json",
                      success : function(data) {
                          if(data.code != '200'){
                              parent.layer.msg("执行失败");
                              return ;
                          }
                          parent.layer.msg("执行成功");
                          $('#exampleTableEvents').bootstrapTable('refresh', {
                              url: server_context+"/sms_signature_list_by_page?"+$("#sms_signature_form").serialize(),
                              contentType: "application/json;charset=utf-8",
                              dataType: "json",
                              queryParams: function (params) {
                                  let resRepor = {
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
      };

      function paramsMatter(value, row, index) {
          var span = document.createElement("span");
          span.setAttribute("title", value);
          span.innerHTML = value;
          return span.outerHTML;
      }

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
          if(parseInt(num) < 10){
              num = '0'+num;
          }
          return num;
      }

      // 签名来源格式化
      function signatureSourceFormatter(value) {
          var map = {
              '0': '企事业单位全称',
              '1': '工信部备案网站',
              '2': 'APP',
              '3': '公众号/小程序',
              '4': '电商平台',
              '5': '商标注册证'
          };
          return map[value] || value;
      }

      // 签名用途格式化
      function signaturePurposeFormatter(value) {
          var map = {'0': '自用', '1': '他用'};
          return map[value] || value;
      }

      $('#exampleTableEvents').bootstrapTable('destroy').bootstrapTable({
      method: "POST",
      url: server_context+"/sms_signature_list_by_page?"+$("#sms_signature_form").serialize(),
          dataType: 'json',
          search: true,
          pagination: true,
          showRefresh: true,
          showToggle: true,
          showColumns: true,
          showLoading: true,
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
          let resRepor = {
              limit: params.limit,
              offset: params.offset
          };
          return resRepor;
      },
     responseHandler: res => {
              layer.msg(res.msg);
              return {
                  "total":res.result.total,
                  "rows": res.result.rows
              }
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
          field: 'signature_name',
          title: '签名名称',
          sortable:true,
      }, {
          field: 'signature_code',
          title: '签名编码',
          sortable:true,
          formatter: function(value) {
              return '【' + value + '】';
          }
      }, {
          field: 'signature_source',
          title: '签名来源',
          sortable:true,
          formatter: function(value) {
              var context = signatureSourceFormatter(value);
              return '<span class="btn btn-primary btn-xs">' + context + '</span>';
          }
      }, {
          field: 'signature_purpose',
          title: '签名用途',
          sortable:true,
          formatter: function(value) {
              return signaturePurposeFormatter(value);
          }
      }, {
          field: 'report_channel_server',
          title: '报备通道商',
          sortable:true,
      }, {
          field: 'report_status',
          title: '报备状态',
          sortable:true,
          formatter: function(value) {
              var map = {'0': '待报备', '1': '报备中', '2': '报备通过', '3': '报备失败'};
              var colorMap = {'0': 'btn-default', '1': 'btn-warning', '2': 'btn-primary', '3': 'btn-danger'};
              return '<span class="btn '+colorMap[value]+' btn-xs">' + (map[value]||'未知') + '</span>';
          }
      }, {
          field: 'create_time',
          title: '创建时间',
          sortable:true,
          formatter: function (value) {
              return getMyDate(value);
          }
      }, {
          field: 'status',
          title: '启用状态',
          sortable: true,
          width:100,
          events: operateEvents2,
          formatter: function (value) {
              var context = "未启用";
              var class_str = "btn-danger btn-xs";
              if (value == "0") { context = "未启用"; class_str = "btn-danger btn-xs"; }
              if (value == "1") { context = "启用"; class_str = "btn-primary btn-xs"; }
              if (value == "2") { context = "禁用"; class_str = "btn-danger btn-xs"; }

              return '<div style="text-align:center"><div class="btn-group"><button id="status" type="button" class="btn '+class_str+'">'+context+'</button></div></div>';
          }
      }, {
          field: 'operate',
          title: '操作',
          events: operateEvents,
          width:180,
          formatter: operateFormatter
      }]
    });

  })();
})(document, window, jQuery);
