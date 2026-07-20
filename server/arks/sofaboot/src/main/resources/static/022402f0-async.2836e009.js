(("undefined"!=typeof globalThis?globalThis:self)["makoChunk_open-semantic-graph"]=("undefined"!=typeof globalThis?globalThis:self)["makoChunk_open-semantic-graph"]||[]).push([["022402f0"],{"538f903f":function(e,t,a){"use strict";a.d(t,"__esModule",{value:!0}),a.d(t,"default",{enumerable:!0,get:function(){return d;}});var l=a("777fffbe"),r=a("4a5e97b9"),i=l._(a("a3c18b54")),s=l._(a("8aa5f6fa")),d=l._(a("c9111fc6")).default.memo(e=>{let{tip:t,tooltipProps:a,children:l,...d}=e;return(0,r.jsx)(s.default,{...a,title:t,children:(0,r.jsx)(i.default,{...d,children:l})});});},"82f158a8":function(e,t,a){"use strict";a.d(t,"__esModule",{value:!0}),a.d(t,"Title",{enumerable:!0,get:function(){return d;}});var l=a("4a5e97b9"),r=a("a99b5a6f");a("c9111fc6");var i=a("b53a8596");let s=r.styled.div`
  .header {
    color: var(--dark-shade-85);
    font-weight: var(--font-medium);
    font-size: ${({$level:e})=>"page"===e?"var(--h1-font-size)":"var(--h3-font-size)"};
    line-height: ${({$level:e})=>"page"===e?"28px":"24px"};
  }
`,d=({className:e,style:t,level:a="page",title:d,titleExtra:o,showBack:n=!1,goBackCb:u,children:c})=>{let f=(0,r.useNavigate)();return(0,l.jsxs)(s,{$level:a,className:e,style:t,children:[(0,l.jsxs)("div",{className:"flex-row mb16",children:[(0,l.jsxs)("div",{className:"header",children:[n&&(0,l.jsx)(r.Icon,{className:"icon mr8 pointer",icon:"ant-design:arrow-left-outlined",onClick:()=>(0,i.isFunction)(u)?u():f(-1)}),d]}),(0,l.jsx)("div",{children:o})]}),(0,l.jsx)("div",{children:c})]});};},"9f577427":function(e,t,a){a.d(t,"__esModule",{value:!0}),a.e(t,{default:function(){return I;}});var l=a("777fffbe"),r=a("852bbaa9"),i=a("4a5e97b9"),s=a("bf67d03f"),d=l._(s),o=a("2702c516"),n=l._(o),u=a("29bdce5e"),c=l._(u),f=a("0572922f"),m=l._(f),p=a("c9111fc6"),g=r._(p),h=a("1ab43453"),b=l._(h),v=a("282e4967"),j=a("c6c3d0b0"),x=l._(j),y=a("bb2fd17c"),P=a("a99b5a6f");let _=["useSearchUserInfo","getSearchUserInfo"],S=e=>{let{queryKeyword:t}=e??{};return(0,P.useQuery)({queryKey:[..._,t],queryFn:async()=>{if(!t)return[];let{result:e}=await (0,y.fuzzySearchAccounts)({queryStr:t});return Array.isArray(e)?e:[];},enabled:!!t});};var N=a("23b82f00"),E=l._(N),C=a("2a9f6f82"),w=l._(C),k=a("b53a8596");let M=e=>{let{loading:t,value:a,onSearch:l,configOptions:r,...s}=e,{delay:o=500}=r??{},n=(0,k.debounce)(e=>null==l?void 0:l(e),o);return(0,i.jsx)(m.default,{value:a,loading:t,allowClear:!0,showSearch:!0,filterOption:!1,onSearch:n,dropdownRender:e=>(0,i.jsx)(w.default,{spinning:t,children:e}),notFoundContent:(0,i.jsx)(E.default,{image:E.default.PRESENTED_IMAGE_SIMPLE,description:d.default.get({id:"spg.components.SelectUserModal.SearchSelect.NoData",dm:"\u6682\u65E0\u6570\u636E"})}),placeholder:d.default.get({id:"spg.components.SelectUserModal.SearchSelect.PleaseEnter",dm:"\u8BF7\u8F93\u5165"}),...s});},T=e=>{let{showProfilePicture:t}=(0,v.useEnv)(),{className:a,style:l,defaultValue:r,value:s,disabledOptions:d=[],...o}=e,n=r??s,[u,c]=(0,g.useState)(),{isFetching:f,data:m=[]}=S({queryKeyword:u}),p=(0,g.useMemo)(()=>null==m?void 0:m.map(e=>{let{employeeCardPic:a=`https://work.alipay-corp.com/photo/${e.workNo}.80x80.jpg`,nickName:l="",realName:r="",workNo:s="",account:o=""}=e;return{...e,label:(0,i.jsxs)(x.default,{children:[t&&(0,i.jsx)(b.default,{src:a}),(0,i.jsxs)(x.default,{direction:"vertical",size:0,children:[(0,i.jsx)("span",{style:{color:"#000000d9",fontSize:"12px",fontWeight:400},children:`${l}(${r})`}),(0,i.jsx)("span",{style:{color:"#000000a6",fontSize:"12px"},children:o})]})]}),displayLabel:(0,i.jsxs)(x.default,{children:[t&&(0,i.jsx)(b.default,{src:a}),(0,i.jsx)(x.default,{direction:"horizontal",size:0,children:(0,i.jsx)("span",{style:{color:"#000000d9",fontSize:"12px",fontWeight:400},children:`${l}(${r} ${o})`})})]}),value:s,disabled:d.includes(s)};}),[m,d]);return(0,g.useEffect)(()=>{n&&"string"==typeof n&&c(n);},[n]),(0,i.jsx)(M,{...o,defaultValue:r,value:s,dropdownMatchSelectWidth:!0,loading:f,options:p,optionLabelProp:"displayLabel",onSearch:c,configOptions:{delay:1e3}});},R=g.default.memo(e=>(0,i.jsx)(T,{...e}));var I=e=>{let{title:t,open:a,onOk:l,onCancel:r}=e,[s]=n.default.useForm();return(0,i.jsx)(c.default,{title:t||d.default.get({id:"spg.components.SelectUserModal.AddMembers",dm:"\u6DFB\u52A0\u6210\u5458"}),open:a,onOk:()=>{s.validateFields().then(e=>{l({...e}),s.resetFields();});},onCancel:r,width:800,children:(0,i.jsxs)(n.default,{form:s,preserve:!1,children:[(0,i.jsx)(n.default.Item,{label:d.default.get({id:"spg.components.SelectUserModal.User",dm:"\u7528\u6237"}),name:"userNos",rules:[{required:!0}],children:(0,i.jsx)(R,{mode:"multiple"})}),(0,i.jsx)(n.default.Item,{label:d.default.get({id:"spg.components.SelectUserModal.Role",dm:"\u89D2\u8272"}),name:"roleType",rules:[{required:!0}],initialValue:"MEMBER",children:(0,i.jsx)(m.default,{style:{width:180},options:[{label:"MEMBER",value:"MEMBER"},{label:"OWNER",value:"OWNER"}]})})]})});};},a34a89f3:function(e,t,a){a.d(t,"__esModule",{value:!0}),a.e(t,{default:function(){return N;}});var l=a("777fffbe"),r=a("852bbaa9"),i=a("4a5e97b9"),s=a("a99b5a6f"),d=a("009640c6"),o=l._(d),n=a("c9111fc6"),u=r._(n),c=a("f08e7e25"),f=l._(c),m=a("bf67d03f"),p=l._(m),g=a("38719f2e"),h=l._(g),b=a("4ea0dba8"),v=a("11bbb626"),j=l._(v);let{Item:x}=h.default,y=s.styled.div`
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
`;var P=a("82f158a8");let _=(0,s.styled)(e=>{let{items:t,wrapperStyle:a,...l}=e,r=(0,s.useSelectedRoutes)(),d=(0,s.useNavigate)(),[o]=(0,s.useSearchParams)(),n=(0,u.useMemo)(()=>{if(t)return t;let e=[];return null==r||r.forEach((t,a)=>{var l,i,s,d,o,n,u,c;(null==t?void 0:null===(l=t.route)||void 0===l?void 0:l.name)&&((0,j.default)(null==t?void 0:null===(i=t.route)||void 0===i?void 0:i.name)?e.push({key:t.pathnameBase,title:p.default.get(null==t?void 0:null===(s=t.route)||void 0===s?void 0:s.name),href:a+1!==r.length?(null==t?void 0:null===(d=t.route)||void 0===d?void 0:d.navPath)||(null==t?void 0:null===(o=t.route)||void 0===o?void 0:o.path):void 0}):e.push({key:t.pathnameBase,title:null==t?void 0:null===(n=t.route)||void 0===n?void 0:n.name,href:a+1!==r.length?(null==t?void 0:null===(u=t.route)||void 0===u?void 0:u.navPath)||(null==t?void 0:null===(c=t.route)||void 0===c?void 0:c.path):void 0}));}),e;},[r]),c=e=>{d((0,b.urlPathWithQuery)(e,[],o));};return(0,i.jsx)(y,{style:{...a},children:(0,i.jsx)(h.default,{...l,children:n.map(e=>(0,i.jsx)(x,{children:e.href?(0,i.jsx)("a",{className:"link-breadcrumb-item",onClick:()=>c(e.href),children:e.title}):(0,i.jsx)("span",{className:"span-breadcrumb-item",children:e.title})},e.key))})});})`
  &.breadcrumb {
    margin-bottom: 10px;
  }
`,S=s.styled.div`
  position: relative;
  padding: 0 var(--padding-lg) var(--padding-lg);
  &.layout-with-breadcrumb {
    padding-top: 12px;
  }
  &.layout-without-breadcrumb {
    padding-top: 24px;
  }
`,N=({children:e,breadcrumb:t=!1,loading:a,title:l,goBack:r,showBack:s,titleProps:d,className:n,...u})=>{if(a)return(0,i.jsx)(o.default,{active:!0});let c=!!t;return(0,i.jsxs)(S,{...u,className:(0,f.default)([{"layout-without-breadcrumb":!c},{"layout-with-breadcrumb":c},n]),children:[!1!==t&&(0,i.jsx)(_,{className:"breadcrumb",...t}),(l||(null==d?void 0:d.title))&&(0,i.jsx)(P.Title,{level:"page",title:l,goBackCb:r,showBack:s,...d}),e]});};},c1aa5a50:function(e,t,a){a.d(t,"__esModule",{value:!0}),a.e(t,{default:function(){return W;}});var l=a("777fffbe"),r=a("852bbaa9"),i=a("4a5e97b9"),s=a("a34a89f3"),d=l._(s),o=a("538f903f"),n=l._(o),u=a("282e4967"),c=a("54db9362"),f=a("bf67d03f"),m=l._(f),p=a("9f577427"),g=l._(p),h=a("337ef38b"),b=a("a99b5a6f"),v=a("a3c18b54"),j=l._(v),x=a("893e3cd4"),y=l._(x),P=a("250e4206"),_=l._(P),S=a("d935c0d9"),N=l._(S),E=a("0572922f"),C=l._(E),w=a("2a9f6f82"),k=l._(w),M=a("c9111fc6"),T=r._(M),R=a("10227981"),I=a("7ed80784"),z=l._(I),O=a("245bf2cc"),A=l._(O);let B=(0,b.styled)(A.default)`
  flex: 1;
  overflow: scroll;

  .ant-table-thead {
    position: sticky;
    top: 0;
    z-index: 1;
  }

  .ant-table-tbody > tr > td {
    padding: 8px;
  }

  .ant-table-pagination {
    position: sticky;
    bottom: 0;
    z-index: 1;
    background: #fff;
    padding: 16px 0;
    margin: 0;
  }
`,U=(0,b.styled)(z.default)`
  height: calc(100vh - 164px);

  .ant-card-body,
  .ant-spin-nested-loading,
  .ant-spin-container {
    height: 100%;
  }

  .ant-spin-container {
    display: flex;
    flex-direction: column;
  }
`,L=m.default.get({id:"spg.ProjectConfig.Permission.OwnerOrSuperTubeOnly",dm:"\u4EC5Owner\u6216\u8D85\u7BA1\u53EF\u64CD\u4F5C"});var W=()=>{var e;let t=Number((0,R.getProjectId)()),{showProfilePicture:a}=(0,u.useEnv)(),{userInfo:l}=(0,c.useUserInfo)({resourceTag:"KNOWLEDGE_BASE",resourceId:Number((0,R.getProjectId)())}),[r]=(null==l?void 0:l.permissionList)||[],s=null==l?void 0:null===(e=l.permissionList)||void 0===e?void 0:e.some(e=>{var t;return["SUPER","OWNER"].includes(null===(t=e.accountRoleInfo)||void 0===t?void 0:t.roleName);}),[o,f]=(0,T.useState)(!1),[p,v]=(0,T.useState)(""),[x,P]=(0,T.useState)(""),[S,E]=(0,T.useState)({pageSize:10,current:1,total:0}),{isFetching:w,refetch:M,data:I={data:[],total:0}}=(0,b.useQuery)({queryFn:async()=>{let e=await (0,h.getPermissionList)({resourceTag:"KNOWLEDGE_BASE",resourceId:t,queryStr:p,roleType:x,pageNo:S.current,pageSize:S.pageSize});if(e.success&&e.result)return e.result;},queryKey:["getPermissionList",t,p,x,S],enabled:!1,retry:!1});(0,T.useEffect)(()=>{M();},[t,p,x,S]);let{run:z,loading:O}=(0,b.useRequest)(h.create,{manual:!0,formatResult:e=>(e.success&&(_.default.success(m.default.get({id:"spg.ProjectConfig.Permission.AddedSuccessfully",dm:"\u6DFB\u52A0\u6210\u529F"})),f(!1),M()),e)}),{run:A,loading:W}=(0,b.useRequest)(h.deleteUsingDELETE,{manual:!0,formatResult:e=>(e.success&&(_.default.success(m.default.get({id:"spg.ProjectConfig.Permission.RemovalSucceeded",dm:"\u79FB\u9664\u6210\u529F"})),M()),e)}),{run:$,loading:q}=(0,b.useRequest)(h.update,{manual:!0,formatResult:e=>(e.success&&(_.default.success(m.default.get({id:"spg.ProjectConfig.Permission.UpdateSucceeded",dm:"\u66F4\u65B0\u6210\u529F"})),M()),e)}),D=[{title:"ID",key:"userName",render:(e,t)=>(0,i.jsxs)("div",{children:[a&&(0,i.jsx)("img",{src:`https://work.alipay-corp.com/photo/${t.userNo}.80x80.jpg`,style:{marginRight:5,borderRadius:"50%",width:26,height:26}}),(0,i.jsx)("span",{children:t.userName||t.userNo})]})},{title:m.default.get({id:"spg.ProjectConfig.Permission.Permissions",dm:"\u6743\u9650"}),key:"roleName",render:(e,t)=>{var a;return(0,i.jsx)(C.default,{style:{width:200},disabled:!s,options:[{label:m.default.get({id:"spg.ProjectConfig.Permission.ProjectAdministratorOwner",dm:"\u9879\u76EE\u7BA1\u7406\u5458\uFF08Owner\uFF09"}),value:"OWNER"},{label:m.default.get({id:"spg.ProjectConfig.Permission.ProjectMember",dm:"\u9879\u76EE\u6210\u5458\uFF08Member\uFF09"}),value:"MEMBER"}],value:null===(a=t.accountRoleInfo)||void 0===a?void 0:a.roleName,onChange:e=>{$({id:t.id},{id:t.id,roleType:e,resourceIds:[t.resourceId],resourceTag:t.resourceTag,userNos:[t.userNo]});}});}},{title:m.default.get({id:"spg.ProjectConfig.Permission.Operation",dm:"\u64CD\u4F5C"}),width:120,render:(e,t)=>(0,i.jsx)(N.default,{title:`\u{786E}\u{5B9A}\u{79FB}\u{9664} ${t.userName||t.userNo} \u{5417}\u{FF1F}`,okText:m.default.get({id:"spg.ProjectConfig.Permission.Determine",dm:"\u786E\u5B9A"}),cancelText:m.default.get({id:"spg.ProjectConfig.Permission.Cancel",dm:"\u53D6\u6D88"}),onConfirm:()=>{A({id:t.id},{id:t.id,resourceIds:[t.resourceId],resourceTag:t.resourceTag,userNos:[t.userNo]});},children:(null==r?void 0:r.userNo)===t.userNo?(0,i.jsx)(j.default,{type:"link",children:m.default.get({id:"spg.ProjectConfig.Permission.Exit",dm:"\u9000\u51FA"})}):(0,i.jsx)(n.default,{disabled:!s,tip:s?"":L,type:"link",children:m.default.get({id:"spg.ProjectConfig.Permission.Remove",dm:"\u79FB\u9664"})})})}];return(0,i.jsxs)(d.default,{titleProps:{title:m.default.get({id:"spg.ProjectConfig.Permission.Permissions",dm:"\u6743\u9650"})},children:[(0,i.jsx)(U,{children:(0,i.jsxs)(k.default,{spinning:w||O||W||q,children:[(0,i.jsxs)("div",{style:{display:"flex",alignItems:"center",justifyContent:"space-between",marginBottom:16},children:[(0,i.jsx)("div",{children:m.default.get({id:"spg.ProjectConfig.Permission.TotalOfDatatotalPeople",dm:"\u5171 {dataTotal} \u4EBA"},{dataTotal:I.total})}),(0,i.jsxs)("div",{children:[(0,i.jsx)("span",{children:m.default.get({id:"spg.ProjectConfig.Permission.PermissionType",dm:"\u6743\u9650\u7C7B\u578B\uFF1A"})}),(0,i.jsx)(C.default,{style:{width:150},className:"mr16",value:x,placeholder:m.default.get({id:"spg.ProjectConfig.Permission.PleaseSelectAPermissionType",dm:"\u8BF7\u9009\u62E9\u6743\u9650\u7C7B\u578B"}),disabled:!1,options:[{label:m.default.get({id:"spg.ProjectConfig.Permission.All",dm:"\u5168\u90E8"}),value:""},{label:m.default.get({id:"spg.ProjectConfig.Permission.ProjectAdministrator",dm:"\u9879\u76EE\u7BA1\u7406\u5458"}),value:"OWNER"},{label:m.default.get({id:"spg.ProjectConfig.Permission.ProjectMembers",dm:"\u9879\u76EE\u6210\u5458"}),value:"MEMBER"}],onChange:P}),(0,i.jsx)(y.default.Search,{style:{width:255},className:"mr24",placeholder:m.default.get({id:"spg.ProjectConfig.Permission.EnterUserNameToSearch",dm:"\u8F93\u5165\u7528\u6237\u540D\u79F0\u641C\u7D22"}),allowClear:!0,onSearch:v}),(0,i.jsx)(n.default,{disabled:!s,tip:s?"":L,type:"primary",onClick:()=>{f(!0);},children:m.default.get({id:"spg.ProjectConfig.Permission.AddMembers",dm:"\u6DFB\u52A0\u6210\u5458"})})]})]}),(0,i.jsx)(B,{showHeader:!0,columns:D,dataSource:I.data,onChange:e=>{E({pageSize:e.pageSize,current:e.current});},pagination:{position:["bottomRight"],total:I.total,current:S.current,pageSize:S.pageSize,showSizeChanger:!0,showQuickJumper:!0}})]})}),(0,i.jsx)(g.default,{open:o,onOk:e=>{z({resourceTag:"KNOWLEDGE_BASE",resourceIds:[t],roleType:e.roleType,userNos:e.userNos});},onCancel:()=>{f(!1);}})]});};},f08e7e25:function(e,t,a){"use strict";a.d(t,"__esModule",{value:!0}),a.d(t,"default",{enumerable:!0,get:function(){return l;}});var l=a("777fffbe")._(a("6b04140e")).default;}}]);