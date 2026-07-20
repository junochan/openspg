(("undefined"!=typeof globalThis?globalThis:self)["makoChunk_open-semantic-graph"]=("undefined"!=typeof globalThis?globalThis:self)["makoChunk_open-semantic-graph"]||[]).push([["e3e7869b"],{"075397e0":function(e,t,n){n.d(t,"__esModule",{value:!0}),n.e(t,{fetchSchemaData:function(){return m;},fetchSchemaDetail:function(){return b;},fetchSchemaTree:function(){return p;},knowledgeModelDataState:function(){return g;},setSchemaInfo:function(){return v;}});var r=n("d1751d7c"),a=n("6d189338"),i=n("be729dc0"),o=n("01a8d967"),s=n("5cee8e65"),d=n("a99b5a6f"),l=n("10227981"),u=n("6648263a");let c=(e,t)=>{let n=(0,u.transformRelationGraphData)({nodes:e.entityTypeDTOList||[],edges:e.relationTypeDTOList||[]}),r=t.nodes.map(e=>String(e.id)),a=n.nodes.filter(e=>!r.includes(String(e.id)))||[],i={};n.nodes.filter(e=>r.includes(String(e.id))).forEach(e=>{i[String(e.id)]=e;});let o=t.edges.map(e=>String(e.id)),s=n.edges.filter(e=>!o.includes(String(e.id)))||[],d={};n.edges.filter(e=>o.includes(String(e.id))).forEach(e=>{d[String(e.id)]=e;});let l={},c={};return{mergeSchema:{nodes:t.nodes.map(e=>{let t=i[String(e.id)];if(t){let n={...e,...t,id:String(t.id),propertyList:(e.propertyList||[]).concat((t.propertyList||[]).map(e=>({...e,isLLMExtract:!0}))),operation:"U",myDraft:!0};return l[String(e.id)]=n,n;}return e;}).concat(a.map(e=>{let t={...e,id:String(e.id),virtual:!0,isLLMExtract:!0};return l[String(e.id)]=t,t;})),edges:t.edges.map(e=>{let t=d[String(e.id)];if(t){let n={...e,...t,id:String(t.id),propertyList:(e.propertyList||[]).concat((t.propertyList||[]).map(e=>({...e,isLLMExtract:!0}))),operation:"U",myDraft:!0};return c[String(e.id)]=n,n;}return e;}).concat(s.map(e=>{let t={...e,virtual:!0,isLLMExtract:!0};return c[String(e.id)]=t,t;}))},nodeDetails:l,edgeDetails:c};};r._(n("c0c154a0"),t);let f={nodes:[],edges:[]},g=(0,d.proxy)({graphData:void 0,schemaInfo:void 0,fetching:void 0,schemaDetail:void 0,dynamicConfig:void 0,schemaData:f,schemaTreeData:{},relativeProjects:[],jobData:{graphLoading:!1,subGraph:{resultNodes:[],resultEdges:[]}}}),p=async()=>{let e=Number((0,l.getProjectId)());g.fetching=!0;let t=await (0,o.getSchemaTreeWithProject)({projectId:e});if(t.success&&t.result){let{data:e}=(0,a.addExtraInfoToTree)(t.result,!0);g.schemaTreeData=e,g.relativeProjects=(0,a.getTreeRelativeProjects)(e);}return g.fetching=!1,t;},h=async e=>{g.jobData.graphLoading=!0;let t=await (0,s.builderQuery)({request:{id:e.taskId,jobId:e.id}});if(null==t?void 0:t.success){var n,r;let a={resultNodes:(null===(n=t.result)||void 0===n?void 0:n.resultNodes)||[],resultEdges:(null===(r=t.result)||void 0===r?void 0:r.resultEdges)||[]},o=await (0,i.schemaDiff)({subGraph:a,job:e});return g.jobData.graphLoading=!1,g.jobData.subGraph=a,{diffSchema:o.result||{entityTypeDTOList:[],relationTypeDTOList:[]},subGraph:a};}return g.jobData.graphLoading=!1,g.jobData.subGraph={resultNodes:[],resultEdges:[]},{diffSchema:void 0,subGraph:void 0};},m=async e=>{let t=!!(null==e?void 0:e.taskId)&&!!(null==e?void 0:e.taskId),n=Number((0,l.getProjectId)());g.fetching=!0;let r=t?[h(e)]:[],[i,s]=await Promise.all([(0,o.getSchemaAndRelation)({projectId:n}),...r]);if(i.success&&i.result){let e=i.result,n=e.entityTypeDTOList||[],r=e.relationTypeDTOList||[],o=(0,a.transformRelationGraphData)({nodes:n.filter(e=>e.name!==a.rootNode.name),edges:r}),d=o;if(t&&(null==s?void 0:s.diffSchema)){let{mergeSchema:e}=c(s.diffSchema,o);d=e;}return g.schemaData=d,g.fetching=!1,o;}return g.schemaData=f,g.fetching=!1,f;},v=e=>{g.schemaInfo=e,e||(g.dynamicConfig=void 0,g.schemaDetail=void 0,g.fetching=void 0);};async function y(e,t){return(0,d.request)("/v1/schemas/getDynamicConfig",{method:"GET",params:{...e},...t||{}});}let b=async e=>{let t;if(!e)return g.fetching=!1;g.fetching=!0;let n=null,{type:r,isSchema:a}=e;if(a){let a="TYPE";switch(r){case"node":case"combo":t=await (0,o.getSchemaEntityProperties)({id:Number(e.id)});break;case"edge":a="RELATION",t=await (0,o.getSchemaRelationProperties)({id:Number(e.id)});}let i=Number(e.id);if(isNaN(i)||(n=await y({type:a,ids:i})),n&&n.success&&n.result?g.dynamicConfig=n.result:g.dynamicConfig=void 0,t.success&&t.result)return g.schemaDetail=t.result,g.fetching=!1,t.result;}g.schemaDetail=void 0,g.dynamicConfig=void 0,g.fetching=!1;};},"30b4a11c":function(e,t,n){n.d(t,"__esModule",{value:!0}),n.e(t,{default:function(){return h;}});var r=n("777fffbe"),a=n("852bbaa9"),i=n("e343dbfb"),o=r._(i),s=n("4a5e97b9"),d=n("a99b5a6f"),l=n("c9111fc6"),u=a._(l),c=n("b53a8596");let f={wordWrap:"on",minimap:{enabled:!1},lineNumbers:"off",wrappingIndent:"none",renderLineHighlight:"none",overviewRulerBorder:!1,hideCursorInOverviewRuler:!0,glyphMargin:!1,folding:!1,lineDecorationsWidth:0,lineNumbersMinChars:0,selectionHighlight:!1,scrollbar:{vertical:"hidden",horizontal:"hidden"}},g=`
background-color: #fff;
border: 1px solid #e3e4e6;
transition: all 0.3s, height 0s;
border-radius: 6px;
overflow: hidden;
padding: 8px;
&:hover {
  border-color: #597ef7;
}
&.focused {
  border-color: #597ef7;
  box-shadow: 0 0 0 2px rgba(47, 84, 235, 0.2);
  outline: 0;
}
`,p=(0,d.styled)(o.default)`
  ${({$bordered:e})=>e?g:""};
`,h=o.default;h.TextArea=({value:e,onChange:t,options:n,bordered:r=!0,autoSize:a={minRows:2},...i})=>{let o=(0,u.useMemo)(()=>(0,c.merge)(f,n),[n]);return(0,s.jsx)(p,{language:"text",code:e,setCode:t,options:o,autoSize:a,$bordered:r,...i});};},"5089840f":function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.d(t,"getMixedLocaleFieldValue",{enumerable:!0,get:function(){return a;}});let r=n("777fffbe")._(n("bf67d03f")).default.getCurrentLocale(),a=(e={},t)=>{let{fileName:n="name",lang:a=r,fileNameZh:i,onlyLocale:o=!1,defaultValue:s="-"}=t||{},d=i||n+"Zh",l=e["zh-CN"===a?d:n],u=e["zh-CN"===a?n:d];return u||l?u?l?o?l:`${l}(${u})`:u:l:s;};},"5cee8e65":function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.e(t,{builderQuery:function(){return a;},list:function(){return i;},mark:function(){return o;},unMark:function(){return s;}});var r=n("5e4a088b");async function a(e,t){return(0,r.request)("/public/v1/reasoner/task/builder/query",{method:"GET",params:{...e,request:void 0,...e.request},...t||{}});}async function i(e,t){return(0,r.request)("/public/v1/reasoner/task/list",{method:"GET",params:{...e,request:void 0,...e.request},...t||{}});}async function o(e,t){return(0,r.request)("/public/v1/reasoner/task/mark",{method:"POST",headers:{"Content-Type":"application/json"},data:e,...t||{}});}async function s(e,t){return(0,r.request)("/public/v1/reasoner/task/unmark",{method:"POST",headers:{"Content-Type":"application/json"},data:e,...t||{}});}},"5f976b66":function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.e(t,{CONSTRAINT_TYPE:function(){return o;},INFO_COLUMN:function(){return r;},RELATION_CATEGORY:function(){return s;},RELATION_DIRECTION:function(){return i;},RULE_TYPE:function(){return a;},baseSchemePropertyNameMap:function(){return v;},infoColumnMapping:function(){return p;},relationDirectionMapping:function(){return m;},ruleTypeMapping:function(){return h;}});var r,a,i,o,s,d,l,u,c,f,g=n("777fffbe")._(n("bf67d03f"));(d=r||(r={}))[d.NAME=0]="NAME",d[d.DESCRIPTION=1]="DESCRIPTION",d[d.MODIFY_TIME=2]="MODIFY_TIME",d[d.KNOWLEDGE_COUNT=3]="KNOWLEDGE_COUNT",d[d.SOURCE=4]="SOURCE",d[d.TARGET=5]="TARGET",d[d.RELATION_DIRECTION=6]="RELATION_DIRECTION";let p={0:g.default.get({id:"spg.src.constants.knowledgeBuild.Name",dm:"\u540D\u79F0"}),1:g.default.get({id:"spg.src.constants.knowledgeBuild.Description",dm:"\u63CF\u8FF0"}),2:g.default.get({id:"spg.src.constants.knowledgeBuild.LastEditTime",dm:"\u6700\u8FD1\u7F16\u8F91\u65F6\u95F4"}),3:g.default.get({id:"spg.src.constants.knowledgeBuild.CumulativeQuantityOfKnowledge",dm:"\u77E5\u8BC6\u7D2F\u79EF\u6570\u91CF"}),4:g.default.get({id:"spg.src.constants.knowledgeBuild.StartingPoint",dm:"\u8D77\u70B9"}),5:g.default.get({id:"spg.src.constants.knowledgeBuild.End",dm:"\u7EC8\u70B9"}),6:g.default.get({id:"spg.src.constants.knowledgeBuild.RelationshipType",dm:"\u5173\u7CFB\u7C7B\u578B"})};(l=a||(a={})).RELATION="RELATION",l.PROPERTY="PROPERTY",l.CONCEPT="CONCEPT";let h={RELATION:{name:"RELATION",nameZh:g.default.get({id:"spg.src.constants.knowledgeBuild.RelationshipRules",dm:"\u5173\u7CFB\u89C4\u5219"})},PROPERTY:{name:"PROPERTY",nameZh:g.default.get({id:"spg.src.constants.knowledgeBuild.AttributeRules",dm:"\u5C5E\u6027\u89C4\u5219"})},CONCEPT:{name:"CONCEPT",nameZh:g.default.get({id:"spg.src.constants.knowledgeBuild.ConceptRules",dm:"\u6982\u5FF5\u89C4\u5219"})}};(u=i||(i={})).TRANSITIVE="TRANSITIVE",u.BOTH="BOTH",u.SINGLE="SINGLE",u.NULL="NULL";let m={TRANSITIVE:g.default.get({id:"spg.src.constants.knowledgeBuild.TransferRelationship",dm:"\u4F20\u9012\u5173\u7CFB"}),BOTH:g.default.get({id:"spg.src.constants.knowledgeBuild.SymmetricRelation",dm:"\u5BF9\u79F0\u5173\u7CFB"}),SINGLE:g.default.get({id:"spg.src.constants.knowledgeBuild.OneWayRelationship",dm:"\u5355\u5411\u5173\u7CFB"}),NULL:g.default.get({id:"spg.src.constants.knowledgeBuild.None",dm:"\u65E0"})};(c=o||(o={})).UNIQUE="UNIQUE",c.REQUIRE="REQUIRE",c.ENUM="ENUM",c.MAXIMUM_LT_OE="MAXIMUM_LT_OE",c.MAXIMUM_LT="MAXIMUM_LT",c.MINIMUM_GT_OE="MINIMUM_GT_OE",c.MINIMUM_GT="MINIMUM_GT",c.REGULAR="REGULAR",c.MULTIVALUE="MULTIVALUE",(f=s||(s={})).BASIC="BASIC_TYPE",f.CONCEPT="CONCEPT_TYPE",f.ENTITY="ENTITY_TYPE",f.EVENT="EVENT_TYPE",f.STANDARD="STANDARD_TYPE",f.ONE_LEVEL="ONE_LEVEL_TYPE";let v={id:"ID",name:g.default.get({id:"spg.src.constants.knowledgeBuild.Name",dm:"\u540D\u79F0"}),description:g.default.get({id:"spg.src.constants.knowledgeBuild.Description",dm:"\u63CF\u8FF0"}),__from_id__:g.default.get({id:"spg.src.constants.knowledgeBuild.StartingPoint",dm:"\u8D77\u70B9"}),__to_id__:g.default.get({id:"spg.src.constants.knowledgeBuild.End",dm:"\u7EC8\u70B9"})};},"6241ff32":function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.e(t,{DrawerStyle:function(){return u;},PropertyTable:function(){return g;},PropertyTitle:function(){return p;},RadioGroup:function(){return c;},SiderBtn:function(){return y;},SiderBtnContainer:function(){return b;},SiderContainer:function(){return m;},StyleMenu:function(){return v;},StyledDescriptions:function(){return h;},TabBar:function(){return f;}});var r=n("777fffbe"),a=n("82f158a8"),i=n("a99b5a6f"),o=r._(n("0ba8d2ca")),s=r._(n("cf9136c5")),d=r._(n("00408d1a")),l=r._(n("245bf2cc"));let u=(0,i.createGlobalStyle)`
  .akg-components-drawer {
    .ant-drawer-header {
      border-bottom: none;
    }
    .akg-components-drawer-body{
      height: 100%;
    }
  }
`,c=(0,i.styled)(d.default.Group)`
  position: absolute;
  left: 24px;
  top: 24px;
`,f=(0,i.styled)(d.default.Group)`
  position: sticky;
  z-index: 10;
  top: 0;
  padding: 0px 24px 16px !important;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
`,g=(0,i.styled)(l.default)`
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
`,p=(0,i.styled)(a.Title)`
  position: sticky;
  top: 49px;
  z-index: 6;
  padding: 8px 16px 8px 24px;
  background: #fff;

  & > div {
    margin-bottom: 0;
  }
`,h=(0,i.styled)(o.default)`
  .ant-descriptions-item-content {
    color: var(--deep-blue-68);
    &-extra {
      color: var(--deep-blue-35);
    }
  }
`,m=i.styled.div`
  background: #f0f2f500;
  box-shadow: 1px 0px 0 0px #000a1a0f;
  height: 100%;
  position: relative;
`,v=(0,i.styled)(s.default)`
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
`,y=i.styled.div`
  width: 80px; /* 原始宽度 */
  height: 14px; /* 原始高度 */
  background-color: #5273a80f; /* 背景颜色 */
  clip-path: polygon(20% 0%, 80% 0%, 100% 100%, 0% 100%); /* 原始裁剪路径 */
  transform-origin: center; /* 以中心点为基准进行旋转 */
  position: absolute;
  right: -40px;
  top: 50%;
  transform: rotate(90deg) translateY(-50%);
`,b=i.styled.div`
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
`;},"7f60a454":function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.e(t,{getEntityDetail:function(){return a;},getEnumValues:function(){return i;},getOneHopGraph:function(){return o;},getSampleData:function(){return s;},search:function(){return d;}});var r=n("5e4a088b");async function a(e,t){return(0,r.request)("/v1/datas/getEntityDetail",{method:"POST",headers:{"Content-Type":"application/json"},data:e,...t||{}});}async function i(e,t){let{name:n}=e;return(0,r.request)(`/v1/datas/getEnumValues/${n}`,{method:"GET",params:{...e},...t||{}});}async function o(e,t){return(0,r.request)("/v1/datas/getOneHopGraph",{method:"POST",headers:{"Content-Type":"application/json"},data:e,...t||{}});}async function s(e,t){return(0,r.request)("/v1/datas/getSampleData",{method:"GET",params:{...e},...t||{}});}async function d(e,t){return(0,r.request)("/v1/datas/search",{method:"GET",params:{...e},...t||{}});}},"829db8dc":function(e,t,n){n.d(t,"__esModule",{value:!0}),n.e(t,{default:function(){return G;}});var r=n("777fffbe"),a=n("852bbaa9"),i=n("4a5e97b9"),o=n("6d189338"),s=n("82f158a8"),d=n("a0e77699"),l=n("b21e850b"),u=n("bcf983fa"),c=n("bf67d03f"),f=r._(c),g=n("a99b5a6f"),p=n("a3c18b54"),h=r._(p),m=n("2a9f6f82"),v=r._(m),y=n("c9111fc6"),b=a._(y),x=n("4ea0dba8"),S=n("8334c4f1"),w=n("f4ff228b"),E=n("b71a6da9"),T=n("30b4a11c"),_=r._(T),C=n("250e4206"),I=r._(C),M=n("cc24072b"),N=r._(M),D=n("10227981"),L=n("5e4a088b");async function k(e){return(0,L.request)("/v1/schemas/getSchemaScript",{method:"GET",params:{projectId:e}});}async function R(e){return(0,L.request)("/v1/schemas",{method:"POST",headers:{"Content-Type":"application/json"},data:{data:e}});}let O=e=>{let{onSaveSuccess:t,onSaveFinally:n,onFetchSuccess:r}=e||{},a=(0,D.getProjectId)(),{isFetching:i,refetch:o,data:s=""}=(0,g.useQuery)({queryFn:async()=>{let e=await k(a),t="";return e.success&&e.result&&(null==r||r(e.result),t=e.result),null==n||n(),t;},queryKey:["getSchema",a],enabled:!1,retry:!1}),{run:d,loading:l}=(0,g.useRequest)(R,{manual:!0,onSuccess:()=>{null==t||t();}});return{schemaScript:s,schemaScriptFetching:i,getSchemaScript:o,schemaScriptSaving:l,saveSchemaScript:d};};var j=(0,b.forwardRef)((e,t)=>{let[n,r]=(0,b.useState)(""),{schemaScriptFetching:a,getSchemaScript:o,saveSchemaScript:s,schemaScriptSaving:d}=O({onSaveSuccess:()=>{I.default.success(f.default.get({id:"spg.KnowledgeModel.components.Edit.SaveSuccessfully",dm:"\u4FDD\u5B58\u6210\u529F"}));},onSaveFinally:()=>{w.schemaScriptUiState.saving=!1;},onFetchSuccess:e=>{r(e);}});return(0,b.useEffect)(()=>{o();},[]),(0,b.useImperativeHandle)(t,()=>({onSave:()=>(w.schemaScriptUiState.saving=!0,s(n))})),(0,i.jsxs)(i.Fragment,{children:[(0,i.jsxs)("div",{className:"schema-editor-title",children:[(a||d)&&(0,i.jsx)(v.default,{indicator:(0,i.jsx)(N.default,{spin:!0,style:{fontSize:11,color:"#fff "}})}),(0,i.jsx)("span",{className:"ml8",children:f.default.get({id:"spg.KnowledgeModel.components.Edit.ModelEditing",dm:"\u6A21\u578B\u7F16\u8F91"})})]}),(0,i.jsx)("div",{className:"schema-editor",children:(0,i.jsx)(_.default,{language:"plaintext",height:"100%",autoSize:{minRows:10},code:n,setCode:e=>r(e||""),placeholder:"",theme:"vs-dark"})})]});}),P=n("ee2536c7"),K=n("d3aa0d58");let G=()=>{let e=(0,g.useNavigate)(),[t]=(0,g.useSearchParams)(),n=t.get("mode"),r=(0,b.useRef)(null),a=(0,l.useKgsHeight)(r),[c,p]=(0,b.useState)(!1),m=(0,b.useRef)(null),[{saving:y}]=(0,l.useProxyState)(w.schemaScriptUiState),T=(0,u.useMemoizedFn)(()=>{e((0,x.urlPathWithQuery)(d.KNOWLEDGE_MODEL_CONCEPT,[{item:{mode:n===o.GraphMode.normal?"":n}}],t));}),_=(0,u.useMemoizedFn)(()=>{e((0,x.urlPathWithQuery)(d.KNOWLEDGE_MODEL_RULE_MANAGER,[],t));});return(0,i.jsxs)(K.TopBoxDiv,{children:[(0,i.jsx)(s.Title,{level:"page",title:f.default.get({id:"spg.KnowledgeModeling.KnowledgeModel.KnowledgeModel",dm:"\u77E5\u8BC6\u6A21\u578B"}),titleExtra:(0,i.jsx)("div",{children:c?(0,i.jsxs)(i.Fragment,{children:[(0,i.jsx)(h.default,{className:"mr8",onClick:()=>{p(!1);},loading:y,children:f.default.get({id:"spg.KnowledgeModeling.KnowledgeModel.Cancel",dm:"\u53D6\u6D88"})}),(0,i.jsx)(h.default,{className:"mr8",type:"primary",onClick:()=>{var e;null===(e=m.current)||void 0===e||e.onSave().then(()=>{p(!1),(0,w.fetchSchemaTree)(),(0,w.fetchSchemaData)();}).finally(()=>{w.schemaScriptUiState.saving=!1;});},loading:y,children:f.default.get({id:"spg.KnowledgeModeling.KnowledgeModel.Save",dm:"\u4FDD\u5B58"})})]}):(0,i.jsxs)(i.Fragment,{children:[(0,i.jsx)(h.default,{className:"mr8",type:"primary",onClick:()=>{p(!0);},children:f.default.get({id:"spg.KnowledgeModeling.KnowledgeModel.EditSchema",dm:"\u7F16\u8F91schema"})}),(0,i.jsx)(h.default,{className:"mr8",onClick:T,children:f.default.get({id:"spg.KnowledgeModeling.KnowledgeModel.ConceptualModel",dm:"\u6982\u5FF5\u6A21\u578B"})}),(0,i.jsx)(h.default,{onClick:_,children:f.default.get({id:"spg.KnowledgeModeling.KnowledgeModel.RuleManagement",dm:"\u89C4\u5219\u7BA1\u7406"})})]})})}),(0,i.jsx)(K.ContentDiv,{children:c?(0,i.jsx)(j,{ref:m}):(0,i.jsxs)(K.CardWithStyle,{ref:r,children:[a?n===o.GraphMode.tree?(0,i.jsx)(P.KnowledgeModelTreeGraph,{height:a}):(0,i.jsx)(E.KnowledgeModelGraph,{height:a}):(0,i.jsx)(v.default,{style:{height:"100%"},spinning:!0}),(0,i.jsx)(K.KgsSearchStyle,{}),(0,i.jsx)(S.ModeSelect,{})]})})]});};},"82f158a8":function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.d(t,"Title",{enumerable:!0,get:function(){return s;}});var r=n("4a5e97b9"),a=n("a99b5a6f");n("c9111fc6");var i=n("b53a8596");let o=a.styled.div`
  .header {
    color: var(--dark-shade-85);
    font-weight: var(--font-medium);
    font-size: ${({$level:e})=>"page"===e?"var(--h1-font-size)":"var(--h3-font-size)"};
    line-height: ${({$level:e})=>"page"===e?"28px":"24px"};
  }
`,s=({className:e,style:t,level:n="page",title:s,titleExtra:d,showBack:l=!1,goBackCb:u,children:c})=>{let f=(0,a.useNavigate)();return(0,r.jsxs)(o,{$level:n,className:e,style:t,children:[(0,r.jsxs)("div",{className:"flex-row mb16",children:[(0,r.jsxs)("div",{className:"header",children:[l&&(0,r.jsx)(a.Icon,{className:"icon mr8 pointer",icon:"ant-design:arrow-left-outlined",onClick:()=>(0,i.isFunction)(u)?u():f(-1)}),s]}),(0,r.jsx)("div",{children:d})]}),(0,r.jsx)("div",{children:c})]});};},b619094a:function(e,t,n){n.d(t,"__esModule",{value:!0}),n.e(t,{DevTools:function(){return W;},ID:function(){return u.ID;},antlr4:function(){return H.default;},default:function(){return $;},registerOptions:function(){return h;}});var r=n("777fffbe"),a=n("852bbaa9"),i=n("408c6ab8"),o=n("08486579"),s=n("6073f680"),d=n("896b92e7"),l=a._(d),u=n("7e526d8a"),c=n("655c32d7"),f=n("bcda9adc"),g=r._(f),p=n("49cafda9");let h=e=>{s.MonacoEnvironment.container.get(s.LanguageOptionsRegistry).registerOptions(u.ID,e);},m=()=>s.MonacoEnvironment.container.get(s.LanguageOptionsRegistry).getOptions(u.ID),v=e=>s.MonacoEnvironment.container.get(s.LanguageOptionsRegistry).getOptions(e)||{};var y=this&&this.__awaiter||function(e,t,n,r){return new(n||(n=Promise))(function(a,i){function o(e){try{d(r.next(e));}catch(e){i(e);}}function s(e){try{d(r.throw(e));}catch(e){i(e);}}function d(e){var t;e.done?a(e.value):((t=e.value)instanceof n?t:new n(function(e){e(t);})).then(o,s);}d((r=r.apply(e,t||[])).next());});};let b={nodes:[],edges:[]};class x{constructor(){this.cacheContainer=new Map,this.queryFunctions=()=>y(this,void 0,void 0,function*(){return this.query("functions",m().queryFunctions,[]);}),this.querySchema=()=>y(this,void 0,void 0,function*(){return this.query("schema",m().querySchema,b);});}static GET_CACHE_INSTANCE(){return this.queryInstance||(this.queryInstance=new x),this.queryInstance;}getContainer(e){let t=this.cacheContainer.get(e);if(!t){let t=new p.LRU({max:5});return this.cacheContainer.set(e,t),t;}return t;}query(e,t,n){return y(this,void 0,void 0,function*(){let r="__default__",a=this.getContainer(e),i=a.get(r);if(i)return i;if(t)try{let e=yield t();return a.set(r,e),e;}catch(e){}return n;});}clear(){this.cacheContainer.forEach(e=>{e.clear();});}}let S=x.GET_CACHE_INSTANCE(),w={querySchema:()=>y(void 0,void 0,void 0,function*(){return yield S.querySchema();}),queryFunctions:()=>y(void 0,void 0,void 0,function*(){return yield S.queryFunctions();})};var E=this&&this.__awaiter||function(e,t,n,r){return new(n||(n=Promise))(function(a,i){function o(e){try{d(r.next(e));}catch(e){i(e);}}function s(e){try{d(r.throw(e));}catch(e){i(e);}}function d(e){var t;e.done?a(e.value):((t=e.value)instanceof n?t:new n(function(e){e(t);})).then(o,s);}d((r=r.apply(e,t||[])).next());});};class T{constructor(e){this.worker=e;}get triggerCharacters(){return[".",":","|",""];}provideCompletionItems(e,t){return E(this,void 0,void 0,function*(){let n=e.getValue(),r=e.getOffsetAt(t),a=v(e.uri.toString());try{return yield this.worker.getService().doCompletion({code:n,offset:r,lowerCaseKeyword:a.lowerCaseKeyword},w);}catch(e){return{isIncomplete:!1,suggestions:[]};}});}}var _=this&&this.__awaiter||function(e,t,n,r){return new(n||(n=Promise))(function(a,i){function o(e){try{d(r.next(e));}catch(e){i(e);}}function s(e){try{d(r.throw(e));}catch(e){i(e);}}function d(e){var t;e.done?a(e.value):((t=e.value)instanceof n?t:new n(function(e){e(t);})).then(o,s);}d((r=r.apply(e,t||[])).next());});};class C{constructor(e){this.worker=e;}provideDocumentFormattingEdits(e){return _(this,void 0,void 0,function*(){let t=e.getValue();return[{range:e.getFullModelRange(),text:yield this.worker.getService().doFormat({code:t})}];});}}class I{constructor(e){this.worker=e;}provideDocumentRangeFormattingEdits(e,t){return _(this,void 0,void 0,function*(){let n=e.getValueInRange(t);return[{range:t,text:n}];});}}var M=this&&this.__awaiter||function(e,t,n,r){return new(n||(n=Promise))(function(a,i){function o(e){try{d(r.next(e));}catch(e){i(e);}}function s(e){try{d(r.throw(e));}catch(e){i(e);}}function d(e){var t;e.done?a(e.value):((t=e.value)instanceof n?t:new n(function(e){e(t);})).then(o,s);}d((r=r.apply(e,t||[])).next());});};class N{constructor(e){this.worker=e;}provideHover(e,t){return M(this,void 0,void 0,function*(){let n=e.getValue(),r=e.getOffsetAt(t);try{return{contents:((yield this.worker.getService().doHover({code:n,offset:r},w))||[]).map(e=>({value:e,isTrusted:!0,supportHtml:!0}))};}catch(e){return{contents:[],range:void 0};}});}}var D=n("ec254f79"),L=this&&this.__awaiter||function(e,t,n,r){return new(n||(n=Promise))(function(a,i){function o(e){try{d(r.next(e));}catch(e){i(e);}}function s(e){try{d(r.throw(e));}catch(e){i(e);}}function d(e){var t;e.done?a(e.value):((t=e.value)instanceof n?t:new n(function(e){e(t);})).then(o,s);}d((r=r.apply(e,t||[])).next());});};class k{constructor(e){this.worker=e;}getLegend(){return D.LEGEND;}provideDocumentSemanticTokens(e,t,n){return L(this,void 0,void 0,function*(){let t=e.getValue(),n=e.getLinesContent();try{let e=(yield this.worker.getService().doCodeLens({code:t,lines:n},w))||[];return{data:new Uint32Array(e)};}catch(e){return{data:new Uint32Array([])};}});}releaseDocumentSemanticTokens(e){}}var R=this&&this.__awaiter||function(e,t,n,r){return new(n||(n=Promise))(function(a,i){function o(e){try{d(r.next(e));}catch(e){i(e);}}function s(e){try{d(r.throw(e));}catch(e){i(e);}}function d(e){var t;e.done?a(e.value):((t=e.value)instanceof n?t:new n(function(e){e(t);})).then(o,s);}d((r=r.apply(e,t||[])).next());});};class O{constructor(e){this.worker=e;}get signatureHelpTriggerCharacters(){return["(",","];}provideSignatureHelp(e,t){return R(this,void 0,void 0,function*(){let n=e.getValue(),r=e.getOffsetAt(t)+1;try{let e=yield this.worker.getService().doProvideSignature({code:n,offset:r},w);if(e)return{value:e,dispose:()=>{}};return;}catch(e){return;}});}}var j=this&&this.__decorate||function(e,t,n,r){var a,i=arguments.length,o=i<3?t:null===r?r=Object.getOwnPropertyDescriptor(t,n):r;if("object"==typeof Reflect&&"function"==typeof Reflect.decorate)o=Reflect.decorate(e,t,n,r);else for(var s=e.length-1;s>=0;s--)(a=e[s])&&(o=(i<3?a(o):i>3?a(t,n,o):a(t,n))||o);return i>3&&o&&Object.defineProperty(t,n,o),o;},P=this&&this.__metadata||function(e,t){if("object"==typeof Reflect&&"function"==typeof Reflect.metadata)return Reflect.metadata(e,t);},K=this&&this.__param||function(e,t){return function(n,r){t(n,r,e);};},G=this&&this.__awaiter||function(e,t,n,r){return new(n||(n=Promise))(function(a,i){function o(e){try{d(r.next(e));}catch(e){i(e);}}function s(e){try{d(r.throw(e));}catch(e){i(e);}}function d(e){var t;e.done?a(e.value):((t=e.value)instanceof n?t:new n(function(e){e(t);})).then(o,s);}d((r=r.apply(e,t||[])).next());});};let A=class{constructor(e,t){this.listener={},this.editorValidationMap=new Map,this.modelCreate=e=>{let t;let n=e.getLanguageId();if(n!==u.ID)return;let r=e.uri.toString();this.listener[r]=e.onDidChangeContent(()=>{clearTimeout(t);let r=Math.random();this.editorValidationMap.set(e.uri,r),t=window.setTimeout(()=>{this.doValidate(e,e.getValue(),n,r);},300);}),e.onWillDispose(()=>{var e;null===(e=this.listener[r])||void 0===e||e.dispose();});},this.LanguageWorker=e,this.LanguageOptions=t;let n=this.LanguageWorker.getLanguageWorker(u.ID)||"";this.worker=new c.ServiceWorkerClient(n);}init(){this.setupRealConfig();}setupRealConfig(){(0,g.default)(),l.languages.registerCompletionItemProvider(u.ID,new T(this.worker)),l.languages.registerSignatureHelpProvider(u.ID,new O(this.worker)),l.languages.registerDocumentFormattingEditProvider(u.ID,new C(this.worker)),l.languages.registerDocumentRangeFormattingEditProvider(u.ID,new I(this.worker)),l.languages.registerHoverProvider(u.ID,new N(this.worker)),l.languages.registerDocumentSemanticTokensProvider(u.ID,new k(this.worker));}doValidate(e,t,n,r){return G(this,void 0,void 0,function*(){let a=yield this.worker.getService().doValidate({code:t},w);r===this.editorValidationMap.get(e.uri)&&n===e.getLanguageId()&&l.editor.setModelMarkers(e,n,a);});}dispose(){}};A=j([(0,i.singleton)(),K(0,(0,i.inject)(s.LanguageWorkerRegistry)),K(1,(0,i.inject)(s.LanguageOptionsRegistry)),P("design:paramtypes",[s.LanguageWorkerRegistry,s.LanguageOptionsRegistry])],A);var U=this&&this.__decorate||function(e,t,n,r){var a,i=arguments.length,o=i<3?t:null===r?r=Object.getOwnPropertyDescriptor(t,n):r;if("object"==typeof Reflect&&"function"==typeof Reflect.decorate)o=Reflect.decorate(e,t,n,r);else for(var s=e.length-1;s>=0;s--)(a=e[s])&&(o=(i<3?a(o):i>3?a(t,n,o):a(t,n))||o);return i>3&&o&&Object.defineProperty(t,n,o),o;},F=this&&this.__metadata||function(e,t){if("object"==typeof Reflect&&"function"==typeof Reflect.metadata)return Reflect.metadata(e,t);},q=this&&this.__param||function(e,t){return function(n,r){t(n,r,e);};};let B=class{constructor(e){this.languageFeature=e;}onInitialize(){l.languages.register({id:u.ID}),l.editor.onDidCreateModel(this.languageFeature.modelCreate),l.languages.onLanguage(u.ID,()=>{this.languageFeature.init();});}beforeCreate(){}afterCreate(){}canHandle(e){return e===u.ID;}dispose(){this.languageFeature.dispose();}};B=U([(0,i.singleton)({contrib:[s.EditorHandlerContribution,s.InitializeContribution]}),q(0,(0,i.inject)(A)),F("design:paramtypes",[A])],B);var V=n("3a167a8f"),z=n("534698dc"),W=a._(z),Y=n("abe7042b"),H=r._(Y),$=(0,i.Module)(e=>{e(o.WorkerContribution),e(B),e(A),e(V.LightThemeContribution),e(V.DarkThemeContribution);});},b71a6da9:function(e,t,n){n.d(t,"__esModule",{value:!0}),n.e(t,{KnowledgeModelGraph:function(){return C;}});var r=n("777fffbe"),a=n("852bbaa9"),i=n("d1751d7c"),o=n("4a5e97b9"),s=n("6d189338"),d=n("a0e77699"),l=n("b21e850b"),u=n("bf67d03f"),c=r._(u),f=n("a99b5a6f"),g=n("2a9f6f82"),p=r._(g),h=n("c9111fc6"),m=a._(h),v=n("10227981"),y=n("4ea0dba8"),b=n("dc5b459d"),x=n("79424ce5"),S=n("47e722d8"),w=r._(S),E=n("405bcac8"),T=n("8334c4f1"),_=n("f4ff228b");let C=e=>{let t=(0,f.useNavigate)(),[n]=(0,f.useSearchParams)(),r=(0,v.getProjectId)(),{height:a}=e,[i,u]=(0,m.useState)(null),[{focusNodeId:g}]=(0,l.useProxyState)(_.knowledgeModelUiState),[{schemaData:h,fetching:S}]=(0,l.useProxyState)(_.knowledgeModelDataState);(0,m.useEffect)(()=>{(0,_.fetchSchemaData)();},[r]),(0,m.useEffect)(()=>()=>{(0,_.setGraphInitValue)();},[]);let C=e=>{(0,_.setFocusNodeId)(e.id),t((0,y.urlPathWithQuery)(d.KNOWLEDGE_MODEL,[{item:{mode:s.GraphMode.tree,projectId:r}}],n));},I=[{key:"node-config",name:c.default.get({id:"spg.KnowledgeModel.components.Graph.ViewNodeConfiguration",dm:"\u67E5\u770B\u8282\u70B9\u914D\u7F6E"}),enable:({type:e,model:t})=>"node"===e&&!(0,x.isStandardPropertyNode)(t),onClick:e=>e&&C(e.model)}];return(0,m.useEffect)(()=>{if(!i||i.destroyed)return;let e=e=>{let t=i.getElementData(e.target.id).data;(0,_.setSchemaInfo)({type:"node",isSchema:!0,id:String(t.id),entityName:t.name,name:t.name,nameZh:t.nameZh}),(0,_.openSchemaDrawer)();},t=e=>{let t=i.getElementData(e.target.id);if((0,x.isStandardPropertyEdge)(t))return;let n=t.data;(0,_.setSchemaInfo)({type:"edge",isSchema:!0,id:String(n.originId),name:n.type,nameZh:n.typeZh,fromName:n.sourceName,toName:n.targetName}),(0,_.openSchemaDrawer)();},n=()=>{(0,_.closeSchemaDrawer)();};return i.on(E.NodeEvent.CLICK,e),i.on(E.EdgeEvent.CLICK,t),i.on(E.CanvasEvent.CLICK,n),()=>{i.off(E.NodeEvent.CLICK,e),i.off(E.EdgeEvent.CLICK,t),i.off(E.CanvasEvent.CLICK,n);};},[i]),(0,o.jsx)(p.default,{spinning:!!S,children:(0,o.jsxs)(b.Graph,{onInit:e=>u(e),isMergeEdge:!0,isSchema:!0,style:{height:a},schemaData:(0,w.default)(h)||x.EMPTY_DATA,locale:(0,f.getLocale)(),focusNodeId:g,afterFirstRender:e=>{g&&(setTimeout(()=>{e.emit(E.NodeEvent.CLICK,{target:{id:g},targetType:"node"});},16),(0,_.setFocusNodeId)());},options:{autoFit:"center"},children:[(0,o.jsx)(b.Search,{allowShortcutKey:!0,alwaysShowBox:!0,onSelectFinish:(e,t)=>{if(!i||i.destroyed)return;let{id:n}=t,r=i.getElementType(n);i.emit(`${r}:click`,{target:{id:n}});},style:{left:223,top:24}}),(0,o.jsx)(b.Contextmenu,{itemTypes:["node"],items:I}),(0,o.jsx)(b.Toolbar,{style:{bottom:100,left:24},items:[b.ToolbarKey.FitView,b.ToolbarKey.ZoomIn,b.ToolbarKey.ZoomOut,b.ToolbarKey.FullScreen,b.ToolbarKey.ExportImg]}),(0,o.jsx)(b.CategoryLegend,{style:{left:24}}),(0,o.jsx)(T.SchemaDrawer,{})]})});};i._(n("ee2536c7"),t);},bc7b36fe:function(e,t,n){e.exports="";},be729dc0:function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.e(t,{deleteUsingGET:function(){return a;},getById:function(){return i;},list:function(){return o;},schemaDiff:function(){return s;},splitPreview:function(){return d;},submit:function(){return l;}});var r=n("5e4a088b");async function a(e,t){return(0,r.request)("/public/v1/builder/job/delete",{method:"GET",params:{...e},...t||{}});}async function i(e,t){return(0,r.request)("/public/v1/builder/job/get",{method:"GET",params:{...e},...t||{}});}async function o(e,t){return(0,r.request)("/public/v1/builder/job/list",{method:"GET",params:{...e},...t||{}});}async function s(e,t){return(0,r.request)("/public/v1/builder/job/schema/diff",{method:"POST",headers:{"Content-Type":"application/json"},data:e,...t||{}});}async function d(e,t){return(0,r.request)("/public/v1/builder/job/split/preview",{method:"POST",headers:{"Content-Type":"application/json"},data:e,...t||{}});}async function l(e,t){return(0,r.request)("/public/v1/builder/job/submit",{method:"POST",headers:{"Content-Type":"application/json"},data:e,...t||{}});}},c0c154a0:function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.d(t,"getConceptRelationDetail",{enumerable:!0,get:function(){return a;}});let r={"RpgSys.ArmorClass/abc__isA__RpgSys.ArmorClass/__ROOT__":{}},a=e=>{let{name:t,startEntity:n,endEntity:a}=e,i=`${n.type}/${n.primaryKey}`,o=`${a.type}/${a.primaryKey}`;return r[`${i}__${t}__${o}`]||r["RpgSys.ArmorClass/abc__isA__RpgSys.ArmorClass/__ROOT__"];};},d3aa0d58:function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.e(t,{BaseBoxDiv:function(){return s;},CardWithStyle:function(){return l;},ContentDiv:function(){return d;},KgsSearchStyle:function(){return u;},TopBoxDiv:function(){return o;}});var r=n("777fffbe"),a=n("a99b5a6f"),i=r._(n("7ed80784"));let o=a.styled.div`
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
`,s=a.styled.div`
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0px 0px 1px 0px #00000014, 0px 1px 2px 0px #190f0f12,
    0px 2px 4px 0px #0000000d;
  min-height: 300px;
  flex: 1;
  padding: ${e=>e.padding||"0px"};
  overflow: auto;
`,d=a.styled.div`
  height: calc(100vh - 48px);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  flex: 1;
`,l=(0,a.styled)(i.default)`
  overflow: hidden;
  display: flex;
  flex-direction: column;
  flex: 1;

  .ant-card-body {
    overflow: hidden;
    padding: 0;
    flex: 1;
  }
`,u=(0,a.createGlobalStyle)`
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
`;},e343dbfb:function(e,t,n){"use strict";var r=n("852bbaa9")._;n.d(t,"__esModule",{value:!0}),n.e(t,{Editor:function(){return p;},MonacoEditor:function(){return f;},default:function(){return h;}});var a=n("777fffbe"),i=n("852bbaa9"),o=n("4a5e97b9"),s=a._(n("bf67d03f")),d=n("a99b5a6f"),l=a._(n("2a9f6f82")),u=i._(n("c9111fc6"));let c=u.default.lazy(()=>Promise.all([n.ensure("lib_monaco-editor"),n.ensure("f44f43fc")]).then(n.dr(r,n.bind(n,"f44f43fc")))),f=e=>(0,o.jsx)(u.Suspense,{fallback:(0,o.jsx)(l.default,{size:"small"}),children:(0,o.jsx)(c,{...e})}),g=d.styled.div`
  position: relative;
  .monaco-placeholder {
    position: absolute;
    display: none;
    white-space: pre-wrap;
    top: 0px;
    left: 38px;
    color: var(--deep-blue-47);
    font-size: 13px;
    pointer-events: none;
    user-select: none;
    line-height: 20px;
  }

  .decorationsOverviewRuler {
    display: none !important;
  }

  .scroll-decoration {
    box-shadow: none !important;
  }

  .monaco-editor {
    outline-width: 0 !important;
  }
`,p=({language:e,autoSize:t=!1,code:n,setCode:r,placeholder:a=s.default.get({id:"spg.components.Editor.PleaseEnter",dm:"\u8BF7\u8F93\u5165"}),options:i={},style:d,className:l,theme:c="light",height:p=0})=>{let[h,m]=(0,u.useState)(p),v=(0,u.useRef)(null),y=(e,t)=>{e.addCommand(t.KeyMod.CtrlCmd|t.KeyCode.Enter,function(){e.getModel();let n=e.getSelection().getStartPosition();e.executeEdits("",[{range:new t.Range(n.lineNumber,n.column,n.lineNumber,n.column),text:"\n"}]),e.setPosition(new t.Position(n.lineNumber+1,n.column));});};function b(e){let t=document.querySelector(".monaco-placeholder");t&&e?(t.style.display="block","off"===x.lineNumbers&&(t.style.left="0px")):t.style.display="none";}(0,u.useEffect)(()=>{b(!n);},[n]);let x=Object.assign({},{wordWrap:"on",wrappingIndent:"indent",minimap:{enabled:!1}},i);return(0,o.jsxs)(g,{ref:v,style:d,className:l,id:"editor-container",children:[(0,o.jsx)(f,{language:e,height:h,value:n,onMount:(e,r)=>{y(e,r),n||b(!0);let a=()=>{var n;let a=e.getOption(r.editor.EditorOption.lineHeight),i=(null===(n=e.getModel())||void 0===n?void 0:n.getLineCount())||1,o=1,s=1/0;"object"==typeof t&&(o=t.minRows||o,s=t.maxRows||s);let d=Math.min(Math.max(i,o),s);m(`${a*d+5}px`);};a(),e.onDidChangeModelContent(a),v.current&&(e.onDidFocusEditorWidget(()=>{var e;null==v||null===(e=v.current)||void 0===e||e.classList.add("focused");}),e.onDidBlurEditorWidget(()=>{var e;null==v||null===(e=v.current)||void 0===e||e.classList.remove("focused");}));},onChange:e=>{null==r||r(e),b(!e);},options:x,theme:c,loading:""}),(0,o.jsx)("div",{className:"monaco-placeholder",children:a})]});};var h=p;},e5825653:function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.d(t,"default",{enumerable:!0,get:function(){return u;}});var r=n("777fffbe"),a=n("4a5e97b9"),i=r._(n("bf67d03f")),o=r._(n("250e4206")),s=r._(n("259f8f45")),d=r._(n("ee9bcf16")),l=n("7a90ec2c"),u=d.default.memo(e=>{let{text:t="",onCopy:n,children:r,iconStyle:d,showTextInMessage:u,...c}=e,f=u?`${t}  `:"";return(0,a.jsx)(l.CopyToClipboard,{text:String(t),onCopy:(e,t)=>{null==n||n(e,t),o.default.success(i.default.get({id:"spg.components.CopyToClipboard.PrefixstrCopySucceeded",dm:"{prefixStr} \u590D\u5236\u6210\u529F"},{prefixStr:f}));},...c,children:r||(0,a.jsx)(s.default,{style:{fontSize:16,marginLeft:4,...d}})});});},ed5d48b2:function(e,t,n){n.d(t,"__esModule",{value:!0}),n.e(t,{closeSchemaDrawer:function(){return o;},knowledgeModelUiState:function(){return a;},openSchemaDrawer:function(){return s;},schemaScriptUiState:function(){return u;},setAdvancedPropertyData:function(){return i;},setFocusNodeId:function(){return d;},setGraphInitValue:function(){return l;}});var r=n("a99b5a6f");let a=(0,r.proxy)({schemaDrawerOpen:!1,advancedPropertyData:void 0}),i=e=>{a.advancedPropertyData=e;},o=()=>{a.schemaDrawerOpen=!1,a.advancedPropertyData=void 0;},s=()=>a.schemaDrawerOpen=!0,d=e=>a.focusNodeId=e,l=e=>{if(e){a.graphInitValue={focusId:String(e)};return;}a.graphInitValue=void 0;},u=(0,r.proxy)({saving:!1});},ee2536c7:function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0}),n.d(t,"KnowledgeModelTreeGraph",{enumerable:!0,get:function(){return x;}});var r=n("777fffbe"),a=n("4a5e97b9"),i=n("6d189338"),o=n("a0e77699"),s=n("b21e850b"),d=n("bcf983fa"),l=r._(n("bf67d03f")),u=n("a99b5a6f"),c=r._(n("2a9f6f82")),f=n("c9111fc6"),g=n("b53a8596"),p=n("10227981"),h=n("4ea0dba8"),m=n("dc5b459d"),v=n("405bcac8"),y=n("8334c4f1"),b=n("f4ff228b");let x=e=>{let t=(0,u.useNavigate)(),[n]=(0,u.useSearchParams)(),[r]=(0,p.useProjectId)(),{height:x}=e,[S,w]=(0,f.useState)(null),[{focusNodeId:E}]=(0,s.useProxyState)(b.knowledgeModelUiState),[{schemaTreeData:T}]=(0,s.useProxyState)(b.knowledgeModelDataState),{isLoading:_}=(0,u.useQuery)({queryFn:b.fetchSchemaTree,queryKey:["fetchSchemaTree",r],staleTime:0,refetchOnMount:!1}),C=(0,d.useMemoizedFn)(e=>{e!==i.rootNode.id&&(null==S||S.emit(v.NodeEvent.CLICK,{target:{id:e}}));}),I=(0,d.useMemoizedFn)(e=>{(0,b.setFocusNodeId)(String(e.id)),t((0,h.urlPathWithQuery)(o.KNOWLEDGE_MODEL,[{item:{mode:"normal",projectId:r}}],n));}),M=[m.ToolbarKey.ZoomIn,m.ToolbarKey.ZoomOut,m.ToolbarKey.FullScreen,m.ToolbarKey.ExportImg],N=[{key:"relation-config",name:l.default.get({id:"spg.KnowledgeModel.components.TreeGraph.ViewRelationshipConfiguration",dm:"\u67E5\u770B\u5173\u7CFB\u914D\u7F6E"}),enable:({type:e,model:t})=>"node"===e&&t.id!==i.rootNode.id,onClick:e=>e&&I(e.model)}];return(0,f.useEffect)(()=>{if(!S||S.destroyed)return;let e=async e=>{var t,n;let r=null===(t=e.target)||void 0===t?void 0:t.id;if(r&&r!==i.rootNode.id&&S){let e=null===(n=S.getElementData(r).data)||void 0===n?void 0:n.schemaType;(0,b.setSchemaInfo)({type:"node",isSchema:!0,id:String(e.id),entityName:e.name,name:e.name,nameZh:e.nameZh}),(0,b.openSchemaDrawer)();}},t=()=>{(0,b.closeSchemaDrawer)();};return S.on(v.NodeEvent.CLICK,e),S.on(v.CanvasEvent.CLICK,t),()=>{S.off(v.NodeEvent.CLICK,e),S.off(v.CanvasEvent.CLICK,t);};},[S]),(0,a.jsx)(c.default,{spinning:!!_||(0,g.isEmpty)(T),children:(0,a.jsxs)(m.TreeGraph,{onInit:e=>w(e),isSchema:!0,data:(0,g.cloneDeep)(T),locale:(0,u.getLocale)(),style:{height:x},begin:[40,64],focusNodeId:E,afterFirstRender:e=>{E&&(setTimeout(()=>{e.emit(v.NodeEvent.CLICK,{target:{id:E},targetType:"node"});}),(0,b.setFocusNodeId)());},children:[(0,a.jsx)(m.Search,{groupConfig:["node"],allowShortcutKey:!0,alwaysShowBox:!0,style:{left:223,top:24},onSelectFinish:C}),(0,a.jsx)(m.Contextmenu,{itemTypes:["node"],items:N}),(0,a.jsx)(m.Toolbar,{items:M,style:{bottom:100,left:24}}),(0,a.jsx)(y.SchemaDrawer,{})]})});};},f4ff228b:function(e,t,n){"use strict";n.d(t,"__esModule",{value:!0});var r=n("d1751d7c");r._(n("075397e0"),t),r._(n("ed5d48b2"),t);}}]);