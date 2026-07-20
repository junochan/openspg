(("undefined"!=typeof globalThis?globalThis:self)["makoChunk_open-semantic-graph"]=("undefined"!=typeof globalThis?globalThis:self)["makoChunk_open-semantic-graph"]||[]).push([["32e61597"],{"6241ff32":function(e,n,t){"use strict";t.d(n,"__esModule",{value:!0}),t.e(n,{DrawerStyle:function(){return p;},PropertyTable:function(){return u;},PropertyTitle:function(){return m;},RadioGroup:function(){return c;},SiderBtn:function(){return b;},SiderBtnContainer:function(){return w;},SiderContainer:function(){return f;},StyleMenu:function(){return x;},StyledDescriptions:function(){return h;},TabBar:function(){return g;}});var o=t("777fffbe"),i=t("82f158a8"),a=t("a99b5a6f"),d=o._(t("0ba8d2ca")),r=o._(t("cf9136c5")),l=o._(t("00408d1a")),s=o._(t("245bf2cc"));let p=(0,a.createGlobalStyle)`
  .akg-components-drawer {
    .ant-drawer-header {
      border-bottom: none;
    }
    .akg-components-drawer-body{
      height: 100%;
    }
  }
`,c=(0,a.styled)(l.default.Group)`
  position: absolute;
  left: 24px;
  top: 24px;
`,g=(0,a.styled)(l.default.Group)`
  position: sticky;
  z-index: 10;
  top: 0;
  padding: 0px 24px 16px !important;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
`,u=(0,a.styled)(s.default)`
  .ant-table-tbody {
    & > tr {
      height: 40px;
      & > td {
        padding: 0;
        padding-left: 16px;
      }
      &.with-children > td:first-child {
        padding-left: 3px;
      }
    }
  }
`,m=(0,a.styled)(i.Title)`
  position: sticky;
  top: 49px;
  z-index: 6;
  padding: 8px 16px 8px 24px;
  background: #fff;

  & > div {
    margin-bottom: 0;
  }
`,h=(0,a.styled)(d.default)`
  .ant-descriptions-item-content {
    color: var(--deep-blue-68);
    &-extra {
      color: var(--deep-blue-35);
    }
  }
`,f=a.styled.div`
  background: #f0f2f500;
  box-shadow: 1px 0px 0 0px #000a1a0f;
  height: 100%;
  position: relative;
`,x=(0,a.styled)(r.default)`
  border-right: none !important;
  background-color: #f0f2f500;
  width: 168px;
  padding: 8px;
  .ant-menu-item {
    color: #000a1ae3;
    border-radius: 6px;
  }
  .ant-menu-item-selected,
  .ant-menu-submenu-selected .ant-menu-item-selected {
    color: #2f54eb;
    background-color: #00000005 !important;
  }
  .ant-menu-item-selected::after {
    display: none;
  }
`,b=a.styled.div`
  width: 80px; /* 原始宽度 */
  height: 14px; /* 原始高度 */
  background-color: #5273a80f; /* 背景颜色 */
  clip-path: polygon(20% 0%, 80% 0%, 100% 100%, 0% 100%); /* 原始裁剪路径 */
  transform-origin: center; /* 以中心点为基准进行旋转 */
  position: absolute;
  right: -40px;
  top: 50%;
  transform: rotate(90deg) translateY(-50%);
`,w=a.styled.div`
  width: 14px;
  height: 84px;
  cursor: pointer;
  filter: drop-shadow(1px 0 0 #e5e6e8);
  position: absolute;
  top: 50%;
  right: -14px;
  z-index: 10;
  transform: translateY(-50%);
  .shape {
    position: absolute;
    top: 0;
    bottom: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: auto 0;
    overflow: hidden;
    cursor: pointer;
    .shapeContent {
      position: relative;
      display: inline-block;
      width: 14px;
      height: 50px;
      background: #f7f8fa;
      border-radius: 6px;
    }
    .shapeContent::before {
      position: absolute;
      right: 0;
      left: -4px;
      z-index: 999;
      width: 18px;
      height: 23px;
      background: inherit;
      content: '';
      bottom: 2px;
      border-radius: 0 0 6px;
      transform: rotate(-40deg);
      transform-origin: 100% 100%;
    }
    .shapeContent::after {
      position: absolute;
      right: 0;
      left: -4px;
      z-index: 999;
      width: 18px;
      height: 23px;
      background: inherit;
      top: 2px;
      border-radius: 0 6px 0 0;
      transform: rotate(40deg);
      transform-origin: 100% 0;
      content: '';
    }
    .icon {
      position: absolute;
      top: 50%;
      left: 0;
      color: #ccc;
      font-size: 10px;
      transform: translateY(-50%);
      stroke: #ccc;
      stroke-width: 10;
    }
  }
`;},"82f158a8":function(e,n,t){"use strict";t.d(n,"__esModule",{value:!0}),t.d(n,"Title",{enumerable:!0,get:function(){return r;}});var o=t("4a5e97b9"),i=t("a99b5a6f");t("c9111fc6");var a=t("b53a8596");let d=i.styled.div`
  .header {
    color: var(--dark-shade-85);
    font-weight: var(--font-medium);
    font-size: ${({$level:e})=>"page"===e?"var(--h1-font-size)":"var(--h3-font-size)"};
    line-height: ${({$level:e})=>"page"===e?"28px":"24px"};
  }
`,r=({className:e,style:n,level:t="page",title:r,titleExtra:l,showBack:s=!1,goBackCb:p,children:c})=>{let g=(0,i.useNavigate)();return(0,o.jsxs)(d,{$level:t,className:e,style:n,children:[(0,o.jsxs)("div",{className:"flex-row mb16",children:[(0,o.jsxs)("div",{className:"header",children:[s&&(0,o.jsx)(i.Icon,{className:"icon mr8 pointer",icon:"ant-design:arrow-left-outlined",onClick:()=>(0,a.isFunction)(p)?p():g(-1)}),r]}),(0,o.jsx)("div",{children:l})]}),(0,o.jsx)("div",{children:c})]});};},cba47fe0:function(e,n,t){t.d(n,"__esModule",{value:!0}),t.e(n,{default:function(){return k;}});var o=t("777fffbe"),i=t("852bbaa9"),a=t("4a5e97b9"),d=t("a99b5a6f"),r=t("c9111fc6"),l=i._(r),s=t("bf67d03f"),p=o._(s),c=t("4ea0dba8"),g=t("bb690f5d"),u=t("5e4a088b"),m=t("d9d09de9"),h=o._(m),f=t("d3afc76b"),x=t("6241ff32");let b=e=>e.reduce((e,n)=>{if(!n.path||n.hideInMenu)return e;if(n.ignoreCurrLayerMenu)return[...e,...b(n.routes||[])];let t=n.routes&&Array.isArray(n.routes)&&!n.hideChildrenInMenu?b(n.routes):void 0;return e.concat({label:(0,a.jsx)(g.EllipsisTextTip,{text:p.default.get(n.name)||n.name,tooltipProps:{placement:"right"}}),...n.icon&&{icon:(0,a.jsx)(u.Icon,{icon:n.icon,style:{width:16,height:16,lineHeight:"16px"}})},key:n.path,children:t});},[]).filter(Boolean),w=l.default.memo(()=>{let{pathname:e}=(0,d.useLocation)(),n=(0,d.useNavigate)(),[t]=(0,d.useSearchParams)(),o="/"+e.split("/")[1],i=[o+"/"+e.split("/")[2]],[r,s]=(0,l.useState)(i),[p,g]=(0,l.useState)(i),u=f.routes.find(e=>e.path===o),m=b((null==u?void 0:u.routes)||[]);(0,l.useEffect)(()=>{let n=e.split("/"),t=n.reduce((e,t,o)=>(t&&e.push(n.slice(0,o+1).join("/")),e),[]);s(t),g(t);},[e]);let[w,k]=(0,l.useState)(!1);return(0,a.jsxs)(x.SiderContainer,{children:[(0,a.jsx)(x.SiderBtnContainer,{onClick:()=>k(e=>!e),children:(0,a.jsx)("span",{className:"shape",children:(0,a.jsx)("span",{className:"shapeContent",children:(0,a.jsx)(h.default,{className:"icon",rotate:w?180:0})})})}),(0,a.jsx)(x.StyleMenu,{mode:"inline",onClick:e=>{let{key:o}=e;n((0,c.urlPathWithQuery)(o,[],t));},selectedKeys:r,openKeys:p,onOpenChange:g,items:m,inlineCollapsed:w})]});});function k(){return(0,a.jsxs)("div",{style:{display:"flex",height:"100%",overflow:"hidden"},children:[(0,a.jsx)(w,{}),(0,a.jsx)("div",{style:{flex:1,height:"100%",overflow:"hidden"},children:(0,a.jsx)(d.Outlet,{})})]});}},d3afc76b:function(e,n,t){"use strict";t.d(n,"__esModule",{value:!0}),t.d(n,"routes",{enumerable:!0,get:function(){return o;}});let o=[{path:"",redirect:"/knowledge"},{path:"/",redirect:"/knowledge"},{name:{id:"spg.Arrange.Config.KnowledgeBase",dm:"\u77E5\u8BC6\u5E93"},path:"/knowledge",routes:[{path:"",component:"./Home/List",name:"\u77E5\u8BC6\u5E93\u5217\u8868"},{path:"/knowledge/create",component:"./Home/CreateNew",name:"\u521B\u5EFA\u77E5\u8BC6\u5E93",hideInMenu:!0,hideChildrenInMenu:!0},{path:"/knowledge/detail",navPath:"/knowledge/detail/task",component:"./KnowledgeModeling/Layout",name:"\u77E5\u8BC6\u5E93\u8BE6\u60C5",ignoreCurrLayerMenu:!0,routes:[{path:"",redirect:"/knowledge/detail/task"},{path:"/knowledge/detail/task",hideChildrenInMenu:!0,name:{id:"spg.Home.components.ProjectCard.KnowledgeBuilding",dm:"\u77E5\u8BC6\u5E93\u6784\u5EFA"},icon:"ant-design:container-outlined",routes:[{path:"",component:"./KnowledgeModeling/KnowledgeTask"},{path:"/knowledge/detail/task/edit",component:"./KnowledgeModeling/EditTask"},{path:"/knowledge/detail/task/details",component:"./KnowledgeModeling/KnowledgeDetails"}]},{path:"/knowledge/detail/model",hideChildrenInMenu:!0,name:{id:"spg.KnowledgeModeling.KnowledgeModel.KnowledgeModel",dm:"\u77E5\u8BC6\u6A21\u578B"},icon:"local:model",routes:[{path:"",component:"./KnowledgeModeling/KnowledgeModel"},{name:{id:"spg.config.routes.ConceptualModel",dm:"\u6982\u5FF5\u6A21\u578B"},path:"/knowledge/detail/model/conceptual",component:"./KnowledgeModeling/ConceptualModel"},{name:{id:"spg.config.routes.RuleList",dm:"\u89C4\u5219\u5217\u8868"},path:"/knowledge/detail/model/ruleManager",component:"./KnowledgeModeling/RuleList"}]},{path:"/knowledge/detail/exploration",hideChildrenInMenu:!0,name:{id:"spg.KnowledgeModeling.KnowledgeExploration.KnowledgeExploration",dm:"\u77E5\u8BC6\u63A2\u67E5"},icon:"ant-design:deployment-unit-outlined",component:"./KnowledgeModeling/KnowledgeExploration",routes:[{path:"",redirect:"/knowledge/detail/exploration/manage",keepQuery:!0},{path:"/knowledge/detail/exploration/manage",component:"./KnowledgeModeling/KnowledgeExploration/Manage"}]},{path:"/knowledge/detail/callbackTest",hideChildrenInMenu:!0,name:{id:"spg.routes.Retrieval",dm:"\u53EC\u56DE\u6D4B\u8BD5"},icon:"ant-design:file-done-outlined",routes:[{path:"",component:"./KnowledgeModeling/CallbackTest"}]},{path:"/knowledge/detail/settings",keepQuery:!0,name:{id:"spg.routes.name.Configuration",dm:"\u914D\u7F6E"},icon:"ant-design:setting-outlined",component:"./ProjectConfig/Config/Project"},{path:"/knowledge/detail/permission",keepQuery:!0,name:{id:"spg.ProjectConfig.Permission.Permissions",dm:"\u6743\u9650"},icon:"ant-design:team-outlined",component:"./ProjectConfig/Permission"}]}]},{name:{dm:"\u767B\u5F55"},path:"/login",component:"./Login",layout:!1},{path:"/noProjectPermission",keepQuery:!0,component:"./NoProjectPermission"},{name:{id:"spg.DialogContainer.AnswerContent.ListView.Application",dm:"\u5E94\u7528"},path:"/application",routes:[{path:"",component:"./Application/List"},{name:{},path:"/application/detail",navPath:"/application/detail",component:"./Application/Detail/Layout",ignoreCurrLayerMenu:!0,icon:"ant-design:container-outlined",keepQuery:!0,routes:[{path:"",redirect:"/application/detail/arrange",keepQuery:!0},{name:{id:"spg.Arrange.Title.Choreography",dm:"\u7F16\u6392"},path:"/application/detail/arrange",component:"./Application/Detail/Arrange",icon:"ant-design:project-outlined",keepQuery:!0},{path:"/application/detail/integrate",component:"./Application/Detail/Integrate",name:{id:"spg.detail.integration",dm:"\u96C6\u6210"},icon:"ant-design:appstore-outlined",keepQuery:!0},{path:"/application/detail/monitor",component:"./Application/Detail/Monitor",name:{id:"spg.GlobalRightHeader.UserMenu.Monitoring",dm:"\u76D1\u6D4B"},icon:"ant-design:fund-view-outlined",keepQuery:!0},{path:"/application/detail/permission",component:"./Application/Detail/Permission",name:{id:"spg.ProjectConfig.Permission.Permissions",dm:"\u6743\u9650"},icon:"ant-design:team-outlined",keepQuery:!0}]}]},{name:{id:"",dm:""},path:"/app/:access_token",component:"./AnalysisReasoning",headerRender:!1},{path:"/setting",component:"./Setting",hideInMenu:!0,hideChildrenInMenu:!0,routes:[{path:"",redirect:"/setting/model"},{name:{id:"spg.Setting.Model.ModelConfiguration",dm:"\u6A21\u578B\u914D\u7F6E"},path:"/setting/model",component:"./Setting/Model"},{name:{id:"spg.GlobalRightHeader.UserMenu.DataSourceConfiguration",dm:"\u6570\u636E\u6E90\u914D\u7F6E"},path:"/setting/dataSource",component:"./Setting/DataSource"},{name:{id:"spg.GlobalRightHeader.UserMenu.Monitoring",dm:"\u76D1\u6D4B"},path:"/setting/monitor",component:"./Setting/Monitor"},{name:{id:"spg.Home.GlobalConfig.UserConfiguration",dm:"\u7528\u6237\u914D\u7F6E"},path:"/setting/userConfig",component:"./Home/GlobalConfig/UserConfig"}]}];}}]);