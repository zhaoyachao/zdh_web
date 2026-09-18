
(function(document, window, $) {

  // Example Bootstrap Table Events
  // ------------------------------
  (function() {
      var height=400;
      if($(document.body).height()*0.8>height){
          height=$(document.body).height()*0.8
      }
      $('#exampleTableEvents').attr("data-height",height);


      window.operateEvents = {
          'click #edit': function (e, value, row, index) {
              openTabPage(server_context+"/role_add_index.html?id="+row.id, "角色配置");
          }
      };

      function operateFormatter(value, row, index) {
          return [
              '<div role="group">',
              '<button id="edit" name="edit" type="button" class="btn btn-outline btn-sm" title="更新"><i class="glyphicon glyphicon-edit" aria-hidden="true"></i>编辑</button>',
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
          field: 'user_name',
          title: '用户名',
          sortable:true
      },{
          field: 'operate_url',
          title: '操作url',
          sortable:false
      },{
          field: 'operate_context',
          title: '操作说明',
          sortable:false
      },{
          field: 'create_time',
          title: '操作时间',
          formatter: getMyDate,
          sortable:false
      },{
          field: 'time',
          title: '响应时间(秒)',
          sortable:false
      },{
          field: 'operate_input',
          title: '输入参数',
          sortable:false,
          formatter: paramsMatter
      },{
          field: 'operate_output',
          title: '输出参数',
          sortable:false,
          formatter: paramsMatter
      }];

      var url = server_context+"/user_operate_log_list?random="+new Date().getTime();
      var bootstrapTableConf = getTablePageCommon(url);
      bootstrapTableConf['columns'] = columns;
      $('#exampleTableEvents').bootstrapTable(bootstrapTableConf);
    function openTabPage(url, title) {
          var wpd = $(window.parent.document);
          var mainContent = wpd.find('.J_mainContent');
          var thisIframe = mainContent.find("iframe[data-id='" + url + "']");
          var pageTabs = wpd.find('.J_menuTabs .page-tabs-content ');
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
