(("undefined"!=typeof globalThis?globalThis:self)["makoChunk_open-semantic-graph"]=("undefined"!=typeof globalThis?globalThis:self)["makoChunk_open-semantic-graph"]||[]).push([["8dadba10"],{"075397e0":function(e,t,n){n.d(t,"__esModule",{value:!0}),n.e(t,{fetchSchemaData:function(){return m;},fetchSchemaDetail:function(){return b;},fetchSchemaTree:function(){return g;},knowledgeModelDataState:function(){return p;},setSchemaInfo:function(){return v;}});var r=n("d1751d7c"),i=n("6d189338"),a=n("be729dc0"),o=n("01a8d967"),s=n("5cee8e65"),d=n("a99b5a6f"),u=n("10227981"),c=n("6648263a");let l=(e,t)=>{let n=(0,c.transformRelationGraphData)({nodes:e.entityTypeDTOList||[],edges:e.relationTypeDTOList||[]}),r=t.nodes.map(e=>String(e.id)),i=n.nodes.filter(e=>!r.includes(String(e.id)))||[],a={};n.nodes.filter(e=>r.includes(String(e.id))).forEach(e=>{a[String(e.id)]=e;});let o=t.edges.map(e=>String(e.id)),s=n.edges.filter(e=>!o.includes(String(e.id)))||[],d={};n.edges.filter(e=>o.includes(String(e.id))).forEach(e=>{d[String(e.id)]=e;});let u={},l={};return{mergeSchema:{nodes:t.nodes.map(e=>{let t=a[String(e.id)];if(t){let n={...e,...t,id:String(t.id),propertyList:(e.propertyList||[]).concat((t.propertyList||[]).map(e=>({...e,isLLMExtract:!0}))),operation:"U",myDraft:!0};return u[String(e.id)]=n,n;}return e;}).concat(i.map(e=>{let t={...e,id:String(e.id),virtual:!0,isLLMExtract:!0};return u[String(e.id)]=t,t;})),edges:t.edges.map(e=>{let t=d[String(e.id)];if(t){let n={...e,...t,id:String(t.id),propertyList:(e.propertyList||[]).concat((t.propertyList||[]).map(e=>({...e,isLLMExtract:!0}))),operation:"U",myDraft:!0};return l[String(e.id)]=n,n;}return e;}).concat(s.map(e=>{let t={...e,virtual:!0,isLLMExtract:!0};return l[String(e.id)]=t,t;}))},nodeDetails:u,edgeDetails:l};};r._(n("c0c154a0"),t);let f={nodes:[],edges:[]},p=(0,d.proxy)({graphData:void 0,schemaInfo:void 0,fetching:void 0,schemaDetail:void 0,dynamicConfig:void 0,schemaData:f,schemaTreeData:{},relativeProjects:[],jobData:{graphLoading:!1,subGraph:{resultNodes:[],resultEdges:[]}}}),g=async()=>{let e=Number((0,u.getProjectId)());p.fetching=!0;let t=await (0,o.getSchemaTreeWithProject)({projectId:e});if(t.success&&t.result){let{data:e}=(0,i.addExtraInfoToTree)(t.result,!0);p.schemaTreeData=e,p.relativeProjects=(0,i.getTreeRelativeProjects)(e);}return p.fetching=!1,t;},h=async e=>{p.jobData.graphLoading=!0;let t=await (0,s.builderQuery)({request:{id:e.taskId,jobId:e.id}});if(null==t?void 0:t.success){var n,r;let i={resultNodes:(null===(n=t.result)||void 0===n?void 0:n.resultNodes)||[],resultEdges:(null===(r=t.result)||void 0===r?void 0:r.resultEdges)||[]},o=await (0,a.schemaDiff)({subGraph:i,job:e});return p.jobData.graphLoading=!1,p.jobData.subGraph=i,{diffSchema:o.result||{entityTypeDTOList:[],relationTypeDTOList:[]},subGraph:i};}return p.jobData.graphLoading=!1,p.jobData.subGraph={resultNodes:[],resultEdges:[]},{diffSchema:void 0,subGraph:void 0};},m=async e=>{let t=!!(null==e?void 0:e.taskId)&&!!(null==e?void 0:e.taskId),n=Number((0,u.getProjectId)());p.fetching=!0;let r=t?[h(e)]:[],[a,s]=await Promise.all([(0,o.getSchemaAndRelation)({projectId:n}),...r]);if(a.success&&a.result){let e=a.result,n=e.entityTypeDTOList||[],r=e.relationTypeDTOList||[],o=(0,i.transformRelationGraphData)({nodes:n.filter(e=>e.name!==i.rootNode.name),edges:r}),d=o;if(t&&(null==s?void 0:s.diffSchema)){let{mergeSchema:e}=l(s.diffSchema,o);d=e;}return p.schemaData=d,p.fetching=!1,o;}return p.schemaData=f,p.fetching=!1,f;},v=e=>{p.schemaInfo=e,e||(p.dynamicConfig=void 0,p.schemaDetail=void 0,p.fetching=void 0);};async function y(e,t){return(0,d.request)("/v1/schemas/getDynamicConfig",{method:"GET",params:{...e},...t||{}});}let b=async e=>{let t;if(!e)return p.fetching=!1;p.fetching=!0;let n=null,{type:r,isSchema:i}=e;if(i){let i="TYPE";switch(r){case"node":case"combo":t=await (0,o.getSchemaEntityProperties)({id:Number(e.id)});break;case"edge":i="RELATION",t=await (0,o.getSchemaRelationProperties)({id:Number(e.id)});}let a=Number(e.id);if(isNaN(a)||(n=await y({type:i,ids:a})),n&&n.success&&n.result?p.dynamicConfig=n.result:p.dynamicConfig=void 0,t.success&&t.result)return p.schemaDetail=t.result,p.fetching=!1,t.result;}p.schemaDetail=void 0,p.dynamicConfig=void 0,p.fetching=!1;};},"3d29c83b":function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.d(t,"default",{enumerable:!0,get:function(){return T;}});var r=n("777fffbe"),i=n("4a5e97b9"),a=n("6d189338"),o=n("82f158a8"),s=n("a0e77699"),d=n("b21e850b"),u=n("bcf983fa"),c=r._(n("bf67d03f")),l=n("a99b5a6f"),f=r._(n("38719f2e")),p=n("c9111fc6"),g=n("10227981"),h=n("4ea0dba8"),m=n("d3aa0d58"),v=n("f4ff228b"),y=n("6eb5e088"),b=n("44a219fc");function T(){let e=(0,l.useNavigate)(),[t]=(0,l.useSearchParams)(),n=(0,g.getProjectId)(),[{fetching:r}]=(0,d.useProxyState)(v.knowledgeModelDataState);(0,p.useEffect)(()=>{(0,v.fetchSchemaData)();},[n]);let T=t.get("mode"),x=(0,p.useRef)(null);(0,d.useKgsHeight)(x);let _=(0,u.useMemoizedFn)(()=>{e((0,h.urlPathWithQuery)(s.KNOWLEDGE_MODEL,[{item:{mode:T===a.GraphMode.normal?"":T}}],t));});return(0,i.jsxs)(b.TopBoxDiv,{children:[(0,i.jsxs)(f.default,{style:{marginBottom:12},children:[(0,i.jsx)(f.default.Item,{className:"pointer",onClick:_,children:c.default.get({id:"spg.KnowledgeModeling.ConceptualModel.KnowledgeModel",dm:"\u77E5\u8BC6\u6A21\u578B"})}),(0,i.jsx)(f.default.Item,{children:c.default.get({id:"spg.KnowledgeModeling.ConceptualModel.ConceptualModel",dm:"\u6982\u5FF5\u6A21\u578B"})})]}),(0,i.jsx)(o.Title,{level:"page",title:c.default.get({id:"spg.KnowledgeModeling.ConceptualModel.ConceptualModel",dm:"\u6982\u5FF5\u6A21\u578B"}),showBack:!0,goBackCb:_}),(0,i.jsx)(b.ContentDiv,{children:(0,i.jsxs)(b.CardWithStyle,{ref:x,children:[(0,i.jsx)(y.ConceptualModelTreeGraph,{}),(0,i.jsx)(m.KgsSearchStyle,{isLoading:r})]})})]});}},"44a219fc":function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.e(t,{CardWithStyle:function(){return d;},ContentDiv:function(){return s;},TopBoxDiv:function(){return o;}});var r=n("777fffbe"),i=n("a99b5a6f"),a=r._(n("7ed80784"));let o=i.styled.div`
  padding: 12px 40px 24px;
  height: var(--content-height);
  display: flex;
  flex-direction: column;
`,s=i.styled.div`
  height: calc(100vh - 48px);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  flex: 1;
`,d=(0,i.styled)(a.default)`
  overflow: hidden;
  display: flex;
  flex-direction: column;
  flex: 1;

  .ant-card-body {
    overflow: hidden;
    padding: 0;
    flex: 1;
  }
`;},"5089840f":function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.d(t,"getMixedLocaleFieldValue",{enumerable:!0,get:function(){return i;}});let r=n("777fffbe")._(n("bf67d03f")).default.getCurrentLocale(),i=(e={},t)=>{let{fileName:n="name",lang:i=r,fileNameZh:a,onlyLocale:o=!1,defaultValue:s="-"}=t||{},d=a||n+"Zh",u=e["zh-CN"===i?d:n],c=e["zh-CN"===i?n:d];return c||u?c?u?o?u:`${u}(${c})`:c:u:s;};},"5cee8e65":function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.e(t,{builderQuery:function(){return i;},list:function(){return a;},mark:function(){return o;},unMark:function(){return s;}});var r=n("5e4a088b");async function i(e,t){return(0,r.request)("/public/v1/reasoner/task/builder/query",{method:"GET",params:{...e,request:void 0,...e.request},...t||{}});}async function a(e,t){return(0,r.request)("/public/v1/reasoner/task/list",{method:"GET",params:{...e,request:void 0,...e.request},...t||{}});}async function o(e,t){return(0,r.request)("/public/v1/reasoner/task/mark",{method:"POST",headers:{"Content-Type":"application/json"},data:e,...t||{}});}async function s(e,t){return(0,r.request)("/public/v1/reasoner/task/unmark",{method:"POST",headers:{"Content-Type":"application/json"},data:e,...t||{}});}},"5f976b66":function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.e(t,{CONSTRAINT_TYPE:function(){return o;},INFO_COLUMN:function(){return r;},RELATION_CATEGORY:function(){return s;},RELATION_DIRECTION:function(){return a;},RULE_TYPE:function(){return i;},baseSchemePropertyNameMap:function(){return v;},infoColumnMapping:function(){return g;},relationDirectionMapping:function(){return m;},ruleTypeMapping:function(){return h;}});var r,i,a,o,s,d,u,c,l,f,p=n("777fffbe")._(n("bf67d03f"));(d=r||(r={}))[d.NAME=0]="NAME",d[d.DESCRIPTION=1]="DESCRIPTION",d[d.MODIFY_TIME=2]="MODIFY_TIME",d[d.KNOWLEDGE_COUNT=3]="KNOWLEDGE_COUNT",d[d.SOURCE=4]="SOURCE",d[d.TARGET=5]="TARGET",d[d.RELATION_DIRECTION=6]="RELATION_DIRECTION";let g={0:p.default.get({id:"spg.src.constants.knowledgeBuild.Name",dm:"\u540D\u79F0"}),1:p.default.get({id:"spg.src.constants.knowledgeBuild.Description",dm:"\u63CF\u8FF0"}),2:p.default.get({id:"spg.src.constants.knowledgeBuild.LastEditTime",dm:"\u6700\u8FD1\u7F16\u8F91\u65F6\u95F4"}),3:p.default.get({id:"spg.src.constants.knowledgeBuild.CumulativeQuantityOfKnowledge",dm:"\u77E5\u8BC6\u7D2F\u79EF\u6570\u91CF"}),4:p.default.get({id:"spg.src.constants.knowledgeBuild.StartingPoint",dm:"\u8D77\u70B9"}),5:p.default.get({id:"spg.src.constants.knowledgeBuild.End",dm:"\u7EC8\u70B9"}),6:p.default.get({id:"spg.src.constants.knowledgeBuild.RelationshipType",dm:"\u5173\u7CFB\u7C7B\u578B"})};(u=i||(i={})).RELATION="RELATION",u.PROPERTY="PROPERTY",u.CONCEPT="CONCEPT";let h={RELATION:{name:"RELATION",nameZh:p.default.get({id:"spg.src.constants.knowledgeBuild.RelationshipRules",dm:"\u5173\u7CFB\u89C4\u5219"})},PROPERTY:{name:"PROPERTY",nameZh:p.default.get({id:"spg.src.constants.knowledgeBuild.AttributeRules",dm:"\u5C5E\u6027\u89C4\u5219"})},CONCEPT:{name:"CONCEPT",nameZh:p.default.get({id:"spg.src.constants.knowledgeBuild.ConceptRules",dm:"\u6982\u5FF5\u89C4\u5219"})}};(c=a||(a={})).TRANSITIVE="TRANSITIVE",c.BOTH="BOTH",c.SINGLE="SINGLE",c.NULL="NULL";let m={TRANSITIVE:p.default.get({id:"spg.src.constants.knowledgeBuild.TransferRelationship",dm:"\u4F20\u9012\u5173\u7CFB"}),BOTH:p.default.get({id:"spg.src.constants.knowledgeBuild.SymmetricRelation",dm:"\u5BF9\u79F0\u5173\u7CFB"}),SINGLE:p.default.get({id:"spg.src.constants.knowledgeBuild.OneWayRelationship",dm:"\u5355\u5411\u5173\u7CFB"}),NULL:p.default.get({id:"spg.src.constants.knowledgeBuild.None",dm:"\u65E0"})};(l=o||(o={})).UNIQUE="UNIQUE",l.REQUIRE="REQUIRE",l.ENUM="ENUM",l.MAXIMUM_LT_OE="MAXIMUM_LT_OE",l.MAXIMUM_LT="MAXIMUM_LT",l.MINIMUM_GT_OE="MINIMUM_GT_OE",l.MINIMUM_GT="MINIMUM_GT",l.REGULAR="REGULAR",l.MULTIVALUE="MULTIVALUE",(f=s||(s={})).BASIC="BASIC_TYPE",f.CONCEPT="CONCEPT_TYPE",f.ENTITY="ENTITY_TYPE",f.EVENT="EVENT_TYPE",f.STANDARD="STANDARD_TYPE",f.ONE_LEVEL="ONE_LEVEL_TYPE";let v={id:"ID",name:p.default.get({id:"spg.src.constants.knowledgeBuild.Name",dm:"\u540D\u79F0"}),description:p.default.get({id:"spg.src.constants.knowledgeBuild.Description",dm:"\u63CF\u8FF0"}),__from_id__:p.default.get({id:"spg.src.constants.knowledgeBuild.StartingPoint",dm:"\u8D77\u70B9"}),__to_id__:p.default.get({id:"spg.src.constants.knowledgeBuild.End",dm:"\u7EC8\u70B9"})};},"6241ff32":function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.e(t,{DrawerStyle:function(){return c;},PropertyTable:function(){return p;},PropertyTitle:function(){return g;},RadioGroup:function(){return l;},SiderBtn:function(){return y;},SiderBtnContainer:function(){return b;},SiderContainer:function(){return m;},StyleMenu:function(){return v;},StyledDescriptions:function(){return h;},TabBar:function(){return f;}});var r=n("777fffbe"),i=n("82f158a8"),a=n("a99b5a6f"),o=r._(n("0ba8d2ca")),s=r._(n("cf9136c5")),d=r._(n("00408d1a")),u=r._(n("245bf2cc"));let c=(0,a.createGlobalStyle)`
  .akg-components-drawer {
    .ant-drawer-header {
      border-bottom: none;
    }
    .akg-components-drawer-body{
      height: 100%;
    }
  }
`,l=(0,a.styled)(d.default.Group)`
  position: absolute;
  left: 24px;
  top: 24px;
`,f=(0,a.styled)(d.default.Group)`
  position: sticky;
  z-index: 10;
  top: 0;
  padding: 0px 24px 16px !important;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
`,p=(0,a.styled)(u.default)`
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
`,g=(0,a.styled)(i.Title)`
  position: sticky;
  top: 49px;
  z-index: 6;
  padding: 8px 16px 8px 24px;
  background: #fff;

  & > div {
    margin-bottom: 0;
  }
`,h=(0,a.styled)(o.default)`
  .ant-descriptions-item-content {
    color: var(--deep-blue-68);
    &-extra {
      color: var(--deep-blue-35);
    }
  }
`,m=a.styled.div`
  background: #f0f2f500;
  box-shadow: 1px 0px 0 0px #000a1a0f;
  height: 100%;
  position: relative;
`,v=(0,a.styled)(s.default)`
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
`,y=a.styled.div`
  width: 80px; /* 原始宽度 */
  height: 14px; /* 原始高度 */
  background-color: #5273a80f; /* 背景颜色 */
  clip-path: polygon(20% 0%, 80% 0%, 100% 100%, 0% 100%); /* 原始裁剪路径 */
  transform-origin: center; /* 以中心点为基准进行旋转 */
  position: absolute;
  right: -40px;
  top: 50%;
  transform: rotate(90deg) translateY(-50%);
`,b=a.styled.div`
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
`;},"6eb5e088":function(e,t,n){n.d(t,"__esModule",{value:!0}),n.e(t,{ConceptualModelTreeGraph:function(){return C;}});var r=n("777fffbe"),i=n("852bbaa9"),a=n("4a5e97b9"),o=n("6d189338"),s=n("b21e850b"),d=n("bcf983fa"),u=n("bf67d03f"),c=r._(u),l=n("a99b5a6f"),f=n("250e4206");r._(f);var p=n("c9111fc6"),g=i._(p),h=n("b53a8596"),m=n("10227981");n("c4ddfd4c");var v=n("f4ff228b"),y=n("d81a5dd2"),b=n("2a9f6f82"),T=r._(b),x=n("88cfdeec"),_=n("dc5b459d"),w=n("405bcac8"),E=n("8334c4f1");let C=e=>{let{isLoading:t=!1}=e,[n,r]=(0,g.useState)([]),[i,u]=(0,g.useState)(null),[{conceptTreeData:f,fetching:p}]=(0,s.useProxyState)(y.conceptModelDataState),b=(0,m.getProjectId)(),{isLoading:C}=(0,l.useQuery)({queryFn:y.fetchConceptTree,queryKey:["fetchConceptTree",b],staleTime:0,refetchOnMount:!1}),S=(0,d.useMemoizedFn)((e,t)=>{if(!i||i.destroyed)return;let{id:n}=t;n!==o.virtualConcept.id&&setTimeout(()=>{i.emit("node:click",{target:{id:n}});},0);});(0,g.useEffect)(()=>{if(!i)return;let e=(e,t)=>{var n,i,a;if((0,h.isEmpty)(e))return[];let s=(null===(n=e.conceptRes)||void 0===n?void 0:n.primaryKey)||(null===(i=e.conceptRes)||void 0===i?void 0:i.name);return(null===(a=e.conceptRes)||void 0===a?void 0:a.metaConcept)&&(s=o.rootKey),(0,y.expandConcept)({metaType:e.conceptRes.label,primaryKey:s,projectId:b},t),r(e=>[...e,t]),[];};i.on(x.TreeEvent.COLLAPSE_EXPAND,t=>{var n,a;let{collapsed:o,id:s}=t,d=i.getNodeData(s);if(0===(null===(n=null==d?void 0:null===(a=d.data)||void 0===a?void 0:a.schemaType)||void 0===n?void 0:n.subTypeCount)){e(null==d?void 0:d.data,null==d?void 0:d.id);return;}r(e=>o?[...e.filter(e=>s!==e)]:[...e,s]);});},[i]),(0,g.useEffect)(()=>{if(!i||i.destroyed)return;let e=async e=>{var t;let n=null===(t=e.target)||void 0===t?void 0:t.id;if(n&&n!==o.virtualConcept.id&&i){let e=i.getElementData(n).data,t=(null==e?void 0:e.conceptDTO)||(null==e?void 0:e.conceptRes)||(null==e?void 0:e.schemaType);t.metaConcept?(0,v.setSchemaInfo)({type:"node",isSchema:!0,id:t.originId||"",entityName:t.label||"",name:t.label||"",nameZh:t.nameZh||""}):(0,v.setSchemaInfo)({type:"node",isSchema:!1,metaType:t.label||"",primaryKey:t.primaryKey||t.name||"",name:t.name||t.primaryKey||""}),(0,v.openSchemaDrawer)();}},t=()=>{(0,v.closeSchemaDrawer)();};return i.on(w.NodeEvent.CLICK,e),i.on(w.CanvasEvent.CLICK,t),()=>{i.off(w.NodeEvent.CLICK,e),i.off(w.CanvasEvent.CLICK,t);};},[i]);let I=[_.ToolbarKey.ZoomIn,_.ToolbarKey.ZoomOut,_.ToolbarKey.FullScreen,_.ToolbarKey.ExportImg];return(0,a.jsx)(T.default,{wrapperClassName:"treeGraphSpin-b5ukD83X",spinning:!!C||!!p||t,children:(0,a.jsxs)(_.TreeGraph,{onInit:e=>u(e),data:f,style:{height:"100%"},locale:(0,l.getLocale)(),begin:[40,64],expandedIds:n,children:[(0,a.jsx)(_.Search,{groupConfig:["node"],style:{left:24,top:24},placeholder:c.default.get({id:"spg.ConceptualModel.components.TreeGraph.SearchForConceptsInThe",dm:"\u641C\u7D22\u753B\u5E03\u4E2D\u7684\u6982\u5FF5"}),nodeGroupTitle:c.default.get({id:"spg.ConceptualModel.components.TreeGraph.Concept",dm:"\u6982\u5FF5"}),alwaysShowBox:!0,allowShortcutKey:!0,onSelectFinish:S}),(0,a.jsx)(_.Toolbar,{style:{bottom:100,left:24},items:I}),(0,a.jsx)(E.SchemaDrawer,{})]})});};},"7f60a454":function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.e(t,{getEntityDetail:function(){return i;},getEnumValues:function(){return a;},getOneHopGraph:function(){return o;},getSampleData:function(){return s;},search:function(){return d;}});var r=n("5e4a088b");async function i(e,t){return(0,r.request)("/v1/datas/getEntityDetail",{method:"POST",headers:{"Content-Type":"application/json"},data:e,...t||{}});}async function a(e,t){let{name:n}=e;return(0,r.request)(`/v1/datas/getEnumValues/${n}`,{method:"GET",params:{...e},...t||{}});}async function o(e,t){return(0,r.request)("/v1/datas/getOneHopGraph",{method:"POST",headers:{"Content-Type":"application/json"},data:e,...t||{}});}async function s(e,t){return(0,r.request)("/v1/datas/getSampleData",{method:"GET",params:{...e},...t||{}});}async function d(e,t){return(0,r.request)("/v1/datas/search",{method:"GET",params:{...e},...t||{}});}},"82f158a8":function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.d(t,"Title",{enumerable:!0,get:function(){return s;}});var r=n("4a5e97b9"),i=n("a99b5a6f");n("c9111fc6");var a=n("b53a8596");let o=i.styled.div`
  .header {
    color: var(--dark-shade-85);
    font-weight: var(--font-medium);
    font-size: ${({$level:e})=>"page"===e?"var(--h1-font-size)":"var(--h3-font-size)"};
    line-height: ${({$level:e})=>"page"===e?"28px":"24px"};
  }
`,s=({className:e,style:t,level:n="page",title:s,titleExtra:d,showBack:u=!1,goBackCb:c,children:l})=>{let f=(0,i.useNavigate)();return(0,r.jsxs)(o,{$level:n,className:e,style:t,children:[(0,r.jsxs)("div",{className:"flex-row mb16",children:[(0,r.jsxs)("div",{className:"header",children:[u&&(0,r.jsx)(i.Icon,{className:"icon mr8 pointer",icon:"ant-design:arrow-left-outlined",onClick:()=>(0,a.isFunction)(c)?c():f(-1)}),s]}),(0,r.jsx)("div",{children:d})]}),(0,r.jsx)("div",{children:l})]});};},b619094a:function(e,t,n){n.d(t,"__esModule",{value:!0}),n.e(t,{DevTools:function(){return z;},ID:function(){return c.ID;},antlr4:function(){return W.default;},default:function(){return $;},registerOptions:function(){return h;}});var r=n("777fffbe"),i=n("852bbaa9"),a=n("408c6ab8"),o=n("08486579"),s=n("6073f680"),d=n("896b92e7"),u=i._(d),c=n("7e526d8a"),l=n("655c32d7"),f=n("bcda9adc"),p=r._(f),g=n("49cafda9");let h=e=>{s.MonacoEnvironment.container.get(s.LanguageOptionsRegistry).registerOptions(c.ID,e);},m=()=>s.MonacoEnvironment.container.get(s.LanguageOptionsRegistry).getOptions(c.ID),v=e=>s.MonacoEnvironment.container.get(s.LanguageOptionsRegistry).getOptions(e)||{};var y=this&&this.__awaiter||function(e,t,n,r){return new(n||(n=Promise))(function(i,a){function o(e){try{d(r.next(e));}catch(e){a(e);}}function s(e){try{d(r.throw(e));}catch(e){a(e);}}function d(e){var t;e.done?i(e.value):((t=e.value)instanceof n?t:new n(function(e){e(t);})).then(o,s);}d((r=r.apply(e,t||[])).next());});};let b={nodes:[],edges:[]};class T{constructor(){this.cacheContainer=new Map,this.queryFunctions=()=>y(this,void 0,void 0,function*(){return this.query("functions",m().queryFunctions,[]);}),this.querySchema=()=>y(this,void 0,void 0,function*(){return this.query("schema",m().querySchema,b);});}static GET_CACHE_INSTANCE(){return this.queryInstance||(this.queryInstance=new T),this.queryInstance;}getContainer(e){let t=this.cacheContainer.get(e);if(!t){let t=new g.LRU({max:5});return this.cacheContainer.set(e,t),t;}return t;}query(e,t,n){return y(this,void 0,void 0,function*(){let r="__default__",i=this.getContainer(e),a=i.get(r);if(a)return a;if(t)try{let e=yield t();return i.set(r,e),e;}catch(e){}return n;});}clear(){this.cacheContainer.forEach(e=>{e.clear();});}}let x=T.GET_CACHE_INSTANCE(),_={querySchema:()=>y(void 0,void 0,void 0,function*(){return yield x.querySchema();}),queryFunctions:()=>y(void 0,void 0,void 0,function*(){return yield x.queryFunctions();})};var w=this&&this.__awaiter||function(e,t,n,r){return new(n||(n=Promise))(function(i,a){function o(e){try{d(r.next(e));}catch(e){a(e);}}function s(e){try{d(r.throw(e));}catch(e){a(e);}}function d(e){var t;e.done?i(e.value):((t=e.value)instanceof n?t:new n(function(e){e(t);})).then(o,s);}d((r=r.apply(e,t||[])).next());});};class E{constructor(e){this.worker=e;}get triggerCharacters(){return[".",":","|",""];}provideCompletionItems(e,t){return w(this,void 0,void 0,function*(){let n=e.getValue(),r=e.getOffsetAt(t),i=v(e.uri.toString());try{return yield this.worker.getService().doCompletion({code:n,offset:r,lowerCaseKeyword:i.lowerCaseKeyword},_);}catch(e){return{isIncomplete:!1,suggestions:[]};}});}}var C=this&&this.__awaiter||function(e,t,n,r){return new(n||(n=Promise))(function(i,a){function o(e){try{d(r.next(e));}catch(e){a(e);}}function s(e){try{d(r.throw(e));}catch(e){a(e);}}function d(e){var t;e.done?i(e.value):((t=e.value)instanceof n?t:new n(function(e){e(t);})).then(o,s);}d((r=r.apply(e,t||[])).next());});};class S{constructor(e){this.worker=e;}provideDocumentFormattingEdits(e){return C(this,void 0,void 0,function*(){let t=e.getValue();return[{range:e.getFullModelRange(),text:yield this.worker.getService().doFormat({code:t})}];});}}class I{constructor(e){this.worker=e;}provideDocumentRangeFormattingEdits(e,t){return C(this,void 0,void 0,function*(){let n=e.getValueInRange(t);return[{range:t,text:n}];});}}var D=this&&this.__awaiter||function(e,t,n,r){return new(n||(n=Promise))(function(i,a){function o(e){try{d(r.next(e));}catch(e){a(e);}}function s(e){try{d(r.throw(e));}catch(e){a(e);}}function d(e){var t;e.done?i(e.value):((t=e.value)instanceof n?t:new n(function(e){e(t);})).then(o,s);}d((r=r.apply(e,t||[])).next());});};class M{constructor(e){this.worker=e;}provideHover(e,t){return D(this,void 0,void 0,function*(){let n=e.getValue(),r=e.getOffsetAt(t);try{return{contents:((yield this.worker.getService().doHover({code:n,offset:r},_))||[]).map(e=>({value:e,isTrusted:!0,supportHtml:!0}))};}catch(e){return{contents:[],range:void 0};}});}}var k=n("ec254f79"),L=this&&this.__awaiter||function(e,t,n,r){return new(n||(n=Promise))(function(i,a){function o(e){try{d(r.next(e));}catch(e){a(e);}}function s(e){try{d(r.throw(e));}catch(e){a(e);}}function d(e){var t;e.done?i(e.value):((t=e.value)instanceof n?t:new n(function(e){e(t);})).then(o,s);}d((r=r.apply(e,t||[])).next());});};class R{constructor(e){this.worker=e;}getLegend(){return k.LEGEND;}provideDocumentSemanticTokens(e,t,n){return L(this,void 0,void 0,function*(){let t=e.getValue(),n=e.getLinesContent();try{let e=(yield this.worker.getService().doCodeLens({code:t,lines:n},_))||[];return{data:new Uint32Array(e)};}catch(e){return{data:new Uint32Array([])};}});}releaseDocumentSemanticTokens(e){}}var N=this&&this.__awaiter||function(e,t,n,r){return new(n||(n=Promise))(function(i,a){function o(e){try{d(r.next(e));}catch(e){a(e);}}function s(e){try{d(r.throw(e));}catch(e){a(e);}}function d(e){var t;e.done?i(e.value):((t=e.value)instanceof n?t:new n(function(e){e(t);})).then(o,s);}d((r=r.apply(e,t||[])).next());});};class O{constructor(e){this.worker=e;}get signatureHelpTriggerCharacters(){return["(",","];}provideSignatureHelp(e,t){return N(this,void 0,void 0,function*(){let n=e.getValue(),r=e.getOffsetAt(t)+1;try{let e=yield this.worker.getService().doProvideSignature({code:n,offset:r},_);if(e)return{value:e,dispose:()=>{}};return;}catch(e){return;}});}}var P=this&&this.__decorate||function(e,t,n,r){var i,a=arguments.length,o=a<3?t:null===r?r=Object.getOwnPropertyDescriptor(t,n):r;if("object"==typeof Reflect&&"function"==typeof Reflect.decorate)o=Reflect.decorate(e,t,n,r);else for(var s=e.length-1;s>=0;s--)(i=e[s])&&(o=(a<3?i(o):a>3?i(t,n,o):i(t,n))||o);return a>3&&o&&Object.defineProperty(t,n,o),o;},j=this&&this.__metadata||function(e,t){if("object"==typeof Reflect&&"function"==typeof Reflect.metadata)return Reflect.metadata(e,t);},A=this&&this.__param||function(e,t){return function(n,r){t(n,r,e);};},G=this&&this.__awaiter||function(e,t,n,r){return new(n||(n=Promise))(function(i,a){function o(e){try{d(r.next(e));}catch(e){a(e);}}function s(e){try{d(r.throw(e));}catch(e){a(e);}}function d(e){var t;e.done?i(e.value):((t=e.value)instanceof n?t:new n(function(e){e(t);})).then(o,s);}d((r=r.apply(e,t||[])).next());});};let U=class{constructor(e,t){this.listener={},this.editorValidationMap=new Map,this.modelCreate=e=>{let t;let n=e.getLanguageId();if(n!==c.ID)return;let r=e.uri.toString();this.listener[r]=e.onDidChangeContent(()=>{clearTimeout(t);let r=Math.random();this.editorValidationMap.set(e.uri,r),t=window.setTimeout(()=>{this.doValidate(e,e.getValue(),n,r);},300);}),e.onWillDispose(()=>{var e;null===(e=this.listener[r])||void 0===e||e.dispose();});},this.LanguageWorker=e,this.LanguageOptions=t;let n=this.LanguageWorker.getLanguageWorker(c.ID)||"";this.worker=new l.ServiceWorkerClient(n);}init(){this.setupRealConfig();}setupRealConfig(){(0,p.default)(),u.languages.registerCompletionItemProvider(c.ID,new E(this.worker)),u.languages.registerSignatureHelpProvider(c.ID,new O(this.worker)),u.languages.registerDocumentFormattingEditProvider(c.ID,new S(this.worker)),u.languages.registerDocumentRangeFormattingEditProvider(c.ID,new I(this.worker)),u.languages.registerHoverProvider(c.ID,new M(this.worker)),u.languages.registerDocumentSemanticTokensProvider(c.ID,new R(this.worker));}doValidate(e,t,n,r){return G(this,void 0,void 0,function*(){let i=yield this.worker.getService().doValidate({code:t},_);r===this.editorValidationMap.get(e.uri)&&n===e.getLanguageId()&&u.editor.setModelMarkers(e,n,i);});}dispose(){}};U=P([(0,a.singleton)(),A(0,(0,a.inject)(s.LanguageWorkerRegistry)),A(1,(0,a.inject)(s.LanguageOptionsRegistry)),j("design:paramtypes",[s.LanguageWorkerRegistry,s.LanguageOptionsRegistry])],U);var q=this&&this.__decorate||function(e,t,n,r){var i,a=arguments.length,o=a<3?t:null===r?r=Object.getOwnPropertyDescriptor(t,n):r;if("object"==typeof Reflect&&"function"==typeof Reflect.decorate)o=Reflect.decorate(e,t,n,r);else for(var s=e.length-1;s>=0;s--)(i=e[s])&&(o=(a<3?i(o):a>3?i(t,n,o):i(t,n))||o);return a>3&&o&&Object.defineProperty(t,n,o),o;},B=this&&this.__metadata||function(e,t){if("object"==typeof Reflect&&"function"==typeof Reflect.metadata)return Reflect.metadata(e,t);},K=this&&this.__param||function(e,t){return function(n,r){t(n,r,e);};};let V=class{constructor(e){this.languageFeature=e;}onInitialize(){u.languages.register({id:c.ID}),u.editor.onDidCreateModel(this.languageFeature.modelCreate),u.languages.onLanguage(c.ID,()=>{this.languageFeature.init();});}beforeCreate(){}afterCreate(){}canHandle(e){return e===c.ID;}dispose(){this.languageFeature.dispose();}};V=q([(0,a.singleton)({contrib:[s.EditorHandlerContribution,s.InitializeContribution]}),K(0,(0,a.inject)(U)),B("design:paramtypes",[U])],V);var F=n("3a167a8f"),Y=n("534698dc"),z=i._(Y),H=n("abe7042b"),W=r._(H),$=(0,a.Module)(e=>{e(o.WorkerContribution),e(V),e(U),e(F.LightThemeContribution),e(F.DarkThemeContribution);});},bc7b36fe:function(e,t,n){e.exports="";},be729dc0:function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.e(t,{deleteUsingGET:function(){return i;},getById:function(){return a;},list:function(){return o;},schemaDiff:function(){return s;},splitPreview:function(){return d;},submit:function(){return u;}});var r=n("5e4a088b");async function i(e,t){return(0,r.request)("/public/v1/builder/job/delete",{method:"GET",params:{...e},...t||{}});}async function a(e,t){return(0,r.request)("/public/v1/builder/job/get",{method:"GET",params:{...e},...t||{}});}async function o(e,t){return(0,r.request)("/public/v1/builder/job/list",{method:"GET",params:{...e},...t||{}});}async function s(e,t){return(0,r.request)("/public/v1/builder/job/schema/diff",{method:"POST",headers:{"Content-Type":"application/json"},data:e,...t||{}});}async function d(e,t){return(0,r.request)("/public/v1/builder/job/split/preview",{method:"POST",headers:{"Content-Type":"application/json"},data:e,...t||{}});}async function u(e,t){return(0,r.request)("/public/v1/builder/job/submit",{method:"POST",headers:{"Content-Type":"application/json"},data:e,...t||{}});}},c0c154a0:function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.d(t,"getConceptRelationDetail",{enumerable:!0,get:function(){return i;}});let r={"RpgSys.ArmorClass/abc__isA__RpgSys.ArmorClass/__ROOT__":{}},i=e=>{let{name:t,startEntity:n,endEntity:i}=e,a=`${n.type}/${n.primaryKey}`,o=`${i.type}/${i.primaryKey}`;return r[`${a}__${t}__${o}`]||r["RpgSys.ArmorClass/abc__isA__RpgSys.ArmorClass/__ROOT__"];};},d3aa0d58:function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.e(t,{BaseBoxDiv:function(){return s;},CardWithStyle:function(){return u;},ContentDiv:function(){return d;},KgsSearchStyle:function(){return c;},TopBoxDiv:function(){return o;}});var r=n("777fffbe"),i=n("a99b5a6f"),a=r._(n("7ed80784"));let o=i.styled.div`
  padding: 24px 40px 24px;
  height: var(--content-height);
  display: flex;
  flex-direction: column;

  .schema-editor-title {
    background: #33373e;
    height: 36px;
    color: #ffffffd9;
    padding-left: 24px;
    line-height: 36px;
    font-size: 12px;
    border-top-left-radius: 12px;
    border-top-right-radius: 12px;
  }

  .schema-editor {
    flex: 1;
    overflow: hidden;
    border-bottom-left-radius: 12px;
    border-bottom-right-radius: 12px;
    background: #1e1e1e;
  }
`,s=i.styled.div`
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0px 0px 1px 0px #00000014, 0px 1px 2px 0px #190f0f12,
    0px 2px 4px 0px #0000000d;
  min-height: 300px;
  flex: 1;
  padding: ${e=>e.padding||"0px"};
  overflow: auto;
`,d=i.styled.div`
  height: calc(100vh - 48px);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  flex: 1;
`,u=(0,i.styled)(a.default)`
  overflow: hidden;
  display: flex;
  flex-direction: column;
  flex: 1;

  .ant-card-body {
    overflow: hidden;
    padding: 0;
    flex: 1;
  }
`,c=(0,i.createGlobalStyle)`
  .kg-search-certain-drop {
    .rc-virtual-list{
      .ant-select-item-group {
        position: sticky;
        background: #fff;
        z-index: 10;
        top: 0px;
        color: #ee1010;
      }
    }
  }
`;},e5825653:function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.d(t,"default",{enumerable:!0,get:function(){return c;}});var r=n("777fffbe"),i=n("4a5e97b9"),a=r._(n("bf67d03f")),o=r._(n("250e4206")),s=r._(n("259f8f45")),d=r._(n("ee9bcf16")),u=n("7a90ec2c"),c=d.default.memo(e=>{let{text:t="",onCopy:n,children:r,iconStyle:d,showTextInMessage:c,...l}=e,f=c?`${t}  `:"";return(0,i.jsx)(u.CopyToClipboard,{text:String(t),onCopy:(e,t)=>{null==n||n(e,t),o.default.success(a.default.get({id:"spg.components.CopyToClipboard.PrefixstrCopySucceeded",dm:"{prefixStr} \u590D\u5236\u6210\u529F"},{prefixStr:f}));},...l,children:r||(0,i.jsx)(s.default,{style:{fontSize:16,marginLeft:4,...d}})});});},ed5d48b2:function(e,t,n){n.d(t,"__esModule",{value:!0}),n.e(t,{closeSchemaDrawer:function(){return o;},knowledgeModelUiState:function(){return i;},openSchemaDrawer:function(){return s;},schemaScriptUiState:function(){return c;},setAdvancedPropertyData:function(){return a;},setFocusNodeId:function(){return d;},setGraphInitValue:function(){return u;}});var r=n("a99b5a6f");let i=(0,r.proxy)({schemaDrawerOpen:!1,advancedPropertyData:void 0}),a=e=>{i.advancedPropertyData=e;},o=()=>{i.schemaDrawerOpen=!1,i.advancedPropertyData=void 0;},s=()=>i.schemaDrawerOpen=!0,d=e=>i.focusNodeId=e,u=e=>{if(e){i.graphInitValue={focusId:String(e)};return;}i.graphInitValue=void 0;},c=(0,r.proxy)({saving:!1});},f4ff228b:function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0});var r=n("d1751d7c");r._(n("075397e0"),t),r._(n("ed5d48b2"),t);}}]);