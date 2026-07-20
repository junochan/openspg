(("undefined"!=typeof globalThis?globalThis:self)["makoChunk_open-semantic-graph"]=("undefined"!=typeof globalThis?globalThis:self)["makoChunk_open-semantic-graph"]||[]).push([["d6a1eff9"],{"2fc64ece":function(e,t,l){l.d(t,"__esModule",{value:!0}),l.e(t,{default:function(){return F;}});var n=l("777fffbe"),d=l("852bbaa9"),i=l("4a5e97b9"),a=l("a34a89f3"),o=n._(a),r=l("bf67d03f"),s=n._(r),u=l("a0e77699"),c=l("a99b5a6f"),f=l("893e3cd4"),g=n._(f),p=l("c9111fc6"),m=d._(p),b=l("10227981"),h=l("5089840f"),v=l("5f976b66"),E=l("c955afb9"),x=n._(E),T=l("5e4a088b");async function R(e,t){return(0,T.request)("/rule/api/getRuleList.json",{method:"GET",params:{...e},...t||{}});}var N=l("a3c18b54"),I=n._(N),_=l("7ed80784"),M=n._(_),L=l("245bf2cc"),y=n._(L),w=l("8b6aa32c"),C=l("e343dbfb"),j=l("27ede792"),O=n._(j),k=l("250e4206"),P=n._(k),S=l("c6c3d0b0"),A=n._(S);let D=(0,c.styled)(O.default)`
  .ant-drawer-header {
    border-bottom: 0;
  }
  .ant-drawer-body {
    padding-top: 0;
    display: flex;
    flex-direction: column;
    height: 100%;
    .dsl-editor-container {
      flex: 1;
      margin-bottom: var(--margin-sm);
      border-radius: var(--border-radius-md);
      border: var(--solid-border);
      overflow: hidden;
    }
    .operate-content {
      width: 100%;
      justify-content: flex-end;
    }
  }
`;async function U(e){return(0,c.request)("/rule/api/updateRule",{method:"POST",headers:{"Content-Type":"application/json"},data:e});}let B=({editing:e=!1,setEditing:t=()=>{},ruleList:l,ruleId:n,onClose:d,prevRule:a,enablePrevRule:o=!1,nextRule:r,enableNextRule:u=!1,btnDisabled:f})=>{var g;let p=(0,b.getProjectId)(),[h,v]=(0,m.useState)((null==l?void 0:null===(g=l.find(e=>e.ruleId===n))||void 0===g?void 0:g.expression)||"");(0,m.useEffect)(()=>{if(n){let e=null==l?void 0:l.find(e=>e.ruleId===n);e&&v(e.expression||"");}},[n,l]);let{run:E,loading:x}=(0,c.useRequest)(U,{manual:!0,formatResult:e=>(e.success&&(P.default.success(s.default.get({id:"spg.KnowledgeModeling.RuleList.RuleDetail.UpdateRuleSucceeded",dm:"\u66F4\u65B0\u89C4\u5219\u6210\u529F"})),d(!0)),e)});return(0,i.jsxs)(D,{width:700,title:s.default.get({id:"spg.KnowledgeModeling.RuleList.RuleDetail.DslDetails",dm:"DSL \u8BE6\u60C5"}),extra:e?(0,i.jsxs)(i.Fragment,{children:[(0,i.jsx)(I.default,{className:"mr8",loading:x,onClick:()=>t(!1),children:s.default.get({id:"spg.KnowledgeModeling.RuleList.RuleDetail.Cancel",dm:"\u53D6\u6D88"})}),(0,i.jsx)(I.default,{type:"primary",disabled:!1,loading:x,onClick:()=>{n&&E({projectId:p,ruleId:n,expression:h});},children:s.default.get({id:"spg.KnowledgeModeling.RuleList.RuleDetail.Save",dm:"\u4FDD\u5B58"})})]}):(0,i.jsx)(i.Fragment,{}),open:!!n,onClose:()=>{x||(t(!1),v(""),d());},children:[(0,i.jsx)("div",{className:"dsl-editor-container",children:(0,i.jsx)(C.MonacoEditor,{options:{readOnly:!e,theme:"light"},value:h,onChange:e=>{v(e||"");}})}),(0,i.jsxs)(A.default,{className:"operate-content",children:[o&&(0,i.jsx)(I.default,{disabled:f,onClick:a,children:s.default.get({id:"spg.KnowledgeModeling.RuleList.RuleDetail.PreviousArticle",dm:"\u4E0A\u4E00\u6761"})}),u&&(0,i.jsx)(I.default,{disabled:f,onClick:r,children:s.default.get({id:"spg.KnowledgeModeling.RuleList.RuleDetail.NextArticle",dm:"\u4E0B\u4E00\u6761"})})]})]});},K=(0,c.styled)(M.default)`
  .flex-row {
    align-items: stretch;
  }
  .rule-table {
    flex: 1;
    .ant-btn-link {
      height: 22px;
      line-height: 1;
    }
    .ant-table-selection-column {
      padding: 0;
    }
  }
`,Y=({searchKey:e})=>{let t=Number((0,b.getProjectId)()),{getPagination:l}=(0,x.default)(),[n,d]=(0,m.useState)(),[a,o]=(0,m.useState)(!1),{data:{result:r=[]}={},isLoading:u,refetch:f}=(0,c.useQuery)(["getRuleList",{projectId:t}],()=>R({projectId:t}),{enabled:!!t}),g=(0,m.useMemo)(()=>{let t=(0,w.isContainsText)(e);return r.filter(l=>{var n,d,i,a;if(!e||t(null===(n=l.startEntity)||void 0===n?void 0:n.name)||t(null===(d=l.startEntity)||void 0===d?void 0:d.nameZh)||t(null===(i=l.objectType)||void 0===i?void 0:i.name)||t(null===(a=l.objectType)||void 0===a?void 0:a.nameZh)||t(l.name)||t(l.nameZh))return!0;let o=v.ruleTypeMapping[l.ruleType].nameZh;return!!(t(l.ruleType)||t(o));});},[e,r]),p=g.length,E=[{title:s.default.get({id:"spg.KnowledgeModeling.RuleList.RuleTable.StartingPoint",dm:"\u8D77\u70B9"}),dataIndex:"startEntity",render:e=>(0,h.getMixedLocaleFieldValue)(e)},{title:s.default.get({id:"spg.KnowledgeModeling.RuleList.RuleTable.Relationship",dm:"\u5173\u7CFB"}),dataIndex:"name",render:(e,t)=>(0,h.getMixedLocaleFieldValue)(t)},{title:s.default.get({id:"spg.KnowledgeModeling.RuleList.RuleTable.End",dm:"\u7EC8\u70B9"}),dataIndex:"objectType",render:e=>(0,h.getMixedLocaleFieldValue)(e)},{title:s.default.get({id:"spg.KnowledgeModeling.RuleList.RuleTable.RuleType",dm:"\u89C4\u5219\u7C7B\u578B"}),dataIndex:"ruleType",render:e=>(0,h.getMixedLocaleFieldValue)(v.ruleTypeMapping[e],{onlyLocale:!0})},{title:s.default.get({id:"spg.KnowledgeModeling.RuleList.RuleTable.ModificationTime",dm:"\u4FEE\u6539\u65F6\u95F4"}),dataIndex:"modifiedDate"},{title:"",key:"operate",fixed:"right",render:(e,t)=>(0,i.jsx)(i.Fragment,{children:(0,i.jsx)(I.default,{type:"link",onClick:()=>{d(t.ruleId),o(!1);},children:s.default.get({id:"spg.KnowledgeModeling.RuleList.RuleTable.Details",dm:"\u8BE6\u60C5"})})})}],T=e=>{let t=g.findIndex(t=>t.ruleId===e);if(-1!==t&&0!==t){let e=t-1;return{ruleId:g[e].ruleId,ruleListIndex:e};}},N=e=>{let{onChange:t,current:n,pageSize:i}=l({total:p}),a=T(e);a?(d(a.ruleId),(n-1)*i+1>a.ruleListIndex+1&&t(n-1,i)):d(void 0);},_=e=>{let t=g.findIndex(t=>t.ruleId===e);if(-1!==t&&t+1!==p){let e=t+1;return{ruleId:g[e].ruleId,ruleListIndex:e};}},M=e=>{let{onChange:t,current:n,pageSize:i}=l({total:p}),a=_(e);a?(d(a.ruleId),n*i<a.ruleListIndex+1&&t(n+1,i)):d(void 0);};return(0,i.jsx)(K,{children:(0,i.jsxs)("div",{className:"flex-row",children:[(0,i.jsx)(y.default,{className:"rule-table",rowKey:"ruleId",columns:E,dataSource:g,loading:u,rowSelection:{selectedRowKeys:n?[n]:void 0,hideSelectAll:!0,renderCell:()=>(0,i.jsx)(i.Fragment,{}),columnWidth:0},scroll:{x:"max-content"},pagination:l({total:p,showQuickJumper:!0})}),(0,i.jsx)(B,{editing:a,setEditing:o,onClose:e=>{d(void 0),o(!1),e&&f();},ruleId:n,ruleList:g||[],btnDisabled:u,prevRule:()=>N(n),enablePrevRule:!!T(n)&&!a,nextRule:()=>M(n),enableNextRule:!!_(n)&&!a})]})});},G=(0,c.styled)(o.default)`
  .search-input {
    width: 288px;
  }
`;function F(){let e=(0,c.useNavigate)(),t=(0,b.getProjectId)(),[l,n]=(0,m.useState)(),d=e=>{n(e.target.value);};return(0,i.jsx)(G,{titleProps:{title:s.default.get({id:"spg.KnowledgeModeling.RuleList.RuleList",dm:"\u89C4\u5219\u5217\u8868"}),showBack:!0,titleExtra:(0,i.jsx)(g.default,{placeholder:s.default.get({id:"spg.KnowledgeModeling.RuleList.PleaseEnterAssociatedEntityConcept",dm:"\u8BF7\u8F93\u5165\u5173\u8054\u5B9E\u4F53/\u6982\u5FF5/\u5173\u7CFB"}),onPressEnter:d,className:"search-input",suffix:(0,i.jsx)(c.Icon,{onClick:d,icon:"ant-design:search-outlined",className:"icon"})})},breadcrumb:!0,goBack:()=>{e(`${u.KNOWLEDGE_MODEL}?projectId=${t}`);},children:(0,i.jsx)(Y,{searchKey:l})});}},"5089840f":function(e,t,l){"use strict";l.d(t,"__esModule",{value:!0}),l.d(t,"getMixedLocaleFieldValue",{enumerable:!0,get:function(){return d;}});let n=l("777fffbe")._(l("bf67d03f")).default.getCurrentLocale(),d=(e={},t)=>{let{fileName:l="name",lang:d=n,fileNameZh:i,onlyLocale:a=!1,defaultValue:o="-"}=t||{},r=i||l+"Zh",s=e["zh-CN"===d?r:l],u=e["zh-CN"===d?l:r];return u||s?u?s?a?s:`${s}(${u})`:u:s:o;};},"5f976b66":function(e,t,l){"use strict";l.d(t,"__esModule",{value:!0}),l.e(t,{CONSTRAINT_TYPE:function(){return a;},INFO_COLUMN:function(){return n;},RELATION_CATEGORY:function(){return o;},RELATION_DIRECTION:function(){return i;},RULE_TYPE:function(){return d;},baseSchemePropertyNameMap:function(){return h;},infoColumnMapping:function(){return p;},relationDirectionMapping:function(){return b;},ruleTypeMapping:function(){return m;}});var n,d,i,a,o,r,s,u,c,f,g=l("777fffbe")._(l("bf67d03f"));(r=n||(n={}))[r.NAME=0]="NAME",r[r.DESCRIPTION=1]="DESCRIPTION",r[r.MODIFY_TIME=2]="MODIFY_TIME",r[r.KNOWLEDGE_COUNT=3]="KNOWLEDGE_COUNT",r[r.SOURCE=4]="SOURCE",r[r.TARGET=5]="TARGET",r[r.RELATION_DIRECTION=6]="RELATION_DIRECTION";let p={0:g.default.get({id:"spg.src.constants.knowledgeBuild.Name",dm:"\u540D\u79F0"}),1:g.default.get({id:"spg.src.constants.knowledgeBuild.Description",dm:"\u63CF\u8FF0"}),2:g.default.get({id:"spg.src.constants.knowledgeBuild.LastEditTime",dm:"\u6700\u8FD1\u7F16\u8F91\u65F6\u95F4"}),3:g.default.get({id:"spg.src.constants.knowledgeBuild.CumulativeQuantityOfKnowledge",dm:"\u77E5\u8BC6\u7D2F\u79EF\u6570\u91CF"}),4:g.default.get({id:"spg.src.constants.knowledgeBuild.StartingPoint",dm:"\u8D77\u70B9"}),5:g.default.get({id:"spg.src.constants.knowledgeBuild.End",dm:"\u7EC8\u70B9"}),6:g.default.get({id:"spg.src.constants.knowledgeBuild.RelationshipType",dm:"\u5173\u7CFB\u7C7B\u578B"})};(s=d||(d={})).RELATION="RELATION",s.PROPERTY="PROPERTY",s.CONCEPT="CONCEPT";let m={RELATION:{name:"RELATION",nameZh:g.default.get({id:"spg.src.constants.knowledgeBuild.RelationshipRules",dm:"\u5173\u7CFB\u89C4\u5219"})},PROPERTY:{name:"PROPERTY",nameZh:g.default.get({id:"spg.src.constants.knowledgeBuild.AttributeRules",dm:"\u5C5E\u6027\u89C4\u5219"})},CONCEPT:{name:"CONCEPT",nameZh:g.default.get({id:"spg.src.constants.knowledgeBuild.ConceptRules",dm:"\u6982\u5FF5\u89C4\u5219"})}};(u=i||(i={})).TRANSITIVE="TRANSITIVE",u.BOTH="BOTH",u.SINGLE="SINGLE",u.NULL="NULL";let b={TRANSITIVE:g.default.get({id:"spg.src.constants.knowledgeBuild.TransferRelationship",dm:"\u4F20\u9012\u5173\u7CFB"}),BOTH:g.default.get({id:"spg.src.constants.knowledgeBuild.SymmetricRelation",dm:"\u5BF9\u79F0\u5173\u7CFB"}),SINGLE:g.default.get({id:"spg.src.constants.knowledgeBuild.OneWayRelationship",dm:"\u5355\u5411\u5173\u7CFB"}),NULL:g.default.get({id:"spg.src.constants.knowledgeBuild.None",dm:"\u65E0"})};(c=a||(a={})).UNIQUE="UNIQUE",c.REQUIRE="REQUIRE",c.ENUM="ENUM",c.MAXIMUM_LT_OE="MAXIMUM_LT_OE",c.MAXIMUM_LT="MAXIMUM_LT",c.MINIMUM_GT_OE="MINIMUM_GT_OE",c.MINIMUM_GT="MINIMUM_GT",c.REGULAR="REGULAR",c.MULTIVALUE="MULTIVALUE",(f=o||(o={})).BASIC="BASIC_TYPE",f.CONCEPT="CONCEPT_TYPE",f.ENTITY="ENTITY_TYPE",f.EVENT="EVENT_TYPE",f.STANDARD="STANDARD_TYPE",f.ONE_LEVEL="ONE_LEVEL_TYPE";let h={id:"ID",name:g.default.get({id:"spg.src.constants.knowledgeBuild.Name",dm:"\u540D\u79F0"}),description:g.default.get({id:"spg.src.constants.knowledgeBuild.Description",dm:"\u63CF\u8FF0"}),__from_id__:g.default.get({id:"spg.src.constants.knowledgeBuild.StartingPoint",dm:"\u8D77\u70B9"}),__to_id__:g.default.get({id:"spg.src.constants.knowledgeBuild.End",dm:"\u7EC8\u70B9"})};},"82f158a8":function(e,t,l){"use strict";l.d(t,"__esModule",{value:!0}),l.d(t,"Title",{enumerable:!0,get:function(){return o;}});var n=l("4a5e97b9"),d=l("a99b5a6f");l("c9111fc6");var i=l("b53a8596");let a=d.styled.div`
  .header {
    color: var(--dark-shade-85);
    font-weight: var(--font-medium);
    font-size: ${({$level:e})=>"page"===e?"var(--h1-font-size)":"var(--h3-font-size)"};
    line-height: ${({$level:e})=>"page"===e?"28px":"24px"};
  }
`,o=({className:e,style:t,level:l="page",title:o,titleExtra:r,showBack:s=!1,goBackCb:u,children:c})=>{let f=(0,d.useNavigate)();return(0,n.jsxs)(a,{$level:l,className:e,style:t,children:[(0,n.jsxs)("div",{className:"flex-row mb16",children:[(0,n.jsxs)("div",{className:"header",children:[s&&(0,n.jsx)(d.Icon,{className:"icon mr8 pointer",icon:"ant-design:arrow-left-outlined",onClick:()=>(0,i.isFunction)(u)?u():f(-1)}),o]}),(0,n.jsx)("div",{children:r})]}),(0,n.jsx)("div",{children:c})]});};},a34a89f3:function(e,t,l){l.d(t,"__esModule",{value:!0}),l.e(t,{default:function(){return _;}});var n=l("777fffbe"),d=l("852bbaa9"),i=l("4a5e97b9"),a=l("a99b5a6f"),o=l("009640c6"),r=n._(o),s=l("c9111fc6"),u=d._(s),c=l("f08e7e25"),f=n._(c),g=l("bf67d03f"),p=n._(g),m=l("38719f2e"),b=n._(m),h=l("4ea0dba8"),v=l("11bbb626"),E=n._(v);let{Item:x}=b.default,T=a.styled.div`
  .ant-breadcrumb {
    position: relative;
    left: -8px;
    ol > li {
      .ant-breadcrumb-separator {
        margin: 0;
      }
      .ant-breadcrumb-link {
        .link-breadcrumb-item {
          border-radius: 4px;
          padding: 4px 4px;
          margin-inline: 4px;
          color: var(--deep-blue-47);
          &:hover {
            color: var(--deep-blue-68);
            background-color: var(--hover-color);
          }
        }
      }
      .span-breadcrumb-item {
        color: var(--deep-blue-65);
        padding: 4px var(--padding-mini);
      }
    }
  }
`;var R=l("82f158a8");let N=(0,a.styled)(e=>{let{items:t,wrapperStyle:l,...n}=e,d=(0,a.useSelectedRoutes)(),o=(0,a.useNavigate)(),[r]=(0,a.useSearchParams)(),s=(0,u.useMemo)(()=>{if(t)return t;let e=[];return null==d||d.forEach((t,l)=>{var n,i,a,o,r,s,u,c;(null==t?void 0:null===(n=t.route)||void 0===n?void 0:n.name)&&((0,E.default)(null==t?void 0:null===(i=t.route)||void 0===i?void 0:i.name)?e.push({key:t.pathnameBase,title:p.default.get(null==t?void 0:null===(a=t.route)||void 0===a?void 0:a.name),href:l+1!==d.length?(null==t?void 0:null===(o=t.route)||void 0===o?void 0:o.navPath)||(null==t?void 0:null===(r=t.route)||void 0===r?void 0:r.path):void 0}):e.push({key:t.pathnameBase,title:null==t?void 0:null===(s=t.route)||void 0===s?void 0:s.name,href:l+1!==d.length?(null==t?void 0:null===(u=t.route)||void 0===u?void 0:u.navPath)||(null==t?void 0:null===(c=t.route)||void 0===c?void 0:c.path):void 0}));}),e;},[d]),c=e=>{o((0,h.urlPathWithQuery)(e,[],r));};return(0,i.jsx)(T,{style:{...l},children:(0,i.jsx)(b.default,{...n,children:s.map(e=>(0,i.jsx)(x,{children:e.href?(0,i.jsx)("a",{className:"link-breadcrumb-item",onClick:()=>c(e.href),children:e.title}):(0,i.jsx)("span",{className:"span-breadcrumb-item",children:e.title})},e.key))})});})`
  &.breadcrumb {
    margin-bottom: 10px;
  }
`,I=a.styled.div`
  position: relative;
  padding: 0 var(--padding-lg) var(--padding-lg);
  &.layout-with-breadcrumb {
    padding-top: 12px;
  }
  &.layout-without-breadcrumb {
    padding-top: 24px;
  }
`,_=({children:e,breadcrumb:t=!1,loading:l,title:n,goBack:d,showBack:a,titleProps:o,className:s,...u})=>{if(l)return(0,i.jsx)(r.default,{active:!0});let c=!!t;return(0,i.jsxs)(I,{...u,className:(0,f.default)([{"layout-without-breadcrumb":!c},{"layout-with-breadcrumb":c},s]),children:[!1!==t&&(0,i.jsx)(N,{className:"breadcrumb",...t}),(n||(null==o?void 0:o.title))&&(0,i.jsx)(R.Title,{level:"page",title:n,goBackCb:d,showBack:a,...o}),e]});};},c955afb9:function(e,t,l){"use strict";l.d(t,"__esModule",{value:!0}),l.d(t,"default",{enumerable:!0,get:function(){return a;}});var n=l("777fffbe")._(l("bf67d03f")),d=l("c9111fc6");let i={showSizeChanger:!0};function a(e){let[t,l]=(0,d.useState)(e??10),[a,o]=(0,d.useState)(1),r=t*(a-1)+1,s=t*a,u=e=>n.default.get({id:"spg.src.hooks.usePagination.StartinfonoArticleEndinfonoTotalIn",dm:"\u7B2C {startInfoNo} - {endInfoNo} \u6761 / \u5171 {total} \u6761 "},{startInfoNo:r,endInfoNo:s,total:e}),c=(e,t)=>{l(t),o(e);},f=({total:e=0,showTotal:l,...n})=>({pageSize:t,current:a,total:e,getPagination:f,onChange:c,showTotal:l?u:void 0,...i,...n});return{pageSize:t,pageNumber:a,page:a,size:t,limit:t,resetPageNumber:()=>{o(1);},getPagination:f,changePagination:c};}},e343dbfb:function(e,t,l){"use strict";var n=l("852bbaa9")._;l.d(t,"__esModule",{value:!0}),l.e(t,{Editor:function(){return p;},MonacoEditor:function(){return f;},default:function(){return m;}});var d=l("777fffbe"),i=l("852bbaa9"),a=l("4a5e97b9"),o=d._(l("bf67d03f")),r=l("a99b5a6f"),s=d._(l("2a9f6f82")),u=i._(l("c9111fc6"));let c=u.default.lazy(()=>Promise.all([l.ensure("lib_monaco-editor"),l.ensure("f44f43fc")]).then(l.dr(n,l.bind(l,"f44f43fc")))),f=e=>(0,a.jsx)(u.Suspense,{fallback:(0,a.jsx)(s.default,{size:"small"}),children:(0,a.jsx)(c,{...e})}),g=r.styled.div`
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
`,p=({language:e,autoSize:t=!1,code:l,setCode:n,placeholder:d=o.default.get({id:"spg.components.Editor.PleaseEnter",dm:"\u8BF7\u8F93\u5165"}),options:i={},style:r,className:s,theme:c="light",height:p=0})=>{let[m,b]=(0,u.useState)(p),h=(0,u.useRef)(null),v=(e,t)=>{e.addCommand(t.KeyMod.CtrlCmd|t.KeyCode.Enter,function(){e.getModel();let l=e.getSelection().getStartPosition();e.executeEdits("",[{range:new t.Range(l.lineNumber,l.column,l.lineNumber,l.column),text:"\n"}]),e.setPosition(new t.Position(l.lineNumber+1,l.column));});};function E(e){let t=document.querySelector(".monaco-placeholder");t&&e?(t.style.display="block","off"===x.lineNumbers&&(t.style.left="0px")):t.style.display="none";}(0,u.useEffect)(()=>{E(!l);},[l]);let x=Object.assign({},{wordWrap:"on",wrappingIndent:"indent",minimap:{enabled:!1}},i);return(0,a.jsxs)(g,{ref:h,style:r,className:s,id:"editor-container",children:[(0,a.jsx)(f,{language:e,height:m,value:l,onMount:(e,n)=>{v(e,n),l||E(!0);let d=()=>{var l;let d=e.getOption(n.editor.EditorOption.lineHeight),i=(null===(l=e.getModel())||void 0===l?void 0:l.getLineCount())||1,a=1,o=1/0;"object"==typeof t&&(a=t.minRows||a,o=t.maxRows||o);let r=Math.min(Math.max(i,a),o);b(`${d*r+5}px`);};d(),e.onDidChangeModelContent(d),h.current&&(e.onDidFocusEditorWidget(()=>{var e;null==h||null===(e=h.current)||void 0===e||e.classList.add("focused");}),e.onDidBlurEditorWidget(()=>{var e;null==h||null===(e=h.current)||void 0===e||e.classList.remove("focused");}));},onChange:e=>{null==n||n(e),E(!e);},options:x,theme:c,loading:""}),(0,a.jsx)("div",{className:"monaco-placeholder",children:d})]});};var m=p;},f08e7e25:function(e,t,l){"use strict";l.d(t,"__esModule",{value:!0}),l.d(t,"default",{enumerable:!0,get:function(){return n;}});var n=l("777fffbe")._(l("6b04140e")).default;}}]);