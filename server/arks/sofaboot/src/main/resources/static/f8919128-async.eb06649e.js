(("undefined"!=typeof globalThis?globalThis:self)["makoChunk_open-semantic-graph"]=("undefined"!=typeof globalThis?globalThis:self)["makoChunk_open-semantic-graph"]||[]).push([["f8919128"],{"6022918c":function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.e(t,{create:function(){return a;},createApiKey:function(){return i;},deleteApiKey:function(){return d;},deleteUsingDELETE:function(){return r;},deploy:function(){return l;},getApiKeyInfo:function(){return p;},getAppInfo:function(){return s;},getAppInfoByAccessToken:function(){return c;},getAppList:function(){return u;},update:function(){return g;},updateAccessToken:function(){return m;}});var o=n("5e4a088b");async function a(e,t){return(0,o.request)("/v1/app",{method:"POST",headers:{"Content-Type":"application/json"},data:e,...t||{}});}async function i(e,t,n){let{appid:a}=e;return(0,o.request)(`/v1/app/${a}/apikey`,{method:"POST",headers:{"Content-Type":"application/json"},params:{...e},data:t,...n||{}});}async function r(e,t){let{appid:n}=e;return(0,o.request)(`/v1/app/${n}`,{method:"DELETE",params:{...e},...t||{}});}async function d(e,t){let{appid:n,apiKey:a}=e;return(0,o.request)(`/v1/app/${n}/apikey/${a}`,{method:"DELETE",params:{...e},...t||{}});}async function l(e,t){return(0,o.request)("/v1/app/deploy",{method:"POST",headers:{"Content-Type":"application/json"},data:e,...t||{}});}async function p(e,t){let{appid:n}=e;return(0,o.request)(`/v1/app/${n}/apikey`,{method:"GET",params:{...e},...t||{}});}async function s(e,t){let{appid:n}=e;return(0,o.request)(`/v1/app/${n}`,{method:"GET",params:{...e},...t||{}});}async function c(e,t){let{accessToken:n}=e;return(0,o.request)(`/v1/app/access_token/${n}`,{method:"GET",params:{...e},...t||{}});}async function u(e,t){return(0,o.request)("/v1/app/list",{method:"GET",params:{...e},...t||{}});}async function g(e,t,n){let{appid:a}=e;return(0,o.request)(`/v1/app/${a}`,{method:"PUT",headers:{"Content-Type":"application/json"},params:{...e},data:t,...n||{}});}async function m(e,t,n){let{appid:a}=e;return(0,o.request)(`/v1/app/${a}/access_token`,{method:"PUT",headers:{"Content-Type":"application/json"},params:{...e},data:t,...n||{}});}},"7eb112a8":function(e,t,n){n.d(t,"__esModule",{value:!0}),n.e(t,{default:function(){return L;}});var o=n("777fffbe"),a=n("852bbaa9"),i=n("4a5e97b9"),r=n("6022918c"),d=n("a99b5a6f"),l=n("2a9f6f82"),p=o._(l),s=n("c9111fc6"),c=a._(s),u=n("ee9bcf16"),g=n("bf67d03f"),m=o._(g),h=n("4ea0dba8"),f=n("bb690f5d"),x=n("5e4a088b"),b=n("d3afc76b"),y=n("bea460ac"),k=n("82f158a8"),w=n("0ba8d2ca"),v=o._(w),C=n("cf9136c5"),M=o._(C),j=n("00408d1a"),T=o._(j),A=n("245bf2cc"),K=o._(A);(0,d.createGlobalStyle)`
  .akg-components-drawer {
    .ant-drawer-header {
      border-bottom: none;
    }
    .akg-components-drawer-body{
      height: 100%;
    }
  }
`,(0,d.styled)(T.default.Group)`
  position: absolute;
  left: 24px;
  top: 24px;
`,(0,d.styled)(T.default.Group)`
  position: sticky;
  z-index: 10;
  top: 0;
  padding: 0px 24px 16px !important;
`,(0,d.styled)(K.default)`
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
`,(0,d.styled)(k.Title)`
  position: sticky;
  top: 49px;
  z-index: 6;
  padding: 8px 16px 8px 24px;
  background: #fff;

  & > div {
    margin-bottom: 0;
  }
`,(0,d.styled)(v.default)`
  .ant-descriptions-item-content {
    color: var(--deep-blue-68);
    &-extra {
      color: var(--deep-blue-35);
    }
  }
`;let P=d.styled.div`
  background: #f0f2f500;
  box-shadow: 1px 0px 0 0px #000a1a0f;
  height: 100%;
  position: relative;
  padding: 18px 9px;
`,S=(0,d.styled)(M.default)`
  border-right: none !important;
  background: transparent !important;
  background-color: #f0f2f500;
  width: 168px;
  padding: 8px;
  .ant-menu-item {
    color: #000a1ae3;
    border-radius: 6px;
  }
  .ant-menu {
    background: transparent !important;
  }
  .ant-menu-item-selected,
  .ant-menu-submenu-selected .ant-menu-item-selected {
    color: #2f54eb;
    background-color: #00000005 !important;
  }
  .ant-menu-item-selected::after {
    display: none;
  }
`;d.styled.div`
  width: 80px; /* 原始宽度 */
  height: 14px; /* 原始高度 */
  background-color: #5273a80f; /* 背景颜色 */
  clip-path: polygon(20% 0%, 80% 0%, 100% 100%, 0% 100%); /* 原始裁剪路径 */
  transform-origin: center; /* 以中心点为基准进行旋转 */
  position: absolute;
  right: -40px;
  top: 50%;
  transform: rotate(90deg) translateY(-50%);
`,d.styled.div`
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
      /* background: #f7f8fa; */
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
`;let _=e=>e.reduce((e,t)=>{if(!t.path)return e;if(t.ignoreCurrLayerMenu)return[...e,..._(t.routes||[])];let n=t.routes&&Array.isArray(t.routes)&&!t.hideChildrenInMenu?_(t.routes):void 0;return e.concat({label:(0,i.jsx)(f.EllipsisTextTip,{text:m.default.get(t.name),tooltipProps:{placement:"right"}}),...t.icon&&{icon:(0,i.jsx)(x.Icon,{icon:t.icon,style:{width:16,height:16,lineHeight:"16px"}})},key:t.path,children:n});},[]).filter(Boolean),E=c.default.memo(()=>{let{pathname:e}=(0,d.useLocation)(),t=(0,d.useNavigate)(),[n]=(0,d.useSearchParams)(),o="/"+e.split("/")[1],a=[o+"/"+e.split("/")[2]],[r,l]=(0,c.useState)(a),[p,s]=(0,c.useState)(a),u=b.routes.find(e=>e.path===o),g=_((null==u?void 0:u.routes)||[]),{appInfo:m}=(0,y.useStore)(),{name:f="",logo:x=""}=m;(0,c.useEffect)(()=>{let t=e.split("/"),n=t.reduce((e,n,o)=>(n&&e.push(t.slice(0,o+1).join("/")),e),[]);l(n),s(n);},[e]);let[k,w]=(0,c.useState)(!1);return(0,i.jsxs)(P,{children:[(0,i.jsx)("div",{className:"application-NlGDVbT4",children:(0,i.jsxs)("div",{className:"title-Kt_1Gaj0",children:[(0,i.jsx)("img",{src:x,className:"icon-UpYScoCn"}),(0,i.jsx)("div",{className:"name-85fwsxd8",children:f})]})}),(0,i.jsx)(S,{mode:"inline",onClick:e=>{let{key:o}=e;t((0,h.urlPathWithQuery)(o,[],n));},selectedKeys:r,openKeys:p,onOpenChange:s,items:g,inlineCollapsed:k})]});});var I=n("f6a97c9f");function L(){let{appInfo:e,setAppInfo:t}=(0,y.useAppInfoState)(),[n,o]=(0,c.useState)(!1),a=(0,I.getAppId)(),l=()=>{(0,r.getAppInfo)({appid:Number(a)}).then(e=>{t(null==e?void 0:e.result);});},s=()=>{o(!0),(0,r.getAppInfo)({appid:Number(a)}).then(async e=>{let n=e.result;e.success&&n?(o(!1),t(n)):o(!1);}).catch(e=>{o(!1);});};return(0,u.useEffect)(()=>{s();},[]),(0,i.jsx)(y.StoreContext.Provider,{value:{appInfo:e,setAppInfo:t,updateApp:(e,t)=>{let{onSuccess:n}=t||{};o(!0),(0,r.update)({appid:Number(a)},{...e}).then(e=>{e.success&&(l(),null==n||n());}).catch(e=>{console.error("\u66F4\u65B0\u5931\u8D25",e);}).finally(()=>{o(!1);});},refreshApp:l,loading:n},children:(0,i.jsxs)("div",{style:{display:"flex",height:"100%",overflow:"hidden"},children:[(0,i.jsx)(E,{}),(0,i.jsx)("div",{style:{flex:1,height:"100%",overflow:"hidden"},children:(0,i.jsx)(p.default,{spinning:n,style:{height:"100vh"},children:(0,i.jsx)(d.Outlet,{})})})]})});}},"82f158a8":function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.d(t,"Title",{enumerable:!0,get:function(){return d;}});var o=n("4a5e97b9"),a=n("a99b5a6f");n("c9111fc6");var i=n("b53a8596");let r=a.styled.div`
  .header {
    color: var(--dark-shade-85);
    font-weight: var(--font-medium);
    font-size: ${({$level:e})=>"page"===e?"var(--h1-font-size)":"var(--h3-font-size)"};
    line-height: ${({$level:e})=>"page"===e?"28px":"24px"};
  }
`,d=({className:e,style:t,level:n="page",title:d,titleExtra:l,showBack:p=!1,goBackCb:s,children:c})=>{let u=(0,a.useNavigate)();return(0,o.jsxs)(r,{$level:n,className:e,style:t,children:[(0,o.jsxs)("div",{className:"flex-row mb16",children:[(0,o.jsxs)("div",{className:"header",children:[p&&(0,o.jsx)(a.Icon,{className:"icon mr8 pointer",icon:"ant-design:arrow-left-outlined",onClick:()=>(0,i.isFunction)(s)?s():u(-1)}),d]}),(0,o.jsx)("div",{children:l})]}),(0,o.jsx)("div",{children:c})]});};},bea460ac:function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.e(t,{StoreContext:function(){return i;},useAppInfoState:function(){return a;},useStore:function(){return r;}});var o=n("ee9bcf16");let a=()=>{let[e,t]=(0,o.useState)({accessToken:"",description:"",id:0,logo:"",name:"",config:{chat:{},kb:[],llm:{}},status:1,appDeployTime:""});return{appInfo:e,setAppInfo:(0,o.useCallback)(e=>{t(t=>({...t,...e}));},[])};},i=(0,o.createContext)(null),r=()=>{let e=(0,o.useContext)(i);if(!e)throw Error("useStore must be used within StoreProvider");return e;};},d3afc76b:function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.d(t,"routes",{enumerable:!0,get:function(){return o;}});let o=[{path:"",redirect:"/knowledge"},{path:"/",redirect:"/knowledge"},{name:{id:"spg.Arrange.Config.KnowledgeBase",dm:"\u77E5\u8BC6\u5E93"},path:"/knowledge",routes:[{path:"",component:"./Home/List",name:"\u77E5\u8BC6\u5E93\u5217\u8868"},{path:"/knowledge/create",component:"./Home/CreateNew",name:"\u521B\u5EFA\u77E5\u8BC6\u5E93",hideInMenu:!0,hideChildrenInMenu:!0},{path:"/knowledge/detail",navPath:"/knowledge/detail/task",component:"./KnowledgeModeling/Layout",name:"\u77E5\u8BC6\u5E93\u8BE6\u60C5",ignoreCurrLayerMenu:!0,routes:[{path:"",redirect:"/knowledge/detail/task"},{path:"/knowledge/detail/task",hideChildrenInMenu:!0,name:{id:"spg.Home.components.ProjectCard.KnowledgeBuilding",dm:"\u77E5\u8BC6\u5E93\u6784\u5EFA"},icon:"ant-design:container-outlined",routes:[{path:"",component:"./KnowledgeModeling/KnowledgeTask"},{path:"/knowledge/detail/task/edit",component:"./KnowledgeModeling/EditTask"},{path:"/knowledge/detail/task/details",component:"./KnowledgeModeling/KnowledgeDetails"}]},{path:"/knowledge/detail/model",hideChildrenInMenu:!0,name:{id:"spg.KnowledgeModeling.KnowledgeModel.KnowledgeModel",dm:"\u77E5\u8BC6\u6A21\u578B"},icon:"local:model",routes:[{path:"",component:"./KnowledgeModeling/KnowledgeModel"},{name:{id:"spg.config.routes.ConceptualModel",dm:"\u6982\u5FF5\u6A21\u578B"},path:"/knowledge/detail/model/conceptual",component:"./KnowledgeModeling/ConceptualModel"},{name:{id:"spg.config.routes.RuleList",dm:"\u89C4\u5219\u5217\u8868"},path:"/knowledge/detail/model/ruleManager",component:"./KnowledgeModeling/RuleList"}]},{path:"/knowledge/detail/exploration",hideChildrenInMenu:!0,name:{id:"spg.KnowledgeModeling.KnowledgeExploration.KnowledgeExploration",dm:"\u77E5\u8BC6\u63A2\u67E5"},icon:"ant-design:deployment-unit-outlined",component:"./KnowledgeModeling/KnowledgeExploration",routes:[{path:"",redirect:"/knowledge/detail/exploration/manage",keepQuery:!0},{path:"/knowledge/detail/exploration/manage",component:"./KnowledgeModeling/KnowledgeExploration/Manage"}]},{path:"/knowledge/detail/callbackTest",hideChildrenInMenu:!0,name:{id:"spg.routes.Retrieval",dm:"\u53EC\u56DE\u6D4B\u8BD5"},icon:"ant-design:file-done-outlined",routes:[{path:"",component:"./KnowledgeModeling/CallbackTest"}]},{path:"/knowledge/detail/settings",keepQuery:!0,name:{id:"spg.routes.name.Configuration",dm:"\u914D\u7F6E"},icon:"ant-design:setting-outlined",component:"./ProjectConfig/Config/Project"},{path:"/knowledge/detail/permission",keepQuery:!0,name:{id:"spg.ProjectConfig.Permission.Permissions",dm:"\u6743\u9650"},icon:"ant-design:team-outlined",component:"./ProjectConfig/Permission"}]}]},{name:{dm:"\u767B\u5F55"},path:"/login",component:"./Login",layout:!1},{path:"/noProjectPermission",keepQuery:!0,component:"./NoProjectPermission"},{name:{id:"spg.DialogContainer.AnswerContent.ListView.Application",dm:"\u5E94\u7528"},path:"/application",routes:[{path:"",component:"./Application/List"},{name:{},path:"/application/detail",navPath:"/application/detail",component:"./Application/Detail/Layout",ignoreCurrLayerMenu:!0,icon:"ant-design:container-outlined",keepQuery:!0,routes:[{path:"",redirect:"/application/detail/arrange",keepQuery:!0},{name:{id:"spg.Arrange.Title.Choreography",dm:"\u7F16\u6392"},path:"/application/detail/arrange",component:"./Application/Detail/Arrange",icon:"ant-design:project-outlined",keepQuery:!0},{path:"/application/detail/integrate",component:"./Application/Detail/Integrate",name:{id:"spg.detail.integration",dm:"\u96C6\u6210"},icon:"ant-design:appstore-outlined",keepQuery:!0},{path:"/application/detail/monitor",component:"./Application/Detail/Monitor",name:{id:"spg.GlobalRightHeader.UserMenu.Monitoring",dm:"\u76D1\u6D4B"},icon:"ant-design:fund-view-outlined",keepQuery:!0},{path:"/application/detail/permission",component:"./Application/Detail/Permission",name:{id:"spg.ProjectConfig.Permission.Permissions",dm:"\u6743\u9650"},icon:"ant-design:team-outlined",keepQuery:!0}]}]},{name:{id:"",dm:""},path:"/app/:access_token",component:"./AnalysisReasoning",headerRender:!1},{path:"/setting",component:"./Setting",hideInMenu:!0,hideChildrenInMenu:!0,routes:[{path:"",redirect:"/setting/model"},{name:{id:"spg.Setting.Model.ModelConfiguration",dm:"\u6A21\u578B\u914D\u7F6E"},path:"/setting/model",component:"./Setting/Model"},{name:{id:"spg.GlobalRightHeader.UserMenu.DataSourceConfiguration",dm:"\u6570\u636E\u6E90\u914D\u7F6E"},path:"/setting/dataSource",component:"./Setting/DataSource"},{name:{id:"spg.GlobalRightHeader.UserMenu.Monitoring",dm:"\u76D1\u6D4B"},path:"/setting/monitor",component:"./Setting/Monitor"},{name:{id:"spg.Home.GlobalConfig.UserConfiguration",dm:"\u7528\u6237\u914D\u7F6E"},path:"/setting/userConfig",component:"./Home/GlobalConfig/UserConfig"}]}];},f6a97c9f:function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.d(t,"getAppId",{enumerable:!0,get:function(){return a;}});var o=n("fa64f550");let a=()=>{var e,t;return(null===(e=(0,o.parse)(null===(t=window.location.href.toLowerCase().split("?"))||void 0===t?void 0:t[1]))||void 0===e?void 0:e.appid)||"";};}}]);