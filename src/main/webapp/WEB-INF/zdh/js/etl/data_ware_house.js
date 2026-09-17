
(function(document, window, $) {

  // Example Bootstrap Table Events
  // ------------------------------
  (function() {
      var height=400;
      if($(document.body).height()*0.8>height){
          height=$(document.body).height()*0.8
      }
      $('#exampleTableEvents').attr("data-height",height);
      function deleteMs(id) {
          $.ajax({
              url: server_context+"/data_ware_house_del",
              data: "id=" + id,
              type: "post",
              async:false,
              dataType: "json",
              success: function (data) {
                  if(data.code != "200"){
                      layer.msg(data.msg);
                      return
                  }
                  $('#exampleTableEvents').bootstrapTable('refresh', {
                      url: server_context+"/data_ware_house_list2?"+$("#etl_task_form").serialize(),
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
              openTabPage(server_context+"/data_ware_house_detail_index.html?id=" + row.id, "表信息:"+row.issue_context)
          },
          // 'click #del': function (e, value, row, index) {
          //     layer.confirm('是否删除数据模型', {
          //         btn: ['确定','取消'] //按钮
          //     }, function(index){
          //         deleteMs(row.id);
          //         layer.close(layer.index);
          //     }, function(){
          //
          //     });
          // },
          'click #apply': function (e, value, row, index) {
              var applyFormHtml = '<div style="padding:15px;">' +
                  '<div class="form-group">' +
                  '<label>数据信息</label>' +
                  '<input class="form-control" type="text" value="' + (row.issue_context||'') + '" readonly style="background:#f5f5f5;">' +
                  '</div>' +
                  '<div class="form-group">' +
                  '<label>产品 <span style="color:red;">*</span></label>' +
                  '<select id="apply_product_code" class="form-control">' +
                  '<option value="">请选择产品</option>' +
                  '</select>' +
                  '</div>' +
                  '<div class="form-group">' +
                  '<label>归属组 <span style="color:red;">*</span></label>' +
                  '<select id="apply_dim_group" class="form-control">' +
                  '<option value="">请先选择产品</option>' +
                  '</select>' +
                  '</div>' +
                  '<div class="form-group">' +
                  '<label>申请说明</label>' +
                  '<textarea id="apply_reason" class="form-control" rows="3" placeholder="请输入申请原因（可选）"></textarea>' +
                  '</div>' +
                  '</div>';

              var applyLayerIndex = layer.open({
                  type: 1,
                  title: '申请数据',
                  area: ['450px', '420px'],
                  shadeClose: false,
                  content: applyFormHtml,
                  btn: ['提交申请', '取消'],
                  success: function(layero) {
                      // 加载产品列表
                      $.ajax({
                          url: server_context + "/get_dim_product",
                          type: "post",
                          dataType: "json",
                          success: function(data) {
                              if (data.code == '200' && data.result) {
                                  var opts = '<option value="">请选择产品</option>';
                                  for (var i = 0; i < data.result.length; i++) {
                                      var selected = data.result[i].dim_value_code === row.product_code ? ' selected' : '';
                                      opts += '<option value="' + data.result[i].dim_value_code + '"' + selected + '>' + data.result[i].dim_value_name + '</option>';
                                  }
                                  $('#apply_product_code').html(opts);
                                  // 触发加载归属组
                              }
                          }
                      });

                      // 产品变化时加载归属组
                      $(layero).find('#apply_product_code').on('change', function() {
                          var productCode = $(this).val();
                          if (!productCode) {
                              $('#apply_dim_group').html('<option value="">请先选择产品</option>');
                              return;
                          }
                          $.ajax({
                              url: server_context + "/get_dim_group",
                              type: "post",
                              dataType: "json",
                              data: "product_code=" + productCode,
                              success: function(data) {
                                  if (data.code == '200' && data.result) {
                                      var opts = '<option value="">请选择归属组</option>';
                                      for (var i = 0; i < data.result.length; i++) {
                                          opts += '<option value="' + data.result[i].dim_value_code + '">' + data.result[i].dim_value_name + '</option>';
                                      }
                                      $('#apply_dim_group').html(opts);
                                  } else {
                                      $('#apply_dim_group').html('<option value="">暂无归属组</option>');
                                  }
                              },
                              error: function() {
                                  $('#apply_dim_group').html('<option value="">加载失败</option>');
                              }
                          });
                      });

                      // 如果默认选中了产品，触发加载归属组
                      if ($('#apply_product_code').val()) {
                          $('#apply_product_code').trigger('change');
                      }
                  },
                  yes: function(index) {
                      var productCode = $('#apply_product_code').val();
                      var dimGroup = $('#apply_dim_group').val();
                      if (!productCode) {
                          layer.msg("请选择产品");
                          return;
                      }
                      if (!dimGroup) {
                          layer.msg("请选择归属组");
                          return;
                      }
                      $.ajax({
                          url: server_context + "/data_apply_add",
                          data: "issue_id=" + row.id + "&product_code=" + productCode + "&dim_group=" + dimGroup,
                          type: "post",
                          async: false,
                          dataType: "json",
                          success: function(data) {
                              layer.msg(data.msg);
                              if (data.code == '200') {
                                  layer.close(applyLayerIndex);
                              }
                          },
                          error: function(data) {
                              layer.msg("申请失败");
                          }
                      });
                  }
              });
          }
      };

      function operateFormatter(value, row, index) {
          return [
              ' <div class="btn-group" id="exampleTableEventsToolbar" role="group">' +
              ' <button id="edit" name="edit" type="button" class="btn btn-outline btn-sm" title="查看"><i class="glyphicon glyphicon-edit" aria-hidden="true"></i>编辑\n' +
              '                                    </button>',
              // ' <button id="del" name="del" type="button" class="btn btn-outline btn-sm" title="删除">\n' +
              // '                                        <i class="glyphicon glyphicon-trash" aria-hidden="true"></i>删除\n' +
              // '                                    </button>',
              ' <button id="apply" name="apply" type="button" class="btn btn-outline btn-sm" title="申请">\n' +
              '                                        <i class="glyphicon glyphicon-open" aria-hidden="true"></i>\n' +
              '                                    </button>'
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


      $('#exampleTableEvents').bootstrapTable({
      method: "POST",
      url: server_context+"/data_ware_house_list2?"+$("#etl_task_form").serialize(),
      search: false,
      pagination: false,
      showRefresh: false,
      showToggle: false,
      showColumns: false,
      iconSize: 'outline',
      toolbar: '#exampleTableEventsToolbar',
      icons: {
        refresh: 'glyphicon-repeat',
        toggle: 'glyphicon-list-alt',
        columns: 'glyphicon-list'
      },
          responseHandler:function (res) {
              if(res.code != "200"){
                  layer.msg(res.msg);
                  return ;
              }
              return res.result;
          },
        columns: [{
            checkbox: true,
            field:'state',
            sortable:false
        }, {
            field: 'id',
            title: 'ID',
            sortable:false
        }, {
            field: 'issue_context',
            title: '发布数据说明',
            sortable:false
        },{
            field: 'data_source_type_input',
            title: '输入数据源类型',
            sortable:false
        }, {
            field: 'data_sources_table_name_input',
            title: '输入数据源表',
            sortable:false
        },{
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
        }]
    });

    var $result = $('#examplebtTableEventsResult');

      function openTabPage(url, title) {
          var wpd = $(window.parent.document);
          var mainContent = wpd.find('.J_mainContent');
          var thisIframe = mainContent.find("iframe[data-id='" + url + "']");
          var pageTabs = wpd.find('.J_menuTabs .page-tabs-content ')
          pageTabs.find(".J_menuTab.active").removeClass("active");
          mainContent.find("iframe").css("display", "none");
          if (thisIframe.length > 0) {	// 选项卡已打开
              thisIframe.css("display", "inline");
              pageTabs.find(".J_menuTab[data-id='" + url + "']").addClass("active");
          } else {
              var menuItem = wpd.find("a.J_menuItem[href='" + url + "']");
              var dataIndex = title == undefined ? menuItem.attr("data-index") : '9999';
              var _title = title == undefined ? menuItem.find('.nav-label').text() : title;
              var iframe = '<iframe class="J_iframe" name="iframe' + dataIndex + '" width="100%" height="100%" src="' + url + '" frameborder="0" data-id="' + url
                  + '" seamless="" style="display: inline;"></iframe>';
              pageTabs.append(
                  ' <a href="javascript:;" class="J_menuTab active" data-id="' + url + '">' + _title + ' <i class="fa fa-times-circle"></i></a>');
              mainContent.append(iframe);
              //显示loading提示
              var loading = top.layer.load();
              mainContent.find('iframe:visible').load(function () {
                  //iframe加载完成后隐藏loading提示
                  top.layer.close(loading);
              });
          }

      }
  })();
})(document, window, jQuery);
