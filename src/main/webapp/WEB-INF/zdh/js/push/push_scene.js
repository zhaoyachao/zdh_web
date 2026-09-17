(function(document, window, $) {

  // Example Bootstrap Table Events
  // ------------------------------
  (function() {
      var height=400;
      if($(document.body).height()*0.8>height){
          height=$(document.body).height()*0.8
      }
      $('#exampleTableEvents').attr("data-height",height);

      // 新增：新标签页打开场景配置页
      $('#add').click(function () {
          openTabPage(server_context+"/push_scene_add_index?id=-1", "场景推送配置");
      });

      // 编辑：新标签页打开场景配置页
      $('#edit').click(function () {
        var rows = $("#exampleTableEvents").bootstrapTable('getSelections');
        if (rows.length == 0) {
            layer.msg("请先选择要编辑的记录!");
            return;
        } else if (rows.length > 1) {
            layer.msg("只能选择一条记录进行编辑!");
            return;
        } else {
            var row = rows[0];
            openTabPage(server_context+"/push_scene_add_index?id="+row.id, "场景推送配置-"+row.scene_name);
        }
      });

      // 删除
      $('#remove').click(function () {
        var rows = $("#exampleTableEvents").bootstrapTable('getSelections');
        if (rows.length == 0) {
            layer.msg("请先选择要删除的记录!");
            return;
        } else {
            layer.confirm('是否删除场景推送配置', {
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
              url : server_context+"/push_scene_delete",
              data : "ids=" + ids,
              type : "post",
              dataType : "json",
              success : function(data) {
                  if(data.code != '200'){
                      layer.msg("执行失败");
                      return ;
                  }
                  layer.msg("执行成功");
                  $('#exampleTableEvents').bootstrapTable('refresh', {
                      url: server_context+"/push_scene_list_by_page?"+$("#push_scene_form").serialize(),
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
              error : function (data) {
                  console.info("error: " + data.responseText);
              }
          });
      }

      window.operateEvents = {
          'click #edit': function (e, value, row, index) {
              openTabPage(server_context+"/push_scene_add_index?id="+row.id, "场景推送配置-"+row.scene_name);
          },
          'click #del': function (e, value, row, index) {
              layer.confirm('是否删除场景推送配置', {
                  btn: ['确定','取消']
              }, function(index){
                  var ids = new Array();
                  ids.push(row.id);
                  deleteMs(ids);
                  layer.close(layer.index)
              }, function(){

              });
          },
          'click #view': function (e, value, row, index) {
              openTabPage(server_context+"/push_scene_exec_log_index?id="+row.id, "场景推送记录-"+row.scene_name+"-"+row.id);
          }
      };

      function operateFormatter(value, row, index) {
          var edit_class = "btn btn-primary btn-xs "+ get_edit_class(row);
          var del_class = "btn btn-danger btn-xs "+ get_del_class(row);
          return [
              ' <div class="btn-group" id="exampleTableEventsToolbar" role="group">' +
              ' <button id="edit" name="edit" type="button" class="'+edit_class+'" title="编辑"><i class="glyphicon glyphicon-edit" aria-hidden="true"></i>编辑\n' +
              '                                    </button>',
              ' <button id="del" name="del" type="button" class="'+del_class+'" title="删除">\n' +
              '                                        <i class="glyphicon glyphicon-trash" aria-hidden="true"></i>删除\n' +
              '                                    </button>',
              ' <button id="view" name="view" type="button" class="btn btn-outline btn-sm" title="历史记录">\n' +
              '                                        <i class="glyphicon glyphicon-eye-open" aria-hidden="true"></i>\n' +
              '                                    </button>'
               +
              '</div>'
          ].join('');
      }

      function paramsMatter(value, row, index) {
          var span = document.createElement("span");
          span.setAttribute("title", value);
          span.innerHTML = value;
          return span.outerHTML;
      }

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
              oTime = oYear +'-'+ getzf(oMonth) +'-'+ getzf(oDay) +" "+getzf(oHour)+":"+getzf(oMin)+":"+getzf(oSen);
          return oTime;
      };

      function getzf(num){
          if(parseInt(num) < 10){
              num = '0'+num;
          }
          return num;
      }

      function sceneTypeFormatter(value, row, index) {
          if (value == 'file_push') {
              return '<span class="label label-primary">文件推送</span>';
          } else {
              return '<span class="label label-default">' + (value||'未知') + '</span>';
          }
      }

      function statusFormatter(value, row, index) {
          if (value == '0') {
              return '<span class="label label-default">草稿</span>';
          } else if (value == '1') {
              return '<span class="label label-primary">启用</span>';
          } else if (value == '2') {
              return '<span class="label label-warning">停用</span>';
          } else {
              return '<span class="label label-default">' + (value||'未知') + '</span>';
          }
      }

      // 新标签页打开
      function openTabPage(url, title) {
          var wpd = $(window.parent.document);
          var mainContent = wpd.find('.J_mainContent');
          var thisIframe = mainContent.find("iframe[data-id='" + url + "']");
          var pageTabs = wpd.find('.J_menuTabs .page-tabs-content ')
          pageTabs.find(".J_menuTab.active").removeClass("active");
          mainContent.find("iframe").css("display", "none");
          if (thisIframe.length > 0) {
              thisIframe.css("display", "inline");
              pageTabs.find(".J_menuTab[data-id='" + url + "']").addClass("active");
          } else {
              var dataIndex = '9999';
              var _title = title == undefined ? '场景推送配置' : title;
              var iframe = '<iframe class="J_iframe" name="iframe' + dataIndex + '" width="100%" height="100%" src="' + url + '" frameborder="0" data-id="' + url
                  + '" seamless="" style="display: inline;"></iframe>';
              pageTabs.append(
                  ' <a href="javascript:;" class="J_menuTab active" data-id="' + url + '">' + _title + ' <i class="fa fa-times-circle"></i></a>');
              mainContent.append(iframe);
              var loading = top.layer.load();
              mainContent.find('iframe:visible').load(function () {
                  top.layer.close(loading);
              });
          }
      }

      $('#exampleTableEvents').bootstrapTable('destroy').bootstrapTable({
      method: "POST",
      url: server_context+"/push_scene_list_by_page?"+$("#push_scene_form").serialize(),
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
            field: 'scene_code',
            title: '场景编码',
            sortable:true,
            formatter: paramsMatter,
            cellStyle: formatTableUnit
        }, {
            field: 'scene_name',
            title: '场景名称',
            sortable:true,
            formatter: paramsMatter,
            cellStyle: formatTableUnit
        }, {
            field: 'scene_type',
            title: '场景类型',
            sortable:true,
            formatter: sceneTypeFormatter
        }, {
            field: 'product_code',
            title: '归属产品',
            sortable:true,
            formatter: paramsMatter,
            cellStyle: formatTableUnit
        }, {
            field: 'status',
            title: '状态',
            sortable:true,
            formatter: statusFormatter
        }, {
            field: 'description',
            title: '描述',
            sortable:true,
            formatter: paramsMatter,
            cellStyle: formatTableUnit
        }, {
            field: 'create_time',
            title: '创建时间',
            sortable:true,
            formatter: function (value, row, index) {
                return getMyDate(value);
            }
        },{
            field: 'operate',
            title: '操作',
            events: operateEvents,
            width:250,
            formatter: operateFormatter
        }]
    });

  })();
})(document, window, jQuery);
